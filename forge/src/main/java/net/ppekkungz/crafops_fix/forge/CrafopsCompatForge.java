package net.ppekkungz.crafops_fix.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.ppekkungz.crafops_fix.client.emote.EmoteModule;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;

/** Forge ไม่ยอมให้ mod id มีขีดกลาง จึงใช้ crafops_compat */
@Mod(CrafopsCompatForge.MOD_ID)
public class CrafopsCompatForge {
    public static final String MOD_ID = "crafops_compat";

    public CrafopsCompatForge() {
        CraftOpsConfig.get();
        ForgeSyncNetwork.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EmoteModule.init());
    }
}
