package demo.api;

import java.util.List;
import java.util.ServiceLoader;

/** Entry point for applications, so they never deal with ServiceLoader themselves. */
public final class Exporters {
    private Exporters() {}

    /** Returns every exporter registered on the classpath. */
    public static List<Exporter> all() {
        return ServiceLoader.load(Exporter.class).stream()
                .map(ServiceLoader.Provider::get)
                .toList();
    }
}
