package ru.matveylegenda.tiauth.velocity.util;

import com.velocitypowered.api.proxy.Player;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.regex.Pattern;

@UtilityClass
public class VelocityUtils {

    public final Pattern MIN = Pattern.compile("\\{min}");
    public final Pattern MAX = Pattern.compile("\\{max}");
    public final Pattern PLAYER = Pattern.compile("\\{player}");
    public final Pattern NAME = Pattern.compile("\\{name}");
    public final Pattern REAL_NAME = Pattern.compile("\\{realname}");
    public final Pattern TIME = Pattern.compile("\\{time}");
    public final Pattern ATTEMPTS = Pattern.compile("\\{attempts}");
    public final Pattern BACKUP = Pattern.compile("\\{backup}");
    public final Pattern PAGE = Pattern.compile("\\{page}");
    public final Pattern PAGES = Pattern.compile("\\{pages}");
    public final Pattern DATE = Pattern.compile("\\{date}");
    public final Pattern SIZE = Pattern.compile("\\{size}");
    public final Pattern REG_DATE = Pattern.compile("\\{reg_date}");
    public final Pattern LAST_LOGIN = Pattern.compile("\\{last_login}");
    public final Pattern REG_IP = Pattern.compile("\\{reg_ip}");
    public final Pattern LAST_IP = Pattern.compile("\\{last_ip}");
    public final Pattern PREMIUM = Pattern.compile("\\{premium}");
    public final Pattern TOTP = Pattern.compile("\\{totp}");
    public final Pattern RECOVERY_CODES = Pattern.compile("\\{recovery_codes}");
    public final Pattern AUTHENTICATED = Pattern.compile("\\{authenticated}");

    public final Pattern IP = Pattern.compile("\\{ip}");
    public final Pattern ACCOUNTS = Pattern.compile("\\{accounts}");
    public final Pattern TOTAL = Pattern.compile("\\{total}");
    public final Pattern PREMIUM_PERCENT = Pattern.compile("\\{premium_percent}");
    public final Pattern TOTP_PERCENT = Pattern.compile("\\{totp_percent}");
    public final Pattern REGISTERED_TODAY = Pattern.compile("\\{registered_today}");
    public final Pattern REGISTERED_7D = Pattern.compile("\\{registered_7d}");
    public final Pattern REGISTERED_30D = Pattern.compile("\\{registered_30d}");
    public final Pattern ACTIVE_24H = Pattern.compile("\\{active_24h}");
    public final Pattern ACTIVE_7D = Pattern.compile("\\{active_7d}");
    public final Pattern ACTIVE_30D = Pattern.compile("\\{active_30d}");
    public final Pattern SESSIONS = Pattern.compile("\\{sessions}");
    public final Pattern BANNED_IPS = Pattern.compile("\\{banned_ips}");

    public void sendMessage(Audience sender, Component message) {
        if (message.equals(Component.empty())) {
            return;
        }
        sender.sendMessage(message);
    }

    public String getIp(Player player) {
        return player.getRemoteAddress().getAddress().getHostAddress();
    }
}
