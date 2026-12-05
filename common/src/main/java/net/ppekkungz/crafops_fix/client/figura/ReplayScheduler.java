package net.ppekkungz.crafops_fix.client.figura;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;

/** กำหนดเวลาส่งซ้ำ: debounce มีเพดาน แล้วทยอยส่งทีละตัว หนึ่งรอบต่อการเข้าใหม่หนึ่งชุด */
public final class ReplayScheduler {
    private final Deque<Integer> queue = new ArrayDeque<>();
    private long firstJoin = -1;
    private long due = -1;
    private long nextSend = 0;

    public void reset() {
        queue.clear();
        firstJoin = -1;
        due = -1;
        nextSend = 0;
    }

    public void playerJoined(long now) {
        if (due < 0) firstJoin = now;
        due = Math.min(now + FiguraSyncSettings.QUIET_TICKS, firstJoin + FiguraSyncSettings.MAX_WAIT_TICKS);
    }

    /** คืน id ของ ping ที่ต้องส่งใน tick นี้ หรือ null */
    public Integer poll(long now, Collection<Integer> remembered, boolean canSend) {
        if (due >= 0 && now >= due) {
            // เริ่มรอบใหม่ด้วย ping ทั้งหมด ผู้เล่นใหม่จะได้ครบแม้รอบก่อนยังส่งไม่หมด
            queue.clear();
            queue.addAll(remembered);
            due = -1;
        }
        if (queue.isEmpty() || !canSend || now < nextSend) return null;
        nextSend = now + FiguraSyncSettings.SPACING_TICKS;
        return queue.poll();
    }
}
