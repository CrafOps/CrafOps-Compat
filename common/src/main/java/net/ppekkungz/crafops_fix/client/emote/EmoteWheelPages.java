package net.ppekkungz.crafops_fix.client.emote;

import io.github.kosmx.emotes.executor.EmoteInstance;
import io.github.kosmx.emotes.main.config.ClientConfig;
import io.github.kosmx.emotes.main.screen.widget.ModernChooseWheel;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;

import java.util.Arrays;
import java.util.UUID;

/**
 * จำนวนหน้าของ emote wheel: EmoteCraft สร้าง array ของหน้าไว้ครั้งเดียวตอนเปิดเกม
 * ถ้าเปลี่ยนจำนวนหน้าระหว่างเล่นต้องขยาย array ตาม ไม่อย่างนั้นการเลื่อนหน้าจะ crash
 */
public final class EmoteWheelPages {
    private static final int SLOTS_PER_PAGE = 8;

    private EmoteWheelPages() { }

    /** นำจำนวนหน้าจาก config ไปใช้ทันที ขยายอย่างเดียว ไม่ตัดหน้าเก่าทิ้ง เพื่อไม่ให้ emote ที่ตั้งไว้หาย */
    public static void apply() {
        int pages = CraftOpsConfig.get().emote.fastMenuPages;
        if (EmoteInstance.config instanceof ClientConfig config) {
            UUID[][] old = config.fastMenuEmotes;
            if (old.length < pages) {
                UUID[][] grown = Arrays.copyOf(old, pages);
                for (int i = old.length; i < pages; i++) grown[i] = new UUID[SLOTS_PER_PAGE];
                config.fastMenuEmotes = grown;
            }
        }
        ModernChooseWheel.fastMenuPage = Math.min(ModernChooseWheel.fastMenuPage, lastPage());
    }

    /** index หน้าสุดท้ายที่เปิดได้ ไม่เกินขนาด array จริง */
    public static int lastPage() {
        int pages = CraftOpsConfig.get().emote.fastMenuPages;
        if (EmoteInstance.config instanceof ClientConfig config) {
            pages = Math.min(pages, config.fastMenuEmotes.length);
        }
        return pages - 1;
    }
}
