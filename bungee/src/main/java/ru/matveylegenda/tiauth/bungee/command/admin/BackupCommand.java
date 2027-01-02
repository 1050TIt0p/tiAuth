package ru.matveylegenda.tiauth.bungee.command.admin;

import net.md_5.bungee.api.CommandSender;
import ru.matveylegenda.tiauth.bungee.TiAuth;
import ru.matveylegenda.tiauth.bungee.storage.CachedMessages;
import ru.matveylegenda.tiauth.bungee.util.BungeeUtils;
import ru.matveylegenda.tiauth.database.backup.BackupStorage;
import ru.matveylegenda.tiauth.database.backup.DatabaseBackup;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public class BackupCommand implements AdminSubcommand {
    private static final DateTimeFormatter DEFAULT_NAME_FORMAT = DateTimeFormatter.ofPattern(
            "HH-mm-ss_dd-MM-yyyy"
    );
    private static final List<String> ACTIONS = List.of("create", "restore", "list");
    private static final List<String> COMPRESSION_LEVELS = List.of(
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9"
    );

    private final DatabaseBackup databaseBackup;
    private final Path backupDirectory;
    private final AtomicBoolean operationInProgress = new AtomicBoolean();

    public BackupCommand(TiAuth plugin) {
        this.databaseBackup = plugin.getDatabaseBackup();
        this.backupDirectory = plugin.getDataFolder().toPath().resolve("backups");
    }

    @Override
    public String permission() {
        return "tiauth.admin.commands.backup";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "create" -> create(sender, args);
            case "restore" -> restore(sender, args);
            case "list" -> list(sender, args);
            default -> sendUsage(sender);
        }
    }

    @Override
    public List<String> suggest(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return filter(ACTIONS, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("restore")) {
            return BackupStorage.getBackupNames(backupDirectory, args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("create")) {
            return filter(COMPRESSION_LEVELS, args[2]);
        }

        return List.of();
    }

    private void create(CommandSender sender, String[] args) {
        if (args.length > 3) {
            sendUsage(sender);
            return;
        }

        String name = args.length >= 2
                ? BackupStorage.normalizeName(args[1])
                : LocalDateTime.now().format(DEFAULT_NAME_FORMAT);
        if (!BackupStorage.isValidName(name)) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.invalidFileName);
            return;
        }

        int compressionLevel = 0;
        if (args.length == 3) {
            try {
                compressionLevel = Integer.parseInt(args[2]);
            } catch (NumberFormatException exception) {
                BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.invalidCompression);
                return;
            }

            if (compressionLevel < 0 || compressionLevel > 9) {
                BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.invalidCompression);
                return;
            }
        }

        Path backupFile = getBackupFile(name);
        if (Files.exists(backupFile)) {
            sendWithName(sender, CachedMessages.IMP.admin.backup.alreadyExists, name);
            return;
        }

        if (!operationInProgress.compareAndSet(false, true)) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.processing);
            return;
        }

        sendWithName(sender, CachedMessages.IMP.admin.backup.creating, name);
        try {
            databaseBackup.createBackup(backupFile.toFile(), compressionLevel)
                    .whenComplete((success, throwable) -> {
                        operationInProgress.set(false);
                        if (throwable != null || !Boolean.TRUE.equals(success)) {
                            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.createError);
                            return;
                        }

                        sendWithName(sender, CachedMessages.IMP.admin.backup.createSuccess, name);
                    });
        } catch (RuntimeException exception) {
            operationInProgress.set(false);
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.createError);
        }
    }

    private void restore(CommandSender sender, String[] args) {
        if (args.length != 2) {
            sendUsage(sender);
            return;
        }

        String name = BackupStorage.normalizeName(args[1]);
        boolean automatic = name.startsWith(BackupStorage.AUTO_PREFIX);
        if (!BackupStorage.isValidName(automatic ? name.substring(BackupStorage.AUTO_PREFIX.length()) : name)) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.invalidFileName);
            return;
        }

        Path backupFile = getBackupFile(name);
        if ((automatic && !Files.isDirectory(backupFile.getParent(), LinkOption.NOFOLLOW_LINKS))
                || !Files.isRegularFile(backupFile, LinkOption.NOFOLLOW_LINKS)) {
            sendWithName(sender, CachedMessages.IMP.admin.backup.notFound, name);
            return;
        }

        if (!operationInProgress.compareAndSet(false, true)) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.processing);
            return;
        }

        sendWithName(sender, CachedMessages.IMP.admin.backup.restoring, name);
        try {
            databaseBackup.restoreBackupWithResult(backupFile.toFile())
                    .whenComplete((result, throwable) -> {
                        operationInProgress.set(false);
                        if (throwable != null || !result.restored()) {
                            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.restoreError);
                            return;
                        }

                        if (!result.skippedAddons().isEmpty()) {
                            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.restorePartial
                                    .replace("{backup}", name)
                                    .replace("{addons}", String.join(", ", result.skippedAddons())));
                            return;
                        }

                        sendWithName(sender, CachedMessages.IMP.admin.backup.restoreSuccess, name);
                    });
        } catch (RuntimeException exception) {
            operationInProgress.set(false);
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.restoreError);
        }
    }

    private void list(CommandSender sender, String[] args) {
        if (args.length > 2) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.listUsage);
            return;
        }

        int page;
        try {
            page = args.length == 2 ? Integer.parseInt(args[1]) : 1;
        } catch (NumberFormatException exception) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.listUsage);
            return;
        }
        if (page < 1) {
            BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.listUsage);
            return;
        }

        databaseBackup.listBackups(backupDirectory, page).whenComplete((result, throwable) -> {
            CachedMessages.Admin.Backup messages = CachedMessages.IMP.admin.backup;
            if (throwable != null) {
                BungeeUtils.sendMessage(sender, messages.listError);
                return;
            }
            if (result.total() == 0) {
                BungeeUtils.sendMessage(sender, messages.listEmpty);
                return;
            }
            if (page > result.pages()) {
                BungeeUtils.sendMessage(sender, messages.invalidPage
                        .replace("{pages}", String.valueOf(result.pages())));
                return;
            }

            BungeeUtils.sendMessage(sender, messages.listHeader
                    .replace("{total}", String.valueOf(result.total()))
                    .replace("{page}", String.valueOf(page))
                    .replace("{pages}", String.valueOf(result.pages())));
            for (BackupStorage.BackupEntry entry : result.entries()) {
                BungeeUtils.sendMessage(sender, messages.listEntry
                        .replace("{backup}", entry.name())
                        .replace("{date}", entry.formattedDate())
                        .replace("{size}", entry.formattedSize()));
            }
        });
    }

    private List<String> filter(List<String> values, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        return values.stream()
                .filter(value -> value.startsWith(prefix))
                .toList();
    }

    private Path getBackupFile(String name) {
        return backupDirectory.resolve(name + BackupStorage.FILE_EXTENSION);
    }

    private void sendUsage(CommandSender sender) {
        BungeeUtils.sendMessage(sender, CachedMessages.IMP.admin.backup.usage);
    }

    private void sendWithName(CommandSender sender, String message, String name) {
        BungeeUtils.sendMessage(sender, message.replace("{backup}", name));
    }
}
