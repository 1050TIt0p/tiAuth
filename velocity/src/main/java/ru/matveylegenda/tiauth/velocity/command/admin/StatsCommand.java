package ru.matveylegenda.tiauth.velocity.command.admin;

import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.Component;
import ru.matveylegenda.tiauth.cache.BanCache;
import ru.matveylegenda.tiauth.cache.SessionCache;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.repository.AuthUserRepository.Stats;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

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
    public void execute(CommandSource sender, String[] args) {
        if (args.length != 0) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.admin.stats.usage);
            return;
        }

        database.getAuthUserRepository().getStats()
                .thenAccept(stats -> sendStats(sender, stats))
                .exceptionally(throwable -> {
                    VelocityUtils.sendMessage(sender, CachedComponents.IMP.queryError);
                    return null;
                });
    }

    private void sendStats(CommandSource sender, Stats stats) {
        Component message = CachedComponents.IMP.admin.stats.message
                .replaceText(builder -> builder.match(VelocityUtils.TOTAL).replacement(format(stats.total())))
                .replaceText(builder -> builder.match(VelocityUtils.PREMIUM).replacement(format(stats.premium())))
                .replaceText(builder -> builder.match(VelocityUtils.PREMIUM_PERCENT).replacement(stats.percentage(stats.premium())))
                .replaceText(builder -> builder.match(VelocityUtils.TOTP).replacement(format(stats.totp())))
                .replaceText(builder -> builder.match(VelocityUtils.TOTP_PERCENT).replacement(stats.percentage(stats.totp())))
                .replaceText(builder -> builder.match(VelocityUtils.REGISTERED_TODAY).replacement(format(stats.registeredToday())))
                .replaceText(builder -> builder.match(VelocityUtils.REGISTERED_7D).replacement(format(stats.registered7d())))
                .replaceText(builder -> builder.match(VelocityUtils.REGISTERED_30D).replacement(format(stats.registered30d())))
                .replaceText(builder -> builder.match(VelocityUtils.ACTIVE_24H).replacement(format(stats.active24h())))
                .replaceText(builder -> builder.match(VelocityUtils.ACTIVE_7D).replacement(format(stats.active7d())))
                .replaceText(builder -> builder.match(VelocityUtils.ACTIVE_30D).replacement(format(stats.active30d())))
                .replaceText(builder -> builder.match(VelocityUtils.SESSIONS).replacement(format(SessionCache.countActive())))
                .replaceText(builder -> builder.match(VelocityUtils.BANNED_IPS).replacement(format(BanCache.countBannedIps())));
        VelocityUtils.sendMessage(sender, message);
    }

    private String format(long value) {
        return String.format(Locale.ROOT, "%,d", value).replace(',', ' ');
    }
}
