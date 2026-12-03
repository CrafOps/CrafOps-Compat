package net.ppekkungz.crafops_fix.emote;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Pair;
import io.github.kosmx.emotes.api.events.server.ServerEmoteAPI;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;

import java.util.UUID;

/**
 * ฝั่ง server ของการซิงก์: เมื่อ client ขอซิงก์ จะตรวจระยะแล้วตอบ emote ที่เป้าหมายกำลังเล่น
 * พร้อม tick ปัจจุบัน ให้ client เล่นต่อจากจุดเดียวกัน
 * ทำงานได้ทั้งเซิร์ฟเวอร์เฉพาะและ integrated server ตอน singleplayer / LAN
 */
public final class ServerEmoteSync {
    private ServerEmoteSync() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(EmoteSyncChannels.REQUEST, ServerEmoteSync::onRequest);
    }

    private static void onRequest(MinecraftServer server, ServerPlayer requester,
                                  net.minecraft.server.network.ServerGamePacketListenerImpl handler,
                                  FriendlyByteBuf buf, net.fabricmc.fabric.api.networking.v1.PacketSender sender) {
        UUID targetId = buf.readUUID();
        // handler นี้รันบน network thread ต้องย้ายไป server thread ก่อนแตะข้อมูลผู้เล่น
        server.execute(() -> handle(server, requester, targetId));
    }

    private static void handle(MinecraftServer server, ServerPlayer requester, UUID targetId) {
        ServerPlayer target = server.getPlayerList().getPlayer(targetId);
        double limit = CraftOpsConfig.get().emote.syncDistance;

        boolean ok = false;
        UUID emoteId = null;
        int tick = 0;
        if (target != null && target != requester && requester.distanceToSqr(target) <= limit * limit) {
            Pair<KeyframeAnimation, Integer> played = ServerEmoteAPI.getPlayedEmote(targetId);
            if (played != null && played.getLeft() != null) {
                ok = true;
                emoteId = played.getLeft().getUuid();
                tick = played.getRight() == null ? 0 : played.getRight();
                if (CraftOpsConfig.get().debug.syncServer) {
                    System.out.println("[CrafOps sync] server: target=" + target.getName().getString()
                            + " emote=" + emoteId + " tick=" + tick + " length=" + played.getLeft().getLength()
                            + " infinite=" + played.getLeft().isInfinite());
                }
            }
        }

        FriendlyByteBuf out = PacketByteBufs.create();
        out.writeBoolean(ok);
        out.writeUUID(targetId);
        if (ok) {
            out.writeUUID(emoteId);
            out.writeVarInt(tick);
        }
        ServerPlayNetworking.send(requester, EmoteSyncChannels.REPLY, out);
    }
}
