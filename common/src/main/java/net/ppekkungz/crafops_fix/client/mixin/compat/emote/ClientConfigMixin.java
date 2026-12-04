package net.ppekkungz.crafops_fix.client.mixin.compat.emote;

import io.github.kosmx.emotes.main.config.ClientConfig;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({ClientConfig.class})
public class ClientConfigMixin {
    @ModifyConstant(method = {"<init>"}, constant = {@Constant(intValue = 10, ordinal = 0)}, remap = false)
    private int fastMenuPages(int original) {
        return CraftOpsConfig.get().emote.fastMenuPages;
    }
}
