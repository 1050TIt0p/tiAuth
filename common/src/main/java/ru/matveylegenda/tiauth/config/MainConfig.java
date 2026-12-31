package ru.matveylegenda.tiauth.config;

import net.elytrium.serializer.LoadResult;
import net.elytrium.serializer.SerializerConfig;
import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.annotations.NewLine;
import net.elytrium.serializer.annotations.Transient;
import net.elytrium.serializer.language.object.YamlSerializable;
import ru.matveylegenda.tiauth.database.DatabaseType;
import ru.matveylegenda.tiauth.hash.HashType;
import ru.matveylegenda.tiauth.util.BarColor;
import ru.matveylegenda.tiauth.util.BarStyle;
import ru.matveylegenda.tiauth.util.colorizer.Serializer;

import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class MainConfig extends YamlSerializable {

    @Transient
    private static final SerializerConfig CONFIG = new SerializerConfig.Builder()
            .setCommentValueIndent(1)
            .build();

    @Transient
    public static final MainConfig IMP = new MainConfig();

    public MainConfig() {
        super(Paths.get("plugins/tiAuth/config.yml"), CONFIG);
        this.servers = new Servers();
        this.database = new Database();
        this.auth = new Auth();
        this.bossBar = new BossBar();
        this.title = new Title();
        this.actionBar = new ActionBar();
    }

    @Override
    public LoadResult reload() {
        LoadResult result = super.reload();
        compiledNickPattern = Pattern.compile(nickPattern);
        return result;
    }

    public boolean isValidNick(String name) {
        return compiledNickPattern.matcher(name).matches();
    }

    @Comment({
            @CommentValue("Доступные варианты:"),
            @CommentValue("LEGACY - \"&fПример &#650dbdтекста\""),
            @CommentValue("MINIMESSAGE - \"<white>Пример</white> <color:#650dbd>текста</color>\" (https://webui.advntr.dev/)")
    })
    public Serializer serializer = Serializer.LEGACY;

    @Comment({
            @CommentValue("Доступные языки: RU, EN")
    })
    public MessagesConfig.Lang lang = MessagesConfig.Lang.RU;

    public Servers servers;

    @NewLine
    public static class Servers {
        @Comment({
                @CommentValue("Использовать ли виртуальный сервер PicoLimbo (https://github.com/Quozul/PicoLimbo) для сервера авторизации"),
                @CommentValue("Настройка виртуального сервера в plugins/tiAuth/picolimbo/config.toml")
        })
        public boolean useVirtualServer = false;

        @Comment({
                @CommentValue("Автоматически настраивать форвардинг PicoLimbo при каждом запуске прокси"),
                @CommentValue("Отключите, чтобы настраивать раздел [forwarding] в picolimbo/config.toml вручную")
        })
        public boolean virtualServerAutoForwarding = true;

        @Comment({
                @CommentValue("Порт виртуального сервера")
        })
        public int virtualServerPort = 65535;

        @Comment({
                @CommentValue("Обновлять ли автоматически PicoLimbo если доступно обновление")
        })
        public boolean virtualServerAutoUpdate = true;

        @NewLine
        @Comment({
                @CommentValue("Сервер авторизации на который будет перемещать игроков для регистрации/авторизации"),
                @CommentValue("При использовании виртуального сервера убедитесь, что в конфигурации BungeeCord у вас нет сервера с таким же названием")
        })
        public String auth = "auth";

        @Comment({
                @CommentValue("Куда отправить игрока после регистрации или входа"),
                @CommentValue("auto - автоматически определяется на основе настроек прокси"),
                @CommentValue("Чтобы указать сервер вручную, замените auto на его название, например hub")
        })
        public String backend = "auto";

        public boolean isAutoBackend() {
            return backend.equalsIgnoreCase("auto");
        }

        @NewLine
        @Comment({
                @CommentValue("Настройки предварительной проверки доступности auth/backend сервера при входе игрока на прокси"),
                @CommentValue("Если проверка отключена, прокси сразу попытается подключить игрока к выбранному серверу")
        })
        public AvailabilityCheck availabilityCheck = new AvailabilityCheck();

        public static class AvailabilityCheck {
            @Comment(
                    value = @CommentValue("Проверять ли доступность сервера перед первоначальным подключением игрока"),
                    at = Comment.At.SAME_LINE
            )
            public boolean enabled = false;

            @Comment(
                    value = @CommentValue("Максимальное время ожидания ответа сервера в секундах (минимум 1)"),
                    at = Comment.At.SAME_LINE
            )
            public int timeoutSeconds = 3;

            @Comment(
                    value = @CommentValue("Время хранения результата проверки в секундах (0 отключает кеш)"),
                    at = Comment.At.SAME_LINE
            )
            public int cacheSeconds = 3;
        }

        @NewLine
        @Comment({
                @CommentValue("При backend: auto используются настройки доменов самой прокси, этот список игнорируется"),
                @CommentValue("При ручном выборе бэкенда здесь можно задать отдельный сервер для каждого домена"),
                @CommentValue("Если домен не указан в списке, используется бэкенд-сервер")
        })
        public Map<String, String> forcedHosts = new LinkedHashMap<>(Map.of(
                "play.example.com", "hub",
                "creative.example.com", "creative"
        ));
    }

    public Database database;

    @NewLine
    public static class Database {
        @Comment({
                @CommentValue("Тип базы данных"),
                @CommentValue("Доступные варианты: SQLITE, H2, MYSQL, POSTGRESQL")
        })
        public DatabaseType type = DatabaseType.H2;
        public String host;
        public int port;
        public String database;
        public String user;
        public String password;

        @NewLine
        @Comment({
                @CommentValue("Настройки автоматического создания бекапов базы данных"),
                @CommentValue("Автоматические бекапы сохраняются в plugins/tiAuth/backups/auto")
        })
        public Backup backup = new Backup();

        public static class Backup {
            @Comment(
                    value = @CommentValue("Создавать ли автоматические бекапы базы данных"),
                    at = Comment.At.SAME_LINE
            )
            public boolean enabled = false;

            @Comment(
                    value = @CommentValue("Интервал между бекапами в минутах (минимум 1)"),
                    at = Comment.At.SAME_LINE
            )
            public int intervalMinutes = 1440;

            @Comment(
                    value = @CommentValue("Степень сжатия автоматических бекапов от 0 до 9"),
                    at = Comment.At.SAME_LINE
            )
            public int compressionLevel = 0;

            @Comment({
                    @CommentValue("Сколько автоматических бекапов хранить (0 отключает очистку)"),
                    @CommentValue("После создания нового бекапа удаляются самые старые файлы .backup из backups/auto по времени последнего изменения")
            })
            public int maxBackup = 0;
        }

        @NewLine
        @Comment({
                @CommentValue("Параметры пула соединений (H2, MySQL, PostgreSQL")
        })
        @Comment(
                value = @CommentValue("Максимальное время ожидания соединения из пула"),
                at = Comment.At.SAME_LINE
        )
        public long connectionTimeoutMs = 30000;
        @Comment(
                value = @CommentValue("Максимальное время простоя соединения в пуле. Применяется только если min-idle меньше max-pool-size"),
                at = Comment.At.SAME_LINE
        )
        public long idleTimeoutMs = 600000;
        @Comment(
                value = @CommentValue("Максимальное время жизни соединения в пуле. После этого соединение будет закрыто и открыто новое, если требуется"),
                at = Comment.At.SAME_LINE
        )
        public long maxLifetimeMs = 1800000;
        @Comment(
                value = {
                        @CommentValue("Максимальное количество соединений в пуле"),
                        @CommentValue("Для H2 рекомендуется использовать небольшое количество соединений, например 2"),
                        @CommentValue("Для MySQL и PostgreSQL можно выставить больше, например 10")
                },
                at = Comment.At.SAME_LINE
        )
        public int maxPoolSize = 2;
        @Comment(
                value = {
                        @CommentValue("Минимальное количество простаивающих соединений в пуле. -1 = max-pool-size")
                },
                at = Comment.At.SAME_LINE
        )
        public int minIdle = -1;
    }

    @NewLine
    @Comment({
            @CommentValue("Алиасы команд")
    })
    public Aliases aliases = new Aliases();

    public static class Aliases {
        public List<String> tiauth = List.of("auth");
        public List<String> login = List.of("log", "l");
        public List<String> register = List.of("reg");
        public List<String> unregister = List.of("unreg");
        public List<String> changepassword = List.of("changepass");
        public List<String> premium = List.of("license");
        public List<String> logout = List.of("signout");
        public List<String> totp = List.of("2fa");
    }

    public Auth auth;

    @NewLine
    public static class Auth {
        @Comment({
                @CommentValue("Количество попыток ввода пароля")
        })
        public int loginAttempts = 3;

        @Comment({
                @CommentValue("Банить ли игрока при исчерпании попыток авторизации")
        })
        public boolean banPlayer = true;

        @Comment({
                @CommentValue("На сколько секунд банить игрока при исчерпании попыток авторизации")
        })
        public int banTime = 60;

        @Comment({
                @CommentValue("Раз в сколько секунд игроку отправляется сообщение о требованием в регистрации/авторизации")
        })
        public int reminderInterval = 3;

        @Comment({
                @CommentValue("Сколько секунд дается игроку на регистрацию/авторизацию")
        })
        public int timeoutSeconds = 60;

        @Comment({
                @CommentValue("Сколько игрок может заходить без авторизации, если его IP не изменился")
        })
        public int sessionLifetimeMinutes = 60;

        @Comment({
                @CommentValue("Минимальная длина пароля")
        })
        public int minPasswordLength = 6;

        @Comment({
                @CommentValue("Максимальная длина пароля")
        })
        public int maxPasswordLength = 32;

        @Comment({
                @CommentValue("Запрещать при регистрации и смене пароля пароли, совпадающие с ником без учёта регистра")
        })
        public boolean denyPasswordEqualToUsername = true;

        @Comment({
                @CommentValue("Регулярное выражение для пароля")
        })
        public String passwordPattern = "^[a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]*$";

        @Comment({
                @CommentValue("Алгоритм хеширования пароля"),
                @CommentValue("Доступные варианты:"),
                @CommentValue("BCRYPT (рекомендуемый)"),
                @CommentValue("SHA256"),
                @CommentValue("ARGON2")
        })
        public HashType hashAlgorithm = HashType.BCRYPT;

        @Comment({
                @CommentValue("Сложность алгоритма Bcrypt"),
                @CommentValue("Значение по умолчанию оптимально, не трогайте если не знаете как это работает!")
        })
        public int bcryptCost = 12;

        @Comment({
                @CommentValue("Настройки алгоритма Argon2"),
                @CommentValue("Значения по умолчанию оптимальны, не трогайте если не знаете как это работает!")
        })
        public int argon2Iterations = 2;
        public int argon2Memory = 65536;
        public int argon2Parallelism = 1;

        @Comment({
                @CommentValue("Команды, которые можно использовать во время авторизации")
        })
        public List<String> allowedCommands = List.of(
                "/login",
                "/log",
                "/l",
                "/register",
                "/reg",
                "/2fa",
                "/totp"
        );

        @Comment({
                @CommentValue("Использовать ли диалоговое окно для регистрации/авторизации"),
                @CommentValue("Работает только на клиентах 1.21.6+")
        })
        public boolean useDialogs = true;

        @Comment({
                @CommentValue("Настройки внешнего вида диалогов регистрации/авторизации"),
                @CommentValue("Ширина задаётся в пикселях и ограничена Minecraft диапазоном 1-1024")
        })
        public Dialog dialog = new Dialog();

        public static class Dialog {
            public int inputWidth = 200;
            public int confirmButtonWidth = 200;
            public int notificationWidth = 200;

            @Comment({
                    @CommentValue("Показывать ли названия полей ввода")
            })
            public boolean showInputLabels = true;
        }

        @Comment({
                @CommentValue("Нужно ли повторять игроку пароль в /register")
        })
        public boolean repeatPasswordWhenRegister = true;

        @NewLine
        @Comment({
                @CommentValue("Настройки двухфакторной аутентификации (2FA/TOTP)")
        })
        public Totp totp = new Totp();

        public static class Totp {
            @Comment({
                    @CommentValue("Включить 2FA")
            })
            public boolean enabled = true;

            @Comment({
                    @CommentValue("Отображаемое имя в приложении-аутентификаторе")
            })
            public String issuer = "Your Minecraft Server";

            @Comment({
                    @CommentValue("URL для генерации QR-кода. {data} заменяется на otpauth:// URI")
            })
            public String qrGeneratorUrl = "https://api.qrserver.com/v1/create-qr-code/?data={data}&size=200x200&ecc=M&margin=30";

            @Comment({
                    @CommentValue("Требовать пароль при включении 2FA")
            })
            public boolean needPassword = true;

            @Comment({
                    @CommentValue("Количество кодов восстановления")
            })
            public int recoveryCodesAmount = 16;

            @NewLine
            @Comment({
                    @CommentValue("Максимальное количество неверных попыток TOTP перед баном")
            })
            public int maxAttempts = 3;

            @Comment({
                    @CommentValue("Банить игрока при исчерпании попыток TOTP")
            })
            public boolean banPlayer = true;

            @Comment({
                    @CommentValue("На сколько секунд банить игрока при исчерпании попыток TOTP")
            })
            public int banTime = 60;

            @NewLine
            @Comment({
                    @CommentValue("Сколько секунд дается игроку на ввод TOTP кода после успешного ввода пароля")
            })
            public int timeoutSeconds = 60;
        }
    }

    public BossBar bossBar;

    @NewLine
    public static class BossBar {
        public boolean enabled = true;
        @Comment(
                value = @CommentValue("PINK / BLUE / RED / GREEN / YELLOW / PURPLE / WHITE"),
                at = Comment.At.SAME_LINE
        )
        public BarColor color = BarColor.PURPLE;
        @Comment(
                value = @CommentValue("SOLID / SEGMENTED_6 / SEGMENTED_10 / SEGMENTED_12 / SEGMENTED_20"),
                at = Comment.At.SAME_LINE
        )
        public BarStyle style = BarStyle.SEGMENTED_12;
    }

    public Title title;

    @NewLine
    public static class Title {
        public boolean enabled = false;
        public boolean enabledOnAuth = false;
    }

    public ActionBar actionBar;

    @NewLine
    public static class ActionBar {
        public boolean enabled = false;
    }

    @NewLine
    @Comment({
            @CommentValue("Регулярное выражение для ника")
    })
    public String nickPattern = "^[a-zA-Z0-9_]{3,16}$";

    @Transient
    private volatile Pattern compiledNickPattern = Pattern.compile(nickPattern);

    @Comment({
            @CommentValue("Максимальное количество одновременно играющих аккаунтов с одного IP")
    })
    public int maxOnlineAccountsPerIp = 10;
    @Comment({
            @CommentValue("Максимальное количество зарегистрированных аккаунтов с одного IP")
    })
    public int maxRegisteredAccountsPerIp = 10;

    public List<String> excludedIps = List.of("127.0.0.1");

    @NewLine
    @Comment({
            @CommentValue("Проверять ли обновления при запуске")
    })
    public boolean checkUpdates = true;

    public Libraries libraries = new Libraries();

    @NewLine
    public static class Libraries {
        public SQLite sqlite = new SQLite();

        public static class SQLite {
            public String version = "3.50.3.0";
        }

        public H2 h2 = new H2();

        public static class H2 {
            public String version = "2.3.232";
        }

        public MySQL mysql = new MySQL();

        public static class MySQL {
            public String version = "9.4.0";
        }

        public PostgreSQL postgresql = new PostgreSQL();

        public static class PostgreSQL {
            public String version = "42.7.7";
        }
    }
}
