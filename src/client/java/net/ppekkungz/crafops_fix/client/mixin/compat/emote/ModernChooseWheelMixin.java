package net.ppekkungz.crafops_fix.client.mixin.compat.emote;

import io.github.kosmx.emotes.main.screen.widget.AbstractFastChooseWidget;
import io.github.kosmx.emotes.main.screen.widget.ModernChooseWheel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.ppekkungz.crafops_fix.client.emote.EmoteWheelPages;
import net.ppekkungz.crafops_fix.client.emote.FiveMEmoteSync;
import net.ppekkungz.crafops_fix.client.screen.EmoteSettingsScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * ปุ่ม SYNC (Button ของ vanilla) และไอคอนเปิดหน้าตั้งค่า บน emote wheel
 * จัดตำแหน่งอิงจากปุ่ม All Emotes จริง: ถ้าที่พอจะเรียงแถวเดียวกัน ถ้าจอแคบจะซ้อนขึ้นด้านบนแทน
 */
@Mixin(value = ModernChooseWheel.class, remap = false)
public abstract class ModernChooseWheelMixin<MATRIX, WIDGET> {
    @Unique private static final ResourceLocation CRAFTOPS_LOGO = new ResourceLocation("crafops_fix", "textures/gui/logo_icon.png");
    @Unique private static final int CRAFTOPS_LOGO_PX = 64;
    @Unique private static final int CRAFTOPS_GAP = 4;
    @Unique private static final String CRAFTOPS_SYNC_KEY = "crafops_fix.button.sync_emote";

    @Shadow @Final
    private AbstractFastChooseWidget<MATRIX, WIDGET> widget;

    // ค่า 9 เดิมคือ index หน้าสุดท้ายของ wheel (pages - 1)
    @ModifyConstant(method = {"mouseClicked"}, constant = {@Constant(intValue = 9)}, remap = false)
    private int craftops$mouseClickedMaxPage(int original) {
        return EmoteWheelPages.lastPage();
    }

    @ModifyConstant(method = {"mouseScrolled"}, constant = {@Constant(intValue = 9)}, remap = false)
    private int craftops$mouseScrolledMaxPage(int original) {
        return EmoteWheelPages.lastPage();
    }

    @Inject(method = {"render"}, at = {@At("TAIL")}, remap = false)
    private void craftops$renderButtons(Object matrices, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null || !(matrices instanceof GuiGraphics g)) {
            return;
        }
        int[][] layout = craftops$layout(mc);
        int[] s = layout[0];
        int[] icon = layout[1];

        Button.builder(Component.translatable(CRAFTOPS_SYNC_KEY), b -> { })
                .bounds(s[0], s[1], s[2], s[3]).build()
                .render(g, mouseX, mouseY, delta);

        // ไอคอนล้วน ไม่มีกรอบปุ่ม; ขอบขาวบางๆ เฉพาะตอนเมาส์ชี้
        if (craftops$inside(mouseX, mouseY, icon)) {
            g.fill(icon[0] - 1, icon[1] - 1, icon[0] + icon[2] + 1, icon[1] + icon[3] + 1, 0xFFFFFFFF);
        }
        g.blit(CRAFTOPS_LOGO, icon[0], icon[1], icon[2], icon[3], 0f, 0f,
                CRAFTOPS_LOGO_PX, CRAFTOPS_LOGO_PX, CRAFTOPS_LOGO_PX, CRAFTOPS_LOGO_PX);
    }

    @Inject(method = {"mouseClicked"}, at = {@At("HEAD")}, remap = false, cancellable = true)
    private void craftops$checkButtonClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null || button != 0) {
            return;
        }
        int[][] layout = craftops$layout(mc);
        if (craftops$inside(mouseX, mouseY, layout[0])) {
            FiveMEmoteSync.sync();
            cir.setReturnValue(true);
        } else if (craftops$inside(mouseX, mouseY, layout[1])) {
            mc.setScreen(new EmoteSettingsScreen(mc.screen));
            cir.setReturnValue(true);
        }
    }

    /** คืน {กรอบ SYNC, กรอบไอคอน} แต่ละกรอบเป็น x, y, w, h */
    @Unique
    private int[][] craftops$layout(Minecraft mc) {
        Screen screen = mc.screen;
        Button all = craftops$findAllEmotes(screen);
        int aw = all != null ? all.getWidth() : 100;
        int ah = all != null ? all.getHeight() : 20;
        int ax = all != null ? all.getX() : screen.width - aw - 24;
        int ay = all != null ? all.getY() : screen.height - ah - 10;

        int sw = Math.max(aw, mc.font.width(Component.translatable(CRAFTOPS_SYNC_KEY)) + 12);
        int rowIconX = ax - CRAFTOPS_GAP - sw - CRAFTOPS_GAP - ah;
        if (rowIconX >= widget.x + widget.size + CRAFTOPS_GAP) {
            return new int[][]{
                    {ax - CRAFTOPS_GAP - sw, ay, sw, ah},
                    {rowIconX, ay, ah, ah}};
        }
        // จอแคบ: ซ้อนขึ้นเหนือ All Emotes ชิดขวา เพื่อไม่ทับวงล้อ
        int syncY = ay - CRAFTOPS_GAP - ah;
        return new int[][]{
                {ax + aw - sw, syncY, sw, ah},
                {ax + aw - ah, syncY - CRAFTOPS_GAP - ah, ah, ah}};
    }

    /** ปุ่ม All Emotes คือปุ่ม vanilla ที่อยู่ล่างสุดในมุมขวาล่างของหน้าจอ */
    @Unique
    private static Button craftops$findAllEmotes(Screen screen) {
        Button best = null;
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button b && b.visible
                    && b.getX() + b.getWidth() / 2 > screen.width / 2
                    && b.getY() > screen.height * 2 / 3
                    && (best == null || b.getY() > best.getY())) {
                best = b;
            }
        }
        return best;
    }

    @Unique
    private static boolean craftops$inside(double mx, double my, int[] r) {
        return mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }
}
