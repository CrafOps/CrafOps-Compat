package net.ppekkungz.crafops_fix.client.figura;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** หาผู้เล่นใหม่จากรายชื่อใน player list */
public final class JoinDetector {
    private final Set<UUID> known = new HashSet<>();
    private long settleUntil = -1;

    public void reset() {
        known.clear();
        settleUntil = -1;
    }

    /** คืน true ถ้ารอบนี้มีผู้เล่นจริง (ไม่ใช่ตัวเอง) โผล่มาใหม่หลังพ้นช่วงตั้งต้น */
    public boolean update(Collection<UUID> online, UUID self, long now) {
        if (settleUntil < 0) settleUntil = now + FiguraSyncSettings.SETTLE_TICKS;
        boolean newcomer = false;
        for (UUID id : online) {
            // UUID version 2 คือ NPC ของปลั๊กอินอย่าง Citizens ไม่ใช่ผู้ชมจริง
            if (!id.equals(self) && id.version() != 2 && !known.contains(id)) {
                newcomer = true;
                break;
            }
        }
        known.clear();
        known.addAll(online);
        return newcomer && now >= settleUntil;
    }
}
