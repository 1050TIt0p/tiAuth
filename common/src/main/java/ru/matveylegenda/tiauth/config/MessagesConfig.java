package ru.matveylegenda.tiauth.config;

import net.elytrium.serializer.SerializerConfig;
import net.elytrium.serializer.annotations.NewLine;
import net.elytrium.serializer.annotations.Transient;
import net.elytrium.serializer.language.object.YamlSerializable;

import java.nio.file.Path;

public class MessagesConfig extends YamlSerializable {

    @Transient
    private static final SerializerConfig CONFIG = new SerializerConfig.Builder()
            .setCommentValueIndent(1)
            .build();

    @Transient
    public static volatile MessagesConfig IMP = new MessagesConfig(getMessageConfigPath());

    public MessagesConfig(Path path) {
        super(path, CONFIG);
        this.admin = new Admin();
        this.player = new Player();
        loadLang(MainConfig.IMP.lang);
    }

    public static void reloadMessages() {
        MessagesConfig messages = new MessagesConfig(getMessageConfigPath());
        messages.reload();
        IMP = messages;
    }

    private static Path getMessageConfigPath() {
        return switch (MainConfig.IMP.lang) {
            case RU -> Path.of("plugins/tiAuth", "lang", "messages_ru.yml");
            case EN -> Path.of("plugins/tiAuth", "lang", "messages_en.yml");
        };
    }

    public String prefix;
    public String onlyPlayer;
    public String queryError;
    public String processing;
    public String playerNotFound;
    public String noPermission;

    public Admin admin;
    public Player player;

    @NewLine
    public static class Admin {
        public String usage;
        public Config config = new Config();
        public Info info = new Info();
        public Stats stats = new Stats();
        public Accounts accounts = new Accounts();
        public Unregister unregister = new Unregister();
        public ChangePassword changePassword = new ChangePassword();
        public ForceLogin forceLogin = new ForceLogin();
        public Logout logout = new Logout();
        public ForceRegister forceRegister = new ForceRegister();
        public ForcePremium forcePremium = new ForcePremium();
        public Migrate migrate = new Migrate();
        public Backup backup = new Backup();

        @NewLine
        public static class Config {
            public String reload;
        }

        @NewLine
        public static class Info {
            public String usage;
            public String message;
            public String yes;
            public String no;
            public String unknown;
        }

        @NewLine
        public static class Stats {
            public String usage;
            public String message;
        }

        @NewLine
        public static class Accounts {
            public String usage;
            public String message;
            public String notFound;
        }

        @NewLine
        public static class Unregister {
            public String usage;
            public String success;
        }

        @NewLine
        public static class ChangePassword {
            public String usage;
            public String success;
        }

        @NewLine
        public static class ForceLogin {
            public String usage;
            public String isAuthenticated;
            public String success;
        }

        @NewLine
        public static class Logout {
            public String usage;
            public String noSession;
            public String success;
            public String premium;
        }

        @NewLine
        public static class ForceRegister {
            public String usage;
            public String alreadyRegistered;
            public String success;
        }

        @NewLine
        public static class ForcePremium {
            public String usage;
            public String enabled;
            public String disabled;
        }

        @NewLine
        public static class Migrate {
            public String usage;
            public String error;
            public String invalidFileName;
            public String success;
        }

        @NewLine
        public static class Backup {
            public String usage;
            public String listUsage;
            public String listHeader;
            public String listEntry;
            public String listEmpty;
            public String invalidPage;
            public String listError;
            public String invalidFileName;
            public String invalidCompression;
            public String alreadyExists;
            public String notFound;
            public String creating;
            public String createSuccess;
            public String createError;
            public String restoring;
            public String restoreSuccess;
            public String restorePartial;
            public String restoreError;
        }
    }

    @NewLine
    public static class Player {
        public CheckPassword checkPassword = new CheckPassword();
        public Register register = new Register();
        public Unregister unregister = new Unregister();
        public Login login = new Login();
        public ChangePassword changePassword = new ChangePassword();
        public Logout logout = new Logout();
        public Totp totp = new Totp();
        public Premium premium = new Premium();
        public Kick kick = new Kick();
        public Reminder reminder = new Reminder();
        public Dialog dialog = new Dialog();
        public BossBar bossBar = new BossBar();
        public Title title = new Title();
        public ActionBar actionBar = new ActionBar();

        public static class CheckPassword {
            public String wrongPassword;
            public String invalidLength;
            public String invalidPattern;
            public String matchesUsername;
            public String passwordEmpty;
        }

        @NewLine
        public static class Register {
            public String usage;
            public String mismatch;
            public String alreadyRegistered;
            public String success;
        }

        @NewLine
        public static class Unregister {
            public String usage;
            public String success;
        }

