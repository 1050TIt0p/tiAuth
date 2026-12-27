package ru.matveylegenda.tiauth.bungee.listener;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.CustomClickEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.manager.AuthManager;
import ru.matveylegenda.tiauth.config.MainConfig;

public class DialogListener implements Listener {
    private final AuthManager authManager;

    public DialogListener(TiAuth plugin) {
        this.authManager = plugin.getAuthManager();
    }

    @EventHandler
    public void onCustomClick(CustomClickEvent event) {
        boolean login = event.getId().equals("minecraft:tiauth_login");
        if (!login && !event.getId().equals("minecraft:tiauth_register")) {
            return;
        }

        event.setCancelled(true);
        ProxiedPlayer player = event.getPlayer();
        if (player == null || !(event.getData() instanceof JsonObject data)) {
            return;
        }

        if (!(data.get("password") instanceof JsonPrimitive value) || !value.isString()) {
            return;
        }

        String password = value.getAsString().trim();
        if (login) {
            authManager.loginPlayer(player, password);
            return;
        }

        String repeatPassword = password;
        if (MainConfig.IMP.auth.repeatPasswordWhenRegister) {
            if (!(data.get("repeatPassword") instanceof JsonPrimitive repeat) || !repeat.isString()) {
                return;
            }
            repeatPassword = repeat.getAsString().trim();
        }
        authManager.registerPlayer(player, password, repeatPassword);
    }
}
