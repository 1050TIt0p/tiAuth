package ru.matveylegenda.tiauth.database;

import com.j256.ormlite.jdbc.DataSourceConnectionSource;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.misc.TransactionManager;
import com.j256.ormlite.support.ConnectionSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;
import ru.matveylegenda.tiauth.database.model.AuthUser;
import ru.matveylegenda.tiauth.database.model.RecoveryCode;
import ru.matveylegenda.tiauth.database.repository.AuthUserRepository;
import ru.matveylegenda.tiauth.database.repository.RecoveryCodeRepository;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public class Database {

    public static final Logger LOGGER = Logger.getLogger("tiAuth-Database");

    private final ConnectionSource connectionSource;
    private final HikariDataSource dataSource;
    private final AuthUserRepository authUserRepository;
    private final RecoveryCodeRepository recoveryCodeRepository;
    private final ExecutorService executor;

    private Database(ConnectionSource connectionSource) throws SQLException {
        this.connectionSource = connectionSource;
        this.dataSource = null;
        executor = Executors.newSingleThreadExecutor();
        this.authUserRepository = new AuthUserRepository(connectionSource, executor);
        this.recoveryCodeRepository = new RecoveryCodeRepository(connectionSource, executor);
    }

    private Database(ConnectionSource connectionSource, HikariDataSource dataSource) throws SQLException {
        this.connectionSource = connectionSource;
        this.dataSource = dataSource;
        executor = Executors.newFixedThreadPool(dataSource.getMaximumPoolSize());
        this.authUserRepository = new AuthUserRepository(connectionSource, executor);
        this.recoveryCodeRepository = new RecoveryCodeRepository(connectionSource, executor);
    }

    public static Database forSQLite(File file) throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            Database.LOGGER.log(Level.WARNING, "SQLite JDBC driver not found", e);
        }

        ConnectionSource connectionSource = new JdbcConnectionSource("jdbc:sqlite:" + file.getAbsolutePath());
        return new Database(connectionSource);
    }

    public static Database forH2(File file,
                                 long connectionTimeout, long idleTimeout, long maxLifetime, int maxPoolSize, int minIdle) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:" + file.getAbsolutePath());
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setMaximumPoolSize(maxPoolSize);
        if (minIdle > 0) config.setMinimumIdle(minIdle);

        config.setDriverClassName("org.h2.Driver");

        HikariDataSource dataSource = new HikariDataSource(config);
        ConnectionSource connectionSource = new DataSourceConnectionSource(dataSource, dataSource.getJdbcUrl());

        return new Database(connectionSource, dataSource);
    }

    public static Database forMySQL(String host, int port, String database, String user, String password,
                                    long connectionTimeout, long idleTimeout, long maxLifetime, int maxPoolSize, int minIdle) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database);
        config.setUsername(user);
        config.setPassword(password);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setMaximumPoolSize(maxPoolSize);
        if (minIdle > 0) config.setMinimumIdle(minIdle);

        config.setDriverClassName("com.mysql.cj.jdbc.Driver");

        HikariDataSource dataSource = new HikariDataSource(config);
        ConnectionSource connectionSource = new DataSourceConnectionSource(dataSource, dataSource.getJdbcUrl());

        return new Database(connectionSource, dataSource);
    }

    public static Database forPostgreSQL(String host, int port, String database, String user, String password,
                                         long connectionTimeout, long idleTimeout, long maxLifetime, int maxPoolSize, int minIdle) throws SQLException {

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://" + host + ":" + port + "/" + database);
        config.setUsername(user);
        config.setPassword(password);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setMaximumPoolSize(maxPoolSize);
        if (minIdle > 0) config.setMinimumIdle(minIdle);

        config.setDriverClassName("org.postgresql.Driver");

        HikariDataSource dataSource = new HikariDataSource(config);
        ConnectionSource connectionSource = new DataSourceConnectionSource(dataSource, dataSource.getJdbcUrl());

        return new Database(connectionSource, dataSource);
    }

    public CompletableFuture<Void> restoreData(List<AuthUser> users, List<RecoveryCode> codes) {
        return CompletableFuture.runAsync(() -> {
            try {
                TransactionManager.callInTransaction(connectionSource, () -> {
                    authUserRepository.replaceUsersInTransaction(users);
                    recoveryCodeRepository.replaceCodesInTransaction(codes);
                    return null;
                });
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    public void close() throws Exception {
        if (dataSource != null) {
            dataSource.close();
        }

        executor.shutdown();
        connectionSource.close();
    }
}
