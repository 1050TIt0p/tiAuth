package ru.matveylegenda.tiauth.velocity.command.player;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.recovery.RecoveryCodeGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.config.MainConfig;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.util.EncryptionUtils;
import ru.matveylegenda.tiauth.util.PlayerLock;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.manager.AuthManager;
import ru.matveylegenda.tiauth.velocity.manager.TotpManager;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

public class TotpCommand implements SimpleCommand {
    private final AuthManager authManager;
    private final TotpManager totpManager;
    private final Database database;
    private final TiAuth plugin;
    private final PlayerLock playerLock = new PlayerLock();
    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final RecoveryCodeGenerator codesGenerator = new RecoveryCodeGenerator();

    public TotpCommand(TiAuth plugin) {
        this.plugin = plugin;
        this.authManager = plugin.getAuthManager();
        this.totpManager = plugin.getTotpManager();
        this.database = plugin.getDatabase();
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource sender = invocation.source();
        String[] args = invocation.arguments();

        if (!(sender instanceof Player player)) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.onlyPlayer);
            return;
        }

        String name = player.getUsername();

        if (args.length == 1 && !args[0].equalsIgnoreCase("enable") && !args[0].equalsIgnoreCase("disable")
                && !args[0].equalsIgnoreCase("recovery")) {
            if (AuthCache.isTotpPending(name)) {
                totpManager.processTotpChallenge(player, args[0]);
                return;
            }
        }

        if (!player.hasPermission("tiauth.player.2fa")) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.noPermission);
            return;
        }

        if (args.length == 0) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.usage);
            return;
        }

        if (args[0].equalsIgnoreCase("enable")) {
            handleEnable(player, args);
        } else if (args[0].equalsIgnoreCase("verify")) {
            handleVerify(player, args);
        } else if (args[0].equalsIgnoreCase("disable") || args[0].equalsIgnoreCase("recovery")) {
            handleDisableOrRecovery(player, args);
        } else {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.usage);
        }
    }

    private void handleEnable(Player player, String[] args) {
        String name = player.getUsername();

        if (MainConfig.IMP.auth.totp.needPassword) {
            if (args.length != 2) {
                VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.enableUsage);
                return;
            }
        } else {
            if (args.length != 1) {
                VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.enableUsage);
                return;
            }
        }

        plugin.getDatabase().getAuthUserRepository().getUser(name)
                .thenCompose(user -> {
                    if (user == null) {
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.notRegistered);
                        return CompletableFuture.completedFuture(null);
                    }

                    if (user.getTotpToken() != null && !user.getTotpToken().isEmpty()) {
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.alreadyEnabled);
                        return CompletableFuture.completedFuture(null);
                    }

                    if (MainConfig.IMP.auth.totp.needPassword) {
                        String password = args[1];
                        if (!authManager.getHash().verifyPassword(password, user.getPassword())) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.checkPassword.wrongPassword);
                            return CompletableFuture.completedFuture(null);
                        }
                    }

                    String secret = secretGenerator.generate();
                    AuthCache.setTotpEnableSecret(name, secret);

                    QrData qrData = new QrData.Builder()
                            .label(name)
                            .secret(secret)
                            .issuer(MainConfig.IMP.auth.totp.issuer)
                            .build();
                    String qrUrl = MainConfig.IMP.auth.totp.qrGeneratorUrl.replace("{data}",
                            URLEncoder.encode(qrData.getUri(), StandardCharsets.UTF_8));

                    VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.qr.clickEvent(ClickEvent.openUrl(qrUrl)));

                    VelocityUtils.sendMessage(
                            player,
                            CachedComponents.IMP.player.totp.token
                                    .replaceText(builder -> builder.match(Pattern.compile("\\{0}")).replacement(secret))
                                    .clickEvent(ClickEvent.copyToClipboard(secret))
                    );

                    return generateRecoveryCodes(player)
                            .thenRun(() -> VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.verified));
                })
                .exceptionally(throwable -> {
                    VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                    return null;
                });
    }

    private void handleVerify(Player player, String[] args) {
        String name = player.getUsername();

        if (args.length != 2) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.verifyUsage);
            return;
        }

        String secret = AuthCache.getTotpEnableSecret(name);
        if (secret == null) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.enableUsage);
            return;
        }

        String secretEncrypted;

        try {
            secretEncrypted = EncryptionUtils.encrypt(secret, plugin.getSecretKey());
        } catch (Exception e) {
            plugin.getLogger().error("Error during secret encryption", e);
            return;
        }

        if (TotpManager.TOTP_CODE_VERIFIER.isValidCode(secret, args[1])) {
            plugin.getDatabase().getAuthUserRepository().updateTotpToken(name, secretEncrypted)
                    .thenAccept(result -> {
                        AuthCache.removeTotpEnableSecret(name);
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.successful);
                    })
                    .exceptionally(throwable -> {
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                        return null;
                    });
        } else {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.wrong);
        }
    }

    private CompletableFuture<Void> generateRecoveryCodes(Player player) {
        String[] codes = codesGenerator.generateCodes(MainConfig.IMP.auth.totp.recoveryCodesAmount);
        String[] hashedCodes = new String[codes.length];

        for (int i = 0; i < codes.length; i++) {
            hashedCodes[i] = TotpManager.RECOVERY_HASH.hashPassword(codes[i]);
        }

        return database.getRecoveryCodeRepository().replaceCodesByUsername(player.getUsername(), hashedCodes)
                .thenRun(() -> {
                    String codesStr = String.join(", ", codes);

                    VelocityUtils.sendMessage(
                            player,
                            CachedComponents.IMP.player.totp.recovery
                                    .replaceText(builder -> builder.match(Pattern.compile("\\{0}")).replacement(codesStr))
                                    .clickEvent(ClickEvent.copyToClipboard(codesStr))
                    );
                });
    }

    private void handleDisableOrRecovery(Player player, String[] args) {
        String name = player.getUsername();
        if (!AuthCache.isAuthenticated(name)) {
            return;
        }

        boolean recovery = args[0].equalsIgnoreCase("recovery");
        if (args.length != 2) {
            VelocityUtils.sendMessage(player, recovery ? CachedComponents.IMP.player.totp.recoveryUsage : CachedComponents.IMP.player.totp.disableUsage);
            return;
        }

        if (recovery && (!MainConfig.IMP.auth.totp.enabled || MainConfig.IMP.auth.totp.recoveryCodesAmount <= 0)) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.recoveryDisabled);
            return;
        }

        playerLock.execute(name, () -> database.getAuthUserRepository().getUser(name)
                .thenCompose(user -> {
                    if (user == null) {
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.notRegistered);
                        return CompletableFuture.completedFuture(null);
                    }

                    if (user.getTotpToken() == null || user.getTotpToken().isEmpty()) {
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.alreadyDisabled);
                        return CompletableFuture.completedFuture(null);
                    }

                    String totpToken;

                    try {
                        totpToken = EncryptionUtils.decrypt(user.getTotpToken(), plugin.getSecretKey());
                    } catch (Exception e) {
                        plugin.getLogger().error("Error during secret decryption", e);
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                        return CompletableFuture.completedFuture(null);
                    }

                    if (!recovery && TotpManager.RECOVERY_CODE_PATTERN.matcher(args[1]).matches()) {
                        String hashedCode = TotpManager.RECOVERY_HASH.hashPassword(args[1]);
                        return database.getRecoveryCodeRepository().getRecoveryCode(hashedCode)
                                .thenCompose(code -> {
                                    if (code == null || !code.getUsername().equals(name.toLowerCase(Locale.ROOT))) {
                                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.wrong);
                                        return CompletableFuture.completedFuture(null);
                                    }
                                    return disableTotp(player);
                                });
                    }

                    if (!TotpManager.TOTP_CODE_VERIFIER.isValidCode(totpToken, args[1])) {
                        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.wrong);
                        return CompletableFuture.completedFuture(null);
                    }

                    if (recovery) {
                        return generateRecoveryCodes(player)
                                .thenRun(() -> VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.recoveryUpdated));
                    }
                    return disableTotp(player);
                })
                .exceptionally(throwable -> {
                    VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                    return null;
                }));
    }

    private CompletableFuture<Void> disableTotp(Player player) {
        String name = player.getUsername();
        return database.getRecoveryCodeRepository().removeCodesByUsername(name)
                .thenCompose(v -> database.getAuthUserRepository().updateTotpToken(name, ""))
                .thenRun(() -> VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.disabled));
    }
}
