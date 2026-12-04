package net.ppekkungz.crafops_fix.forge;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.ppekkungz.crafops_fix.client.emote.ClientEmoteSync;
import net.ppekkungz.crafops_fix.emote.ServerEmoteSync;
import net.ppekkungz.crafops_fix.emote.SyncReply;

import java.util.Optional;
import java.util.UUID;

public final class ForgeSyncNetwork {
    // ยอมรับอีกฝั่งที่ไม่มีมอด เพื่อให้ต่อเซิร์ฟเวอร์ทั่วไปได้และตกไปใช้ client mode
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("crafops_fix", "emote_sync"), () -> "1", v -> true, v -> true);

    public record Request(UUID targetId) {
        void write(FriendlyByteBuf buf) {
            buf.writeUUID(targetId);
        }

        static Request read(FriendlyByteBuf buf) {
            return new Request(buf.readUUID());
        }
    }

    private ForgeSyncNetwork() { }

    static void register() {
        CHANNEL.registerMessage(0, Request.class, Request::write, Request::read, (message, context) -> {
            ServerPlayer sender = context.get().getSender();
            if (sender != null) {
                context.get().enqueueWork(() -> ServerEmoteSync.handle(sender, message.targetId()));
            }
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(1, SyncReply.class, SyncReply::write, SyncReply::read, (reply, context) -> {
            context.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientEmoteSync.apply(reply)));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
}
