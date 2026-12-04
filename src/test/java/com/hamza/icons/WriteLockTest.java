package com.hamza.icons;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WriteLockTest {
    @TempDir
    Path root;

    private Path lockFile() {
        return root.resolve(GeneratedFiles.LOCK);
    }

    private IconSet icons() {
        return IconSet.of(TestIcon.DRAWING).png("icon.png", 16);
    }

    private Set<Path> catalog() {
        return Set.of(root.resolve("icon.png"));
    }

    @Test
    void aLockFileLeftByAKilledRunDoesNotBlockTheNextOne() throws IOException {
        Files.writeString(lockFile(), "process 999999 left-behind");

        icons().writeTracked(root, catalog(), Set.of(), false);

        assertTrue(Files.isRegularFile(root.resolve("icon.png")));
        assertFalse(Files.exists(lockFile()));
    }

    @Test
    void aFailedWriteReleasesTheLock() throws IOException {
        // The catalog does not list the output, so recording it fails after the lock is taken.
        assertThrows(IllegalArgumentException.class, () -> icons().writeTracked(root, Set.of(), Set.of(), false));
        assertFalse(Files.exists(lockFile()));

        icons().writeTracked(root, catalog(), Set.of(), false);
        assertTrue(Files.isRegularFile(root.resolve("icon.png")));
    }

    @Test
    void aRunInAnotherProcessBlocksWritingUntilItEnds() throws Exception {
        Process holder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", location(WriteLock.class) + File.pathSeparator + location(Holder.class),
                Holder.class.getName(), root.toString())
                .redirectErrorStream(true).start();
        try {
            var output = new BufferedReader(new InputStreamReader(holder.getInputStream(), StandardCharsets.UTF_8));
            assertEquals("locked", output.readLine());

            IOException busy = assertThrows(IOException.class,
                    () -> icons().writeTracked(root, catalog(), Set.of(), false));
            assertTrue(busy.getMessage().contains("Another app-icons run (process " + holder.pid() + ")"),
                    busy.getMessage());
            assertFalse(Files.exists(root.resolve("icon.png")));
            assertFalse(Files.exists(root.resolve(GeneratedFiles.NAME)));
        } finally {
            holder.getOutputStream().close();
            assertTrue(holder.waitFor(30, TimeUnit.SECONDS));
        }
        assertEquals(0, holder.exitValue());
        assertFalse(Files.exists(lockFile()));

        icons().writeTracked(root, catalog(), Set.of(), false);
        assertTrue(Files.isRegularFile(root.resolve("icon.png")));
    }

    private static String location(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    }

    /** Another generator: holds the folder's lock until its standard input closes. */
    static final class Holder {
        public static void main(String[] args) throws IOException {
            try (WriteLock lock = WriteLock.acquire(Path.of(args[0]))) {
                System.out.println("locked");
                System.out.flush();
                System.in.read();
            }
        }
    }
}
