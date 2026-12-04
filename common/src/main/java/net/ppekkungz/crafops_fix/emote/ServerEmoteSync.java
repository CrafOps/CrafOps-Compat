package net.ppekkungz.crafops_fix.emote;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Pair;
import io.github.kosmx.emotes.api.events.server.ServerEmoteAPI;
import net.minecraft.server.level.ServerPlayer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.platform.CraftOpsPlatform;

import java.util.UUID;

/**
 * ฝั่ง server ของการซิงก์: เมื่อ client ขอซิงก์ จะตรวจระยะแล้วตอบ emote ที่เป้าหมายกำลังเล่น
 * พร้อม tick ปัจจุบัน ให้ client เล่นต่อจากจุดเดียวกัน
 * ทำงานได้ทั้งเซิร์ฟเวอร์เฉพาะและ integrated server ตอน singleplayer / LAN
 */
public final class ServerEmoteSync {
    private ServerEmoteSync() { }

    /** ต้องเรียกบน server thread */
    public static void handle(ServerPlayer requester, UUID targetId) {
        ServerPlayer target = requester.server.getPlayerList().getPlayer(targetId);
        double limit = CraftOpsConfig.get().emote.syncDistance;

        SyncReply reply = new SyncReply(false, targetId, null, 0);
        if (target != null && target != requester && requester.distanceToSqr(target) <= limit * limit) {
            Pair<KeyframeAnimation, Integer> played = ServerEmoteAPI.getPlayedEmote(targetId);
            if (played != null && played.getLeft() != null) {
                UUID emoteId = played.getLeft().getUuid();
                int tick = played.getRight() == null ? 0 : played.getRight();
                reply = new SyncReply(true, targetId, emoteId, tick);
                if (CraftOpsConfig.get().debug.syncServer) {
                    System.out.println("[CrafOps sync] server: target=" + target.getName().getString()
                            + " emote=" + emoteId + " tick=" + tick + " length=" + played.getLeft().getLength()
                            + " infinite=" + played.getLeft().isInfinite());
                }
            }
        }
        CraftOpsPlatform.sendSyncReply(requester, reply);
    }
}
