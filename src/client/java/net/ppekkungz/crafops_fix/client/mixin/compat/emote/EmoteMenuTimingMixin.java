package net.ppekkungz.crafops_fix.client.mixin.compat.emote;

import io.github.kosmx.emotes.main.screen.EmoteMenu;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** วัดเวลาทั้งหมดที่ใช้สร้างหน้า emote (รวมการโหลด emote ของ EmoteCraft) เมื่อเปิด debug.timing */
@Mixin(value = EmoteMenu.class, remap = false)
public abstract class EmoteMenuTimingMixin {
    // HEAD ของ constructor ทำงานก่อน super() จึงต้องเป็น static
    private static long craftops$startNanos;

    @Inject(method = "<init>", at = @At("HEAD"))
    private static void craftops$menuStart(CallbackInfo ci) {
        craftops$startNanos = System.nanoTime();
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void craftops$menuEnd(CallbackInfo ci) {
        if (CraftOpsConfig.get().debug.timing) {
            System.out.println("[CrafOps timing] EmoteMenu constructor total="
                    + (System.nanoTime() - craftops$startNanos) / 1_000_000L + "ms");
        }
    }
}
