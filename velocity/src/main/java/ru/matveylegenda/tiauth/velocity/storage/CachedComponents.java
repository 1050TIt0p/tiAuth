package ru.matveylegenda.tiauth.velocity.storage;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import ru.matveylegenda.tiauth.config.MessagesConfig;

import static ru.matveylegenda.tiauth.util.Utils.COLORIZER;

public class CachedComponents {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    public static volatile CachedComponents IMP = new CachedComponents(MessagesConfig.IMP);

    public CachedComponents(MessagesConfig messagesConfig) {
        load(messagesConfig);
    }

    public Component onlyPlayer;
    public Component queryError;
    public Component processing;
    public Component playerNotFound;
    public Component noPermission;
    public Admin admin;
    public Player player;

    public static class Admin {
        public Component usage;
        public Config config;
        public Info info;
        public Stats stats;
        public Accounts accounts;
        public Unregister unregister;
        public ChangePassword changePassword;
        public ForceLogin forceLogin;
        public Logout logout;
        public ForceRegister forceRegister;
        public ForcePremium forcePremium;
        public Migrate migrate;
        public Backup backup;

        public static class Config {
            public Component reload;
        }

        public static class Info {
            public Component usage;
            public Component message;
        }

        public static class Stats {
            public Component usage;
            public Component message;
        }

        public static class Accounts {
            public Component usage;
            public Component message;
            public Component notFound;
        }

        public static class Unregister {
            public Component usage;
            public Component success;
        }

        public static class ChangePassword {
            public Component usage;
            public Component success;
        }

        public static class ForceLogin {
            public Component usage;
            public Component isAuthenticated;
            public Component success;
        }

        public static class Logout {
            public Component usage;
            public Component noSession;
            public Component success;
            public Component premium;
        }

        public static class ForceRegister {
            public Component usage;
            public Component alreadyRegistered;
            public Component success;
        }

        public static class ForcePremium {
            public Component usage;
            public Component enabled;
            public Component disabled;
        }

        public static class Migrate {
            public Component usage;
            public Component error;
            public Component invalidFileName;
            public Component success;
        }

        public static class Backup {
            public Component usage;
            public Component listUsage;
            public Component listHeader;
            public Component listEntry;
            public Component listEmpty;
            public Component invalidPage;
            public Component listError;
            public Component invalidFileName;
            public Component invalidCompression;
            public Component alreadyExists;
            public Component notFound;
            public Component creating;
            public Component createSuccess;
            public Component createError;
            public Component restoring;
            public Component restoreSuccess;
            public Component restorePartial;
            public Component restoreError;
        }
    }

    public static class Player {
        public CheckPassword checkPassword;
        public Register register;
        public Unregister unregister;
        public Login login;
        public ChangePassword changePassword;
        public Logout logout;
        public Totp totp;
        public Premium premium;
        public Kick kick;
        public Reminder reminder;
        public Dialog dialog;
        public BossBar bossBar;
        public Title title;
        public ActionBar actionBar;

        public static class CheckPassword {
            public Component wrongPassword;
            public Component invalidLength;
            public Component invalidPattern;
            public Component matchesUsername;
            public Component passwordEmpty;
        }

        public static class Register {
            public Component usage;
            public Component mismatch;
            public Component alreadyRegistered;
            public Component success;
        }

        public static class Unregister {
            public Component usage;
            public Component success;
        }

        public static class Login {
            public Component usage;
            public Component notRegistered;
            public Component alreadyLogged;
            public Component wrongPassword;
            public Component success;
        }

        public static class ChangePassword {
            public Component usage;
            public Component success;
        }

        public static class Logout {
            public Component logoutByPremium;
            public Component success;
            public Component forced;
        }

        public static class Totp {
            public Component usage;
            public Component enableUsage;
            public Component verifyUsage;
            public Component disableUsage;
            public Component recoveryUsage;
            public Component recoveryUpdated;
            public Component recoveryDisabled;
            public Component successful;
            public Component verified;
            public Component disabled;
            public Component wrong;
            public Component alreadyEnabled;
            public Component alreadyDisabled;
            public Component qr;
            public Component token;
            public Component recovery;
            public Component needPassword;
            public Component prompt;
        }

        public static class Premium {
            public Component usage;
            public Component confirmation;
            public Component confirmButton;
            public Component alreadyEnabled;
            public Component enabled;
            public Component disabled;
        }

