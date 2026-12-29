package ru.matveylegenda.tiauth.picolimbo;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class PicoLimboForwarding {
    public static final PicoLimboForwarding NONE = new PicoLimboForwarding("NONE", null, null);
    public static final PicoLimboForwarding LEGACY = new PicoLimboForwarding("LEGACY", null, null);

    private final String method;
    private final String secret;
    private final List<String> tokens;

    public static PicoLimboForwarding modern(String secret) {
        return new PicoLimboForwarding("MODERN", secret, null);
    }

    public static PicoLimboForwarding bungeeGuard(String token) {
        return new PicoLimboForwarding("BUNGEE_GUARD", null, List.of(token));
    }

    void apply(Path path) throws IOException {
        Path file = path.toRealPath();
        String text = Files.readString(file);
        CommentedConfig config = parse(text);
        CommentedConfig forwarding = config.get("forwarding");
        if (forwarding == null) {
            forwarding = config.createSubConfig();
            config.set("forwarding", forwarding);
        }

        if (!matches(forwarding)) {
            forwarding.set("method", method);
            setOrRemove(forwarding, "secret", secret);
            setOrRemove(forwarding, "tokens", tokens);

            TomlWriter writer = new TomlWriter();
            writer.setIndent("");
            writer.setNewline(text.contains("\r\n") ? "\r\n" : "\n");
            String updated = writer.writeToString(config);
            if (!config.equals(parse(updated))) {
                throw new IOException("Cannot safely update [forwarding] in PicoLimbo config.toml");
            }
            save(file, updated);
        }
        LibraryLoader.LOGGER.info("PicoLimbo forwarding: " + method);
    }

    private boolean matches(CommentedConfig forwarding) {
        return method.equals(forwarding.get("method"))
                && Objects.equals(secret, forwarding.get("secret"))
                && Objects.equals(tokens, forwarding.get("tokens"));
    }

    private void setOrRemove(CommentedConfig forwarding, String key, Object value) {
        if (value == null) {
            forwarding.remove(key);
        } else {
            forwarding.set(key, value);
        }
    }

    private CommentedConfig parse(String text) throws IOException {
        try {
            CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new);
            new TomlParser().parse(text, config, ParsingMode.REPLACE);
            return config;
        } catch (RuntimeException e) {
            throw new IOException("Invalid TOML in PicoLimbo config.toml");
        }
    }

    private void save(Path file, String text) throws IOException {
        Path temporary = Files.createTempFile(file.getParent(), "forwarding-", ".tmp");
        try {
            Files.writeString(temporary, text);
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
