package net.ppekkungz.crafops_fix.client.figura;

/** ค่าที่ปรับได้ของการส่ง ping ซ้ำ หน่วยเวลาเป็น tick (20 tick = 1 วินาที) */
public final class FiguraSyncSettings {
    /** จำและส่งซ้ำเฉพาะ ping ที่ชื่อขึ้นต้นด้วยคำนี้ */
    public static final String PING_PREFIX = "sync_";
    /** ช่วงหลังเข้าเซิร์ฟที่รายชื่อผู้เล่นถือเป็นชุดตั้งต้น ไม่นับเป็นคนใหม่ */
    public static final int SETTLE_TICKS = 100;
    /** รอหลังมีคนเข้าใหม่ (ถ้ามีคนเข้าเพิ่มจะเริ่มนับใหม่) */
    public static final int QUIET_TICKS = 100;
    /** รอรวมไม่เกินค่านี้นับจากคนแรกที่เข้า */
    public static final int MAX_WAIT_TICKS = 300;
    /** ระยะห่างระหว่าง ping แต่ละตัว */
    public static final int SPACING_TICKS = 20;
    /**
     * ถ้าใน 1 วินาทีล่าสุด Figura ส่ง ping ไปแล้วถึงจำนวนนี้ (รวมของ script เอง) จะรอก่อน
     * ฝั่ง client ของ Figura ไม่มีตัวเลข rate limit (backend เป็นคนกำหนด) จึงเผื่อไว้ต่ำ ๆ
     */
    public static final int MAX_RECENT_PINGS = 4;

    private FiguraSyncSettings() { }
}
