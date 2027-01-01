# Java SPI demo

A report exporter whose formats are separate JARs, discovered with `ServiceLoader`.

Run `./run.sh` (needs JDK 17 or newer, on macOS or Linux). It runs the same `app.jar` four times and
changes only the classpath.

- `exporter-api/`: the `Exporter` interface (the SPI), the `Sale` record, and `Exporters`, which wraps `ServiceLoader`.
- `exporter-csv/`, `exporter-json/`: providers, each registered in `META-INF/services/demo.api.Exporter`.
- `app/`: calls `Exporters.all()` and uses whatever providers are on the classpath.
