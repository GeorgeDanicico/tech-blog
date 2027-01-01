package demo.app;

import demo.api.Exporter;
import demo.api.Exporters;
import demo.api.Sale;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        var sales = List.of(new Sale("keyboard", 3), new Sale("mouse", 5));
        var exporters = Exporters.all();

        if (exporters.isEmpty()) {
            System.out.println("No exporters found");
        }
        for (Exporter exporter : exporters) {
            System.out.println("[" + exporter.format() + "]");
            System.out.println(exporter.export(sales));
        }
    }
}
