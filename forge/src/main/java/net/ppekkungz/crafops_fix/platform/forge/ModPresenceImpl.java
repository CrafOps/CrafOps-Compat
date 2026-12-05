package net.ppekkungz.crafops_fix.platform.forge;

import net.minecraftforge.fml.loading.FMLLoader;

public final class ModPresenceImpl {
    private ModPresenceImpl() { }

    /** ใช้รายชื่อมอดช่วง loading ได้ตั้งแต่ก่อน ModList พร้อม */
    public static boolean isLoaded(String modId) {
        return FMLLoader.getLoadingModList().getModFileById(modId) != null;
    }
}
