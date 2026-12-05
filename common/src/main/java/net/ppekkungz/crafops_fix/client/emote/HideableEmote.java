package net.ppekkungz.crafops_fix.client.emote;

/** เพิ่มเข้าไปใน animation ของ playerAnimator ด้วย mixin: ซ่อนท่าทางโดยที่ animation ยังเดินต่อ */
public interface HideableEmote {
    void craftops$setHidden(boolean hidden);
}