        @NewLine
        public static class Login {
            public String usage;
            public String notRegistered;
            public String alreadyLogged;
            public String wrongPassword;
            public String success;
        }

        @NewLine
        public static class ChangePassword {
            public String usage;
            public String success;
        }

        @NewLine
        public static class Logout {
            public String logoutByPremium;
            public String success;
            public String forced;
        }

        @NewLine
        public static class Totp {
            public String usage;
            public String enableUsage;
            public String verifyUsage;
            public String disableUsage;
            public String recoveryUsage;
            public String recoveryUpdated;
            public String recoveryDisabled;
            public String successful;
            public String verified;
            public String disabled;
            public String wrong;
            public String alreadyEnabled;
            public String alreadyDisabled;
            public String qr;
            public String token;
            public String recovery;
            public String needPassword;
            public String prompt;
        }

        @NewLine
        public static class Premium {
            public String usage;
            public String confirmation;
            public String confirmButton;
            public String alreadyEnabled;
            public String enabled;
            public String disabled;
        }

        @NewLine
        public static class Kick {
            public String timeout;
            public String realname;
            public String tooManyAttempts;
            public String ban;
            public String invalidNickPattern;
            public String ipLimitOnlineReached;
            public String ipLimitRegisteredReached;
            public String totpTimeout;
            public String totpTooManyAttempts;
            public String totpBan;
            public String authServerUnavailable;
            public String backendServerUnavailable;
        }

        @NewLine
        public static class Reminder {
            public String login;
            public String register;
        }

        @NewLine
        public static class Dialog {
            public Register register = new Register();
            public Login login = new Login();
            public Notifications notifications = new Notifications();

            public static class Register {
                public String title;
                public String passwordField;
                public String repeatPasswordField;
                public String confirmButton;
            }

            public static class Login {
                public String title;
                public String passwordField;
                public String confirmButton;
            }

            public static class Notifications {
                public String wrongPassword;
                public String invalidLength;
                public String invalidPattern;
                public String matchesUsername;
                public String mismatch;
                public String passwordEmpty;
            }
        }

        @NewLine
        public static class BossBar {
            public String message;
        }

        public static class Title {
            public Stage login = new Stage();
            public Stage register = new Stage();
            public String onAuthTitle;
            public String onAuthSubTitle;

            public static class Stage {
                public String title;
                public String subTitle;
            }
        }

        public static class ActionBar {
            public String message;
        }
    }

