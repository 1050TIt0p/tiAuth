package ru.matveylegenda.tiauth.bungee.command.admin;

import net.md_5.bungee.api.CommandSender;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.cache.BanCache;
import ru.matveylegenda.tiauth.cache.SessionCache;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.repository.AuthUserRepository.Stats;

import java.util.Locale;

public class StatsCommand implements AdminSubcommand {
    private final Database database;

    public StatsCommand(TiAuth plugin) {
        this.database = plugin.getDatabase();
    }

    @Override
    public String permission() {
        return "tiauth.admin.commands.stats";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length != 0) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.stats.usage);
            return;
        }

        database.getAuthUserRepository().getStats()
                .thenAccept(stats -> sendStats(sender, stats))
                .exceptionally(throwable -> {
                    BungeeUtils.sendMessage(sender, CachedMessages.IMP.queryError);
                    return null;
                });
    }

    private void sendStats(CommandSender sender, Stats stats) {
        String message = CachedMessages.IMP.admin.stats.message
                .replace("{total}", format(stats.total()))
                .replace("{premium}", format(stats.premium()))
                .replace("{premium_percent}", stats.percentage(stats.premium()))
                .replace("{totp}", format(stats.totp()))
                .replace("{totp_percent}", stats.percentage(stats.totp()))
                .replace("{registered_today}", format(stats.registeredToday()))
                .replace("{registered_7d}", format(stats.registered7d()))
                .replace("{registered_30d}", format(stats.registered30d()))
                .replace("{active_24h}", format(stats.active24h()))
                .replace("{active_7d}", format(stats.active7d()))
                .replace("{active_30d}", format(stats.active30d()))
                .replace("{sessions}", format(SessionCache.countActive()))
                .replace("{banned_ips}", format(BanCache.countBannedIps()));
        BungeeUtils.sendMessage(sender, message);
    }

    private String format(long value) {
        return String.format(Locale.ROOT, "%,d", value).replace(',', ' ');
    }
}
