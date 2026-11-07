package app;

import java.time.Clock;
import persistence.PersistencePaths;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        new ConsoleApplication(System.in, System.out, Clock.systemDefaultZone(),
                PersistencePaths.defaultFile()).run();
    }
}
