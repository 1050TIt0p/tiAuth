package ru.matveylegenda.tiauth.bungee.command.player;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.manager.AuthManager;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.cache.PremiumCache;

public class PremiumCommand extends Command {
    private final AuthManager authManager;

    public PremiumCommand(TiAuth plugin, String name, String... aliases) {
        super(name, null, aliases);
        this.authManager = plugin.getAuthManager();
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer player)) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.onlyPlayer);

            return;
        }

        if (!player.hasPermission("tiauth.player.premium")) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.noPermission);
            return;
        }

        CachedMessages.Player.Premium messages = CachedMessages.IMP.player.premium;
        boolean confirm = args.length == 1 && args[0].equalsIgnoreCase("confirm");
        if (args.length > 0 && !confirm) {
            BungeeUtils.sendMessage(player, messages.usage);
            return;
        }

        boolean premium = PremiumCache.isPremium(player.getName());
        if (premium && confirm) {
            BungeeUtils.sendMessage(player, messages.alreadyEnabled);
            return;
        }

        if (!premium && !confirm) {
            BaseComponent message = TextComponent.fromLegacy(messages.confirmation);
            BaseComponent button = TextComponent.fromLegacy(messages.confirmButton);
            if (!button.toPlainText().isBlank()) {
                button.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/premium confirm"));
                if (message.toPlainText().isBlank()) {
                    message = button;
                } else {
                    message.addExtra("\n");
                    message.addExtra(button);
                }
            }
            BungeeUtils.sendMessage(player, message);
            return;
        }

        authManager.setPremium(player, confirm);
    }
}
