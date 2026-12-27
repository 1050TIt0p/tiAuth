package ru.matveylegenda.tiauth.database.repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.stmt.UpdateBuilder;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.model.AuthUser;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;

public class AuthUserRepository {

    private final ExecutorService executor;
    private final Dao<AuthUser, String> authUserDao;

    public AuthUserRepository(ConnectionSource connectionSource, ExecutorService executor) throws SQLException {
        authUserDao = DaoManager.createDao(connectionSource, AuthUser.class);
        TableUtils.createTableIfNotExists(connectionSource, AuthUser.class);
        migrateTotpColumn();
        this.executor = executor;
    }

    private void migrateTotpColumn() {
        try {
            authUserDao.executeRawNoArgs(
                    "ALTER TABLE auth_users ADD COLUMN totpToken VARCHAR(255) DEFAULT ''"
            );
        } catch (SQLException ignored) {
        }
    }

    public record Stats(long total, long premium, long totp,
                        long registeredToday, long registered7d, long registered30d,
                        long active24h, long active7d, long active30d) {

        public String percentage(long count) {
            long tenths = total == 0 ? 0 : Math.round(count * 1000.0 / total);
            return tenths % 10 == 0 ? String.valueOf(tenths / 10) : String.valueOf(tenths / 10.0);
        }
    }

    public CompletableFuture<Stats> getStats() {
        return CompletableFuture.supplyAsync(() -> {
            ZonedDateTime now = ZonedDateTime.now();
            long today = now.toLocalDate().atStartOfDay(now.getZone()).toInstant().toEpochMilli();
            long day = now.minusHours(24).toInstant().toEpochMilli();
            long week = now.minusHours(7 * 24).toInstant().toEpochMilli();
            long month = now.minusHours(30 * 24).toInstant().toEpochMilli();
            long end = now.toInstant().toEpochMilli();
            String registered = column("regDate");
            String login = column("lastLogin");

            try {
                String[] row = authUserDao.queryBuilder().selectRaw(
                        "COUNT(*)",
                        "COUNT(CASE WHEN " + column("premium") + " THEN 1 END)",
                        "COUNT(NULLIF(TRIM(" + column("totpToken") + "), ''))",
                        countBetween(registered, today, end),
                        countBetween(registered, week, end),
                        countBetween(registered, month, end),
                        countBetween(login, day, end),
                        countBetween(login, week, end),
                        countBetween(login, month, end)
                ).queryRawFirst();
                return new Stats(Long.parseLong(row[0]), Long.parseLong(row[1]), Long.parseLong(row[2]),
                        Long.parseLong(row[3]), Long.parseLong(row[4]), Long.parseLong(row[5]),
                        Long.parseLong(row[6]), Long.parseLong(row[7]), Long.parseLong(row[8]));
            } catch (SQLException e) {
                Database.LOGGER.log(Level.WARNING, "Error during account statistics query", e);
                throw new CompletionException(e);
            }
        }, executor);
    }

    private String column(String name) {
        StringBuilder escaped = new StringBuilder();
        authUserDao.getConnectionSource().getDatabaseType().appendEscapedEntityName(escaped, name);
        return escaped.toString();
    }

    private String countBetween(String column, long start, long end) {
        return "COUNT(CASE WHEN " + column + " BETWEEN " + start + " AND " + end + " THEN 1 END)";
    }

