package ru.matveylegenda.tiauth.velocity.command.player;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.manager.AuthManager;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;
import ru.matveylegenda.tiauth.cache.PremiumCache;

public class PremiumCommand implements SimpleCommand {
    private final AuthManager authManager;

    public PremiumCommand(TiAuth plugin) {
        this.authManager = plugin.getAuthManager();
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource sender = invocation.source();

        if (!(sender instanceof Player player)) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.onlyPlayer);
            return;
        }

        if (!player.hasPermission("tiauth.player.premium")) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.noPermission);
            return;
        }

        String[] args = invocation.arguments();
        CachedComponents.Player.Premium messages = CachedComponents.IMP.player.premium;
        boolean confirm = args.length == 1 && args[0].equalsIgnoreCase("confirm");
        if (args.length > 0 && !confirm) {
            VelocityUtils.sendMessage(player, messages.usage);
            return;
        }

        boolean premium = PremiumCache.isPremium(player.getUsername());
        if (premium && confirm) {
            VelocityUtils.sendMessage(player, messages.alreadyEnabled);
            return;
        }

        if (!premium && !confirm) {
            Component message = messages.confirmation;
            if (!messages.confirmButton.equals(Component.empty())) {
                Component button = messages.confirmButton.clickEvent(ClickEvent.runCommand("/premium confirm"));
                message = message.equals(Component.empty()) ? button : message.appendNewline().append(button);
            }
            VelocityUtils.sendMessage(player, message);
            return;
        }

        authManager.setPremium(player, confirm);
    }
}
