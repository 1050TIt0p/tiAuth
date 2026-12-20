package ru.matveylegenda.tiauth.velocity.listener;

import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.GameProfileRequestEvent;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.util.GameProfile;
import com.velocitypowered.api.util.UuidUtils;
import net.kyori.adventure.text.Component;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.cache.BanCache;
import ru.matveylegenda.tiauth.cache.PremiumCache;
import ru.matveylegenda.tiauth.config.MainConfig;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.manager.AuthManager;
import ru.matveylegenda.tiauth.velocity.manager.TaskManager;
import ru.matveylegenda.tiauth.velocity.manager.TotpManager;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;
import ru.matveylegenda.tiauth.util.FloodgateSupport;

import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

public class AuthListener {

    private final TiAuth plugin;
    private final Database database;
    private final AuthManager authManager;
    private final TaskManager taskManager;
    private final TotpManager totpManager;
    private final Pattern nickPattern;
    private final ProxyServer proxyServer;

    public AuthListener(TiAuth plugin) {
        this.plugin = plugin;
        this.database = plugin.getDatabase();
        this.authManager = plugin.getAuthManager();
        this.taskManager = plugin.getTaskManager();
        this.totpManager = plugin.getTotpManager();
        this.nickPattern = Pattern.compile(MainConfig.IMP.nickPattern);
        this.proxyServer = plugin.getServer();
    }

    @Subscribe
    public EventTask onPreLogin(PreLoginEvent event) {
        String username = event.getUsername();
        String ip = event.getConnection().getRemoteAddress().getAddress().getHostAddress();

        if (!nickPattern.matcher(username).matches()) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(CachedComponents.IMP.player.kick.invalidNickPattern));
            return null;
        }

        if (BanCache.isBanned(ip)) {
            Component kickMessage = CachedComponents.IMP.player.kick.ban.replaceText(builder -> builder
                    .match(VelocityUtils.TIME)
                    .replacement(String.valueOf(BanCache.getRemainingSeconds(ip))));
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(kickMessage));
            return null;
        }

        if (BanCache.isTotpBanned(ip)) {
            Component kickMessage = CachedComponents.IMP.player.kick.totpBan.replaceText(builder -> builder
                    .match(VelocityUtils.TIME)
                    .replacement(String.valueOf(BanCache.getTotpRemainingSeconds(ip))));
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(kickMessage));
            return null;
        }

        if (PremiumCache.isPremium(username)) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.forceOnlineMode());
            return null;
        }

        int count = getPlayersCountByIp(ip);
        if (!MainConfig.IMP.excludedIps.contains(ip)) {
            if (count >= MainConfig.IMP.maxOnlineAccountsPerIp) {
                event.setResult(PreLoginEvent.PreLoginComponentResult.denied(CachedComponents.IMP.player.kick.ipLimitOnlineReached));
                return null;
            }
        }

        CompletableFuture<Void> future = database.getAuthUserRepository().getUser(username)
                .thenCompose(user -> {
                    if (user == null) {
                        if (!MainConfig.IMP.excludedIps.contains(ip)) {
                            return database.getAuthUserRepository().getUserCountByIp(ip)
                                    .thenAccept(ipCount -> {
                                        if (ipCount >= MainConfig.IMP.maxRegisteredAccountsPerIp) {
                                            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(CachedComponents.IMP.player.kick.ipLimitRegisteredReached));
                                        } else {
                                            event.setResult(PreLoginEvent.PreLoginComponentResult.allowed());
                                        }
                                    });
                        } else {
                            event.setResult(PreLoginEvent.PreLoginComponentResult.allowed());
                            return CompletableFuture.completedFuture(null);
                        }
                    } else {
                        if (user.isPremium()) {
                            event.setResult(PreLoginEvent.PreLoginComponentResult.forceOnlineMode());
                            PremiumCache.addPremium(username);
                        } else {
                            event.setResult(PreLoginEvent.PreLoginComponentResult.allowed());
                        }

                        return CompletableFuture.completedFuture(null);
                    }
                })
                .exceptionally(throwable -> {
                    event.setResult(PreLoginEvent.PreLoginComponentResult.denied(CachedComponents.IMP.queryError));
                    return null;
                });

        return EventTask.resumeWhenComplete(future);
    }

    @Subscribe
    public void onGameProfile(GameProfileRequestEvent event) {
        GameProfile gameProfile = event.getGameProfile();
        if (FloodgateSupport.isFloodgatePlayer(gameProfile.getId())) {
            return;
        }
        event.setGameProfile(gameProfile.withId(UuidUtils.generateOfflinePlayerUuid(event.getUsername())));
    }

    @Subscribe
    public EventTask onPlayerChooseInitialServer(PlayerChooseInitialServerEvent event) {
        Player player = event.getPlayer();
        CompletableFuture<Void> future = new CompletableFuture<>();

        authManager.forceAuth(player, event, future);
        return EventTask.resumeWhenComplete(future);
    }

    @Subscribe
    public void onServerPreConnect(ServerPreConnectEvent event) {
        Player player = event.getPlayer();
        String targetServer = event.getOriginalServer().getServerInfo().getName();

        if (!AuthCache.isAuthenticated(player.getUsername()) &&
                !targetServer.equals(MainConfig.IMP.servers.auth)) {
            event.setResult(ServerPreConnectEvent.ServerResult.denied());
        }
    }

    @Subscribe
    public void onServerConnected(ServerPostConnectEvent event) {
        Player player = event.getPlayer();
        String connectedServer = event.getPlayer().getCurrentServer().get().getServerInfo().getName();

        if (connectedServer.equals(MainConfig.IMP.servers.auth) &&
                !AuthCache.isAuthenticated(player.getUsername())) {
            authManager.showLoginDialog(player);

            database.getAuthUserRepository().getUser(player.getUsername())
                    .whenComplete((user, throwable) -> {
                        if (throwable != null) {
                            player.disconnect(CachedComponents.IMP.queryError);
                            return;
                        }

                        boolean registered = user != null;
                        Component reminderMessage = registered
                                ? CachedComponents.IMP.player.reminder.login
                                : CachedComponents.IMP.player.reminder.register;

                        taskManager.startDisplayTimerTask(player, registered);
                        taskManager.startAuthTimeoutTask(player);
                        taskManager.startAuthReminderTask(player, reminderMessage);
                    });
        } else {
            taskManager.cancelTasks(player);
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        Player player = event.getPlayer();
        String username = player.getUsername();

        if (AuthCache.isAuthenticated(username)) {
            AuthCache.logout(username);
        }

        totpManager.clearTotpState(username);
        taskManager.cancelTasks(player);
    }

    public int getPlayersCountByIp(String ip) {
        int count = 0;

        for (Player player : proxyServer.getAllPlayers()) {
            String playerIp = VelocityUtils.getIp(player);
            if (playerIp.equals(ip)) {
                count++;
            }
        }

        return count;
    }
}
