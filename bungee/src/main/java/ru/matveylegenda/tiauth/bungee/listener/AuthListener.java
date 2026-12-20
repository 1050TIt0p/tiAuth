package ru.matveylegenda.tiauth.bungee.listener;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.*;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.event.EventPriority;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.manager.AuthManager;
import ru.matveylegenda.tiauth.bungee.manager.TaskManager;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.cache.BanCache;
import ru.matveylegenda.tiauth.cache.PremiumCache;
import ru.matveylegenda.tiauth.cache.SessionCache;
import ru.matveylegenda.tiauth.config.MainConfig;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.util.FloodgateSupport;

import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.regex.Pattern;

public class AuthListener implements Listener {
    private static Field UNIQUE_ID_FIELD;
    private static Field REWRITE_ID_FIELD;

    static {
        try {
            Class<?> INITIAL_HANDLER_CLASS = Class.forName("net.md_5.bungee.connection.InitialHandler");

            UNIQUE_ID_FIELD = INITIAL_HANDLER_CLASS.getDeclaredField("uniqueId");
            UNIQUE_ID_FIELD.setAccessible(true);

            REWRITE_ID_FIELD = INITIAL_HANDLER_CLASS.getDeclaredField("rewriteId");
            REWRITE_ID_FIELD.setAccessible(true);
        } catch (ClassNotFoundException | NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    private final TiAuth plugin;
    private final Database database;
    private final AuthManager authManager;
    private final TaskManager taskManager;
    private final Pattern nickPattern;

    public AuthListener(TiAuth plugin) {
        this.plugin = plugin;
        this.database = plugin.getDatabase();
        this.authManager = plugin.getAuthManager();
        this.taskManager = plugin.getTaskManager();
        this.nickPattern = Pattern.compile(MainConfig.IMP.nickPattern);
    }

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        PendingConnection connection = event.getConnection();

        if (!nickPattern.matcher(connection.getName()).matches()) {
            event.setReason(TextComponent.fromLegacy(CachedMessages.IMP.player.kick.invalidNickPattern));
            event.setCancelled(true);
            return;
        }

        String ip = ((InetSocketAddress) connection.getSocketAddress()).getAddress().getHostAddress();
        if (BanCache.isBanned(ip)) {
            event.setReason(TextComponent.fromLegacy(CachedMessages.IMP.player.kick.ban
                    .replace("{time}", String.valueOf(BanCache.getRemainingSeconds(ip)))));
            event.setCancelled(true);
            return;
        }

        if (BanCache.isTotpBanned(ip)) {
            event.setReason(TextComponent.fromLegacy(CachedMessages.IMP.player.kick.totpBan
                    .replace("{time}", String.valueOf(BanCache.getTotpRemainingSeconds(ip)))));
            event.setCancelled(true);
            return;
        }

        if (PremiumCache.isPremium(connection.getName())) {
            connection.setOnlineMode(true);
            return;
        }

        int count = getPlayersCountByIp(ip);

        if (!MainConfig.IMP.excludedIps.contains(ip)) {
            if (count >= MainConfig.IMP.maxOnlineAccountsPerIp) {
                event.setReason(TextComponent.fromLegacy(CachedMessages.IMP.player.kick.ipLimitOnlineReached));
                event.setCancelled(true);
                return;
            }
        }

        event.registerIntent(plugin);
        database.getAuthUserRepository().getUser(connection.getName())
                .thenCompose(user -> {
                    if (user == null) {
                        connection.setOnlineMode(false);

                        if (!MainConfig.IMP.excludedIps.contains(ip)) {
                            return database.getAuthUserRepository().getUserCountByIp(ip)
                                    .thenAccept(ipCount -> {
                                        if (ipCount >= MainConfig.IMP.maxRegisteredAccountsPerIp) {
                                            event.setReason(TextComponent.fromLegacy(CachedMessages.IMP.player.kick.ipLimitRegisteredReached));
                                            event.setCancelled(true);
                                        }
                                    });
                        }
                    } else if (user.isPremium()) {
                        connection.setOnlineMode(true);
                        PremiumCache.addPremium(connection.getName());
                    } else {
                        connection.setOnlineMode(false);
                    }

                    return CompletableFuture.completedFuture(null);
                })
                .exceptionally(throwable -> {
                    event.setReason(TextComponent.fromLegacy(CachedMessages.IMP.queryError));
                    event.setCancelled(true);
                    return null;
                })
                .whenComplete((result, throwable) -> event.completeIntent(plugin));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onLogin(LoginEvent event) {
        PendingConnection connection = event.getConnection();

        if (!connection.isOnlineMode() || FloodgateSupport.isFloodgatePlayer(connection.getUniqueId())) {
            return;
        }

        try {
            UUID offlineId = UUID.nameUUIDFromBytes(
                    ("OfflinePlayer:" + connection.getName()).getBytes(StandardCharsets.UTF_8)
            );
            UNIQUE_ID_FIELD.set(connection, offlineId);
            REWRITE_ID_FIELD.set(connection, offlineId);
        } catch (IllegalAccessException e) {
            TiAuth.logger.log(Level.WARNING, "Failed to set offline UUID for player " + connection.getName(), e);
        }
    }

    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        ProxiedPlayer player = event.getPlayer();
        event.registerIntent(plugin);

        authManager.forceAuth(player, event);
    }

    @EventHandler
    public void onServerConnect(ServerConnectEvent event) {
        ProxiedPlayer player = event.getPlayer();

        if (event.getReason() == ServerConnectEvent.Reason.JOIN_PROXY) {
            return;
        }

        if (!AuthCache.isAuthenticated(player.getName()) &&
                !event.getTarget().getName().equals(MainConfig.IMP.servers.auth)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onServerConnectedEvent(ServerConnectedEvent event) {
        ProxiedPlayer player = event.getPlayer();

        if (event.getServer().getInfo().getName().equals(MainConfig.IMP.servers.auth) &&
                !AuthCache.isAuthenticated(player.getName())) {
            authManager.showLoginDialog(player);

            database.getAuthUserRepository().getUser(player.getName())
                    .whenComplete((user, throwable) -> {
                        if (throwable != null) {
                            player.disconnect(TextComponent.fromLegacy(CachedMessages.IMP.queryError));
                            return;
                        }

                        boolean registered = user != null;
                        String reminderMessage = registered
                                ? CachedMessages.IMP.player.reminder.login
                                : CachedMessages.IMP.player.reminder.register;

                        taskManager.startDisplayTimerTask(player, registered);
                        taskManager.startAuthTimeoutTask(player);
                        taskManager.startAuthReminderTask(player, reminderMessage);
                    });
        } else {
            taskManager.cancelTasks(player);
        }
    }

    @EventHandler
    public void onPlayerDisconnect(PlayerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();

        if (AuthCache.isAuthenticated(player.getName())) {
            AuthCache.logout(player.getName());
        }

        plugin.getTotpManager().clearTotpState(player.getName());
        taskManager.cancelTasks(player);
    }

    public int getPlayersCountByIp(String ip) {
        int count = 0;

        for (ProxiedPlayer player : ProxyServer.getInstance().getPlayers()) {
            String playerIp = BungeeUtils.getIp(player);
            if (playerIp.equals(ip)) {
                count++;
            }
        }

        return count;
    }
}
