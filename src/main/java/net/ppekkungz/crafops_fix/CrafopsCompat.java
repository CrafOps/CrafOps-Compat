package net.ppekkungz.crafops_fix;

import net.fabricmc.api.ModInitializer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.emote.ServerEmoteSync;

public class CrafopsCompat implements ModInitializer {

    @Override
    public void onInitialize() {
        // รันทั้งบน server, integrated server (singleplayer/LAN) และ client
        CraftOpsConfig.get();
        ServerEmoteSync.register();
    }
}
