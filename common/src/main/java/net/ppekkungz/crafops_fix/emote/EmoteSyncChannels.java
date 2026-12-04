package net.ppekkungz.crafops_fix.emote;

import net.minecraft.resources.ResourceLocation;

/** ชื่อ channel ที่ใช้ร่วมกันระหว่าง client กับ server สำหรับการซิงก์ emote */
public final class EmoteSyncChannels {
    /** client -> server: ขอซิงก์กับผู้เล่นเป้าหมาย payload: UUID ของเป้าหมาย */
    public static final ResourceLocation REQUEST = new ResourceLocation("crafops_fix", "emote_sync_request");
    /** server -> client: ผลการขอซิงก์ payload: boolean ok, UUID เป้าหมาย, และถ้า ok: UUID ของ emote, varint tick */
    public static final ResourceLocation REPLY = new ResourceLocation("crafops_fix", "emote_sync_reply");

    private EmoteSyncChannels() { }
}
