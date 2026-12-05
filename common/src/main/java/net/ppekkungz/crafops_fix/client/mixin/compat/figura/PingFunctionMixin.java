package net.ppekkungz.crafops_fix.client.mixin.compat.figura;

import net.ppekkungz.crafops_fix.client.figura.FiguraSyncModule;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.api.ping.PingFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * PingFunction.invoke คือจุดเดียวที่ script เรียก ping: ผ่านการเช็ก isHost แล้ว, มี id กับ avatar เจ้าของ
 * และ arguments ถูกแปลงเป็น byte[] แล้ว เราแค่อ่านค่าที่ส่งเข้า NetworkStuff.sendPing โดยไม่แก้
 */
@Mixin(value = PingFunction.class, remap = false)
public abstract class PingFunctionMixin {
    @Shadow @Final private int id;
    @Shadow @Final private Avatar owner;

    @ModifyArg(method = "invoke",
            at = @At(value = "INVOKE", target = "Lorg/figuramc/figura/backend2/NetworkStuff;sendPing(IZ[B)V"),
            index = 2, require = 0)
    private byte[] craftops$rememberPing(byte[] data) {
        FiguraSyncModule.capture(owner, id, data);
        return data;
    }
}
