package ru.matveylegenda.tiauth.velocity.command.admin;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.cache.PremiumCache;
import ru.matveylegenda.tiauth.cache.SessionCache;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

public class LogoutCommand implements AdminSubcommand {
    private final TiAuth plugin;

    public LogoutCommand(TiAuth plugin) {
        this.plugin = plugin;
    }

    @Override
    public String permission() {
        return "tiauth.admin.commands.logout";
    }

    @Override
    public void execute(CommandSource sender, String[] args) {
        CachedComponents.Admin.Logout messages = CachedComponents.IMP.admin.logout;
        if (args.length != 1) {
            VelocityUtils.sendMessage(sender, messages.usage);
            return;
        }

        String name = args[0];
        Player player = plugin.getServer().getPlayer(name).orElse(null);
        if (player != null && AuthCache.isAuthenticated(name)) {
            plugin.getAuthManager().logoutPlayer(player, CachedComponents.IMP.player.logout.forced);
        } else if (SessionCache.getIP(name) != null) {
            SessionCache.removePlayer(name);
        } else {
            VelocityUtils.sendMessage(sender, messages.noSession
                    .replaceText(builder -> builder.match(VelocityUtils.PLAYER).replacement(name)));
            return;
        }

        Component message = PremiumCache.isPremium(name) ? messages.premium : messages.success;
        VelocityUtils.sendMessage(sender, message
                .replaceText(builder -> builder.match(VelocityUtils.PLAYER).replacement(name)));
    }
}
