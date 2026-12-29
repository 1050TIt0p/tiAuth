package ru.matveylegenda.tiauth.velocity.util;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import lombok.experimental.UtilityClass;
import ru.matveylegenda.tiauth.picolimbo.PicoLimboForwarding;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@UtilityClass
public class ForwardingResolver {

    public PicoLimboForwarding resolve() throws IOException {
        Config config;
        try {
            config = new TomlParser().parse(Files.readString(Path.of("velocity.toml")));
        } catch (RuntimeException e) {
            throw new IOException("Invalid TOML in velocity.toml");
        }

        String mode = config.getOrElse("player-info-forwarding-mode", "none");
        return switch (mode.toLowerCase(Locale.ROOT)) {
            case "none" -> PicoLimboForwarding.NONE;
            case "legacy" -> PicoLimboForwarding.LEGACY;
            case "bungeeguard" -> PicoLimboForwarding.bungeeGuard(readSecret(config));
            case "modern" -> PicoLimboForwarding.modern(readSecret(config));
            default -> throw new IOException("Unknown player-info-forwarding-mode in velocity.toml");
        };
    }

    private String readSecret(Config config) throws IOException {
        String secret = System.getenv("VELOCITY_FORWARDING_SECRET");
        if (secret == null || secret.isBlank()) {
            String file = config.getOrElse("forwarding-secret-file", "forwarding.secret");
            secret = String.join("", Files.readAllLines(Path.of(file)));
        }
        if (secret.isBlank()) {
            throw new IOException("Empty Velocity forwarding secret. Check forwarding-secret-file in velocity.toml");
        }
        return secret;
    }
}