    public void loadLang(Lang lang) {
        switch (lang) {
            case RU -> {
                prefix = "&#8833ECᴀ&#7F65E7ᴜ&#7796E3ᴛ&#6EC8DEʜ &8»";
                onlyPlayer = "{prefix} &fКоманду может использовать только игрок";
                queryError = "{prefix} &fПроизошла ошибка при запросе к базе данных. Сообщите администрации!";
                processing = "{prefix} &fПодождите, пока завершится обработка предыдущего запроса";
                playerNotFound = "{prefix} &fИгрок не найден";
                noPermission = "{prefix} &fНедостаточно прав";

                admin.usage = "{prefix} &fИспользование: &#8833EC/tiauth <reload|info|stats|accounts|unregister|changepassword|forcelogin|logout|forceregister|forcepremium|migrate|backup>";
                admin.config.reload = "{prefix} &fКонфиги перезагружены";
                admin.info.usage = "{prefix} &fИспользование: &#8833EC/tiauth info <ник>";
                admin.info.message = "{prefix} &fИнформация об аккаунте &#8833EC{player}\n"
                        + "&fРегистрация: &#8833EC{reg_date}\n"
                        + "&fПоследний вход: &#8833EC{last_login}\n"
                        + "&fIP регистрации: &#8833EC{reg_ip}\n"
                        + "&fПоследний IP: &#8833EC{last_ip}\n"
                        + "&fPremium: &#8833EC{premium}\n"
                        + "&fПривязан TOTP: &#8833EC{totp}\n"
                        + "&fОсталось резервных кодов: &#8833EC{recovery_codes}\n"
                        + "&fАвторизован: &#8833EC{authenticated}";
                admin.info.yes = "Да";
                admin.info.no = "Нет";
                admin.info.unknown = "Неизвестно";
                admin.stats.usage = "{prefix} &fИспользование: &#8833EC/tiauth stats";
                admin.stats.message = "{prefix} &fСтатистика сервера\n"
                        + "&fВсего аккаунтов: &#8833EC{total}\n"
                        + "&fЛицензионных аккаунтов: &#8833EC{premium} &7({premium_percent}%)\n"
                        + "&fАккаунтов с 2FA: &#8833EC{totp} &7({totp_percent}%)\n"
                        + "&fРегистраций за сегодня: &#8833EC{registered_today}\n"
                        + "&fРегистраций за 7 дней: &#8833EC{registered_7d}\n"
                        + "&fРегистраций за 30 дней: &#8833EC{registered_30d}\n"
                        + "&fАктивных аккаунтов за 24 часа: &#8833EC{active_24h}\n"
                        + "&fАктивных аккаунтов за 7 дней: &#8833EC{active_7d}\n"
                        + "&fАктивных аккаунтов за 30 дней: &#8833EC{active_30d}\n"
                        + "&fАктивных сессий: &#8833EC{sessions}\n"
                        + "&fВременно заблокированных IP: &#8833EC{banned_ips}";
                admin.accounts.usage = "{prefix} &fИспользование: &#8833EC/tiauth accounts <ник/IP>";
                admin.accounts.message = "{prefix} &fАккаунты с IP &#8833EC{ip} &7({total})&f: &#8833EC{accounts}";
                admin.accounts.notFound = "{prefix} &fАккаунты с таким IP не найдены или у игрока нет сохранённого IP";
                admin.unregister.usage = "{prefix} &fИспользование: &#8833EC/tiauth unregister <ник>";
                admin.unregister.success = "{prefix} &fВы успешно удалили аккаунт игрока &#8833EC{player}";
                admin.changePassword.usage = "{prefix} &fИспользование: &#8833EC/tiauth changepassword <игрок> <пароль>";
                admin.changePassword.success = "{prefix} &fВы успешно изменили пароль игрока &#8833EC{player}";
                admin.forceLogin.usage = "{prefix} &fИспользование: &#8833EC/tiauth forcelogin <ник>";
                admin.forceLogin.isAuthenticated = "{prefix} &fИгрок &#8833EC{player} &fуже авторизован";
                admin.forceLogin.success = "{prefix} &fВы успешно авторизовали игрока &#8833EC{player}";
                admin.logout.usage = "{prefix} &fИспользование: &#8833EC/tiauth logout <ник>";
                admin.logout.noSession = "{prefix} &fУ игрока &#8833EC{player} &fнет активной сессии";
                admin.logout.success = "{prefix} &fСессия игрока &#8833EC{player} &fсброшена";
                admin.logout.premium = "{prefix} &fСессия игрока &#8833EC{player} &fсброшена. Автоматический вход по лицензии остаётся включённым";
                admin.forceRegister.usage = "{prefix} &fИспользование: &#8833EC/tiauth forceregister <ник> <пароль>";
                admin.forceRegister.alreadyRegistered = "{prefix} &fИгрок &#8833EC{player} &fуже зарегистрирован";
                admin.forceRegister.success = "{prefix} &fВы успешно зарегистрировали аккаунт &#8833EC{player}";
                admin.forcePremium.usage = "{prefix} &fИспользование: &#8833EC/tiauth forcepremium <ник>";
                admin.forcePremium.enabled = "{prefix} &fВы успешно включили премиум-режим для игрока &#8833EC{player}";
                admin.forcePremium.disabled = "{prefix} &fВы успешно выключили премиум-режим для игрока &#8833EC{player}";
                admin.backup.usage = "{prefix} &fИспользование:\n"
                        + "&#8833EC/tiauth backup list [страница]\n"
                        + "&#8833EC/tiauth backup create [название] [сжатие 0-9]\n"
                        + "&#8833EC/tiauth backup restore <название|auto/название>";
                admin.backup.listUsage = "{prefix} &fИспользование: &#8833EC/tiauth backup list [страница]";
                admin.backup.listHeader = "{prefix} &fБэкапы &7({total}) &8| &fСтраница &#8833EC{page}&7/{pages}";
                admin.backup.listEntry = "&8• &#8833EC{backup} &8| &f{date} &8| &7{size}";
                admin.backup.listEmpty = "{prefix} &fБэкапов пока нет";
                admin.backup.invalidPage = "{prefix} &fТакой страницы нет. Укажите номер от &#8833EC1 &fдо &#8833EC{pages}";
                admin.backup.listError = "{prefix} &fНе удалось получить список бэкапов";
                admin.backup.invalidFileName = "{prefix} &fНедопустимое название бэкапа";
                admin.backup.invalidCompression = "{prefix} &fСтепень сжатия должна быть числом от &#8833EC0 &fдо &#8833EC9";
                admin.backup.alreadyExists = "{prefix} &fБэкап &#8833EC{backup} &fуже существует";
                admin.backup.notFound = "{prefix} &fБэкап &#8833EC{backup} &fне найден";
                admin.backup.creating = "{prefix} &fСоздание бэкапа &#8833EC{backup}&f...";
                admin.backup.createSuccess = "{prefix} &fБэкап &#8833EC{backup} &fуспешно создан";
                admin.backup.createError = "{prefix} &fПроизошла ошибка при создании бэкапа";
                admin.backup.restoring = "{prefix} &fВосстановление бэкапа &#8833EC{backup}&f...";
                admin.backup.restoreSuccess = "{prefix} &fБэкап &#8833EC{backup} &fуспешно восстановлен";
                admin.backup.restorePartial = "{prefix} &fБэкап &#8833EC{backup} &eвосстановлен частично. &fПропущены данные отсутствующих аддонов: &#8833EC{addons}";
                admin.backup.restoreError = "{prefix} &fПроизошла ошибка при восстановлении бэкапа";
                admin.migrate.usage = "{prefix} &fИспользование: &#8833EC/tiauth migrate <sourceplugin> <sourcedatabase> [file] [user] [password] [host] [port] [name]";
                admin.migrate.error = "{prefix} &fПроизошла ошибка при миграции базы данных";
                admin.migrate.invalidFileName = "{prefix} &fНедопустимое имя файла";
                admin.migrate.success = "{prefix} &fБаза данных успешно мигрирована";

                player.checkPassword.wrongPassword = "{prefix} &fНеверный пароль";
                player.checkPassword.invalidLength = "{prefix} &fДлина пароля должна быть от &#8833EC{min} &fдо &#8833EC{max} &fсимволов";
                player.checkPassword.invalidPattern = "{prefix} &fПароль содержит недопустимые символы";
                player.checkPassword.matchesUsername = "{prefix} &fПароль не должен совпадать с ником игрока";
                player.checkPassword.passwordEmpty = "{prefix} &fПароль не может быть пустым";
                player.register.usage = "{prefix} &fИспользование: &#8833EC/register <пароль> <пароль>";
                player.register.mismatch = "{prefix} &fПароли не совпадают";
                player.register.alreadyRegistered = "{prefix} &fВы уже зарегистрированы";
                player.register.success = "{prefix} &fВы успешно зарегистрировались";
                player.unregister.usage = "{prefix} &fИспользование: &#8833EC/unregister <пароль>";
                player.unregister.success = "{prefix} &fВы успешно удалили аккаунт";
                player.login.usage = "{prefix} &fИспользование: &#8833EC/login <пароль>";
                player.login.notRegistered = "{prefix} &fВы еще не зарегистрированы";
                player.login.alreadyLogged = "{prefix} &fВы уже авторизованы";
                player.login.wrongPassword = "{prefix} &fНеверный пароль. Осталось &#8833EC{attempts} &fпопыток";
                player.login.success = "{prefix} &fВы успешно авторизовались";
                player.changePassword.usage = "{prefix} &fИспользование: &#8833EC/changepassword <старый пароль> <новый пароль>";
                player.changePassword.success = "{prefix} &fВы успешно изменили пароль";
                player.logout.logoutByPremium = "{prefix} &fВы не можете разлогиниться из-за &#8833ECпремиум режима";
                player.logout.success = "{prefix} &fВы успешно вышли из аккаунта";
                player.logout.forced = "{prefix} &fАдминистратор завершил вашу сессию. Подключитесь заново";
                player.totp.usage = "{prefix} &fИспользование: &#8833EC/2fa enable [пароль]&f, &#8833EC/2fa verify <код>&f, &#8833EC/2fa recovery <код из приложения>&f или &#8833EC/2fa disable <код>";
                player.totp.enableUsage = "{prefix} &fИспользование: &#8833EC/2fa enable [пароль]";
                player.totp.verifyUsage = "{prefix} &fИспользование: &#8833EC/2fa verify <код>";
                player.totp.disableUsage = "{prefix} &fИспользование: &#8833EC/2fa disable <код>";
                player.totp.recoveryUsage = "{prefix} &fИспользование: &#8833EC/2fa recovery <код из приложения>";
                player.totp.recoveryUpdated = "{prefix} &fКоды восстановления обновлены. Старые коды больше не действуют.";
                player.totp.recoveryDisabled = "{prefix} &fГенерация кодов восстановления отключена.";
                player.totp.successful = "{prefix} &f2FA успешно &#8833ECвключена";
                player.totp.verified = "{prefix} &fQR-код сгенерирован. Подтвердите через &#8833EC/2fa verify <код>";
                player.totp.disabled = "{prefix} &f2FA успешно &#8833ECотключена";
                player.totp.wrong = "{prefix} &fНеверный 2FA ключ";
                player.totp.alreadyEnabled = "{prefix} &f2FA уже включена. Отключите её через &#8833EC/2fa disable <код>";
                player.totp.alreadyDisabled = "{prefix} &f2FA уже отключена";
                player.totp.qr = "{prefix} &fНажмите &#8833ECздесь &fчтобы открыть QR-код в браузере";
                player.totp.token = "{prefix} &fВаш 2FA токен &7(нажмите чтобы скопировать)&f: &6{0}";
                player.totp.recovery = "{prefix} &fВаши коды восстановления &7(нажмите чтобы скопировать)&f: &6{0}";
                player.totp.needPassword = "{prefix} &fДля включения 2FA требуется ввести пароль от аккаунта";
                player.totp.prompt = "{prefix} &fПожалуйста, введите 2FA ключ используя &#8833EC/2fa <код>";
                player.premium.usage = "{prefix} &fИспользование: &#8833EC/premium [confirm]";
                player.premium.confirmation = "{prefix} &fВключить премиум-режим?\n&cБез лицензии Minecraft вы не сможете снова войти под этим ником.\n&fДля подтверждения введите &#8833EC/premium confirm &fили нажмите кнопку ниже.";
                player.premium.confirmButton = "&#8833EC[Подтвердить]";
                player.premium.alreadyEnabled = "{prefix} &fПремиум-режим уже включён";
                player.premium.enabled = "{prefix} &fПремиум-режим &#8833ECвключён";
                player.premium.disabled = "{prefix} &fПремиум-режим &#8833ECвыключен";
                player.kick.timeout = "{prefix} &fВы не успели авторизоваться";
                player.kick.realname = "{prefix} &fПравильный ник: &#8833EC{realname}\n&fВаш ник: &#8833EC{name}";
                player.kick.tooManyAttempts = "{prefix} &fВы превысили количество попыток для ввода пароля";
                player.kick.ban = "{prefix} &fВаш аккаунт заблокирован на &#8833EC{time} &fсекунд за превышение попыток ввода пароля";
                player.kick.invalidNickPattern = "{prefix} &fВаш ник содержит запрещенные символы";
                player.kick.ipLimitOnlineReached = "{prefix} &fС этого IP-адреса играет максимальное количество аккаунтов";
                player.kick.ipLimitRegisteredReached = "{prefix} &fС этого IP-адреса зарегистрировано слишком много аккаунтов";
                player.kick.totpTimeout = "{prefix} &fВы не успели ввести 2FA код";
                player.kick.totpTooManyAttempts = "{prefix} &fВы превысили количество попыток для ввода 2FA кода";
                player.kick.totpBan = "{prefix} &fВаш аккаунт заблокирован на &#8833EC{time} &fсекунд за превышение попыток ввода 2FA кода";
                player.kick.authServerUnavailable = "{prefix} &fСервер авторизации не отвечает. Сообщите администратору сервера";
                player.kick.backendServerUnavailable = "{prefix} &fОсновной сервер не отвечает. Сообщите администратору сервера";
                player.reminder.login = "{prefix} &fАвторизируйтесь командой &#8833EC/login <пароль>";
                player.reminder.register = "{prefix} &fЗарегистрируйтесь командой &#8833EC/register <пароль> <пароль>";
                player.dialog.register.title = "Регистрация";
                player.dialog.register.passwordField = "Пароль";
                player.dialog.register.repeatPasswordField = "Повторите пароль";
                player.dialog.register.confirmButton = "Зарегистрироваться";
                player.dialog.login.title = "Авторизация";
                player.dialog.login.passwordField = "Пароль";
                player.dialog.login.confirmButton = "Авторизоваться";
                player.dialog.notifications.wrongPassword = "&cНеверный пароль\nОсталось {attempts} попыток";
                player.dialog.notifications.invalidLength = "&cДлина пароля должна быть от {min} до {max} символов";
                player.dialog.notifications.invalidPattern = "&cПароль содержит недопустимые символы";
                player.dialog.notifications.matchesUsername = "&cПароль не должен совпадать с ником";
                player.dialog.notifications.mismatch = "&cПароли не совпадают";
                player.dialog.notifications.passwordEmpty = "&cПароль не может быть пустым";
                player.bossBar.message = "{prefix} &fОсталось &#8833EC{time} &fсекунд";
                player.title.login.title = "{prefix}";
                player.title.login.subTitle = "&fАвторизируйтесь, осталось &#8833EC{time} &fсекунд";
                player.title.register.title = "{prefix}";
                player.title.register.subTitle = "&fЗарегистрируйтесь, осталось &#8833EC{time} &fсекунд";
                player.title.onAuthTitle = "{prefix}";
                player.title.onAuthSubTitle = "&fВы &#8833ECуспешно &fавторизовались";
                player.actionBar.message = "{prefix} &fОсталось &#8833EC{time} &fсекунд";
            }
            case EN -> {
                prefix = "&#8833ECᴀ&#7F65E7ᴜ&#7796E3ᴛ&#6EC8DEʜ &8»";
                onlyPlayer = "{prefix} &fThis command can only be used by a player";
                queryError = "{prefix} &fAn error occurred while querying the database. Please contact the administration!";
                processing = "{prefix} &fPlease wait until the previous request is processed";
                playerNotFound = "{prefix} &fPlayer not found";
                noPermission = "{prefix} &fInsufficient permissions";

                admin.usage = "{prefix} &fUsage: &#8833EC/tiauth <reload|info|stats|accounts|unregister|changepassword|forcelogin|logout|forceregister|forcepremium|migrate|backup>";
                admin.config.reload = "{prefix} &fConfigs reloaded";
                admin.info.usage = "{prefix} &fUsage: &#8833EC/tiauth info <player>";
                admin.info.message = "{prefix} &fAccount information for &#8833EC{player}\n"
                        + "&fRegistered: &#8833EC{reg_date}\n"
                        + "&fLast login: &#8833EC{last_login}\n"
                        + "&fRegistration IP: &#8833EC{reg_ip}\n"
                        + "&fLast IP: &#8833EC{last_ip}\n"
                        + "&fPremium: &#8833EC{premium}\n"
                        + "&fTOTP linked: &#8833EC{totp}\n"
                        + "&fRecovery codes remaining: &#8833EC{recovery_codes}\n"
                        + "&fAuthenticated: &#8833EC{authenticated}";
                admin.info.yes = "Yes";
                admin.info.no = "No";
                admin.info.unknown = "Unknown";
                admin.stats.usage = "{prefix} &fUsage: &#8833EC/tiauth stats";
                admin.stats.message = "{prefix} &fServer statistics\n"
                        + "&fTotal accounts: &#8833EC{total}\n"
                        + "&fPremium accounts: &#8833EC{premium} &7({premium_percent}%)\n"
                        + "&fAccounts with 2FA: &#8833EC{totp} &7({totp_percent}%)\n"
                        + "&fRegistrations today: &#8833EC{registered_today}\n"
                        + "&fRegistrations in the last 7 days: &#8833EC{registered_7d}\n"
                        + "&fRegistrations in the last 30 days: &#8833EC{registered_30d}\n"
                        + "&fActive accounts in the last 24 hours: &#8833EC{active_24h}\n"
                        + "&fActive accounts in the last 7 days: &#8833EC{active_7d}\n"
                        + "&fActive accounts in the last 30 days: &#8833EC{active_30d}\n"
                        + "&fActive sessions: &#8833EC{sessions}\n"
                        + "&fTemporarily banned IPs: &#8833EC{banned_ips}";
                admin.accounts.usage = "{prefix} &fUsage: &#8833EC/tiauth accounts <player/IP>";
                admin.accounts.message = "{prefix} &fAccounts with IP &#8833EC{ip} &7({total})&f: &#8833EC{accounts}";
                admin.accounts.notFound = "{prefix} &fNo matching accounts found or the player has no saved IP";
                admin.unregister.usage = "{prefix} &fUsage: &#8833EC/tiauth unregister <player>";
                admin.unregister.success = "{prefix} &fYou have successfully deleted the account of player &#8833EC{player}";
                admin.changePassword.usage = "{prefix} &fUsage: &#8833EC/tiauth changepassword <player> <password>";
                admin.changePassword.success = "{prefix} &fYou have successfully changed the password for player &#8833EC{player}";
                admin.forceLogin.usage = "{prefix} &fUsage: &#8833EC/tiauth forcelogin <nickname>";
                admin.forceLogin.isAuthenticated = "{prefix} &fPlayer &#8833EC{player} &fis already authenticated";
                admin.forceLogin.success = "{prefix} &fYou have successfully authenticated player &#8833EC{player}";
                admin.logout.usage = "{prefix} &fUsage: &#8833EC/tiauth logout <nickname>";
                admin.logout.noSession = "{prefix} &fPlayer &#8833EC{player} &fhas no active session";
                admin.logout.success = "{prefix} &fEnded the session for &#8833EC{player}";
                admin.logout.premium = "{prefix} &fEnded the session for &#8833EC{player}&f. Premium auto-login remains enabled";
                admin.forceRegister.usage = "{prefix} &fUsage: &#8833EC/tiauth forceregister <username> <password>";
                admin.forceRegister.alreadyRegistered = "{prefix} &fPlayer &#8833EC{player} &fis already registered";
                admin.forceRegister.success = "{prefix} &fYou have successfully registered the account &#8833EC{player}";
                admin.forcePremium.usage = "{prefix} &fUsage: &#8833EC/tiauth forcepremium <player>";
                admin.forcePremium.enabled = "{prefix} &fYou have successfully enabled premium mode for player &#8833EC{player}";
                admin.forcePremium.disabled = "{prefix} &fYou have successfully disabled premium mode for player &#8833EC{player}";
                admin.backup.usage = "{prefix} &fUsage:\n"
                        + "&#8833EC/tiauth backup list [page]\n"
                        + "&#8833EC/tiauth backup create [name] [compression 0-9]\n"
                        + "&#8833EC/tiauth backup restore <name|auto/name>";
                admin.backup.listUsage = "{prefix} &fUsage: &#8833EC/tiauth backup list [page]";
                admin.backup.listHeader = "{prefix} &fBackups &7({total}) &8| &fPage &#8833EC{page}&7/{pages}";
                admin.backup.listEntry = "&8• &#8833EC{backup} &8| &f{date} &8| &7{size}";
                admin.backup.listEmpty = "{prefix} &fNo backups found";
                admin.backup.invalidPage = "{prefix} &fPage not found. Enter a number from &#8833EC1 &fto &#8833EC{pages}";
                admin.backup.listError = "{prefix} &fCould not list backups";
                admin.backup.invalidFileName = "{prefix} &fInvalid backup name";
                admin.backup.invalidCompression = "{prefix} &fCompression level must be a number between &#8833EC0 &fand &#8833EC9";
                admin.backup.alreadyExists = "{prefix} &fBackup &#8833EC{backup} &falready exists";
                admin.backup.notFound = "{prefix} &fBackup &#8833EC{backup} &fwas not found";
                admin.backup.creating = "{prefix} &fCreating backup &#8833EC{backup}&f...";
                admin.backup.createSuccess = "{prefix} &fBackup &#8833EC{backup} &fhas been successfully created";
                admin.backup.createError = "{prefix} &fAn error occurred while creating the backup";
                admin.backup.restoring = "{prefix} &fRestoring backup &#8833EC{backup}&f...";
                admin.backup.restoreSuccess = "{prefix} &fBackup &#8833EC{backup} &fhas been successfully restored";
                admin.backup.restorePartial = "{prefix} &fBackup &#8833EC{backup} &ewas partially restored. &fSkipped data for missing addons: &#8833EC{addons}";
                admin.backup.restoreError = "{prefix} &fAn error occurred while restoring the backup";
                admin.migrate.usage = "{prefix} &fUsage: &#8833EC/tiauth migrate <sourceplugin> <sourcedatabase> [file] [user] [password] [host] [port] [name]";
                admin.migrate.error = "{prefix} &fAn error occurred during database migration";
                admin.migrate.invalidFileName = "{prefix} &fInvalid file name";
                admin.migrate.success = "{prefix} &fDatabase has been successfully migrated";

                player.checkPassword.wrongPassword = "{prefix} &fWrong password";
                player.checkPassword.invalidLength = "{prefix} &fPassword length must be between &#8833EC{min} &fand &#8833EC{max} &fcharacters";
                player.checkPassword.invalidPattern = "{prefix} &fPassword contains invalid characters";
                player.checkPassword.matchesUsername = "{prefix} &fThe password must not match the player's username";
                player.checkPassword.passwordEmpty = "{prefix} &fPassword cannot be empty";
                player.register.usage = "{prefix} &fUsage: &#8833EC/register <password> <password>";
                player.register.mismatch = "{prefix} &fPasswords do not match";
                player.register.alreadyRegistered = "{prefix} &fYou are already registered";
                player.register.success = "{prefix} &fYou have successfully registered";
                player.unregister.usage = "{prefix} &fUsage: &#8833EC/unregister <password>";
                player.unregister.success = "{prefix} &fYou have successfully deleted your account";
                player.login.usage = "{prefix} &fUsage: &#8833EC/login <password>";
                player.login.notRegistered = "{prefix} &fYou are not registered yet";
                player.login.alreadyLogged = "{prefix} &fYou are already logged in";
                player.login.wrongPassword = "{prefix} &fWrong password. &#8833EC{attempts} attempts left";
                player.login.success = "{prefix} &fYou have successfully logged in";
                player.changePassword.usage = "{prefix} &fUsage: &#8833EC/changepassword <old password> <new password>";
                player.changePassword.success = "{prefix} &fYou have successfully changed your password";
                player.logout.logoutByPremium = "{prefix} &fYou cannot log out due to &#8833ECpremium mode";
                player.logout.success = "{prefix} &fYou have successfully logged out";
                player.logout.forced = "{prefix} &fAn administrator ended your session. Please reconnect";
                player.totp.usage = "{prefix} &fUsage: &#8833EC/2fa enable [password]&f, &#8833EC/2fa verify <code>&f, &#8833EC/2fa recovery <app code>&f or &#8833EC/2fa disable <code>";
                player.totp.enableUsage = "{prefix} &fUsage: &#8833EC/2fa enable [password]";
                player.totp.verifyUsage = "{prefix} &fUsage: &#8833EC/2fa verify <code>";
                player.totp.disableUsage = "{prefix} &fUsage: &#8833EC/2fa disable <code>";
                player.totp.recoveryUsage = "{prefix} &fUsage: &#8833EC/2fa recovery <app code>";
                player.totp.recoveryUpdated = "{prefix} &fRecovery codes regenerated. The old codes are no longer valid.";
                player.totp.recoveryDisabled = "{prefix} &fRecovery code generation is disabled.";
                player.totp.successful = "{prefix} &f2FA has been &#8833ECenabled";
                player.totp.verified = "{prefix} &fQR code generated. Confirm using &#8833EC/2fa verify <code>";
                player.totp.disabled = "{prefix} &f2FA has been &#8833ECdisabled";
                player.totp.wrong = "{prefix} &fWrong 2FA key";
                player.totp.alreadyEnabled = "{prefix} &f2FA is already enabled. Disable it using &#8833EC/2fa disable <code>";
                player.totp.alreadyDisabled = "{prefix} &f2FA is already disabled";
                player.totp.qr = "{prefix} &fClick &#8833EChere &fto open QR code in browser";
                player.totp.token = "{prefix} &fYour 2FA token &7(click to copy)&f: &6{0}";
                player.totp.recovery = "{prefix} &fYour recovery codes &7(click to copy)&f: &6{0}";
                player.totp.needPassword = "{prefix} &fYou need to enter your password to enable 2FA";
                player.totp.prompt = "{prefix} &fPlease enter your 2FA key using &#8833EC/2fa <code>";
                player.premium.usage = "{prefix} &fUsage: &#8833EC/premium [confirm]";
                player.premium.confirmation = "{prefix} &fEnable premium mode?\n&cWithout a Minecraft license, you won't be able to rejoin with this username.\n&fType &#8833EC/premium confirm &for click the button below.";
                player.premium.confirmButton = "&#8833EC[Enable premium mode]";
                player.premium.alreadyEnabled = "{prefix} &fPremium mode is already enabled";
                player.premium.enabled = "{prefix} &fPremium mode &#8833ECenabled";
                player.premium.disabled = "{prefix} &fPremium mode &#8833ECdisabled";
                player.kick.timeout = "{prefix} &fYou did not authenticate in time";
                player.kick.realname = "{prefix} &fCorrect nickname: &#8833EC{realname}\n&fYour nickname: &#8833EC{name}";
                player.kick.tooManyAttempts = "{prefix} &fYou exceeded the number of password attempts";
                player.kick.ban = "{prefix} &fYour account has been locked for &#8833EC{time} &fseconds due to exceeding password attempts";
                player.kick.invalidNickPattern = "{prefix} &fYour nickname contains invalid characters";
                player.kick.ipLimitOnlineReached = "{prefix} &fToo many accounts are currently playing from this IP address";
                player.kick.ipLimitRegisteredReached = "{prefix} &fToo many accounts registered from this IP address";
                player.kick.totpTimeout = "{prefix} &fYou did not enter the 2FA code in time";
                player.kick.totpTooManyAttempts = "{prefix} &fYou exceeded the number of 2FA attempts";
                player.kick.totpBan = "{prefix} &fYour account has been locked for &#8833EC{time} &fseconds due to exceeding 2FA attempts";
                player.kick.authServerUnavailable = "{prefix} &fThe authentication server is not responding. Please contact the server administrator";
                player.kick.backendServerUnavailable = "{prefix} &fThe backend server is not responding. Please contact the server administrator";
                player.reminder.login = "{prefix} &fAuthenticate using &#8833EC/login <password>";
                player.reminder.register = "{prefix} &fRegister using &#8833EC/register <password> <password>";
                player.dialog.register.title = "Registration";
                player.dialog.register.passwordField = "Password";
                player.dialog.register.repeatPasswordField = "Repeat Password";
                player.dialog.register.confirmButton = "Register";
                player.dialog.login.title = "Login";
                player.dialog.login.passwordField = "Password";
                player.dialog.login.confirmButton = "Login";
                player.dialog.notifications.wrongPassword = "&cWrong password\n{attempts} attempts left";
                player.dialog.notifications.invalidLength = "&cPassword length must be between {min} and {max} characters";
                player.dialog.notifications.invalidPattern = "&cPassword contains invalid characters";
                player.dialog.notifications.matchesUsername = "&cThe password must not match your username";
                player.dialog.notifications.mismatch = "&cPasswords do not match";
                player.dialog.notifications.passwordEmpty = "&cPassword cannot be empty";
                player.bossBar.message = "{prefix} &fTime remaining: &#8833EC{time} &fseconds";
                player.title.login.title = "{prefix}";
                player.title.login.subTitle = "&fLog in, &#8833EC{time} &fseconds remaining";
                player.title.register.title = "{prefix}";
                player.title.register.subTitle = "&fRegister, &#8833EC{time} &fseconds remaining";
                player.title.onAuthTitle = "{prefix}";
                player.title.onAuthSubTitle = "&fYou have &#8833ECsuccessfully &flogged in";
                player.actionBar.message = "{prefix} &fTime remaining: &#8833EC{time} &fseconds";
            }
        }
    }

    public enum Lang {
        RU,
        EN
    }
}
