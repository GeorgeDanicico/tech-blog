package demo.csv;

import demo.api.Exporter;
import demo.api.Sale;
import java.util.List;
import java.util.stream.Collectors;

// Values are not escaped, to keep the demo focused on the SPI.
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
