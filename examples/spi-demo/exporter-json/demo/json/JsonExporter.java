package demo.json;

import demo.api.Exporter;
import demo.api.Sale;
import java.util.List;
import java.util.stream.Collectors;

// Values are not escaped, to keep the demo focused on the SPI.
public class JsonExporter implements Exporter {
    @Override
    public String format() {
        return "json";
    }

    @Override
    public String export(List<Sale> sales) {
        return sales.stream()
                .map(s -> "{\"product\":\"%s\",\"quantity\":%d}".formatted(s.product(), s.quantity()))
                .collect(Collectors.joining(",", "[", "]"));
    }
}
