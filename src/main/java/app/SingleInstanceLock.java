package app;

import java.io.Closeable;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Prevents two application clients from overwriting the same snapshot simultaneously. */
public final class SingleInstanceLock implements Closeable {
    private final FileChannel channel;
    private final FileLock lock;

    private SingleInstanceLock(FileChannel channel, FileLock lock) {
        this.channel = channel;
        this.lock = lock;
    }

    public static SingleInstanceLock acquire(Path dataFile) {
        if (dataFile == null) {
            throw new IllegalArgumentException("Data file is required");
        }

        Path lockPath = dataFile.toAbsolutePath().resolveSibling(
                dataFile.getFileName() + ".lock");
        FileChannel channel;
        try {
            Files.createDirectories(lockPath.getParent());
            channel = FileChannel.open(lockPath, StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not open application lock file: " + lockPath,
                    exception);
        }

        try {
            FileLock lock = channel.tryLock();
            if (lock == null) {
                closeQuietly(channel);
                throw alreadyRunning(null);
            }
            return new SingleInstanceLock(channel, lock);
        } catch (OverlappingFileLockException exception) {
            closeQuietly(channel);
            throw alreadyRunning(exception);
        } catch (IOException exception) {
            closeQuietly(channel);
            throw new IllegalStateException("Could not acquire application lock: " + lockPath,
                    exception);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            lock.release();
        } finally {
            channel.close();
        }
    }

    private static IllegalStateException alreadyRunning(Throwable cause) {
        return new IllegalStateException(
                "Another Smart Food Delivery window is already running", cause);
    }

    private static void closeQuietly(FileChannel channel) {
        try {
            channel.close();
        } catch (IOException ignored) {
            // Preserve the failure that prevented the lock from being acquired.
        }
    }
}
