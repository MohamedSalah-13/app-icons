package com.hamza.icons;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.READ;
import static java.nio.file.StandardOpenOption.WRITE;

/**
 * Lets one generator at a time write to an output folder, across processes. The operating system holds the lock and
 * drops it when the process ends, so a run that is killed leaves nothing that blocks the next one.
 *
 * <p>The lock file lives in the temporary folder, named after the output folder, and is never deleted: deleting it
 * would let a run that opened it just before lock a file no other run can see. It holds the holder's process id,
 * written and cleared only through the locked channel, because on Linux and macOS closing any other handle to the file
 * would release the lock.
 */
final class WriteLock implements AutoCloseable {
    /** Locked instead of the note itself, which Windows would then forbid other processes to read. */
    private static final long LOCKED_BYTE = 1L << 30;

    private final FileChannel channel;

    private WriteLock(FileChannel channel) {
        this.channel = channel;
    }

    /** Locks the folder, or fails at once if another run holds it. */
    static WriteLock acquire(Path base) throws IOException {
        Path path = path(base);
        FileChannel channel = FileChannel.open(path, CREATE, READ, WRITE, NOFOLLOW_LINKS);
        try {
            FileLock lock;
            try {
                lock = channel.tryLock(LOCKED_BYTE, 1, false);
            } catch (OverlappingFileLockException heldInThisJvm) {
                throw busy(base, "");
            }
            if (lock == null) {
                throw busy(base, holder(path));
            }
            channel.truncate(0);
            channel.write(ByteBuffer.wrap(("process " + ProcessHandle.current().pid())
                    .getBytes(StandardCharsets.UTF_8)), 0);
            return new WriteLock(channel);
        } catch (IOException | RuntimeException failure) {
            channel.close();
            throw failure;
        }
    }

    /** The lock file for an output folder, the same for every run of this user whatever path leads to the folder. */
    static Path path(Path base) throws IOException {
        String folder = System.getProperty("user.name") + "\n" + base.toRealPath();
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(folder.getBytes(StandardCharsets.UTF_8));
            String name = "app-icons-" + HexFormat.of().formatHex(digest, 0, 16) + ".lock";
            return Path.of(System.getProperty("java.io.tmpdir")).resolve(name);
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static IOException busy(Path base, String holder) {
        return new IOException("Another app-icons run" + holder + " is writing to " + base
                + ". Wait for it to finish and run again.");
    }

    /** Read by a process that holds no lock on the file, so the extra handle costs nothing. */
    private static String holder(Path path) throws IOException {
        try {
            String note = Files.readString(path, StandardCharsets.UTF_8);
            return note.matches("process \\d+") ? " (" + note + ")" : "";
        } catch (NoSuchFileException gone) {
            return "";
        }
    }

    /** Clears the note, then releases the lock by closing the channel. */
    @Override
    public void close() throws IOException {
        try {
            channel.truncate(0);
        } finally {
            channel.close();
        }
    }
}
