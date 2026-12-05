package net.ppekkungz.crafops_fix.client.emote;

import io.github.kosmx.emotes.executor.emotePlayer.IEmotePlayerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;

/** โมดูล emote: ซ่อน emote ของผู้เล่นที่อยู่ไกลเกิน renderDistance */
public final class EmoteModule {
    private EmoteModule() { }

    /**
     * เช็กระยะทุก tick เพราะผู้เล่นเดินเข้าออกระยะระหว่างที่ emote เล่นอยู่ได้
     * emote ไม่ถูกหยุดหรือปฏิเสธ แค่ไม่แสดงท่า เมื่อกลับเข้าระยะจึงตรงจังหวะเดิมต่อได้ทันที
     */
    public static void clientTick(Minecraft mc) {
        LocalPlayer local = mc.player;
        ClientLevel level = mc.level;
        if (local == null || level == null) {
            return;
        }
        double maxDistance = CraftOpsConfig.get().emote.renderDistance;
        double maxDistanceSq = maxDistance * maxDistance;
        for (AbstractClientPlayer player : level.players()) {
            if (player == local) {
                continue;
            }
            Object emote = ((IEmotePlayerEntity<?>) player).getEmote();
            if (emote instanceof HideableEmote hideable) {
                hideable.craftops$setHidden(local.distanceToSqr(player) > maxDistanceSq);
            }
        }
    }
}
