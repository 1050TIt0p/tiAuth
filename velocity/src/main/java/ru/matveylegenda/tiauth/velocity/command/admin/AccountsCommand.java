package ru.matveylegenda.tiauth.velocity.command.admin;

import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.Component;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

import java.util.List;

public class AccountsCommand implements AdminSubcommand {
    private final Database database;

    public AccountsCommand(TiAuth plugin) {
        this.database = plugin.getDatabase();
    }

    @Override
    public String permission() {
        return "tiauth.admin.commands.accounts";
    }

    @Override
    public void execute(CommandSource sender, String[] args) {
        if (args.length != 1) {
            VelocityUtils.sendMessage(sender, CachedComponents.IMP.admin.accounts.usage);
            return;
        }

        database.getAuthUserRepository().getAccounts(args[0])
                .thenAccept(accounts -> {
                    if (accounts.isEmpty()) {
                        VelocityUtils.sendMessage(sender, CachedComponents.IMP.admin.accounts.notFound);
                        return;
                    }
                    accounts.forEach((ip, names) -> sendAccounts(sender, ip, names));
                })
                .exceptionally(throwable -> {
                    VelocityUtils.sendMessage(sender, CachedComponents.IMP.queryError);
                    return null;
                });
    }

    private void sendAccounts(CommandSource sender, String ip, List<String> names) {
        Component message = CachedComponents.IMP.admin.accounts.message
                .replaceText(builder -> builder.match(VelocityUtils.IP).replacement(ip))
                .replaceText(builder -> builder.match(VelocityUtils.TOTAL).replacement(String.valueOf(names.size())))
                .replaceText(builder -> builder.match(VelocityUtils.ACCOUNTS).replacement(String.join(", ", names)));
        VelocityUtils.sendMessage(sender, message);
    }
}
