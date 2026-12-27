package ru.matveylegenda.tiauth.bungee.command.admin;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.cache.PremiumCache;
import ru.matveylegenda.tiauth.cache.SessionCache;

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
    public void execute(CommandSender sender, String[] args) {
        CachedMessages.Admin.Logout messages = CachedMessages.IMP.admin.logout;
        if (args.length != 1) {
            BungeeUtils.sendMessage(sender, messages.usage);
            return;
        }

        String name = args[0];
        ProxiedPlayer player = plugin.getProxy().getPlayer(name);
        if (player != null && AuthCache.isAuthenticated(name)) {
            plugin.getAuthManager().logoutPlayer(player, CachedMessages.IMP.player.logout.forced);
        } else if (SessionCache.getIP(name) != null) {
            SessionCache.removePlayer(name);
        } else {
            BungeeUtils.sendMessage(sender, messages.noSession.replace("{player}", name));
            return;
        }

        String message = PremiumCache.isPremium(name) ? messages.premium : messages.success;
        BungeeUtils.sendMessage(sender, message.replace("{player}", name));
    }
}
