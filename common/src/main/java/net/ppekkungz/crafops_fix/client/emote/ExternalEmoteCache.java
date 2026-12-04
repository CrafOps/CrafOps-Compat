package net.ppekkungz.crafops_fix.client.emote;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * แคช emote ของไฟล์ในโฟลเดอร์หลักที่ EmoteCraft อ่านใหม่ทุกครั้งที่เปิดหน้า emote
 * key = path ของไฟล์, ค่า = stamp (เวลาแก้ไข+ขนาด) กับผลการอ่าน ไฟล์ที่ไม่เปลี่ยนจะไม่ถูกอ่านซ้ำ
 */
public final class ExternalEmoteCache {
    private record Entry(String stamp, List<KeyframeAnimation> animations) { }

    private static final Map<String, Entry> CACHE = new HashMap<>();

    private ExternalEmoteCache() { }

    /** คืน list ใหม่ทุกครั้ง (ไม่คืน list ที่เก็บไว้) หรือ null ถ้าไม่มีแคชที่ใช้ได้ */
    public static synchronized List<KeyframeAnimation> get(File file) {
        try {
            Entry entry = CACHE.get(file.getAbsolutePath());
            if (entry != null && entry.stamp().equals(stampOf(file))) {
                return new ArrayList<>(entry.animations());
            }
        } catch (IOException ignored) {
            // อ่านสถานะไฟล์ไม่ได้ ให้ไปอ่านไฟล์จริงแทน
        }
        return null;
    }

    public static synchronized void put(File file, List<KeyframeAnimation> animations) {
        try {
            CACHE.put(file.getAbsolutePath(), new Entry(stampOf(file), new ArrayList<>(animations)));
        } catch (IOException ignored) {
            // ไม่เก็บแคชถ้าอ่านสถานะไฟล์ไม่ได้
        }
    }

    private static String stampOf(File file) throws IOException {
        Path p = file.toPath();
        return Files.getLastModifiedTime(p).toMillis() + ":" + Files.size(p);
    }
}
