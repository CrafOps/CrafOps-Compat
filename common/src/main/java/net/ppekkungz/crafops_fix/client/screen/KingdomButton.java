package net.ppekkungz.crafops_fix.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class KingdomButton extends Button {
    public enum Style { LIGHT, GREEN, RED, CLOSE }

    private static final int OUTLINE = 0xFF1A1A1E;

    private Style style;

    public KingdomButton(int x, int y, int width, int height, Component message, Style style, OnPress onPress) {
        super(x, y, width, height, message, onPress, Button.DEFAULT_NARRATION);
        this.style = style;
    }

    /** ใช้กับปุ่มสลับ ON/OFF ที่เปลี่ยนสีตามสถานะ */
    public void setStyle(Style style) {
        this.style = style;
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();
        boolean hover = active && isHovered();

        int fill, highlight, shadow, textColor;
        boolean textShadow;
        switch (style) {
            case GREEN -> {
                fill = hover ? 0xFF4CA83A : 0xFF3E8E2E;
                highlight = 0xFF66BE50;
                shadow = 0xFF265E1B;
                textColor = 0xFFFFFFFF;
                textShadow = true;
            }
            case RED -> {
                fill = hover ? 0xFFD84838 : 0xFFC23A2C;
                highlight = 0xFFE4685A;
                shadow = 0xFF85221A;
                textColor = 0xFFFFFFFF;
                textShadow = true;
            }
            case CLOSE -> {
                fill = hover ? 0xFF4A4A52 : 0xFF33333A;
                highlight = 0xFF5E5E66;
                shadow = 0xFF1E1E22;
                textColor = hover ? 0xFFFFFFFF : 0xFFD0D0D0;
                textShadow = false;
            }
            default -> {
                fill = hover ? 0xFFEDEDED : 0xFFD6D6D6;
                highlight = 0xFFFAFAFA;
                shadow = 0xFF8C8C8C;
                textColor = 0xFF3A3A3E;
                textShadow = false;
            }
        }
        if (!active) {
            fill = 0xFFB4B4B4;
            highlight = 0xFFC8C8C8;
            shadow = 0xFF7C7C7C;
            textColor = 0xFF8A8A8A;
            textShadow = false;
        }

        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, OUTLINE);
        context.fill(x, y, x + w, y + h, fill);

        if (style == Style.CLOSE) {
            context.fill(x, y, x + w, y + 1, highlight);
            context.fill(x, y, x + 1, y + h, highlight);
            context.fill(x, y + h - 1, x + w, y + h, shadow);
            context.fill(x + w - 1, y, x + w, y + h, shadow);
            int r = Math.max(2, Math.min(w, h) / 2 - 5);
            drawCross(context, x + w / 2 - 1, y + h / 2 - 1, r, textColor);
            return;
        }

        context.fill(x, y, x + w, y + 1, highlight);
        context.fill(x, y, x + 1, y + h - 2, highlight);
        context.fill(x, y + h - 2, x + w, y + h, shadow);
        context.fill(x + w - 1, y, x + w, y + h, shadow);

        Font tr = Minecraft.getInstance().font;
        Component msg = getMessage();
        int tx = x + (w - tr.width(msg)) / 2;
        int ty = y + (h - 2 - 8) / 2 + 1;
        context.drawString(tr, msg, tx, ty, textColor, textShadow);
    }

    // Each step is a 2x2 block, so the cross spans [c - r, c + r + 2) and its center sits at c + 1.
    private static void drawCross(GuiGraphics context, int cx, int cy, int r, int color) {
        for (int i = -r; i <= r; i++) {
            context.fill(cx + i, cy + i, cx + i + 2, cy + i + 2, color);
            context.fill(cx + i, cy - i, cx + i + 2, cy - i + 2, color);
        }
    }
}
