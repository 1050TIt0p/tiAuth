package ru.matveylegenda.tiauth.velocity.manager;

import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.ConnectionRequestBuilder;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import ru.matveylegenda.tiauth.cache.AuthCache;
import ru.matveylegenda.tiauth.cache.BanCache;
import ru.matveylegenda.tiauth.cache.PremiumCache;
import ru.matveylegenda.tiauth.cache.SessionCache;
import ru.matveylegenda.tiauth.config.MainConfig;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.model.AuthUser;
import ru.matveylegenda.tiauth.hash.Hash;
import ru.matveylegenda.tiauth.hash.HashFactory;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.api.event.PlayerAuthEvent;
import ru.matveylegenda.tiauth.velocity.api.event.PlayerRegisterEvent;
import ru.matveylegenda.tiauth.velocity.dialog.VelocityDialogService;
import ru.matveylegenda.tiauth.velocity.dialog.VelocityDialogServiceFactory;
import ru.matveylegenda.tiauth.util.PasswordCheck;
import ru.matveylegenda.tiauth.util.PlayerLock;
import ru.matveylegenda.tiauth.util.ServerAvailabilityChecker;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class AuthManager {

    private final PlayerLock playerLock = new PlayerLock();
    private final Map<Player, String> initialServers = new ConcurrentHashMap<>();
    private final TiAuth plugin;
    private final Database database;
    private final TaskManager taskManager;
    private final VelocityDialogService dialogService;

    @Setter
    private Pattern passwordPattern;
    @Setter
    @Getter
    private Hash hash;

    public AuthManager(TiAuth plugin) {
        this.plugin = plugin;
        this.database = plugin.getDatabase();
        this.taskManager = plugin.getTaskManager();
        this.dialogService = VelocityDialogServiceFactory.create(plugin, this);
        this.passwordPattern = Pattern.compile(MainConfig.IMP.auth.passwordPattern);
        this.hash = HashFactory.create(MainConfig.IMP.auth.hashAlgorithm);
    }

    public void registerPlayer(Player player, String password, String repeatPassword) {
        String name = player.getUsername();

        if (!password.equals(repeatPassword)) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.register.mismatch);
            if (supportsDialog(player)) {
                showLoginDialog(player, CachedComponents.IMP.player.dialog.notifications.mismatch);
            }
            return;
        }

        if (rejectPassword(player, password, PasswordCheck.EMPTY, PasswordCheck.LENGTH, PasswordCheck.PATTERN, PasswordCheck.USERNAME)) {
            return;
        }

        playerLock.execute(name, () -> database.getAuthUserRepository().getUser(name)
                    .thenCompose(user -> {
                        if (user != null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.register.alreadyRegistered);
                            return CompletableFuture.completedFuture(null);
                        }

                        return completeRegistrationAsync(player, name, password);
                    })
                    .whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            player.disconnect(CachedComponents.IMP.queryError);
                        }
                    }));
    }

    public CompletableFuture<Boolean> registerUser(String username, String password, String ip) {
        return registerUserAsync(username, password, ip)
                .thenApply(result -> true)
                .exceptionally(throwable -> false);
    }

    public void unregisterPlayer(Player player, String password) {
        String name = player.getUsername();

        if (rejectPassword(player, password, PasswordCheck.LENGTH)) {
            return;
        }

        playerLock.execute(name, () -> database.getAuthUserRepository().getUser(name)
                    .thenCompose(user -> {
                        if (user == null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.notRegistered);
                            return CompletableFuture.completedFuture(null);
                        }

                        if (!hash.verifyPassword(password, user.getPassword())) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.checkPassword.wrongPassword);
                            return CompletableFuture.completedFuture(null);
                        }

                        return deleteAccount(name)
                                .thenRun(() -> player.disconnect(CachedComponents.IMP.player.unregister.success));
                    })
                    .whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                        }
                    }));
    }

    public CompletableFuture<Boolean> unregisterUser(String username) {
        return deleteAccount(username)
                .thenApply(result -> true)
                .exceptionally(throwable -> false);
    }

    private CompletableFuture<Void> deleteAccount(String username) {
        return database.getAuthUserRepository().deleteUser(username)
                .thenRun(() -> {
                    SessionCache.removePlayer(username);
                    PremiumCache.removePremium(username);
                });
    }

    public void loginPlayer(Player player, String password) {
        String name = player.getUsername();

        if (AuthCache.isAuthenticated(name)) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.alreadyLogged);
            return;
        }

        if (AuthCache.isTotpPending(name)) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.totp.prompt);
            return;
        }

        if (AuthCache.isPendingVerification(name)) {
            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.alreadyLogged);
            return;
        }

        if (rejectPassword(player, password, PasswordCheck.EMPTY)) {
            return;
        }

        playerLock.execute(name, () -> database.getAuthUserRepository().getUser(name)
                    .thenCompose(user -> {
                        if (user == null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.notRegistered);
                            return CompletableFuture.completedFuture(null);
                        }

                        if (!hash.verifyPassword(password, user.getPassword())) {
                            processFailedLogin(player, name);
                            return CompletableFuture.completedFuture(null);
                        }

                        if (plugin.getTotpManager().requireTotpChallenge(player, user)) {
                            clearAuthDialog(player);
                            return CompletableFuture.completedFuture(null);
                        }

                        return processSuccessfulLoginAsync(player, name);
                    })
                    .whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            player.disconnect(CachedComponents.IMP.queryError);
                        }
                    }));
    }

    public CompletableFuture<Void> loginPlayer(Player player, boolean forceLogin) {
        String name = player.getUsername();
        return authenticatePlayer(player, name, forceLogin);
    }

    public void changePasswordPlayer(Player player, String oldPassword, String newPassword) {
        String name = player.getUsername();

        if (rejectPassword(player, oldPassword, PasswordCheck.EMPTY, PasswordCheck.LENGTH)) {
            return;
        }
        if (rejectPassword(player, newPassword, PasswordCheck.EMPTY, PasswordCheck.LENGTH, PasswordCheck.PATTERN, PasswordCheck.USERNAME)) {
            return;
        }

        playerLock.execute(name, () -> database.getAuthUserRepository().getUser(name)
                    .thenCompose(user -> {
                        if (user == null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.notRegistered);
                            return CompletableFuture.completedFuture(null);
                        }

                        if (!hash.verifyPassword(oldPassword, user.getPassword())) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.checkPassword.wrongPassword);
                            return CompletableFuture.completedFuture(null);
                        }

                        return updatePasswordAsync(name, newPassword)
                                .thenAccept(result -> VelocityUtils.sendMessage(player, CachedComponents.IMP.player.changePassword.success));
                    })
                    .whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                        }
                    }));
    }

    public CompletableFuture<Boolean> changePasswordUser(String username, String password) {
        return updatePasswordAsync(username, password)
                .thenApply(result -> true)
                .exceptionally(throwable -> false);
    }

    public void logoutPlayer(Player player) {
        logoutPlayer(player, CachedComponents.IMP.player.logout.success);
    }

    public void logoutPlayer(Player player, Component reason) {
        taskManager.cancelTasks(player);
        AuthCache.logout(player.getUsername());
        SessionCache.removePlayer(player.getUsername());
        player.disconnect(reason);
    }

    public void setPremium(Player player, boolean enabled) {
        String name = player.getUsername();

        playerLock.execute(name, () -> database.getAuthUserRepository().setPremium(name, enabled)
                    .thenAccept(result -> {
                        if (enabled) {
                            PremiumCache.addPremium(name);
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.premium.enabled);
                        } else {
                            PremiumCache.removePremium(name);
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.player.premium.disabled);
                        }
                    })
                    .whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            VelocityUtils.sendMessage(player, CachedComponents.IMP.queryError);
                        }
                    }));
    }

    public void forceAuth(Player player, PlayerChooseInitialServerEvent event, CompletableFuture<Void> future) {
        String name = player.getUsername();
        if (event != null) {
            event.getInitialServer().ifPresent(server -> initialServers.put(player, server.getServerInfo().getName()));
        }

        database.getAuthUserRepository().getUser(name)
                .whenComplete((user, throwable) -> {
                    if (throwable != null) {
                        player.disconnect(CachedComponents.IMP.queryError);
                        completeInitialServerSelection(future);
                        return;
                    }

                    if (user != null && !player.getUsername().equals(user.getRealName())) {
                        player.disconnect(CachedComponents.IMP.player.kick.realname
                                .replaceText(builder -> builder
                                        .match(VelocityUtils.REAL_NAME)
                                        .replacement(user.getRealName()))
                                .replaceText(builder -> builder
                                        .match(VelocityUtils.NAME)
                                        .replacement(player.getUsername())));
                        completeInitialServerSelection(future);
                        return;
                    }

                    String sessionIP = SessionCache.getIP(name);
                    String remoteIp = VelocityUtils.getIp(player);

                    if (user != null && (PremiumCache.isPremium(name) || remoteIp.equals(sessionIP))) {
                        AuthCache.setAuthenticated(name);
                        database.getAuthUserRepository().updateLastLogin(name, remoteIp);

                        if (event != null) {
                            Optional<RegisteredServer> backend = resolveBackend(player);
                            setInitialServer(player, event, future, backend, CachedComponents.IMP.player.kick.backendServerUnavailable);
                        } else {
                            connectToBackend(player);
                        }
                        return;
                    }

                    if (event == null && future == null) {
                        connectToAuthServer(player);
                    } else if (event != null) {
                        Optional<RegisteredServer> authServer = plugin.getServer().getServer(MainConfig.IMP.servers.auth);
                        setInitialServer(player, event, future, authServer, CachedComponents.IMP.player.kick.authServerUnavailable);
                    }
                });
    }

    public void showLoginDialog(Player player) {
        showLoginDialog(player, null);
    }

    public void showLoginDialog(Player player, Component noticeComponent) {
        if (!MainConfig.IMP.auth.useDialogs || !supportsDialog(player)) {
            return;
        }

        database.getAuthUserRepository().getUser(player.getUsername())
                .thenAccept(user -> {
                    List<VelocityDialogService.TextInput> inputs = new ArrayList<>();
                    Component title;
                    Component confirmButton;
                    String actionId;

                    if (user != null) {
                        title = CachedComponents.IMP.player.dialog.login.title;
                        confirmButton = CachedComponents.IMP.player.dialog.login.confirmButton;
                        actionId = "minecraft:tiauth_login";
                        inputs.add(new VelocityDialogService.TextInput(
                                "password",
                                CachedComponents.IMP.player.dialog.login.passwordField
                        ));
                    } else {
                        title = CachedComponents.IMP.player.dialog.register.title;
                        confirmButton = CachedComponents.IMP.player.dialog.register.confirmButton;
                        actionId = "minecraft:tiauth_register";
                        inputs.add(new VelocityDialogService.TextInput(
                                "password",
                                CachedComponents.IMP.player.dialog.register.passwordField
                        ));
                        if (MainConfig.IMP.auth.repeatPasswordWhenRegister) {
                            inputs.add(new VelocityDialogService.TextInput(
                                    "repeatPassword",
                                    CachedComponents.IMP.player.dialog.register.repeatPasswordField
                            ));
                        }
                    }

                    dialogService.show(player, title, inputs, confirmButton, actionId, noticeComponent);
                })
                .exceptionally(throwable -> {
                    player.disconnect(CachedComponents.IMP.queryError);
                    return null;
                });
    }

    private CompletableFuture<Void> registerUserAsync(String username, String password, String ip) {
        return database.getAuthUserRepository().registerUser(
                new AuthUser(
                        username.toLowerCase(Locale.ROOT),
                        username,
                        hash.hashPassword(password),
                        false,
                        ip
                )
        );
    }

    private CompletableFuture<Void> updatePasswordAsync(String username, String password) {
        String hashedPassword = hash.hashPassword(password);
        return database.getAuthUserRepository().updatePassword(username, hashedPassword);
    }

    private CompletableFuture<Void> completeRegistrationAsync(Player player, String name, String password) {
        String ip = VelocityUtils.getIp(player);

        return registerUserAsync(name, password, ip)
                .thenRun(() -> {
                    VelocityUtils.sendMessage(player, CachedComponents.IMP.player.register.success);
                    AuthCache.setAuthenticated(name);
                    SessionCache.addPlayer(name, ip);
                    taskManager.cancelTasks(player);
                    clearAuthDialog(player);
                    showAuthTitle(player);

                    PlayerRegisterEvent playerRegisterEvent = new PlayerRegisterEvent(player);
                    plugin.getServer().getEventManager().fire(playerRegisterEvent).thenAccept(firedEvent -> {
                        if (firedEvent.isMoveToBackendServer()) {
                            connectToBackend(player);
                        } else {
                            clearInitialServer(player);
                        }
                    });
                });
    }

    private void processFailedLogin(Player player, String name) {
        String lowerName = name.toLowerCase(Locale.ROOT);
        int attempts = AuthCache.incrementLoginAttempts(lowerName);

        if (attempts >= MainConfig.IMP.auth.loginAttempts) {
            player.disconnect(CachedComponents.IMP.player.kick.tooManyAttempts);
            if (MainConfig.IMP.auth.banPlayer) {
                BanCache.addBan(VelocityUtils.getIp(player));
            }
            AuthCache.resetLoginAttempts(lowerName);
            return;
        }

        reject(
                player,
                CachedComponents.IMP.player.login.wrongPassword.replaceText(builder -> builder
                        .match(VelocityUtils.ATTEMPTS)
                        .replacement(String.valueOf(MainConfig.IMP.auth.loginAttempts - attempts))),
                CachedComponents.IMP.player.dialog.notifications.wrongPassword.replaceText(builder -> builder
                        .match(VelocityUtils.ATTEMPTS)
                        .replacement(String.valueOf(MainConfig.IMP.auth.loginAttempts - attempts)))
        );
    }

    private CompletableFuture<Void> processSuccessfulLoginAsync(Player player, String name) {
        VelocityUtils.sendMessage(player, CachedComponents.IMP.player.login.success);
        return authenticatePlayer(player, name, false);
    }

    private CompletableFuture<Void> authenticatePlayer(Player player, String name, boolean forceLogin) {
        String ip = VelocityUtils.getIp(player);
        String lowerName = name.toLowerCase(Locale.ROOT);

        AuthCache.setAuthenticated(name);
        database.getAuthUserRepository().updateLastLogin(name, ip);
        SessionCache.addPlayer(name, ip);
        AuthCache.resetLoginAttempts(lowerName);
        taskManager.cancelTasks(player);
        clearAuthDialog(player);
        showAuthTitle(player);

        PlayerAuthEvent playerAuthEvent = new PlayerAuthEvent(player, forceLogin);
        return plugin.getServer().getEventManager().fire(playerAuthEvent)
                .thenCompose(firedEvent -> {
                    if (firedEvent.isMoveToBackendServer()) {
                        return connectToBackend(player);
                    }
                    clearInitialServer(player);
                    return CompletableFuture.completedFuture(null);
                });
    }

    private void showAuthTitle(Player player) {
        if (!MainConfig.IMP.title.enabledOnAuth) {
            return;
        }

        Title componentTitle = Title.title(
                CachedComponents.IMP.player.title.onAuthTitle,
                CachedComponents.IMP.player.title.onAuthSubTitle,
                0,
                21,
                6);
        player.showTitle(componentTitle);
    }

    private void connectToAuthServer(Player player) {
        Optional<RegisteredServer> serverOpt = plugin.getServer().getServer(MainConfig.IMP.servers.auth);
        if (serverOpt.isEmpty()) {
            player.disconnect(CachedComponents.IMP.player.kick.authServerUnavailable);
            return;
        }

        connect(player, serverOpt.get(), CachedComponents.IMP.player.kick.authServerUnavailable);
    }

    private void setInitialServer(
            Player player,
            PlayerChooseInitialServerEvent event,
            CompletableFuture<Void> future,
            Optional<RegisteredServer> target,
            Component unavailableMessage
    ) {
        if (target.isEmpty()) {
            player.disconnect(unavailableMessage);
            completeInitialServerSelection(future);
            return;
        }

        RegisteredServer server = target.get();
        MainConfig.Servers.AvailabilityCheck settings = MainConfig.IMP.servers.availabilityCheck;
        if (!settings.enabled) {
            event.setInitialServer(server);
            completeInitialServerSelection(future);
            return;
        }

        ServerAvailabilityChecker.isReachable(
                server.getServerInfo().getAddress(),
                settings.timeoutSeconds,
                settings.cacheSeconds
        ).whenComplete((reachable, throwable) -> {
            try {
                if (throwable != null || !reachable) {
                    player.disconnect(unavailableMessage);
                } else {
                    event.setInitialServer(server);
                }
            } finally {
                completeInitialServerSelection(future);
            }
        });
    }

    private void completeInitialServerSelection(CompletableFuture<Void> future) {
        if (future != null) {
            future.complete(null);
        }
    }

    public void clearInitialServer(Player player) {
        initialServers.remove(player);
    }

    private CompletableFuture<Void> connectToBackend(Player player) {
        return resolveBackend(player)
                .map(backend -> connect(player, backend, CachedComponents.IMP.player.kick.backendServerUnavailable))
                .orElseGet(() -> {
                    player.disconnect(CachedComponents.IMP.player.kick.backendServerUnavailable);
                    return CompletableFuture.completedFuture(null);
                });
    }

    private Optional<RegisteredServer> resolveBackend(Player player) {
        String initial = initialServers.remove(player);
        MainConfig.Servers servers = MainConfig.IMP.servers;
        if (!servers.isAutoBackend()) {
            return getForcedBackend(player).or(this::getDefaultBackend);
        }

        if (initial != null && !initial.equalsIgnoreCase(servers.auth)) {
            return plugin.getServer().getServer(initial);
        }

        var config = plugin.getServer().getConfiguration();
        List<String> forced = player.getVirtualHost()
                .map(host -> config.getForcedHosts().get(host.getHostString().toLowerCase(Locale.ROOT)))
                .orElseGet(List::of);
        return Stream.concat(forced.stream(), config.getAttemptConnectionOrder().stream())
                .filter(name -> !name.equalsIgnoreCase(servers.auth))
                .map(plugin.getServer()::getServer)
                .flatMap(Optional::stream)
                .findFirst();
    }

    private Optional<RegisteredServer> getForcedBackend(Player player) {
        return player.getVirtualHost()
                .flatMap(this::getForcedHost)
                .flatMap(plugin.getServer()::getServer);
    }

    private Optional<RegisteredServer> getDefaultBackend() {
        return plugin.getServer().getServer(MainConfig.IMP.servers.backend);
    }

    private CompletableFuture<Void> connect(Player player, RegisteredServer target, Component unavailableMessage) {
        if (player.getCurrentServer().map(current -> current.getServer().equals(target)).orElse(false)) {
            return CompletableFuture.completedFuture(null);
        }

        return player.createConnectionRequest(target).connect()
                .handle((result, throwable) -> {
                    if (throwable != null || result.getStatus() == ConnectionRequestBuilder.Status.SERVER_DISCONNECTED) {
                        player.disconnect(unavailableMessage);
                    }
                    return null;
                });
    }

    private Optional<String> getForcedHost(InetSocketAddress virtualHost) {
        return Optional.ofNullable(MainConfig.IMP.servers.forcedHosts.get(virtualHost.getHostString().toLowerCase()));
    }

    private boolean supportsDialog(Player player) {
        return dialogService.isAvailable()
                && player.getProtocolVersion().noLessThan(ProtocolVersion.MINECRAFT_1_21_6);
    }

    private void clearAuthDialog(Player player) {
        if (MainConfig.IMP.auth.useDialogs && supportsDialog(player)) {
            dialogService.clear(player);
        }
    }

    public void closeDialogs() {
        dialogService.close();
    }

    boolean reject(
            Player player,
            Component chat,
            Component dialog
    ) {
        VelocityUtils.sendMessage(player, chat);

        if (!AuthCache.isAuthenticated(player.getUsername()) && supportsDialog(player)) {
            showLoginDialog(player, dialog);
        }

        return true;
    }

    private boolean rejectPassword(Player player, String password, PasswordCheck... checks) {
        Set<PasswordCheck> checkSet = EnumSet.copyOf(Arrays.asList(checks));
        Component errorMessage;
        Component dialogMessage;

        if (checkSet.contains(PasswordCheck.EMPTY) && password.isEmpty()) {
            errorMessage = CachedComponents.IMP.player.checkPassword.passwordEmpty;
            dialogMessage = CachedComponents.IMP.player.dialog.notifications.passwordEmpty;
        } else if (checkSet.contains(PasswordCheck.LENGTH) && (password.length() < MainConfig.IMP.auth.minPasswordLength ||
                password.length() > MainConfig.IMP.auth.maxPasswordLength)) {
            errorMessage = CachedComponents.IMP.player.checkPassword.invalidLength
                    .replaceText(builder -> builder
                            .match(VelocityUtils.MIN)
                            .replacement(String.valueOf(MainConfig.IMP.auth.minPasswordLength)))
                    .replaceText(builder -> builder
                            .match(VelocityUtils.MAX)
                            .replacement(String.valueOf(MainConfig.IMP.auth.maxPasswordLength)));
            dialogMessage = CachedComponents.IMP.player.dialog.notifications.invalidLength
                    .replaceText(builder -> builder
                            .match(VelocityUtils.MIN)
                            .replacement(String.valueOf(MainConfig.IMP.auth.minPasswordLength)))
                    .replaceText(builder -> builder
                            .match(VelocityUtils.MAX)
                            .replacement(String.valueOf(MainConfig.IMP.auth.maxPasswordLength)));
        } else if (checkSet.contains(PasswordCheck.PATTERN) && !passwordPattern.matcher(password).matches()) {
            errorMessage = CachedComponents.IMP.player.checkPassword.invalidPattern;
            dialogMessage = CachedComponents.IMP.player.dialog.notifications.invalidPattern;
        } else if (checkSet.contains(PasswordCheck.USERNAME) && MainConfig.IMP.auth.denyPasswordEqualToUsername &&
                player.getUsername().equalsIgnoreCase(password)) {
            errorMessage = CachedComponents.IMP.player.checkPassword.matchesUsername;
            dialogMessage = CachedComponents.IMP.player.dialog.notifications.matchesUsername;
        } else {
            return false;
        }

        return reject(player, errorMessage, dialogMessage);
    }
}
