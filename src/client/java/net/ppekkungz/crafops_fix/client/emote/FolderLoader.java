package net.ppekkungz.crafops_fix.client.emote;

import dev.kosmx.playerAnim.core.data.AnimationFormat;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.opennbs.NBSFileUtils;
import dev.kosmx.playerAnim.core.util.MathHelper;
import dev.kosmx.playerAnim.core.util.UUIDMap;
import io.github.kosmx.emotes.executor.EmoteInstance;
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.EnumSet;
import java.util.List;
import java.util.StringJoiner;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class FolderLoader {
    public static final int MAX_DEPTH = 3;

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
        for (Path p : files) {
            String n = p.getFileName().toString().toLowerCase();
            if (n.endsWith(".json") || n.endsWith(bin) || (quark && n.endsWith(".emote"))) load(out, root, p);
        }
        EmoteInstance.instance.getLogger().log(Level.INFO,
                "[EmoteFolders] scanned " + files.size() + " files in subfolders", true);
    }

    private static void load(UUIDMap<KeyframeAnimation> out, Path root, Path p) {
        Path rel = root.relativize(p);
        StringJoiner folder = new StringJoiner("/");
        for (int i = 0; i < rel.getNameCount() - 1; i++) folder.add(rel.getName(i).toString());
        String fileName = p.getFileName().toString();
        String base = fileName.substring(0, fileName.lastIndexOf('.'));
        try {
            List<KeyframeAnimation> list;
            try (InputStream in = Files.newInputStream(p)) { list = UniversalEmoteSerializer.readData(in, fileName); }

            Path icon = p.resolveSibling(base + ".png");
            if (Files.isRegularFile(icon)) {
                for (KeyframeAnimation a : list) {
                    try (InputStream in = Files.newInputStream(icon)) { a.extraData.put("iconData", MathHelper.readFromIStream(in)); }
                }
            }
            Path song = p.resolveSibling(base + ".nbs");
            if (Files.isRegularFile(song) && list.size() == 1) {
                try (DataInputStream d = new DataInputStream(Files.newInputStream(song))) {
                    list.get(0).extraData.put("song", NBSFileUtils.read(d));
                } catch (IOException e) {
                    EmoteInstance.instance.getLogger().log(Level.WARNING, "Error while reading song: " + e.getMessage(), true);
                }
            }
            out.addAll(list);
            for (KeyframeAnimation a : list) FolderRegistry.put(a.getUuid(), folder.toString());
        } catch (Exception e) {
            EmoteInstance.instance.getLogger().log(Level.WARNING, "Error while importing external emote: " + p + ": " + e.getMessage(), true);
        }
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