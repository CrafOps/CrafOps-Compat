package net.ppekkungz.crafops_fix.client.emote;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import io.github.kosmx.emotes.executor.emotePlayer.IEmotePlayerEntity;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.main.emotePlay.EmotePlayer;
import io.github.kosmx.emotes.main.network.ClientEmotePlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.emote.SyncReply;

import java.util.UUID;

/** ฝั่ง client ของ server mode: รับผลจากเซิร์ฟเวอร์แล้วเล่น emote ที่ tick เดียวกับเป้าหมาย */
public final class ClientEmoteSync {
    private ClientEmoteSync() { }

    /** ต้องเรียกบน client thread */
    public static void apply(SyncReply reply) {
        boolean ok = reply.ok();
        UUID targetId = reply.targetId();
        UUID emoteId = reply.emoteId();
        int tick = reply.tick();
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer local = mc.player;
        if (local == null || mc.level == null) {
            return;
        }
        if (!ok) {
            local.displayClientMessage(Component.literal("Can't sync: target is not playing an emote or is too far"), true);
            return;
        }

        KeyframeAnimation animation = findAnimation(emoteId, targetId);
        if (animation == null) {
            local.displayClientMessage(Component.literal("Can't sync: emote is not available on this client"), true);
            return;
        }

        Player target = mc.level.getPlayerByUUID(targetId);
        boolean debug = CraftOpsConfig.get().debug.syncClient;
        Object targetTick = debug ? describeTick(target) : null;
        ((IEmotePlayerEntity<?>) local).playEmote(animation, tick, false);
        // แจ้ง server ว่าเราเล่น emote นี้ที่ tick นี้ เพื่อให้ผู้เล่นคนอื่นเห็นการซิงก์ด้วย
        ClientEmotePlay.clientRepeatLocalEmote(animation, tick, null);
        if (debug) {
            System.out.println("[CrafOps sync] client: received tick=" + tick + " anim=" + animation.getUuid()
                    + " length=" + animation.getLength() + " targetLocalTick=" + targetTick
                    + " localTickAfterPlay=" + describeTick(local));
        }
        String name = target == null ? "player" : target.getName().getString();
        local.displayClientMessage(Component.literal("Synced emote with " + name), true);
    }

    /** tick ปัจจุบันของ EmotePlayer ของผู้เล่น (ใช้ดูว่า client สองฝั่งนับตรงกันหรือไม่) */
    private static Object describeTick(Player player) {
        if (player == null) {
            return "null";
        }
        Object emote = ((IEmotePlayerEntity<?>) player).getEmote();
        if (emote instanceof EmotePlayer<?> playing) {
            return playing.getTick();
        }
        return "not-playing";
    }

    /** หา animation จาก UUID: ลองจากรายการ emote ของ client ก่อน แล้วค่อยดูจากเป้าหมายที่อยู่ใกล้ */
    private static KeyframeAnimation findAnimation(UUID emoteId, UUID targetId) {
        EmoteHolder holder = EmoteHolder.getEmoteFromUuid(emoteId);
        if (holder != null && holder.getEmote() != null) {
            return holder.getEmote();
        }

        Player target = Minecraft.getInstance().level == null ? null
                : Minecraft.getInstance().level.getPlayerByUUID(targetId);
        if (target != null) {
            EmotePlayer<?> playing = (EmotePlayer<?>) ((IEmotePlayerEntity<?>) target).getEmote();
            if (playing != null && playing.getData() != null && emoteId.equals(playing.getData().getUuid())) {
                return playing.getData();
            }
        }
        return null;
    }
}
