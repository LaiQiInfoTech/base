package cn.firco.base;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XrayExecutableTest {
    @TempDir Path directory;

    @Test
    @EnabledOnOs(OS.LINUX)
    void installsVerifiedExecutableUnderItsDigest() throws Exception {
        byte[] binary = {1, 2, 3};
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(binary));
        Path resources = Files.createDirectories(directory.resolve("resources"));
        Path probe = Files.createDirectories(resources.resolve("data/clash/probe"));
        Files.write(probe.resolve("xray"), binary);
        Files.writeString(probe.resolve("xray.sha256"), digest + "\n");
        Path work = directory.resolve("work");

        try (URLClassLoader loader = new URLClassLoader(new URL[]{resources.toUri().toURL()}, null)) {
            Path executable = new XrayExecutable(loader).install(work).getData();
            assertEquals(work.resolve("bin").resolve(digest).resolve("xray"), executable);
            assertTrue(Files.isExecutable(executable));
        }
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    void rejectsBinaryWithMismatchedDigest() throws Exception {
        String digest = "0".repeat(64);
        Path resources = Files.createDirectories(directory.resolve("resources"));
        Path probe = Files.createDirectories(resources.resolve("data/clash/probe"));
        Files.write(probe.resolve("xray"), new byte[]{1});
        Files.writeString(probe.resolve("xray.sha256"), digest);
        Path work = directory.resolve("work");

        try (URLClassLoader loader = new URLClassLoader(new URL[]{resources.toUri().toURL()}, null)) {
            Result<Path> result = new XrayExecutable(loader).install(work);
            assertTrue(result.isFailed());
            assertFalse(Files.exists(work.resolve("bin").resolve(digest).resolve("xray")));
        }
    }

    @Test
    @DisabledOnOs(OS.LINUX)
    void reportsUnsupportedPlatformBeforeCreatingCache() throws Exception {
        Path work = directory.resolve("work");

        Result<Path> result = new XrayExecutable().install(work);

        assertTrue(result.isFailed());
        assertFalse(Files.exists(work));
    }
}
