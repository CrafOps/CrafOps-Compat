package net.ppekkungz.crafops_fix.client.mixin.compat.figura;

import net.ppekkungz.crafops_fix.client.figura.FiguraSyncModule;
import org.figuramc.figura.avatar.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Avatar.clean ถูกเรียกทุกครั้งที่ avatar ถูกถอด (UserData.clear: reload, เปลี่ยน, ล้างทั้งหมด) */
@Mixin(value = Avatar.class, remap = false)
public abstract class AvatarMixin {
    @Inject(method = "clean", at = @At("HEAD"), require = 0)
    private void craftops$forgetPings(CallbackInfo ci) {
        FiguraSyncModule.avatarRemoved((Avatar) (Object) this);
    }
}
