package net.ppekkungz.crafops_fix.client.figura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.backend2.NetworkStuff;

/**
 * ส่ง ping "sync_" ของ avatar ตัวเองซ้ำเมื่อมีผู้เล่นเข้ามาใหม่
 * โหลดคลาสนี้เฉพาะตอนมี Figura เท่านั้น ทุก method ทำงานบน client thread
 */
public final class FiguraSyncModule {
    private static final PingMemory MEMORY = new PingMemory();
    private static final JoinDetector JOINS = new JoinDetector();
    private static final ReplayScheduler SCHEDULER = new ReplayScheduler();
    private static ClientPacketListener lastConnection;
    private static long ticks;

    private FiguraSyncModule() { }

    /** เรียกจาก mixin ตอน script ของเราเรียก ping (การส่งซ้ำไม่ผ่านทางนี้ จึงไม่วนลูป) */
    public static void capture(Avatar owner, int id, byte[] data) {
        if (owner.luaRuntime == null) return;
        String name = owner.luaRuntime.ping.getName(id);
        if (name == null || !name.startsWith(FiguraSyncSettings.PING_PREFIX)) return;
        MEMORY.remember(owner, id, data);
        log("remembered " + name + " (" + data.length + " bytes)");
    }

    /** เรียกจาก mixin ตอน avatar ถูกถอด (reload, เปลี่ยน avatar, ออกจากเกม) */
    public static void avatarRemoved(Avatar avatar) {
        if (MEMORY.forget(avatar)) {
            SCHEDULER.reset();
            log("avatar removed, memory cleared");
        }
    }

    public static void clientTick(Minecraft mc) {
        ClientPacketListener connection = mc.getConnection();
        if (connection != lastConnection) {
            // เคยต่ออยู่แล้วหลุด/ย้ายเซิร์ฟ ให้ล้าง; การต่อครั้งแรกไม่ล้าง ping ที่ script เพิ่งส่ง
            if (lastConnection != null) MEMORY.clear();
            JOINS.reset();
            SCHEDULER.reset();
            lastConnection = connection;
        }
        if (connection == null || mc.player == null) return;
        if (!CraftOpsConfig.get().figura.resyncPings) return;

        ticks++;
        if (JOINS.update(connection.getOnlinePlayerIds(), mc.player.getUUID(), ticks) && !MEMORY.isEmpty()) {
            SCHEDULER.playerJoined(ticks);
            log("new player, replay scheduled");
        }

        Integer id = SCHEDULER.poll(ticks, MEMORY.ids(), canSend());
        if (id == null) return;
        byte[] data = MEMORY.data(id);
        if (data != null) {
            // sync = false: backend ส่งให้คนอื่นอย่างเดียว ไม่สะท้อนกลับมารันซ้ำที่เรา
            NetworkStuff.sendPing(id, false, data);
            log("replayed ping id=" + id);
        }
    }

    /** เงื่อนไขเดียวกับที่ NetworkStuff.sendPing ใช้ทิ้ง ping เงียบ ๆ บวกการเผื่อ rate limit */
    private static boolean canSend() {
        return NetworkStuff.isConnected() && AvatarManager.localUploaded && !AvatarManager.panic
                && NetworkStuff.pingsSent < FiguraSyncSettings.MAX_RECENT_PINGS;
    }

    private static void log(String message) {
        if (CraftOpsConfig.get().debug.figuraSync) {
            System.out.println("[CrafOps figura] " + message);
        }
    }
}
