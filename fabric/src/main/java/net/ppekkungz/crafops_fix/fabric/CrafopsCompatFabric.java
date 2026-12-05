package net.ppekkungz.crafops_fix.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.emote.EmoteSyncChannels;
import net.ppekkungz.crafops_fix.emote.ServerEmoteSync;
import net.ppekkungz.crafops_fix.platform.ModPresence;

import java.util.UUID;

public class CrafopsCompatFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        // รันทั้งบน server, integrated server (singleplayer/LAN) และ client
        CraftOpsConfig.get();
        if (ModPresence.isLoaded("emotecraft")) {
            ServerPlayNetworking.registerGlobalReceiver(EmoteSyncChannels.REQUEST,
                    (server, player, handler, buf, sender) -> {
                        UUID targetId = buf.readUUID();
                        server.execute(() -> ServerEmoteSync.handle(player, targetId));
                    });
        }
    }
}
