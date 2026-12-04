package net.ppekkungz.crafops_fix.platform.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.ppekkungz.crafops_fix.emote.EmoteSyncChannels;
import net.ppekkungz.crafops_fix.emote.SyncReply;

import java.nio.file.Path;
import java.util.UUID;

public final class CraftOpsPlatformImpl {
    private CraftOpsPlatformImpl() { }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static boolean serverSupportsSync() {
        return ClientPlayNetworking.canSend(EmoteSyncChannels.REQUEST);
    }

    public static void sendSyncRequest(UUID targetId) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUUID(targetId);
        ClientPlayNetworking.send(EmoteSyncChannels.REQUEST, buf);
    }

    public static void sendSyncReply(ServerPlayer player, SyncReply reply) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        reply.write(buf);
        ServerPlayNetworking.send(player, EmoteSyncChannels.REPLY, buf);
    }
}
