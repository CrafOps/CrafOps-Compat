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
     * ไฟล์ที่ไม่เปลี่ยนจะไม่ถูกอ่านซ้ำ ทำให้เปิดหน้า emote เร็วขึ้นมาก
     */
    private static final Map<Path, Cached> CACHE = new HashMap<>();

    private record Cached(String stamp, List<KeyframeAnimation> animations) { }

    private static Path norm(Path p) { return p.toAbsolutePath().normalize(); }

    public static boolean isRoot(File dir) {
        return norm(dir.toPath()).equals(norm(EmoteInstance.instance.getExternalEmoteDir().toPath()));
    }

    public static void loadSubfolders(UUIDMap<KeyframeAnimation> out, File rootDir) {
        Path root = norm(rootDir.toPath());
        List<Path> files;
        try (Stream<Path> s = Files.walk(root, MAX_DEPTH + 1)) {
            files = s.filter(Files::isRegularFile).filter(p -> {
                Path rel = root.relativize(p);
                return rel.getNameCount() >= 2 && !rel.getName(0).toString().equalsIgnoreCase("server");
            }).sorted().collect(Collectors.toList());
        } catch (IOException | UncheckedIOException e) {
            EmoteInstance.instance.getLogger().log(Level.WARNING, "Can't scan emote subfolders: " + e.getMessage(), true);
            return;
        }
        boolean quark = EmoteInstance.config.enableQuark.get();
        String bin = "." + AnimationFormat.BINARY.getExtension();

        Set<Path> seen = new HashSet<>();
        for (Path p : files) {
            String n = p.getFileName().toString().toLowerCase();
            if (n.endsWith(".json") || n.endsWith(bin) || (quark && n.endsWith(".emote"))) {
                seen.add(p);
                load(out, root, p);
            }
        }
        // ลบแคชของไฟล์ที่ถูกลบหรือย้ายไปแล้ว
        CACHE.keySet().removeIf(p -> !seen.contains(p));

        EmoteInstance.instance.getLogger().log(Level.INFO,
                "[EmoteFolders] scanned " + files.size() + " files in subfolders", true);
    }

    private static void load(UUIDMap<KeyframeAnimation> out, Path root, Path p) {
        Path rel = root.relativize(p);
        StringJoiner folder = new StringJoiner("/");
        for (int i = 0; i < rel.getNameCount() - 1; i++) folder.add(rel.getName(i).toString());
        String fileName = p.getFileName().toString();
        String base = fileName.substring(0, fileName.lastIndexOf('.'));
        Path icon = p.resolveSibling(base + ".png");
        Path song = p.resolveSibling(base + ".nbs");

        List<KeyframeAnimation> list;
        try {
            String stamp = stampOf(p, icon, song);
            Cached cached = CACHE.get(p);
            if (cached != null && cached.stamp().equals(stamp)) {
                list = cached.animations();
            } else {
                list = parse(p, fileName, icon, song);
                CACHE.put(p, new Cached(stamp, list));
            }
        } catch (Exception e) {
            EmoteInstance.instance.getLogger().log(Level.WARNING, "Error while importing external emote: " + p + ": " + e.getMessage(), true);
            return;
        }

        out.addAll(list);
        for (KeyframeAnimation a : list) FolderRegistry.put(a.getUuid(), folder.toString());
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
