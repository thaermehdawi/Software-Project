package app;

import java.time.Clock;
import persistence.PersistencePaths;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        if (args == null || args.length == 0 || !"--console".equalsIgnoreCase(args[0])) {
            GuiMain.main(args);
            return;
        }
        try (SingleInstanceLock ignored = SingleInstanceLock.acquire(PersistencePaths.defaultFile())) {
            new ConsoleApplication(System.in, System.out, Clock.systemDefaultZone(),
                    PersistencePaths.defaultFile()).run();
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not release application lock", exception);
        }
    }
}
