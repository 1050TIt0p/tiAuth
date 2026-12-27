package ru.matveylegenda.tiauth.bungee.command.admin;

import net.md_5.bungee.api.CommandSender;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.database.Database;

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
    public void execute(CommandSender sender, String[] args) {
        if (args.length != 1) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.accounts.usage);
            return;
        }

        database.getAuthUserRepository().getAccounts(args[0])
                .thenAccept(accounts -> {
                    if (accounts.isEmpty()) {
                        BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.accounts.notFound);
                        return;
                    }
                    accounts.forEach((ip, names) -> sendAccounts(sender, ip, names));
                })
                .exceptionally(throwable -> {
                    BungeeUtils.sendMessage(sender, CachedMessages.IMP.queryError);
                    return null;
                });
    }

    private void sendAccounts(CommandSender sender, String ip, List<String> names) {
        String message = CachedMessages.IMP.admin.accounts.message
                .replace("{ip}", ip)
                .replace("{total}", String.valueOf(names.size()))
                .replace("{accounts}", String.join(", ", names));
        BungeeUtils.sendMessage(sender, message);
    }
}
