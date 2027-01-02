package ru.matveylegenda.tiauth.database.repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.misc.TransactionManager;
import com.j256.ormlite.stmt.DeleteBuilder;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import ru.matveylegenda.tiauth.database.Database;
import ru.matveylegenda.tiauth.database.model.RecoveryCode;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;

public class RecoveryCodeRepository {

    private final ExecutorService executor;
    private final Dao<RecoveryCode, String> recoveryCodeDao;

    public RecoveryCodeRepository(ConnectionSource connectionSource, ExecutorService executor) throws SQLException {
        recoveryCodeDao = DaoManager.createDao(connectionSource, RecoveryCode.class);
        TableUtils.createTableIfNotExists(connectionSource, RecoveryCode.class);
        this.executor = executor;
    }

    public CompletableFuture<Void> replaceCodesByUsername(String username, String[] codes) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                String lowerName = username.toLowerCase(Locale.ROOT);
                TransactionManager.callInTransaction(recoveryCodeDao.getConnectionSource(), () -> {
                    deleteCodes(lowerName);
                    for (String code : codes) {
                        if (recoveryCodeDao.create(new RecoveryCode(code, lowerName)) != 1) {
                            throw new SQLException("Failed to save recovery code");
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

    public CompletableFuture<Void> removeCode(String code) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                RecoveryCode recoveryCode = recoveryCodeDao.queryForId(code);
                if (recoveryCode != null) {
                    recoveryCodeDao.delete(recoveryCode);
                }
                future.complete(null);
            } catch (Exception e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    /** Atomically consumes a recovery code only when it belongs to the given account. */
    public CompletableFuture<Boolean> consumeCode(String code, String username) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                DeleteBuilder<RecoveryCode, String> deleteBuilder = recoveryCodeDao.deleteBuilder();
                deleteBuilder.where().eq("recoveryCode", code)
                        .and().eq("username", username.toLowerCase(Locale.ROOT));
                future.complete(deleteBuilder.delete() == 1);
            } catch (Exception e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> removeCodesByUsername(String username) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                deleteCodes(username.toLowerCase(Locale.ROOT));
                future.complete(null);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    private void deleteCodes(String lowerName) throws SQLException {
        DeleteBuilder<RecoveryCode, String> deleteBuilder = recoveryCodeDao.deleteBuilder();
        deleteBuilder.where().eq("username", lowerName);
        deleteBuilder.delete();
    }

    public CompletableFuture<RecoveryCode> getRecoveryCode(String code) {
        CompletableFuture<RecoveryCode> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                RecoveryCode recoveryCode = recoveryCodeDao.queryForId(code);
                future.complete(recoveryCode);
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Long> countByUsername(String username) {
        CompletableFuture<Long> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                future.complete(recoveryCodeDao.queryBuilder()
                        .where().eq("username", username.toLowerCase(Locale.ROOT))
                        .countOf());
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during recovery code count query", e);
            }
        });
        return future;
    }

    public CompletableFuture<List<RecoveryCode>> getCodes() {
        CompletableFuture<List<RecoveryCode>> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                future.complete(recoveryCodeDao.queryForAll());
            } catch (SQLException e) {
                future.completeExceptionally(e);
                Database.LOGGER.log(Level.WARNING, "Error during database query", e);
            }
        });
        return future;
    }

    public CompletableFuture<Void> replaceCodes(List<RecoveryCode> codes) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        executor.submit(() -> {
            try {
                recoveryCodeDao.callBatchTasks(() -> {
                    replaceCodesInTransaction(codes);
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

    public void replaceCodesInTransaction(List<RecoveryCode> codes) throws SQLException {
        recoveryCodeDao.deleteBuilder().delete();
        for (RecoveryCode code : codes) {
            if (recoveryCodeDao.create(code) != 1) {
                throw new SQLException("Failed to restore recovery code");
            }
        }
    }
}
