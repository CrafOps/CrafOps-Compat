package net.ppekkungz.crafops_fix.client.emote;

import io.github.kosmx.emotes.executor.emotePlayer.IEmotePlayerEntity;
import io.github.kosmx.emotes.main.emotePlay.EmotePlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.platform.CraftOpsPlatform;

public final class FiveMEmoteSync {
    private FiveMEmoteSync() { }

    /**
     * หาผู้เล่นใกล้ที่สุดที่กำลังเล่น emote แล้วซิงก์
     * - ถ้าเซิร์ฟเวอร์มีมอดนี้ (server mode) ขอให้เซิร์ฟเวอร์ตรวจและตอบ emote + tick กลับมา
     * - ถ้าไม่มี (client mode) เล่น emote ของเป้าหมายบนเครื่องเราเอง ซึ่งเห็นแค่ฝั่งเราคนเดียว
     */
    public static void sync() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer local = mc.player;
        ClientLevel level = mc.level;
        if (local == null || level == null) {
            return;
        }

        AbstractClientPlayer target = findNearestPlayingPlayer(local, level);
        if (target == null) {
            local.displayClientMessage(Component.literal("No nearby players playing emotes!"), true);
            return;
        }

        if (CraftOpsPlatform.serverSupportsSync()) {
            CraftOpsPlatform.sendSyncRequest(target.getUUID());
            local.displayClientMessage(Component.literal("Requesting emote sync..."), true);
            return;
        }

        playLocally(local, target);
    }

    private static AbstractClientPlayer findNearestPlayingPlayer(LocalPlayer local, ClientLevel level) {
        double limit = CraftOpsConfig.get().emote.syncDistance;
        double bestDistanceSq = limit * limit;
        AbstractClientPlayer target = null;

        for (AbstractClientPlayer player : level.players()) {
            if (player == local) {
                continue;
            }
            double distanceSq = local.distanceToSqr(player);
            if (distanceSq < bestDistanceSq && ((IEmotePlayerEntity<?>) player).isPlayingEmote()) {
                target = player;
                bestDistanceSq = distanceSq;
            }
        }
        return target;
    }

    private static void playLocally(LocalPlayer local, AbstractClientPlayer target) {
        EmotePlayer<?> targetEmote = (EmotePlayer<?>) ((IEmotePlayerEntity<?>) target).getEmote();
        if (targetEmote != null && targetEmote.isRunning()) {
            ((IEmotePlayerEntity<?>) local).playEmote(targetEmote.getData(), targetEmote.getTick(), false);
            local.displayClientMessage(Component.literal("Synced emote with " + target.getName().getString()), true);
        }
    }
}
