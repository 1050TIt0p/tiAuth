package ru.matveylegenda.tiauth.util;

import lombok.experimental.UtilityClass;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.UUID;

@UtilityClass
public class FloodgateSupport {

    private boolean installed;

    public void initialize(boolean floodgateInstalled) {
        installed = floodgateInstalled;
    }

    public boolean isFloodgatePlayer(UUID uuid) {
        if (!installed || uuid == null) {
            return false;
        }

        FloodgateApi api = FloodgateApi.getInstance();
        return api.isFloodgateId(uuid) || api.isFloodgatePlayer(uuid);
    }
}
