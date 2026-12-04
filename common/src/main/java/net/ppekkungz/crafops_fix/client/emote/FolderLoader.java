package net.ppekkungz.crafops_fix.client.emote;

import dev.kosmx.playerAnim.core.data.AnimationFormat;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.opennbs.NBSFileUtils;
import dev.kosmx.playerAnim.core.util.MathHelper;
import dev.kosmx.playerAnim.core.util.UUIDMap;
import io.github.kosmx.emotes.executor.EmoteInstance;
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class FolderLoader {
    public static final int MAX_DEPTH = 3;

    /**
     * EmoteMenu โหลด emote ใหม่ทุกครั้งที่เปิดหน้า emote จึงแคชผลการอ่านไว้
     * key = path ของไฟล์, ค่า = stamp (เวลาแก้ไข+ขนาด ของไฟล์ json/icon/nbs) กับ animation ที่อ่านได้
     */
    private static final Map<Path, Cached> CACHE = new HashMap<>();

    private record Cached(String stamp, List<KeyframeAnimation> animations) { }

    /** emote หนึ่งไฟล์พร้อมโฟลเดอร์ที่อยู่ */
    private record Loaded(String folder, List<KeyframeAnimation> animations) { }

    /**
     * ผลการสแกนล่าสุด ใช้ซ้ำได้ตราบที่ตัวเฝ้าดูไม่รายงานว่ามีการเปลี่ยนแปลง
     * ทำให้การเปิดหน้า emote ไม่ต้องแตะ filesystem ทุกไฟล์ทุกครั้ง
     */
    private static List<Loaded> lastLoaded = List.of();
    private static volatile boolean dirty = true;
    private static WatchService watchService;
    private static Path watchedRoot;

    private static Path norm(Path p) { return p.toAbsolutePath().normalize(); }

    public static boolean isRoot(File dir) {
        return norm(dir.toPath()).equals(norm(EmoteInstance.instance.getExternalEmoteDir().toPath()));
    }

    public static synchronized void loadSubfolders(UUIDMap<KeyframeAnimation> out, File rootDir) {
        Path root = norm(rootDir.toPath());
        ensureWatching(root);

        // ถ้าตัวเฝ้าดูทำงานอยู่และไม่มีการเปลี่ยนแปลง ใช้ผลเดิมได้เลย
        if (!dirty && watchService != null) {
            for (Loaded l : lastLoaded) apply(out, l);
            return;
        }

        // ตั้ง dirty ก่อนสแกน เพื่อให้การเปลี่ยนแปลงที่เกิดระหว่างสแกนยังถูกนับรอบถัดไป
        dirty = false;

        List<Path> files;
        try (Stream<Path> s = Files.walk(root, MAX_DEPTH + 1)) {
            files = s.filter(Files::isRegularFile).filter(p -> {
                Path rel = root.relativize(p);
                return rel.getNameCount() >= 2 && !rel.getName(0).toString().equalsIgnoreCase("server");
            }).sorted().collect(Collectors.toList());
        } catch (IOException | UncheckedIOException e) {
            dirty = true;
            EmoteInstance.instance.getLogger().log(Level.WARNING, "Can't scan emote subfolders: " + e.getMessage(), true);
            return;
        }
        boolean quark = EmoteInstance.config.enableQuark.get();
        String bin = "." + AnimationFormat.BINARY.getExtension();

        Set<Path> seen = new HashSet<>();
        List<Loaded> result = new ArrayList<>();
        for (Path p : files) {
            String n = p.getFileName().toString().toLowerCase();
            if (n.endsWith(".json") || n.endsWith(bin) || (quark && n.endsWith(".emote"))) {
                seen.add(p);
                Loaded l = load(root, p);
                if (l != null) result.add(l);
            }
        }
        // ลบแคชของไฟล์ที่ถูกลบหรือย้ายไปแล้ว
        CACHE.keySet().removeIf(p -> !seen.contains(p));

        lastLoaded = result;
        for (Loaded l : result) apply(out, l);

        EmoteInstance.instance.getLogger().log(Level.INFO,
                "[EmoteFolders] scanned " + files.size() + " files in subfolders", true);
    }

    private static void apply(UUIDMap<KeyframeAnimation> out, Loaded l) {
        out.addAll(l.animations());
        for (KeyframeAnimation a : l.animations()) FolderRegistry.put(a.getUuid(), l.folder());
    }

    /** คืน null ถ้าอ่านไฟล์ไม่ได้ (จะไม่ถูกลองใหม่จนกว่าจะมีการเปลี่ยนแปลงรอบถัดไป) */
    private static Loaded load(Path root, Path p) {
        Path rel = root.relativize(p);
        StringJoiner folder = new StringJoiner("/");
        for (int i = 0; i < rel.getNameCount() - 1; i++) folder.add(rel.getName(i).toString());
        String fileName = p.getFileName().toString();
        String base = fileName.substring(0, fileName.lastIndexOf('.'));
        Path icon = p.resolveSibling(base + ".png");
        Path song = p.resolveSibling(base + ".nbs");

        try {
            String stamp = stampOf(p, icon, song);
            Cached cached = CACHE.get(p);
            List<KeyframeAnimation> list;
            if (cached != null && cached.stamp().equals(stamp)) {
                list = cached.animations();
            } else {
                list = parse(p, fileName, icon, song);
                CACHE.put(p, new Cached(stamp, list));
            }
            return new Loaded(folder.toString(), list);
        } catch (Exception e) {
            EmoteInstance.instance.getLogger().log(Level.WARNING, "Error while importing external emote: " + p + ": " + e.getMessage(), true);
            return null;
        }
    }

    /** อ่านไฟล์ emote จริง ไอคอนจะถูก decode ครั้งเดียวต่อไฟล์ แทนการ decode ซ้ำทุก animation */
    private static List<KeyframeAnimation> parse(Path p, String fileName, Path icon, Path song) throws IOException {
        List<KeyframeAnimation> list;
        try (InputStream in = Files.newInputStream(p)) {
            list = UniversalEmoteSerializer.readData(in, fileName);
        }

        if (Files.isRegularFile(icon)) {
            ByteBuffer iconData;
            try (InputStream in = Files.newInputStream(icon)) {
                iconData = MathHelper.readFromIStream(in);
            }
            for (KeyframeAnimation a : list) a.extraData.put("iconData", iconData.duplicate());
        }

        if (Files.isRegularFile(song) && list.size() == 1) {
            try (DataInputStream d = new DataInputStream(Files.newInputStream(song))) {
                list.get(0).extraData.put("song", NBSFileUtils.read(d));
            } catch (IOException e) {
                EmoteInstance.instance.getLogger().log(Level.WARNING, "Error while reading song: " + e.getMessage(), true);
            }
        }
        return list;
    }

    /** ลายเซ็นของไฟล์: ถ้าเวลาแก้ไขหรือขนาดเปลี่ยน จะถือว่าต้องอ่านใหม่ */
    private static String stampOf(Path... files) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Path f : files) {
            if (Files.isRegularFile(f)) {
                sb.append(Files.getLastModifiedTime(f).toMillis()).append(':').append(Files.size(f));
            } else {
                sb.append('-');
            }
            sb.append('|');
        }
        return sb.toString();
    }

    /** เริ่มเฝ้าดูโฟลเดอร์ emote ถ้า root เปลี่ยนหรือยังไม่เคยเริ่ม */
    private static void ensureWatching(Path root) {
        if (watchService != null && root.equals(watchedRoot)) return;
        closeWatcher();
        dirty = true;
        try {
            WatchService ws = root.getFileSystem().newWatchService();
            registerTree(ws, root);
            watchService = ws;
            watchedRoot = root;
            Thread t = new Thread(() -> pump(ws), "CrafOps-EmoteWatch");
            t.setDaemon(true);
            t.start();
        } catch (IOException e) {
            // ไม่มีตัวเฝ้าดู: ระบบจะสแกนทุกครั้งเหมือนเดิม (เพราะ watchService เป็น null)
            System.err.println("[CrafOps] Can't watch emote folder, rescanning every time: " + e.getMessage());
        }
    }

    private static void closeWatcher() {
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException ignored) { }
            watchService = null;
            watchedRoot = null;
        }
    }

    /** รับ event แล้วตั้ง dirty; ถ้ามีโฟลเดอร์ย่อยใหม่ก็เพิ่มเข้าไปเฝ้าดูด้วย */
    private static void pump(WatchService ws) {
        try {
            while (true) {
                WatchKey key = ws.take();
                Path dir = (Path) key.watchable();
                for (WatchEvent<?> ev : key.pollEvents()) {
                    dirty = true;
                    if (ev.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path child = dir.resolve((Path) ev.context());
                        if (Files.isDirectory(child)) {
                            try {
                                registerTree(ws, child);
                            } catch (IOException ignored) {
                                // โฟลเดอร์หายไปแล้ว ข้ามไป
                            }
                        }
                    }
                }
                key.reset();
            }
        } catch (InterruptedException | ClosedWatchServiceException ignored) {
            // ปิดตัวเฝ้าดูแล้ว จบการทำงาน
        }
    }

    private static void registerTree(WatchService ws, Path start) throws IOException {
        Files.walkFileTree(start, EnumSet.noneOf(FileVisitOption.class), MAX_DEPTH, new SimpleFileVisitor<Path>() {
            @Override public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes a) {
                try {
                    dir.register(ws, StandardWatchEventKinds.ENTRY_CREATE,
                            StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
                } catch (IOException ignored) {
                    // โฟลเดอร์หายไประหว่างทาง ข้ามไป
                }
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static void watch(Path root, WatchService ws) {
        try {
            Files.walkFileTree(root, EnumSet.noneOf(FileVisitOption.class), MAX_DEPTH, new SimpleFileVisitor<Path>() {
                @Override public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes a) throws IOException {
                    if (!dir.equals(root)) {
                        dir.register(ws, StandardWatchEventKinds.ENTRY_CREATE,
                                StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ignored) { }
    }
}
