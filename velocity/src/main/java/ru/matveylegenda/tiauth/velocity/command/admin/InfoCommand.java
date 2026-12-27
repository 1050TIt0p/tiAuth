package ru.matveylegenda.tiauth.velocity.command.admin;

import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.Component;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.config.MessagesConfig;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.model.AuthUser;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

public class InfoCommand implements AdminSubcommand {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final Database database;

    public InfoCommand(TiAuth plugin) {
        this.database = plugin.getDatabase();
    }

    @Override
    public String permission() {
        return "tiauth.admin.commands.info";
    }

    @Override
    public void execute(CommandSource sender, String[] args) {
        if (args.length != 1) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.admin.info.usage);
            return;
        }

        database.getAuthUserRepository().getUser(args[0])
                .thenCompose(user -> {
                    if (user == null) {
                        VelocityUtils.sendMessage(sender, CachedComponents.IMP.playerNotFound);
                        return CompletableFuture.completedFuture(null);
                    }

                    boolean totp = user.getTotpToken() != null && !user.getTotpToken().isBlank();
                    CompletableFuture<Long> codes = totp
                            ? database.getRecoveryCodeRepository().countByUsername(user.getUsername())
                            : CompletableFuture.completedFuture(0L);
                    return codes.thenAccept(count -> sendInfo(sender, user, totp, count));
                })
                .exceptionally(throwable -> {
                    VelocityUtils.sendMessage(sender, CachedComponents.IMP.queryError);
                    return null;
                });
    }

    private void sendInfo(CommandSource sender, AuthUser user, boolean totp, long count) {
        MessagesConfig.Admin.Info info = MessagesConfig.IMP.admin.info;

        Component message = CachedComponents.IMP.admin.info.message
                .replaceText(builder -> builder
                        .match(VelocityUtils.PLAYER)
                        .replacement(user.getRealName()))
                .replaceText(builder -> builder
                        .match(VelocityUtils.REG_DATE)
                        .replacement(formatDate(user.getRegDate(), info.unknown)))
                .replaceText(builder -> builder
                        .match(VelocityUtils.LAST_LOGIN)
                        .replacement(formatDate(user.getLastLogin(), info.unknown)))
                .replaceText(builder -> builder
                        .match(VelocityUtils.REG_IP)
                        .replacement(formatIp(user.getRegIp(), info.unknown)))
                .replaceText(builder -> builder
                        .match(VelocityUtils.LAST_IP)
                        .replacement(formatIp(user.getLastIp(), info.unknown)))
                .replaceText(builder -> builder
                        .match(VelocityUtils.PREMIUM)
                        .replacement(user.isPremium() ? info.yes : info.no))
                .replaceText(builder -> builder
                        .match(VelocityUtils.TOTP)
                        .replacement(totp ? info.yes : info.no))
                .replaceText(builder -> builder
                        .match(VelocityUtils.RECOVERY_CODES)
                        .replacement(String.valueOf(count)))
                .replaceText(builder -> builder
                        .match(VelocityUtils.AUTHENTICATED)
                        .replacement(AuthCache.isAuthenticated(user.getUsername()) ? info.yes : info.no));
        VelocityUtils.sendMessage(sender, message);
    }

    private String formatDate(long timestamp, String unknown) {
        return timestamp > 0 ? DATE_FORMAT.format(Instant.ofEpochMilli(timestamp)) : unknown;
    }

    private String formatIp(String ip, String unknown) {
        return ip == null || ip.isBlank() ? unknown : ip;
    }
}
