package ru.matveylegenda.tiauth.picolimbo;

import com.sun.jna.Pointer;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PicoLimboRunner implements Runnable {
    private final int port;
    private final Path configPath;
    private final LibraryLoader.RustLib lib;

    @Nullable
    private volatile Pointer cancellation_token;

    public PicoLimboRunner(int port, Path configPath, LibraryLoader.RustLib lib,
                           @Nullable PicoLimboForwarding forwarding) throws IOException {
        this.port = port;
        this.configPath = configPath;
        this.lib = lib;

        extractResource("/picolimbo/spawn.schem", configPath.resolveSibling("spawn.schem"));
        extractResource("/picolimbo/config.toml", configPath);
        if (forwarding != null) {
            forwarding.apply(configPath);
        }
    }

    @Override
    public void run() {
        String[] args = new String[]{
                "pico_limbo_java_wrapper",
                "--config", configPath.toString(),
                "--port", String.valueOf(port)
        };

        cancellation_token = lib.get_cancellation_token();
        try {
            lib.start_app(cancellation_token, args.length, args);
        } finally {
            lib.cleanup_token(cancellation_token);
            cancellation_token = null;
        }
    }

    public void stop() {
        if (cancellation_token != null) {
            lib.stop_app(cancellation_token);
        }
    }

    private void extractResource(String resourcePath, Path targetPath) throws IOException {
        if (Files.exists(targetPath)) {
            return;
        }

        try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Missing PicoLimbo resource: " + resourcePath);
            }

            Files.copy(in, targetPath);
        }
    }
}