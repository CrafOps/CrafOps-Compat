package net.ppekkungz.crafops_fix.emote;

import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

/** ผลการขอซิงก์จาก server; ถ้า ok เป็น false จะไม่มี emoteId กับ tick */
public record SyncReply(boolean ok, UUID targetId, UUID emoteId, int tick) {
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(ok);
        buf.writeUUID(targetId);
        if (ok) {
            buf.writeUUID(emoteId);
            buf.writeVarInt(tick);
        }
    }

    public static SyncReply read(FriendlyByteBuf buf) {
        boolean ok = buf.readBoolean();
        UUID targetId = buf.readUUID();
        return ok ? new SyncReply(true, targetId, buf.readUUID(), buf.readVarInt())
                : new SyncReply(false, targetId, null, 0);
    }
}
