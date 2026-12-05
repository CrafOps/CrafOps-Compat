package net.ppekkungz.crafops_fix.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.platform.ModPresence;

/** Forge ไม่ยอมให้ mod id มีขีดกลาง จึงใช้ crafops_compat */
@Mod(CrafopsCompatForge.MOD_ID)
public class CrafopsCompatForge {
    public static final String MOD_ID = "crafops_compat";

    public CrafopsCompatForge() {
        CraftOpsConfig.get();
        if (ModPresence.isLoaded("emotecraft")) {
            ForgeSyncNetwork.register();
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CrafopsCompatForgeClient.init());
    }
}
