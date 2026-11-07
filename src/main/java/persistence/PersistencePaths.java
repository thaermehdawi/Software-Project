package persistence;

import java.nio.file.Path;
import java.nio.file.Paths;

/** Default location for local runtime data. */
public final class PersistencePaths {
    private PersistencePaths() { }

    public static Path defaultFile() {
        return Paths.get("data", "smart-food-delivery.dat");
    }
}
