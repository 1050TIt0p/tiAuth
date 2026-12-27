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
    public final Pattern REG_DATE = Pattern.compile("\\{reg_date}");
    public final Pattern LAST_LOGIN = Pattern.compile("\\{last_login}");
    public final Pattern REG_IP = Pattern.compile("\\{reg_ip}");
    public final Pattern LAST_IP = Pattern.compile("\\{last_ip}");
    public final Pattern PREMIUM = Pattern.compile("\\{premium}");
    public final Pattern TOTP = Pattern.compile("\\{totp}");
    public final Pattern RECOVERY_CODES = Pattern.compile("\\{recovery_codes}");
    public final Pattern AUTHENTICATED = Pattern.compile("\\{authenticated}");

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
