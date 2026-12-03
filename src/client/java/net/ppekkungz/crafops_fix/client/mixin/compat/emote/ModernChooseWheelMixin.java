package net.ppekkungz.crafops_fix.client.mixin.compat.emote;

import io.github.kosmx.emotes.executor.EmoteInstance;
import io.github.kosmx.emotes.executor.dataTypes.Text;
import io.github.kosmx.emotes.main.screen.widget.AbstractFastChooseWidget;
import io.github.kosmx.emotes.main.screen.widget.ModernChooseWheel;
import net.minecraft.client.Minecraft;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.client.emote.FiveMEmoteSync;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModernChooseWheel.class, remap = false)
public abstract class ModernChooseWheelMixin<MATRIX, WIDGET> {
    private static final String SYNC_TEXT = "Sync Emote";
    private static final int SYNC_TEXT_COLOR = 16755200;

    @Shadow @Final
    private AbstractFastChooseWidget<MATRIX, WIDGET> widget;

    // ค่า 9 เดิมคือ index หน้าสุดท้ายของ wheel (pages - 1)
    @ModifyConstant(method = {"mouseClicked"}, constant = {@Constant(intValue = 9)}, remap = false)
    private int craftops$mouseClickedMaxPage(int original) {
        return CraftOpsConfig.get().emote.fastMenuPages - 1;
    }

    @ModifyConstant(method = {"mouseScrolled"}, constant = {@Constant(intValue = 9)}, remap = false)
    private int craftops$mouseScrolledMaxPage(int original) {
        return CraftOpsConfig.get().emote.fastMenuPages - 1;
    }

    @Inject(method = {"render"}, at = {@At("TAIL")}, remap = false)
    private void craftops$renderSyncButton(MATRIX matrices, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.screen == null) {
            return;
        }
        Text text = EmoteInstance.instance.getDefaults().textFromString(SYNC_TEXT);
        int textWidth = this.widget.textRendererGetWidth(text);
        float x = (float) (client.screen.width - textWidth - 30);
        float y = (float) (client.screen.height - 55);
        this.widget.drawableHelperFill(matrices, (int) x - 4, (int) y - 4, (int) x + textWidth + 4, (int) y + 12, Integer.MIN_VALUE);
        this.widget.textDrawWithShadow(matrices, text, x, y, SYNC_TEXT_COLOR);
    }

    @Inject(method = {"mouseClicked"}, at = {@At("HEAD")}, remap = false, cancellable = true)
    private void craftops$checkSyncClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = Minecraft.getInstance();
        if (client.screen == null) {
            return;
        }
        int textWidth = this.widget.textRendererGetWidth(EmoteInstance.instance.getDefaults().textFromString(SYNC_TEXT));
        float x = (float) (client.screen.width - textWidth - 30);
        float y = (float) (client.screen.height - 55);
        int height = 10;
        if (mouseX >= x - 4.0F && mouseX <= x + textWidth + 4.0F && mouseY >= y - 4.0F && mouseY <= y + height + 4.0F) {
            FiveMEmoteSync.sync();
            cir.setReturnValue(true);
        }
    }
}
