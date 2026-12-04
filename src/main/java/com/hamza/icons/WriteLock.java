package com.hamza.icons;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.UUID;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.READ;
import static java.nio.file.StandardOpenOption.WRITE;

/**
 * Lets one generator at a time write to an output folder, across processes. The operating system holds the lock and
 * drops it when the process ends, so a run that is killed leaves nothing that blocks the next one.
 */
final class WriteLock implements AutoCloseable {
    /**
     * The byte that is locked, far past the note the holder writes: Windows forbids reading a locked range, and the
     * note must stay readable to name the holder and to tell whether this file is still the one at the path.
     */
    private static final long LOCKED_BYTE = 1L << 30;

    private final Path path;
    private final FileChannel channel;
    private final String note;

    private WriteLock(Path path, FileChannel channel, String note) {
        this.path = path;
        this.channel = channel;
        this.note = note;
    }

    /** Locks the folder, or fails at once if another run holds it. */
    static WriteLock acquire(Path base) throws IOException {
        Path path = base.resolve(GeneratedFiles.LOCK);
        String note = "process " + ProcessHandle.current().pid() + " " + UUID.randomUUID();
        FileChannel channel = FileChannel.open(path, CREATE, READ, WRITE, NOFOLLOW_LINKS);
        try {
            FileLock lock;
            try {
                lock = channel.tryLock(LOCKED_BYTE, 1, false);
            } catch (OverlappingFileLockException heldInThisJvm) {
                lock = null;
            }
            if (lock != null) {
                channel.truncate(0);
                channel.write(ByteBuffer.wrap(note.getBytes(StandardCharsets.UTF_8)), 0);
                // A holder deletes the file before releasing it. A lock won on a file no longer at the path guards
                // nothing, because the next run creates and locks a new one.
                if (note.equals(readNote(path))) {
                    return new WriteLock(path, channel, note);
                }
            }
            String holder = readNote(path);
            throw new IOException("Another app-icons run"
                    + (holder == null ? "" : " (" + holder.substring(0, holder.lastIndexOf(' ')) + ")")
                    + " is writing to " + base + ". Wait for it to finish and run again.");
        } catch (IOException | RuntimeException failure) {
            channel.close();
            throw failure;
        }
    }

    private static String readNote(Path path) throws IOException {
        try {
            String note = Files.readString(path, StandardCharsets.UTF_8);
            return note.startsWith("process ") && note.indexOf(' ', "process ".length()) > 0 ? note : null;
        } catch (NoSuchFileException | AccessDeniedException gone) {
            // Windows denies opening a file that another process has deleted but still holds open.
            return null;
        }
    }

    /** Deletes the file while it is still locked, then releases the lock. */
    @Override
    public void close() throws IOException {
        try {
            if (note.equals(readNote(path))) {
                Files.delete(path);
            }
        } finally {
            channel.close();
        }
    }
}
