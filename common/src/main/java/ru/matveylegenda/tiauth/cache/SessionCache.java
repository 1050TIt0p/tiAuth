package ru.matveylegenda.tiauth.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.experimental.UtilityClass;
import ru.matveylegenda.tiauth.config.MainConfig;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class SessionCache {
    private final Cache<String, String> sessions = Caffeine.newBuilder()
            .expireAfterWrite(MainConfig.IMP.auth.sessionLifetimeMinutes, TimeUnit.MINUTES)
            .build();

    public void addPlayer(String name, String ip) {
        sessions.put(name.toLowerCase(Locale.ROOT), ip);
    }

    public void removePlayer(String name) {
        sessions.invalidate(name.toLowerCase(Locale.ROOT));
    }

    public String getIP(String name) {
        return sessions.getIfPresent(name.toLowerCase(Locale.ROOT));
    }

    public long countActive() {
        sessions.cleanUp();
        return sessions.estimatedSize();
    }

    public void updateLifetime() {
        sessions.cleanUp();
        sessions.policy().expireAfterWrite().orElseThrow()
                .setExpiresAfter(MainConfig.IMP.auth.sessionLifetimeMinutes, TimeUnit.MINUTES);
    }

    public void clear() {
        sessions.invalidateAll();
    }
}
