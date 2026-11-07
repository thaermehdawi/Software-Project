package persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/** Stores application snapshots in a local file using atomic replacement. */
public final class FilePersistence {
    private final Path file;

    public FilePersistence(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Persistence file is required");
        }
        this.file = file.toAbsolutePath().normalize();
    }

    public Path getFile() { return file; }

    public boolean exists() { return Files.exists(file); }

    public void save(ApplicationState state) {
        if (state == null) {
            throw new IllegalArgumentException("Persistent state is required");
        }
        Path parent = file.getParent();
        Path temporary = null;
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            temporary = Files.createTempFile(parent, file.getFileName().toString(), ".tmp");
            try (OutputStream output = Files.newOutputStream(temporary,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
                 ObjectOutputStream objects = new ObjectOutputStream(
                         new BufferedOutputStream(output))) {
                objects.writeObject(state);
                objects.flush();
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            temporary = null;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save application data to " + file,
                    exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Preserve the original save failure.
                }
            }
        }
    }

    public ApplicationState load() {
        if (!exists()) {
            throw new IllegalStateException("Persistence file does not exist: " + file);
        }
        try (InputStream input = Files.newInputStream(file, StandardOpenOption.READ);
             ObjectInputStream objects = new ObjectInputStream(
                     new BufferedInputStream(input))) {
            Object value = objects.readObject();
            if (!(value instanceof ApplicationState)) {
                throw new IllegalStateException("Persistence file has an unknown format: " + file);
            }
            ApplicationState state = (ApplicationState) value;
            if (state.getFormatVersion() != 1) {
                throw new IllegalStateException("Unsupported persistence format version: "
                        + state.getFormatVersion());
            }
            return state;
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("Could not load application data from " + file,
                    exception);
        }
    }
}
