package app;

import java.io.Closeable;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Prevents two application clients from overwriting the same snapshot simultaneously. */
public final class SingleInstanceLock implements Closeable {
    private final FileChannel channel;
    private final FileLock lock;

    private SingleInstanceLock(FileChannel channel, FileLock lock) { this.channel = channel; this.lock = lock; }

    public static SingleInstanceLock acquire(Path dataFile) {
        try {
            Path lockPath = dataFile.toAbsolutePath().resolveSibling(dataFile.getFileName() + ".lock");
            Files.createDirectories(lockPath.getParent());
            FileChannel channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock lock = channel.tryLock();
            if (lock == null) { channel.close(); throw new IllegalStateException("Another Smart Food Delivery window is already running"); }
            return new SingleInstanceLock(channel, lock);
        } catch (IOException | java.nio.channels.OverlappingFileLockException e) {
            throw new IllegalStateException("Another Smart Food Delivery window is already running", e);
        }
    }

    @Override public void close() throws IOException { lock.release(); channel.close(); }
}
