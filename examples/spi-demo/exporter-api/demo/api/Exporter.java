package demo.api;

import java.util.List;

/** The SPI: each export format implements this interface. */
public interface Exporter {
    String format();

    String export(List<Sale> sales);
}
