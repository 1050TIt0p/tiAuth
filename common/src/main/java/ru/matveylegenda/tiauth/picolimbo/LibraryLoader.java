package ru.matveylegenda.tiauth.picolimbo;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import ru.matveylegenda.tiauth.config.MainConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LibraryLoader {
    public static final Logger LOGGER = Logger.getLogger("tiAuth-PicoLimbo");

    private static final String BASE_URL = "https://github.com/1050TIt0p/PicoLimbo/releases/latest/download/";
    private static final String LIB_NAME_BASE = "pico_limbo_lib";

    public interface RustLib extends Library {
        void start_app(Pointer ptr, int argc, String[] argv);
        void stop_app(Pointer ptr);
        Pointer get_cancellation_token();
        void cleanup_token(Pointer ptr);
    }

    public static RustLib loadOrDownloadLib(Path dataFolder) throws Exception {
        Path libPath = dataFolder.resolve(getFileName()).toAbsolutePath();
        prepareLibrary(libPath, MainConfig.IMP.servers.virtualServerAutoUpdate);
        return Native.load(libPath.toString(), RustLib.class);
    }

    private static void prepareLibrary(Path libPath, boolean autoUpdate) throws Exception {
        boolean installed = Files.isRegularFile(libPath);
        if (installed && !autoUpdate) {
            return;
        }

        String fileName = libPath.getFileName().toString();
        String expectedHash;
        try {
            expectedHash = getRemoteHash(fileName);
        } catch (IOException e) {
            if (!installed) {
                throw e;
            }
            LOGGER.log(Level.WARNING, "Could not check PicoLimbo for updates. Using installed library", e);
            return;
        }

        if (installed && expectedHash.equalsIgnoreCase(calculateLocalFileHash(libPath))) {
            LOGGER.info("You are using the latest version of PicoLimbo");
            return;
        }

        LOGGER.info("Downloading PicoLimbo...");
        Path temporary = Files.createTempFile(libPath.getParent(), fileName, ".tmp");
        try {
            try (InputStream in = openDownload(fileName);
                 OutputStream out = Files.newOutputStream(temporary)) {
                in.transferTo(out);
            }
            if (!expectedHash.equalsIgnoreCase(calculateLocalFileHash(temporary))) {
                throw new IOException("SHA-256 mismatch for " + fileName);
            }
            Files.move(temporary, libPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("PicoLimbo download verified");
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static String getRemoteHash(String fileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                openDownload(fileName + ".sha256"), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            String hash = line == null ? "" : line.trim().split("\\s+", 2)[0];
            if (!hash.matches("[0-9a-fA-F]{64}")) {
                throw new IOException("Invalid SHA-256 checksum for " + fileName);
            }
            return hash;
        }
    }

    private static InputStream openDownload(String fileName) throws IOException {
        URLConnection connection = URI.create(BASE_URL + fileName).toURL().openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(30_000);
        return connection.getInputStream();
    }

    private static String calculateLocalFileHash(Path filePath) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        return HexFormat.of().formatHex(digest.digest());
    }

    private static String getFileName() {
        String os = System.getProperty("os.name").toLowerCase();
        String arch = System.getProperty("os.arch").toLowerCase();
        if (arch.equals("amd64")) {
            arch = "x86_64";
        }

        if (Platform.isWindows()) {
            return LIB_NAME_BASE + "-windows-x86_64.dll";
        } else if (Platform.isMac()) {
            if (!arch.equals("aarch64")) {
                throw new UnsupportedOperationException("Unsupported macOS arch: " + arch);
            }
            return "lib" + LIB_NAME_BASE + "-macos-aarch64.dylib";
        } else if (Platform.isLinux()) {
            if (arch.equals("x86_64")) {
                return "lib" + LIB_NAME_BASE + "-linux-x86_64-gnu.so";
            } else if (arch.equals("aarch64")) {
                return "lib" + LIB_NAME_BASE + "-linux-aarch64-gnu.so";
            } else {
                throw new UnsupportedOperationException("Unsupported Linux arch: " + arch);
            }
        }
        throw new UnsupportedOperationException("Unsupported OS: " + os);
    }
}
