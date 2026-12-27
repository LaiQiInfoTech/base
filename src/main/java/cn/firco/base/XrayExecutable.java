package cn.firco.base;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

public final class XrayExecutable {
    private static final String RESOURCE = "data/clash/probe/xray";
    private static final Set<PosixFilePermission> PRIVATE_EXECUTABLE = PosixFilePermissions.fromString("rwx------");

    public static final String MISSING_RESOURCE = "XRAY_MISSING_RESOURCE";

    private final ClassLoader loader;
    private volatile Path installedBinary;

    public XrayExecutable() {
        this(XrayExecutable.class.getClassLoader());
    }

    XrayExecutable(ClassLoader loader) {
        this.loader = loader;
    }

    public Result<Path> install(Path directory) throws IOException {
        if (!"Linux".equals(System.getProperty("os.name"))) {
            return Result.fail("内置 Xray 仅支持 Linux");
        }
        String expected;
        try (InputStream digest = openResource(RESOURCE + ".sha256")) {
            expected = new String(digest.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (IOException failure) {
            return Result.failWithCause(MISSING_RESOURCE, "当前构建未打包 Xray", failure);
        }
        if (!expected.matches("[a-f0-9]{64}")) {
            return Result.fail("Xray 探测程序摘要无效");
        }
        Path cache = directory.resolve("bin").resolve(expected);
        Path destination = cache.resolve("xray");
        if (destination.equals(installedBinary) && Files.isExecutable(destination)) {
            return Result.success(destination);
        }
        Files.createDirectories(cache);
        Files.setPosixFilePermissions(cache, PRIVATE_EXECUTABLE);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            if (Files.isRegularFile(destination)) {
                try (DigestInputStream input = new DigestInputStream(Files.newInputStream(destination), digest)) {
                    input.transferTo(OutputStream.nullOutputStream());
                }
            }
            if (!Files.isRegularFile(destination) || !expected.equals(HexFormat.of().formatHex(digest.digest()))) {
                Path temporary = Files.createTempFile(cache, "xray-", ".tmp");
                digest.reset();
                try (DigestInputStream source = new DigestInputStream(openResource(RESOURCE), digest)) {
                    Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING);
                    if (!expected.equals(HexFormat.of().formatHex(digest.digest()))) {
                        return Result.fail("打包的 Xray 探测程序摘要不匹配");
                    }
                    Files.setPosixFilePermissions(temporary, PRIVATE_EXECUTABLE);
                    Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(temporary);
                }
            }
        } catch (NoSuchAlgorithmException failure) {
            return Result.failWithCause("无法校验 Xray 探测程序摘要", failure);
        }
        Files.setPosixFilePermissions(destination, PRIVATE_EXECUTABLE);
        installedBinary = destination;
        return Result.success(destination);
    }

    private InputStream openResource(String path) throws IOException {
        InputStream input = loader.getResourceAsStream(path);
        if (input == null) {
            throw new FileNotFoundException(path);
        }
        return input;
    }
}
