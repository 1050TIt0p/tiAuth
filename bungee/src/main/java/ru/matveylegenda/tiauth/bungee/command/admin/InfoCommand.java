package ru.matveylegenda.tiauth.bungee.command.admin;

import net.md_5.bungee.api.CommandSender;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.config.MessagesConfig;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.model.AuthUser;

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
    public void execute(CommandSender sender, String[] args) {
        if (args.length != 1) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.info.usage);
            return;
        }

        database.getAuthUserRepository().getUser(args[0])
                .thenCompose(user -> {
                    if (user == null) {
                        BungeeUtils.sendMessage(sender, CachedMessages.IMP.playerNotFound);
                        return CompletableFuture.completedFuture(null);
                    }

                    boolean totp = user.getTotpToken() != null && !user.getTotpToken().isBlank();
                    CompletableFuture<Long> codes = totp
                            ? database.getRecoveryCodeRepository().countByUsername(user.getUsername())
                            : CompletableFuture.completedFuture(0L);
                    return codes.thenAccept(count -> sendInfo(sender, user, totp, count));
                })
                .exceptionally(throwable -> {
                    BungeeUtils.sendMessage(sender, CachedMessages.IMP.queryError);
                    return null;
                });
    }

    private void sendInfo(CommandSender sender, AuthUser user, boolean totp, long count) {
        MessagesConfig.Admin.Info info = MessagesConfig.IMP.admin.info;

        String message = CachedMessages.IMP.admin.info.message
                .replace("{player}", user.getRealName())
                .replace("{reg_date}", formatDate(user.getRegDate(), info.unknown))
                .replace("{last_login}", formatDate(user.getLastLogin(), info.unknown))
                .replace("{reg_ip}", formatIp(user.getRegIp(), info.unknown))
                .replace("{last_ip}", formatIp(user.getLastIp(), info.unknown))
                .replace("{premium}", user.isPremium() ? info.yes : info.no)
                .replace("{totp}", totp ? info.yes : info.no)
                .replace("{recovery_codes}", String.valueOf(count))
                .replace("{authenticated}", AuthCache.isAuthenticated(user.getUsername()) ? info.yes : info.no);
        BungeeUtils.sendMessage(sender, message);
    }

    private String formatDate(long timestamp, String unknown) {
        return timestamp > 0 ? DATE_FORMAT.format(Instant.ofEpochMilli(timestamp)) : unknown;
    }

    private String formatIp(String ip, String unknown) {
        return ip == null || ip.isBlank() ? unknown : ip;
    }
}
