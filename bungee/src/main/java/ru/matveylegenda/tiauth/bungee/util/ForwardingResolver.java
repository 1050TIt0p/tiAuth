package ru.matveylegenda.tiauth.bungee.util;

import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;
import ru.matveylegenda.tiauth.picolimbo.PicoLimboForwarding;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

@UtilityClass
public class ForwardingResolver {

    public PicoLimboForwarding resolve(ProxyServer proxy) throws IOException {
        boolean isNullCord = proxy.getName().equalsIgnoreCase("NullCordX");
        Plugin bungeeGuard = isNullCord ? null : proxy.getPluginManager().getPlugin("BungeeGuard");

        if (!proxy.getConfig().isIpForward()) {
            if (bungeeGuard != null) {
                proxy.getLogger().warning("BungeeGuard requires ip_forward: true. PicoLimbo forwarding is disabled.");
            }
            return PicoLimboForwarding.NONE;
        }

        if (isNullCord) {
            return resolveNullCordX();
        }

        if (bungeeGuard != null) {
            Configuration bungeeGuardConfig = readConfig(new File(bungeeGuard.getDataFolder(), "token.yml"));
            return PicoLimboForwarding.bungeeGuard(required(bungeeGuardConfig, "token", "BungeeGuard/token.yml"));
        }

        return PicoLimboForwarding.LEGACY;
    }

    private PicoLimboForwarding resolveNullCordX() throws IOException {
        Configuration waterFallConfig = readConfig(new File("waterfall.yml"));
        return switch (waterFallConfig.getString("forwarding_mode", "").toUpperCase(Locale.ROOT)) {
            case "BUNGEECORD_LEGACY" -> PicoLimboForwarding.LEGACY;
            case "BUNGEEGUARD" -> PicoLimboForwarding.bungeeGuard(required(waterFallConfig, "forwarding_secret", "waterfall.yml"));
            case "VELOCITY_MODERN" -> PicoLimboForwarding.modern(required(waterFallConfig, "forwarding_secret", "waterfall.yml"));
            default -> throw new IOException("Missing or unknown forwarding_mode in waterfall.yml");
        };
    }

    private Configuration readConfig(File file) throws IOException {
        try {
            return ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
        } catch (RuntimeException e) {
            throw new IOException("Invalid YAML in " + file);
        }
    }

    private String required(Configuration config, String key, String file) throws IOException {
        String value = config.getString(key, "");
        if (value.isBlank()) {
            throw new IOException("Missing or empty " + key + " in " + file);
        }
        return value;
    }
}
