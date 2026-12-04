package net.ppekkungz.crafops_fix.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.server.level.ServerPlayer;
import net.ppekkungz.crafops_fix.emote.SyncReply;

import java.nio.file.Path;
import java.util.UUID;

/**
 * ส่วนที่ต่างกันระหว่าง loader ตัวจริงอยู่ที่ platform.fabric.CraftOpsPlatformImpl
 * และ platform.forge.CraftOpsPlatformImpl (Architectury สลับให้ตอน build)
 */
public final class CraftOpsPlatform {
    private CraftOpsPlatform() { }

    @ExpectPlatform
    public static Path configDir() {
        throw new AssertionError();
    }

    /** (client) เซิร์ฟเวอร์ที่ต่ออยู่มีมอดนี้หรือไม่ */
    @ExpectPlatform
    public static boolean serverSupportsSync() {
        throw new AssertionError();
    }

    /** (client -> server) ขอซิงก์กับผู้เล่นเป้าหมาย */
    @ExpectPlatform
    public static void sendSyncRequest(UUID targetId) {
        throw new AssertionError();
    }

    /** (server -> client) ตอบผลการขอซิงก์ */
    @ExpectPlatform
    public static void sendSyncReply(ServerPlayer player, SyncReply reply) {
        throw new AssertionError();
    }
}