        public static class Kick {
            public Component timeout;
            public Component realname;
            public Component tooManyAttempts;
            public Component ban;
            public Component invalidNickPattern;
            public Component ipLimitOnlineReached;
            public Component ipLimitRegisteredReached;
            public Component totpTimeout;
            public Component totpTooManyAttempts;
            public Component totpBan;
            public Component authServerUnavailable;
            public Component backendServerUnavailable;
        }

        public static class Reminder {
            public Component login;
            public Component register;
        }

        public static class Dialog {
            public Register register;
            public Login login;
            public Notifications notifications;

            public static class Register {
                public Component title;
                public Component passwordField;
                public Component repeatPasswordField;
                public Component confirmButton;
            }

            public static class Login {
                public Component title;
                public Component passwordField;
                public Component confirmButton;
            }

            public static class Notifications {
                public Component wrongPassword;
                public Component invalidLength;
                public Component invalidPattern;
                public Component matchesUsername;
                public Component mismatch;
                public Component passwordEmpty;
            }
        }

        public static class BossBar {
            public Component message;
        }

        public static class Title {
            public Stage login;
            public Stage register;
            public Component onAuthTitle;
            public Component onAuthSubTitle;

            public static class Stage {
                public Component title;
                public Component subTitle;
            }
        }

        public static class ActionBar {
            public Component message;
        }
    }

