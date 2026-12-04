package net.ppekkungz.crafops_fix.client.emote;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class FolderRegistry {
    private static final Map<UUID, String> MAP = new ConcurrentHashMap<>();
    public static void clear() { MAP.clear(); }
    public static void put(UUID id, String folder) { MAP.put(id, folder); }
    public static String folderOf(UUID id) { return MAP.getOrDefault(id, ""); }
}