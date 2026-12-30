package ru.matveylegenda.tiauth.velocity.manager;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.scheduler.ScheduledTask;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import ru.matveylegenda.tiauth.config.MainConfig;
import ru.matveylegenda.tiauth.velocity.TiAuth;
import ru.matveylegenda.tiauth.velocity.storage.CachedComponents;
import ru.matveylegenda.tiauth.velocity.util.VelocityUtils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskManager {
    private final Map<UUID, ScheduledTask> authTimeoutTasks = new ConcurrentHashMap<>();
    private final Map<UUID, ScheduledTask> authReminderTasks = new ConcurrentHashMap<>();
    private final Map<UUID, ScheduledTask> displayTimerTasks = new ConcurrentHashMap<>();
    private final Map<UUID, ScheduledTask> totpTimeoutTasks = new ConcurrentHashMap<>();
    private final Map<UUID, BossBar> bossBars = new ConcurrentHashMap<>();

    private final TiAuth plugin;

    public TaskManager(TiAuth plugin) {
        this.plugin = plugin;
    }

    public void startAuthTimeoutTask(Player player) {
        ScheduledTask task = plugin.getServer().getScheduler().buildTask(plugin, () -> {
            if (!player.isActive()) {
                ScheduledTask old = authTimeoutTasks.remove(player.getUniqueId());
                if (old != null) old.cancel();
                return;
            }
            player.disconnect(CachedComponents.IMP.player.kick.timeout);
        }).delay(MainConfig.IMP.auth.timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS).schedule();

        authTimeoutTasks.put(player.getUniqueId(), task);
    }

    public void startTotpTimeoutTask(Player player) {
        ScheduledTask task = plugin.getServer().getScheduler().buildTask(plugin, () -> {
            if (!player.isActive()) {
                ScheduledTask old = totpTimeoutTasks.remove(player.getUniqueId());
                if (old != null) old.cancel();
                return;
            }
            player.disconnect(CachedComponents.IMP.player.kick.totpTimeout);
        }).delay(MainConfig.IMP.auth.totp.timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS).schedule();

        totpTimeoutTasks.put(player.getUniqueId(), task);
    }

    public void startAuthReminderTask(Player player, Component reminder) {
        if (reminder.equals(Component.empty())) {
            return;
        }

        ScheduledTask task = plugin.getServer().getScheduler().buildTask(plugin, () -> {
            if (!player.isActive()) {
                ScheduledTask old = authReminderTasks.remove(player.getUniqueId());
                if (old != null) old.cancel();
                return;
            }
            VelocityUtils.sendMessage(player, reminder);
        }).repeat(MainConfig.IMP.auth.reminderInterval, java.util.concurrent.TimeUnit.SECONDS).schedule();

        authReminderTasks.put(player.getUniqueId(), task);
    }

    public void startDisplayTimerTask(Player player, boolean registered) {
        startDisplayTimerTask(player, MainConfig.IMP.auth.timeoutSeconds, registered);
    }

    public void startDisplayTimerTask(Player player, int timeoutSeconds) {
        startDisplayTimerTask(player, timeoutSeconds, true);
    }

    private void startDisplayTimerTask(Player player, int timeoutSeconds, boolean registered) {
        AtomicInteger counter = new AtomicInteger(timeoutSeconds);
        UUID pid = player.getUniqueId();

        if (MainConfig.IMP.bossBar.enabled) {
            BossBar bar = BossBar.bossBar(
                    Component.empty(),
                    1.0f,
                    BossBar.Color.valueOf(MainConfig.IMP.bossBar.color.getName()),
                    BossBar.Overlay.valueOf(MainConfig.IMP.bossBar.style.getName())
            );
            bossBars.put(pid, bar);
            player.showBossBar(bar);
        }

        ScheduledTask task = plugin.getServer().getScheduler().buildTask(plugin, () -> {
            int c = counter.get();
            if (c <= 0 || !player.isActive()) {
                clearDisplays(player);
                ScheduledTask old = displayTimerTasks.remove(pid);
                if (old != null) old.cancel();
                return;
            }

            if (MainConfig.IMP.title.enabled) {
                sendTitle(player, c, registered);
            }
            if (MainConfig.IMP.actionBar.enabled) {
                sendActionBar(player, c);
            }
            if (MainConfig.IMP.bossBar.enabled) {
                updateBossBar(player, c, timeoutSeconds);
            }

            counter.decrementAndGet();
        }).repeat(1, java.util.concurrent.TimeUnit.SECONDS).schedule();

        displayTimerTasks.put(pid, task);
    }

    private void sendTitle(Player player, int counter, boolean registered) {
        CachedComponents.Player.Title.Stage stage = registered
                ? CachedComponents.IMP.player.title.login
                : CachedComponents.IMP.player.title.register;
        Title componentTitle = Title.title(
                stage.title.replaceText(builder -> builder
                        .match(VelocityUtils.TIME)
                        .replacement(String.valueOf(counter))),
                stage.subTitle.replaceText(builder -> builder
                        .match(VelocityUtils.TIME)
                        .replacement(String.valueOf(counter))),
                0,
                21,
                6);
        player.showTitle(componentTitle);
    }

    private void sendActionBar(Player player, int counter) {
        Component comp = CachedComponents.IMP.player.actionBar.message.replaceText(builder -> builder
                .match(VelocityUtils.TIME)
                .replacement(String.valueOf(counter)));
        player.sendActionBar(comp);
    }

    private void updateBossBar(Player player, int counter, int timeoutSeconds) {
        UUID pid = player.getUniqueId();
        BossBar bar = bossBars.get(pid);
        if (bar != null) {
            bar.name(CachedComponents.IMP.player.bossBar.message.replaceText(builder -> builder
                    .match(VelocityUtils.TIME)
                    .replacement(String.valueOf(counter))));
            bar.progress((float) counter / (float) timeoutSeconds);
        }
    }

    private void clearDisplays(Player player) {
        player.sendActionBar(Component.empty());
        UUID pid = player.getUniqueId();
        BossBar bar = bossBars.remove(pid);
        if (bar != null) {
            player.hideBossBar(bar);
        }
    }

    public void cancelTasks(Player player) {
        UUID pid = player.getUniqueId();

        ScheduledTask t;

        t = authTimeoutTasks.remove(pid);
        if (t != null) t.cancel();

        t = authReminderTasks.remove(pid);
        if (t != null) t.cancel();

        t = displayTimerTasks.remove(pid);
        if (t != null) t.cancel();

        t = totpTimeoutTasks.remove(pid);
        if (t != null) t.cancel();

        BossBar bar = bossBars.remove(pid);
        if (bar != null) {
            player.hideBossBar(bar);
        }
    }
}