    public void load(MessagesConfig config) {
        String prefixRaw = config.prefix;

        onlyPlayer = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.onlyPlayer, prefixRaw)));
        queryError = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.queryError, prefixRaw)));
        processing = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.processing, prefixRaw)));
        playerNotFound = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.playerNotFound, prefixRaw)));
        noPermission = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.noPermission, prefixRaw)));

        admin = new Admin();
        admin.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.usage, prefixRaw)));

        admin.config = new Admin.Config();
        admin.config.reload = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.config.reload, prefixRaw)));

        admin.info = new Admin.Info();
        admin.info.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.info.usage, prefixRaw)));
        admin.info.message = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.info.message, prefixRaw)));

        admin.stats = new Admin.Stats();
        admin.stats.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.stats.usage, prefixRaw)));
        admin.stats.message = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.stats.message, prefixRaw)));

        admin.accounts = new Admin.Accounts();
        admin.accounts.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.accounts.usage, prefixRaw)));
        admin.accounts.message = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.accounts.message, prefixRaw)));
        admin.accounts.notFound = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.accounts.notFound, prefixRaw)));

        admin.unregister = new Admin.Unregister();
        admin.unregister.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.unregister.usage, prefixRaw)));
        admin.unregister.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.unregister.success, prefixRaw)));

        admin.changePassword = new Admin.ChangePassword();
        admin.changePassword.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.changePassword.usage, prefixRaw)));
        admin.changePassword.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.changePassword.success, prefixRaw)));

        admin.forceLogin = new Admin.ForceLogin();
        admin.forceLogin.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forceLogin.usage, prefixRaw)));
        admin.forceLogin.isAuthenticated = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forceLogin.isAuthenticated, prefixRaw)));
        admin.forceLogin.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forceLogin.success, prefixRaw)));
        admin.logout = new Admin.Logout();
        admin.logout.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.logout.usage, prefixRaw)));
        admin.logout.noSession = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.logout.noSession, prefixRaw)));
        admin.logout.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.logout.success, prefixRaw)));
        admin.logout.premium = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.logout.premium, prefixRaw)));

        admin.forceRegister = new Admin.ForceRegister();
        admin.forceRegister.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forceRegister.usage, prefixRaw)));
        admin.forceRegister.alreadyRegistered = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forceRegister.alreadyRegistered, prefixRaw)));
        admin.forceRegister.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forceRegister.success, prefixRaw)));

        admin.forcePremium = new Admin.ForcePremium();
        admin.forcePremium.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forcePremium.usage, prefixRaw)));
        admin.forcePremium.enabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forcePremium.enabled, prefixRaw)));
        admin.forcePremium.disabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.forcePremium.disabled, prefixRaw)));

        admin.migrate = new Admin.Migrate();
        admin.migrate.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.migrate.usage, prefixRaw)));
        admin.migrate.error = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.migrate.error, prefixRaw)));
        admin.migrate.invalidFileName = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.migrate.invalidFileName, prefixRaw)));
        admin.migrate.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.migrate.success, prefixRaw)));

        admin.backup = new Admin.Backup();
        admin.backup.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.usage, prefixRaw)));
        admin.backup.listUsage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.listUsage, prefixRaw)));
        admin.backup.listHeader = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.listHeader, prefixRaw)));
        admin.backup.listEntry = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.listEntry, prefixRaw)));
        admin.backup.listEmpty = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.listEmpty, prefixRaw)));
        admin.backup.invalidPage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.invalidPage, prefixRaw)));
        admin.backup.listError = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.listError, prefixRaw)));
        admin.backup.invalidFileName = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.invalidFileName, prefixRaw)));
        admin.backup.invalidCompression = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.invalidCompression, prefixRaw)));
        admin.backup.alreadyExists = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.alreadyExists, prefixRaw)));
        admin.backup.notFound = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.notFound, prefixRaw)));
        admin.backup.creating = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.creating, prefixRaw)));
        admin.backup.createSuccess = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.createSuccess, prefixRaw)));
        admin.backup.createError = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.createError, prefixRaw)));
        admin.backup.restoring = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.restoring, prefixRaw)));
        admin.backup.restoreSuccess = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.restoreSuccess, prefixRaw)));
        admin.backup.restorePartial = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.restorePartial, prefixRaw)));
        admin.backup.restoreError = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.admin.backup.restoreError, prefixRaw)));

        player = new Player();

        player.checkPassword = new Player.CheckPassword();
        player.checkPassword.wrongPassword = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.checkPassword.wrongPassword, prefixRaw)));
        player.checkPassword.invalidLength = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.checkPassword.invalidLength, prefixRaw)));
        player.checkPassword.invalidPattern = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.checkPassword.invalidPattern, prefixRaw)));
        player.checkPassword.matchesUsername = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.checkPassword.matchesUsername, prefixRaw)));
        player.checkPassword.passwordEmpty = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.checkPassword.passwordEmpty, prefixRaw)));

        player.register = new Player.Register();
        player.register.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.register.usage, prefixRaw)));
        player.register.mismatch = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.register.mismatch, prefixRaw)));
        player.register.alreadyRegistered = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.register.alreadyRegistered, prefixRaw)));
        player.register.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.register.success, prefixRaw)));

        player.unregister = new Player.Unregister();
        player.unregister.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.unregister.usage, prefixRaw)));
        player.unregister.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.unregister.success, prefixRaw)));

        player.login = new Player.Login();
        player.login.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.login.usage, prefixRaw)));
        player.login.notRegistered = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.login.notRegistered, prefixRaw)));
        player.login.alreadyLogged = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.login.alreadyLogged, prefixRaw)));
        player.login.wrongPassword = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.login.wrongPassword, prefixRaw)));
        player.login.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.login.success, prefixRaw)));

        player.changePassword = new Player.ChangePassword();
        player.changePassword.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.changePassword.usage, prefixRaw)));
        player.changePassword.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.changePassword.success, prefixRaw)));

        player.logout = new Player.Logout();
        player.logout.logoutByPremium = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.logout.logoutByPremium, prefixRaw)));
        player.logout.success = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.logout.success, prefixRaw)));
        player.logout.forced = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.logout.forced, prefixRaw)));

        player.premium = new Player.Premium();
        player.premium.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.premium.usage, prefixRaw)));
        player.premium.confirmation = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.premium.confirmation, prefixRaw)));
        player.premium.confirmButton = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.premium.confirmButton, prefixRaw)));
        player.premium.alreadyEnabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.premium.alreadyEnabled, prefixRaw)));
        player.premium.enabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.premium.enabled, prefixRaw)));
        player.premium.disabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.premium.disabled, prefixRaw)));

        player.totp = new Player.Totp();
        player.totp.usage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.usage, prefixRaw)));
        player.totp.enableUsage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.enableUsage, prefixRaw)));
        player.totp.verifyUsage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.verifyUsage, prefixRaw)));
        player.totp.disableUsage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.disableUsage, prefixRaw)));
        player.totp.recoveryUsage = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.recoveryUsage, prefixRaw)));
        player.totp.recoveryUpdated = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.recoveryUpdated, prefixRaw)));
        player.totp.recoveryDisabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.recoveryDisabled, prefixRaw)));
        player.totp.successful = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.successful, prefixRaw)));
        player.totp.verified = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.verified, prefixRaw)));
        player.totp.disabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.disabled, prefixRaw)));
        player.totp.wrong = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.wrong, prefixRaw)));
        player.totp.alreadyEnabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.alreadyEnabled, prefixRaw)));
        player.totp.alreadyDisabled = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.alreadyDisabled, prefixRaw)));
        player.totp.qr = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.qr, prefixRaw)));
        player.totp.token = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.token, prefixRaw)));
        player.totp.recovery = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.recovery, prefixRaw)));
        player.totp.needPassword = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.needPassword, prefixRaw)));
        player.totp.prompt = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.totp.prompt, prefixRaw)));

        player.kick = new Player.Kick();
        player.kick.timeout = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.timeout, prefixRaw)));
        player.kick.realname = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.realname, prefixRaw)));
        player.kick.tooManyAttempts = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.tooManyAttempts, prefixRaw)));
        player.kick.ban = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.ban, prefixRaw)));
        player.kick.invalidNickPattern = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.invalidNickPattern, prefixRaw)));
        player.kick.ipLimitOnlineReached = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.ipLimitOnlineReached, prefixRaw)));
        player.kick.ipLimitRegisteredReached = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.ipLimitRegisteredReached, prefixRaw)));
        player.kick.totpTimeout = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.totpTimeout, prefixRaw)));
        player.kick.totpTooManyAttempts = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.totpTooManyAttempts, prefixRaw)));
        player.kick.totpBan = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.totpBan, prefixRaw)));
        player.kick.authServerUnavailable = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.authServerUnavailable, prefixRaw)));
        player.kick.backendServerUnavailable = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.kick.backendServerUnavailable, prefixRaw)));

        player.reminder = new Player.Reminder();
        player.reminder.login = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.reminder.login, prefixRaw)));
        player.reminder.register = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.reminder.register, prefixRaw)));

        player.dialog = new Player.Dialog();

        player.dialog.register = new Player.Dialog.Register();
        player.dialog.register.title = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.register.title, prefixRaw)));
        player.dialog.register.passwordField = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.register.passwordField, prefixRaw)));
        player.dialog.register.repeatPasswordField = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.register.repeatPasswordField, prefixRaw)));
        player.dialog.register.confirmButton = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.register.confirmButton, prefixRaw)));

        player.dialog.login = new Player.Dialog.Login();
        player.dialog.login.title = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.login.title, prefixRaw)));
        player.dialog.login.passwordField = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.login.passwordField, prefixRaw)));
        player.dialog.login.confirmButton = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.login.confirmButton, prefixRaw)));

        player.dialog.notifications = new Player.Dialog.Notifications();
        player.dialog.notifications.wrongPassword = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.notifications.wrongPassword, prefixRaw)));
        player.dialog.notifications.invalidLength = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.notifications.invalidLength, prefixRaw)));
        player.dialog.notifications.invalidPattern = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.notifications.invalidPattern, prefixRaw)));
        player.dialog.notifications.matchesUsername = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.notifications.matchesUsername, prefixRaw)));
        player.dialog.notifications.mismatch = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.notifications.mismatch, prefixRaw)));
        player.dialog.notifications.passwordEmpty = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.dialog.notifications.passwordEmpty, prefixRaw)));


        player.bossBar = new Player.BossBar();
        player.bossBar.message = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.bossBar.message, prefixRaw)));

        player.title = new Player.Title();
        player.title.login = new Player.Title.Stage();
        player.title.login.title = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.title.login.title, prefixRaw)));
        player.title.login.subTitle = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.title.login.subTitle, prefixRaw)));
        player.title.register = new Player.Title.Stage();
        player.title.register.title = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.title.register.title, prefixRaw)));
        player.title.register.subTitle = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.title.register.subTitle, prefixRaw)));
        player.title.onAuthTitle = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.title.onAuthTitle, prefixRaw)));
        player.title.onAuthSubTitle = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.title.onAuthSubTitle, prefixRaw)));

        player.actionBar = new Player.ActionBar();
        player.actionBar.message = LEGACY.deserialize(COLORIZER.colorize(getPrefixed(config.player.actionBar.message, prefixRaw)));
    }

    private String getPrefixed(String rawMessage, String prefix) {
        return rawMessage.replace("{prefix}", prefix);
    }
}
