package net.ppekkungz.crafops_fix.client.mixin.compat.emote;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.ppekkungz.crafops_fix.client.emote.HideableEmote;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * ซ่อนด้วยการคืนค่าท่าเดิมของโมเดล ไม่แตะ isActive เพราะ playerAnimator จะหยุด tick
 * layer ที่ไม่ active ทำให้ emote ค้างและหลุดจังหวะกับเจ้าของ
 */
@Mixin(value = KeyframeAnimationPlayer.class, remap = false)
public abstract class KeyframePlayerMixin implements HideableEmote {
    @Unique private boolean craftops$hidden;

    @Override
    public void craftops$setHidden(boolean hidden) {
        craftops$hidden = hidden;
    }

    @Inject(method = "get3DTransform", at = @At("HEAD"), cancellable = true)
    private void craftops$hideWhenFar(String modelName, TransformType type, float tickDelta, Vec3f original,
                                      CallbackInfoReturnable<Vec3f> cir) {
        if (craftops$hidden) {
            cir.setReturnValue(original);
        }
    }
}
