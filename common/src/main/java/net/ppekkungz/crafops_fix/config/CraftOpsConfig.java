package net.ppekkungz.crafops_fix.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.ppekkungz.crafops_fix.platform.CraftOpsPlatform;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Config รวมของทั้งมอด เก็บในไฟล์เดียว config/crafops_compat.json
 * แต่ละโมดูลมี section ของตัวเอง (ตอนนี้มีแค่ emote) เพิ่มโมดูลใหม่ได้โดยเพิ่ม field ใหม่ที่นี่
 */
public final class CraftOpsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = CraftOpsPlatform.configDir().resolve("crafops_compat.json");

    private static CraftOpsConfig instance;

    public EmoteSection emote = new EmoteSection();

    public DebugSection debug = new DebugSection();

    public FiguraSection figura = new FiguraSection();

    public static final class FiguraSection {
        /** ส่ง ping ชื่อ sync_ ของ avatar ตัวเองซ้ำเมื่อมีผู้เล่นเข้ามาใหม่ */
        public boolean resyncPings = true;
    }

    /** log สำหรับดีบัก ปิดไว้เป็นค่าเริ่มต้น เปิดได้เฉพาะตอนต้องการตรวจปัญหา */
    public static final class DebugSection {
        /** พิมพ์ log การซิงก์ฝั่ง client (เครื่องที่กดซิงก์) */
        public boolean syncClient = false;
        /** พิมพ์ log การซิงก์ฝั่ง server (เครื่องที่เป็น host / เซิร์ฟเวอร์) */
        public boolean syncServer = false;
        /** พิมพ์เวลาที่ใช้โหลด emote ตอนเปิดหน้า emote */
        public boolean timing = false;
        /** พิมพ์การจำและส่งซ้ำ ping ของ Figura */
        public boolean figuraSync = false;
    }

    public static final class EmoteSection {
        /** เปิดการแยกโฟลเดอร์ของ emote ภายนอก */
        public boolean foldersEnabled = true;
        /** จำนวนหน้าของ emote wheel (1-70) */
        public int fastMenuPages = 10;
        /** จำนวน emote ที่โหลดต่อครั้งในหน้ารายการ (ยิ่งมากยิ่งหนัก) */
        public int cachePageSize = 20;
        /** ระยะ (บล็อก) สูงสุดที่ใช้ sync emote กับผู้เล่นใกล้เคียง */
        public int syncDistance = 10;
        /** ระยะ (บล็อก) สูงสุดที่จะเห็น emote ของผู้เล่นอื่น */
        public double renderDistance = 32.0;
    }

    /** คืนค่า config ปัจจุบัน ถ้ายังไม่โหลดจะโหลดจากไฟล์ก่อน */
    public static synchronized CraftOpsConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    /** โหลดจากไฟล์ ถ้าไม่มีไฟล์จะสร้างไฟล์ค่าเริ่มต้นให้ */
    public static synchronized CraftOpsConfig load() {
        CraftOpsConfig loaded = null;
        if (Files.exists(FILE)) {
            try {
                String json = Files.readString(FILE, StandardCharsets.UTF_8);
                loaded = GSON.fromJson(json, CraftOpsConfig.class);
            } catch (IOException | JsonParseException e) {
                // ไฟล์เสีย: ใช้ค่าเริ่มต้นในหน่วยความจำ แต่ไม่เขียนทับไฟล์เดิม เพื่อให้ผู้ใช้แก้เองได้
                System.err.println("[CrafOps] Can't read " + FILE + ", using defaults: " + e.getMessage());
                instance = new CraftOpsConfig();
                return instance;
            }
        }

        instance = loaded != null ? loaded : new CraftOpsConfig();
        if (instance.emote == null) {
            instance.emote = new EmoteSection();
        }
        if (instance.debug == null) {
            instance.debug = new DebugSection();
        }
        if (instance.figura == null) {
            instance.figura = new FiguraSection();
        }
        instance.sanitize();
        instance.save();
        return instance;
    }

    /** บันทึกค่าปัจจุบันลงไฟล์ */
    public synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[CrafOps] Can't save config " + FILE + ": " + e.getMessage());
        }
    }

    /** ปรับค่าที่หลุดช่วงให้อยู่ในช่วงที่ใช้งานได้ */
    private void sanitize() {
        emote.fastMenuPages = clamp(emote.fastMenuPages, 1, 50);
        emote.cachePageSize = clamp(emote.cachePageSize, 1, 200);
        emote.syncDistance = clamp(emote.syncDistance, 1, 256);
        emote.renderDistance = Math.max(1.0, Math.min(emote.renderDistance, 128.0));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }
}
