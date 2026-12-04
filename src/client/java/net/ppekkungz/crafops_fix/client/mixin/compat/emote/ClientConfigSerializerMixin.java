package net.ppekkungz.crafops_fix.client.mixin.compat.emote;

import io.github.kosmx.emotes.main.config.ClientConfig;
import io.github.kosmx.emotes.main.config.ClientConfigSerializer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({ClientConfigSerializer.class})
public class ClientConfigSerializerMixin {
    @ModifyConstant(method = {"fastMenuSerializer"}, constant = {@Constant(intValue = 10)}, remap = false)
    private int fastMenuSerializer(int original, ClientConfig config) {
        // ไม่เกินขนาด array จริงของ config ที่กำลังบันทึก
        return Math.min(CraftOpsConfig.get().emote.fastMenuPages, config.fastMenuEmotes.length);
    }

    @ModifyConstant(method = {"fastMenuDeserializer"}, constant = {@Constant(intValue = 10)}, remap = false)
    private int fastMenuDeserializer(int original) {
        return CraftOpsConfig.get().emote.fastMenuPages;
    }
}
