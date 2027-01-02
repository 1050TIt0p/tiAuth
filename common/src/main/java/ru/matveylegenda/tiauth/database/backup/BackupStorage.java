package ru.matveylegenda.tiauth.database.backup;

import com.google.gson.Gson;
import com.google.gson.JsonElement;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.regex.Pattern;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

public final class BackupStorage {
    public static final String FILE_EXTENSION = ".backup";
    public static final String AUTO_PREFIX = "auto/";
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,63}$");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());
    private static final Gson GSON = new Gson();

    public record BackupEntry(String name, Instant created, long size) {
        public String formattedDate() {
            return DATE_FORMAT.format(created);
        }

        public String formattedSize() {
            if (size < 1024) {
                return size + " B";
            }
            if (size < 1024 * 1024) {
                return String.format(Locale.ROOT, "%.1f KiB", size / 1024.0);
            }
            if (size < 1024 * 1024 * 1024) {
                return String.format(Locale.ROOT, "%.1f MiB", size / (1024.0 * 1024));
            }
            return String.format(Locale.ROOT, "%.1f GiB", size / (1024.0 * 1024 * 1024));
        }
    }

    public static String normalizeName(String name) {
        if (name.toLowerCase(Locale.ROOT).endsWith(FILE_EXTENSION)) {
            return name.substring(0, name.length() - FILE_EXTENSION.length());
        }
        return name;
    }

    public static boolean isValidName(String name) {
        return NAME_PATTERN.matcher(name).matches();
    }

    public static List<String> getBackupNames(Path directory, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        try {
            return list(directory).stream()
                    .map(BackupEntry::name)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .sorted()
                    .toList();
        } catch (IOException | DirectoryIteratorException | SecurityException ignored) {
            return List.of();
        }
    }

    static List<BackupEntry> list(Path directory) throws IOException {
        if (Files.notExists(directory, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(directory)) {
            return List.of();
        }

        List<BackupEntry> entries = new ArrayList<>();
        addEntries(entries, directory, "");
        Path auto = directory.resolve("auto");
        if (Files.isDirectory(auto, LinkOption.NOFOLLOW_LINKS)) {
            addEntries(entries, auto, AUTO_PREFIX);
        }
        return entries;
    }

    private static void addEntries(List<BackupEntry> entries, Path directory, String prefix) throws IOException {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*" + FILE_EXTENSION)) {
            for (Path file : files) {
                String name = normalizeName(file.getFileName().toString());
                if (!isValidName(name)) {
                    continue;
                }

                try {
                    BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attributes.isRegularFile()) {
                        FileTime created = attributes.creationTime();
                        if (created.toMillis() == 0) {
                            created = attributes.lastModifiedTime();
                        }
                        entries.add(new BackupEntry(prefix + name, created.toInstant(), attributes.size()));
                    }
                } catch (NoSuchFileException ignored) {}
            }
        }
    }

    void write(Path output, BackupData data, int compressionLevel) {
        Path absoluteOutput = output.toAbsolutePath();
        Path directory = absoluteOutput.getParent();
        Path temporary = null;

        try {
            Files.createDirectories(directory);
            temporary = Files.createTempFile(directory, absoluteOutput.getFileName().toString(), ".tmp");
            writeCompressed(temporary, data, compressionLevel);
            moveIntoPlace(temporary, absoluteOutput);
        } catch (Exception exception) {
            deleteTemporaryFile(temporary, exception);
            throw new IllegalStateException("Could not write backup file", exception);
        }
    }

    void cleanupAutoBackups(Path latest, int limit) {
        if (limit <= 0) {
            return;
        }

        record BackupFile(Path path, FileTime modified) {}

        Path current = latest.toAbsolutePath();
        Path directory = current.getParent();
        if (!directory.endsWith("backups/auto") || !Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }

        List<BackupFile> previous = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.backup")) {
            for (Path file : files) {
                if (file.equals(current)) {
                    continue;
                }

                BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                if (attributes.isRegularFile()) {
                    previous.add(new BackupFile(file, attributes.lastModifiedTime()));
                }
            }
        } catch (IOException | DirectoryIteratorException | SecurityException e) {
            DatabaseBackup.LOGGER.log(Level.WARNING, "Could not list automatic backups", e);
            return;
        }

        int excess = previous.size() + 1 - limit;
        if (excess <= 0) {
            return;
        }

        previous.sort(Comparator.comparing(BackupFile::modified).thenComparing(BackupFile::path));
        for (int i = 0; i < excess; i++) {
            Path file = previous.get(i).path();
            try {
                Files.deleteIfExists(file);
            } catch (IOException | SecurityException e) {
                DatabaseBackup.LOGGER.log(Level.WARNING, "Could not delete old automatic backup: " + file, e);
            }
        }
    }

    BackupData read(Path input) {
        try (InflaterInputStream compressed = new InflaterInputStream(Files.newInputStream(input));
             BufferedReader reader = new BufferedReader(new InputStreamReader(compressed, StandardCharsets.UTF_8))) {
            BackupData data = GSON.fromJson(reader, BackupData.class);
            if (data == null || !data.isValid()) {
                throw new IllegalArgumentException("Invalid or unsupported backup file");
            }
            return data;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not read backup file", exception);
        }
    }

    static JsonElement toJson(Object data) {
        return GSON.toJsonTree(data);
    }

    static <T> T fromJson(JsonElement json, Class<T> dataType) {
        return GSON.fromJson(json, dataType);
    }

    private void writeCompressed(Path output, BackupData data, int compressionLevel) throws IOException {
        Deflater deflater = new Deflater(compressionLevel);
        try (DeflaterOutputStream compressed = new DeflaterOutputStream(Files.newOutputStream(output), deflater);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(compressed, StandardCharsets.UTF_8))) {
            GSON.toJson(data, writer);
        } finally {
            deflater.end();
        }
    }

    private void moveIntoPlace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ignored) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void deleteTemporaryFile(Path temporary, Exception originalException) {
        if (temporary == null) {
            return;
        }

        try {
            Files.deleteIfExists(temporary);
        } catch (IOException exception) {
            originalException.addSuppressed(exception);
        }
    }
}