    public CompletableFuture<Void> registerUser(AuthUser user) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                authUserDao.create(user);
                future.complete(null);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> registerUsers(List<AuthUser> users) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                authUserDao.callBatchTasks(() -> {
                    for (AuthUser user : users) {
                        AuthUser exist = authUserDao.queryForId(user.getUsername());
                        if (exist == null) {
                            authUserDao.create(user);
                        }
                    }
                    return null;
                });
                future.complete(null);
            } catch (Exception e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> deleteUser(String username) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                AuthUser user = authUserDao.queryForId(username.toLowerCase(Locale.ROOT));
                if (user != null) {
                    authUserDao.delete(user);
                }
                future.complete(null);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database delete query", e);
            }
        });
        return future;
    }

    public CompletableFuture<AuthUser> getUser(String username) {
        CompletableFuture<AuthUser> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                AuthUser user = authUserDao.queryForId(username.toLowerCase(Locale.ROOT));
                future.complete(user);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<List<AuthUser>> getUsers() {
        CompletableFuture<List<AuthUser>> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                future.complete(authUserDao.queryForAll());
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> replaceUsers(List<AuthUser> users) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                authUserDao.callBatchTasks(() -> {
                    replaceUsersInTransaction(users);
                    return null;
                });
                future.complete(null);
            } catch (Exception e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database restore", e);
            }
        });
        return future;
    }

    public void replaceUsersInTransaction(List<AuthUser> users) throws SQLException {
        authUserDao.deleteBuilder().delete();
        for (AuthUser user : users) {
            if (authUserDao.create(user) != 1) {
                throw new SQLException("Failed to restore user");
            }
        }
    }

    public CompletableFuture<Map<String, List<String>>> getAccounts(String target) {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, List<String>> accounts = new LinkedHashMap<>();
            try {
                String ip = parseIp(target);
                if (ip != null) {
                    findAccounts(accounts, target);
                } else {
                    AuthUser user = authUserDao.queryForId(target.toLowerCase(Locale.ROOT));
                    if (user != null) {
                        findAccounts(accounts, user.getLastIp());
                        findAccounts(accounts, user.getRegIp());
                    }
                }
                return accounts;
            } catch (SQLException e) {
                Database.LOGGER.log(Level.WARNING, "Error during account search", e);
                throw new CompletionException(e);
            }
        }, executor);
    }

    private void findAccounts(Map<String, List<String>> accounts, String address) throws SQLException {
        String ip = parseIp(address);
        if (ip == null || accounts.containsKey(ip)) {
            return;
        }

        List<String> addresses = ip.equals(address) ? List.of(ip) : List.of(ip, address);
        List<String> names = authUserDao.queryBuilder()
                .selectColumns("realName")
                .orderBy("username", true)
                .where().in("lastIp", addresses).or().in("regIp", addresses)
                .query().stream().map(AuthUser::getRealName).toList();
        if (!names.isEmpty()) {
            accounts.put(ip, names);
        }
    }

    private String parseIp(String value) {
        if (value == null || (value.indexOf(':') < 0 && !value.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))) {
            return null;
        }
        try {
            InetAddress address = InetAddress.getByName(value);
            return address.isAnyLocalAddress() ? null : address.getHostAddress();
        } catch (UnknownHostException e) {
            return null;
        }
    }

    public CompletableFuture<Integer> getUserCountByIp(String ip) {
        CompletableFuture<Integer> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                int count = (int) authUserDao.queryBuilder()
                        .where()
                        .eq("lastIp", ip)
                        .countOf();
                future.complete(count);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during IP count query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> updatePassword(String username, String newPassword) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                AuthUser user = authUserDao.queryForId(username.toLowerCase(Locale.ROOT));
                if (user != null) {
                    user.setPassword(newPassword);
                    authUserDao.update(user);
                }
                future.complete(null);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public void updateLastLogin(String username) {
        updateLastLogin(username, null);
    }

    public void updateLastLogin(String username, String ip) {
        long lastLogin = System.currentTimeMillis();
        executor.submit(() -> {
            try {
                UpdateBuilder<AuthUser, String> update = authUserDao.updateBuilder();
                update.updateColumnValue("lastLogin", lastLogin);
                if (ip != null) {
                    update.updateColumnValue("lastIp", ip);
                }
                update.where().eq("username", username.toLowerCase(Locale.ROOT));
                update.update();
            } catch (SQLException e) {
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
    }

    public void updateLastIp(String username, String ip) {
        executor.submit(() -> {
            try {
                AuthUser user = authUserDao.queryForId(username.toLowerCase(Locale.ROOT));
                if (user != null) {
                    user.setLastIp(ip);
                    authUserDao.update(user);
                }
            } catch (SQLException e) {
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
    }

    public CompletableFuture<Void> updateTotpToken(String username, String totpToken) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                AuthUser user = authUserDao.queryForId(username.toLowerCase(Locale.ROOT));
                if (user != null) {
                    user.setTotpToken(totpToken);
                    authUserDao.update(user);
                }
                future.complete(null);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> setPremium(String username, boolean enabled) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                AuthUser user = authUserDao.queryForId(username.toLowerCase(Locale.ROOT));
                if (user != null) {
                    user.setPremium(enabled);
                    authUserDao.update(user);
                }
                future.complete(null);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }
}
