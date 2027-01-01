---
title: Understanding the Java SPI
description: How Java finds implementations at runtime with ServiceLoader and META-INF/services, shown with a small report exporter.
date: "2027-01-01"
readTime: "4 min read"
---

You add the PostgreSQL driver to your project, call `DriverManager.getConnection(...)`, and it works. Your code never mentions a PostgreSQL class, so how does Java find it?

The answer is the **Service Provider Interface** (SPI): a contract that others implement, plus a way to find those implementations at runtime.

To see how it works, we are going to build a small report exporter where each format is a separate JAR. You will need Java 17 or newer, and macOS or Linux for the script. There is no Maven or Gradle, so nothing is hidden. You can find the [full project in my GitHub repository](https://github.com/GeorgeDanicico/tech-blog/tree/main/examples/spi-demo).

## The project

```text
spi-demo/
├── exporter-api/     the contract
├── exporter-csv/     one implementation
├── exporter-json/    another implementation
└── app/              uses whatever it finds
```

The app and both implementations compile against `exporter-api` only. They know nothing about each other. I left the imports out of the snippets below, and each one links to the full file.

## Define the contract

The SPI itself is an ordinary interface, [`Exporter.java`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/exporter-api/demo/api/Exporter.java):

```java
public interface Exporter {
    String format();

    String export(List<Sale> sales);
}
```

`Sale` is a small record with a `product` and a `quantity`.

## Implement it

An implementation is called a *provider*. Here is the CSV one, [`CsvExporter.java`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/exporter-csv/demo/csv/CsvExporter.java):

```java
public class CsvExporter implements Exporter {
    @Override
    public String format() {
        return "csv";
    }

    @Override
    public String export(List<Sale> sales) {
        return sales.stream()
                .map(s -> s.product() + "," + s.quantity())
                .collect(Collectors.joining("\n", "product,quantity\n", ""));
    }
}
```

[`JsonExporter.java`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/exporter-json/demo/json/JsonExporter.java) has the same shape and lives in its own JAR.

## Register it

Java does not keep a list of the classes that implement an interface, so each provider JAR has to announce what it contains. It does that with a text file, [`META-INF/services/demo.api.Exporter`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/exporter-csv/META-INF/services/demo.api.Exporter):

```text
demo.csv.CsvExporter
```

The file must be named after the interface, package included, because `ServiceLoader` builds the path `META-INF/services/<interface name>` to look it up, and it contains the full names of the classes that implement that interface, one per line.

## Find it

`ServiceLoader` looks for that file in every JAR on the classpath and creates an instance of each class listed. I wrapped it in [`Exporters.java`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/exporter-api/demo/api/Exporters.java), inside the API module:

```java
public final class Exporters {
    private Exporters() {}

    /** Returns every exporter registered on the classpath. */
    public static List<Exporter> all() {
        return ServiceLoader.load(Exporter.class).stream()
                .map(ServiceLoader.Provider::get)
                .toList();
    }
}
```

Libraries usually do the same, which is why you rarely see `ServiceLoader` in application code. `DriverManager` does this lookup for JDBC drivers, and `LoggerFactory` does it for SLF4J 2.

The app, [`Main.java`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/app/demo/app/Main.java), only asks for exporters and never names one:

```java
var exporters = Exporters.all();

if (exporters.isEmpty()) {
    System.out.println("No exporters found");
}
for (Exporter exporter : exporters) {
    System.out.println("[" + exporter.format() + "]");
    System.out.println(exporter.export(sales));
}
```

## Run it

[`run.sh`](https://github.com/GeorgeDanicico/tech-blog/blob/main/examples/spi-demo/run.sh) builds the JARs, then runs the same `app.jar` four times. Only the classpath changes:

```bash
base=out/app.jar:out/api.jar
run "1. no providers" "$base"
run "2. csv" "$base:out/csv.jar"
run "3. csv + json" "$base:out/csv.jar:out/json.jar"
run "4. csv without its registration file" "$base:out/csv-unregistered.jar"
```

And the output:

```text
=== 1. no providers
No exporters found

=== 2. csv
[csv]
product,quantity
keyboard,3
mouse,5

=== 3. csv + json
[csv]
product,quantity
keyboard,3
mouse,5
[json]
[{"product":"keyboard","quantity":3},{"product":"mouse","quantity":5}]

=== 4. csv without its registration file
No exporters found
```

Adding JSON took one more JAR and no change to the app. Case 4 is the interesting one: `CsvExporter` is on the classpath, but without its registration file Java never finds it, and there is no error to tell you.

## Things to watch out for

- Providers loaded from the classpath need a public constructor with no arguments.
- If several providers are found, choosing one is up to you. Use something like `format()` rather than taking the first.
- Merging everything into one fat JAR can overwrite the registration files, because they share the same path. With the Maven Shade plugin, use the `ServicesResourceTransformer`.

If you control all the implementations and they live in one Spring application, you probably don't need an SPI: injecting a `List<Exporter>` is simpler. It is most useful when someone else has to plug into your code.
