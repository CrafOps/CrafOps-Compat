package net.ppekkungz.crafops_fix.client.emote;

import dev.kosmx.playerAnim.core.impl.event.EventResult;
import io.github.kosmx.emotes.api.events.client.ClientEmoteEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;

/** โมดูล emote: ซ่อน emote ของผู้เล่นที่อยู่ไกลเกิน renderDistance และรับผลซิงก์จากเซิร์ฟเวอร์ */
public final class EmoteModule {
    private EmoteModule() { }

    public static void init() {
        ClientEmoteEvents.EMOTE_VERIFICATION.register((ClientEmoteEvents.EmoteVerifier) (emote, userId) -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer local = mc.player;
            if (local == null || mc.level == null) {
                return EventResult.PASS;
            }
            Player target = mc.level.getPlayerByUUID(userId);
            if (target == null || target == local) {
                return EventResult.PASS;
            }
            double maxDistance = CraftOpsConfig.get().emote.renderDistance;
            double distanceSq = local.distanceToSqr(target);
            return distanceSq > maxDistance * maxDistance ? EventResult.FAIL : EventResult.PASS;
        });

        ClientEmoteSync.register();
    }
}
