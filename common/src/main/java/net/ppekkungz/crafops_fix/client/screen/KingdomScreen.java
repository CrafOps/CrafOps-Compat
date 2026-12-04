package net.ppekkungz.crafops_fix.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Random;

public abstract class KingdomScreen extends Screen {
    protected static final int DIM = 0x66000000;
    protected static final int FRAME_DARK = 0xFF1C1C20;
    protected static final int FRAME_LIGHT = 0xFFA6A6AC;
    protected static final int FRAME_MID = 0xFF5C5C62;
    protected static final int BODY = 0xFF48484E;
    protected static final int CARD = 0xFF3A3A40;
    protected static final int CARD_EDGE = 0xFF26262A;
    protected static final int CARD_HIGHLIGHT = 0xFF5A5A61;
    protected static final int ROW = 0xFF2B2B30;
    protected static final int ROW_HOVER = 0xFF34343A;
    protected static final int ROW_SELECTED = 0xFF3D5A34;
    protected static final int ROW_BULLET = 0xFF6A6A72;
    protected static final int FIELD_BG = 0xFF1A1A1E;
    protected static final int FIELD_BORDER = 0xFF56565E;
    protected static final int FIELD_FOCUS = 0xFF66BE50;
    protected static final int DIVIDER = 0xFF2A2A2F;
    protected static final int TEXT_WHITE = 0xFFFFFFFF;
    protected static final int TEXT_GREEN = 0xFF55D86A;
    protected static final int TEXT_GRAY = 0xFFB4B4BA;
    protected static final int TEXT_DIM = 0xFF7E7E86;
    protected static final int TEXT_FIELD = 0xFFF0EEE8;
    protected static final int TEXT_ERROR = 0xFFFF6B5E;

    protected int frameX, frameY, frameW, frameH;
    protected int lX, lY, lW, lH;
    protected int rX, rW;
    protected int cardY, cardH;
    protected int greenY, bottomY;
    private int[] speckles = new int[0];

    protected KingdomScreen(Component title) {
        super(title);
    }

    protected void layoutFrame(float leftRatio) {
        layoutFrame(leftRatio, 540, 310);
    }

    /** leftRatio ต่ำกว่า 0.2 ใช้กับหน้าคอลัมน์เดียว (ไม่วาดแผงซ้าย) */
    protected void layoutFrame(float leftRatio, int maxW, int maxH) {
        frameW = Math.min(width - 24, maxW);
        frameH = Math.min(height - 24, maxH);
        frameX = (width - frameW) / 2;
        frameY = (height - frameH) / 2;

        int inX = frameX + 3;
        int inY = frameY + 3;
        int inW = frameW - 6;
        int inH = frameH - 6;
        int pad = 8;

        lX = inX + pad;
        lY = inY + pad;
        lW = (int) (inW * leftRatio) - pad;
        lH = inH - pad * 2;

        rX = lX + lW + pad;
        rW = inX + inW - pad - rX;

        bottomY = lY + lH - 20;
        greenY = bottomY - 30;
        cardY = lY + 38;
        cardH = greenY - 8 - cardY;

        Random random = new Random(1337L);
        int count = (frameW * frameH) / 45;
        speckles = new int[count * 2];
        for (int i = 0; i < count; i++) {
            speckles[i * 2] = frameX + 3 + random.nextInt(Math.max(1, frameW - 6));
            speckles[i * 2 + 1] = frameY + 3 + random.nextInt(Math.max(1, frameH - 6));
        }
    }

    protected KingdomButton addCloseButton() {
        return addRenderableWidget(new KingdomButton(rX + rW - 18, lY, 18, 18, Component.literal("X"),
                KingdomButton.Style.CLOSE, b -> onClose()));
    }

    protected void renderFrame(GuiGraphics context) {
        context.fill(0, 0, width, height, DIM);
        context.fill(frameX, frameY, frameX + frameW, frameY + frameH, FRAME_DARK);
        context.fill(frameX + 1, frameY + 1, frameX + frameW - 1, frameY + frameH - 1, FRAME_LIGHT);
        context.fill(frameX + 2, frameY + 2, frameX + frameW - 2, frameY + frameH - 2, FRAME_MID);
        context.fill(frameX + 3, frameY + 3, frameX + frameW - 3, frameY + frameH - 3, BODY);
        for (int i = 0; i < speckles.length; i += 2) {
            int color = (i & 2) == 0 ? 0x14FFFFFF : 0x18000000;
            context.fill(speckles[i], speckles[i + 1], speckles[i] + 1, speckles[i + 1] + 1, color);
        }
    }

    protected void renderInset(GuiGraphics context, int x, int y, int w, int h, int top, int bottom) {
        context.fill(x - 2, y - 2, x + w + 2, y + h + 2, FRAME_DARK);
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, FRAME_MID);
        context.fillGradient(x, y, x + w, y + h, top, bottom);
    }

    protected void renderTitle(GuiGraphics context, String text) {
        Component title = Component.literal(text);
        float scale = Math.min(2.0f, (rW - 26) / (float) font.width(title));
        context.pose().pushPose();
        context.pose().translate(rX, lY + 1, 0);
        context.pose().scale(scale, scale, 1.0f);
        context.drawString(font, title, 0, 0, TEXT_WHITE, true);
        context.pose().popPose();
    }

    /** Draws "A | B | C" style status segments under the title. Each entry is {text, color}. */
    protected void renderSubtitle(GuiGraphics context, Object... segments) {
        int x = rX;
        int y = lY + 22;
        for (int i = 0; i < segments.length; i += 2) {
            if (i > 0) {
                context.fill(x + 5, y - 1, x + 6, y + 8, TEXT_DIM);
                x += 11;
            }
            String text = (String) segments[i];
            context.drawString(font, text, x, y, (Integer) segments[i + 1], false);
            x += font.width(text);
        }
    }

    protected void renderCard(GuiGraphics context, int x, int y, int w, int h) {
        context.fill(x, y, x + w, y + h, CARD_EDGE);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, CARD);
        context.fill(x + 1, y + 1, x + w - 1, y + 2, CARD_HIGHLIGHT);
    }

    protected void renderFieldBox(GuiGraphics context, int x1, int y1, int x2, int y2, boolean focused) {
        context.fill(x1, y1, x2, y2, focused ? FIELD_FOCUS : FIELD_BORDER);
        context.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, FIELD_BG);
    }

    protected static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(GuiGraphics context) {
        context.fill(0, 0, width, height, DIM);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
