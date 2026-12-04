package net.ppekkungz.crafops_fix.platform.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import net.ppekkungz.crafops_fix.emote.SyncReply;
import net.ppekkungz.crafops_fix.forge.ForgeSyncNetwork;

import java.nio.file.Path;
import java.util.UUID;

public final class CraftOpsPlatformImpl {
    private CraftOpsPlatformImpl() { }

    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static boolean serverSupportsSync() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && ForgeSyncNetwork.CHANNEL.isRemotePresent(connection.getConnection());
    }

    public static void sendSyncRequest(UUID targetId) {
        ForgeSyncNetwork.CHANNEL.sendToServer(new ForgeSyncNetwork.Request(targetId));
    }

    public static void sendSyncReply(ServerPlayer player, SyncReply reply) {
        ForgeSyncNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), reply);
    }
}
