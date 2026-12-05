package net.ppekkungz.crafops_fix.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

/** แยกจาก CraftOpsPlatform เพราะ mixin plugin เรียกก่อนคลาสของ Minecraft จะพร้อม */
public final class ModPresence {
    private ModPresence() { }

    @ExpectPlatform
    public static boolean isLoaded(String modId) {
        throw new AssertionError();
    }
}
