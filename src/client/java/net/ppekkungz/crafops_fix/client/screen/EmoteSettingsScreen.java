package net.ppekkungz.crafops_fix.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.ppekkungz.crafops_fix.client.emote.EmoteWheelPages;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;

import java.util.List;
import java.util.Optional;

/** หน้าตั้งค่า emote: แผงกลางคอลัมน์เดียว มี toggle และช่องตัวเลข */
public class EmoteSettingsScreen extends KingdomScreen {
    private static final int LABEL_W = 132;
    private static final int ROW_H = 18;
    private static final int PITCH = 22;
    private static final int ROW_COUNT = 8;
    private static final int TOGGLE_W = 58;

    private static final int ROW_FOLDERS = 0;
    private static final int ROW_FAST_PAGES = 1;
    private static final int ROW_CACHE = 2;
    private static final int ROW_SYNC_DIST = 3;
    private static final int ROW_RENDER_DIST = 4;
    private static final int ROW_DEBUG_SYNC_CLIENT = 5;
    private static final int ROW_DEBUG_SYNC_SERVER = 6;
    private static final int ROW_DEBUG_TIMING = 7;

    private static final String[] LABEL_KEYS = {
            "crafops_fix.emote.folders",
            "crafops_fix.emote.fast_menu_pages",
            "crafops_fix.emote.cache_page_size",
            "crafops_fix.emote.sync_distance",
            "crafops_fix.emote.render_distance",
            "crafops_fix.debug.sync_client",
            "crafops_fix.debug.sync_server",
            "crafops_fix.debug.timing",
    };
    private static final String[] TOOLTIP_KEYS = {
            "tooltip.crafops_fix.folders",
            "tooltip.crafops_fix.fast_menu_pages",
            "tooltip.crafops_fix.cache_page_size",
            "tooltip.crafops_fix.sync_distance",
            "tooltip.crafops_fix.render_distance",
            "tooltip.crafops_fix.debug_sync_client",
            "tooltip.crafops_fix.debug_sync_server",
            "tooltip.crafops_fix.debug_timing",
    };

    private final Screen parent;
    private final int[] rowY = new int[ROW_COUNT];
    private final KingdomButton[] toggles = new KingdomButton[ROW_COUNT];
    private final EditBox[] fields = new EditBox[ROW_COUNT];

    private int rowX, rowW;
    private String status = "";
    private boolean statusError;

    public EmoteSettingsScreen(Screen parent) {
        super(Component.translatable("screen.crafops_fix.emote_settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // คอลัมน์เดียว: ไม่มีแผงซ้าย จึงส่ง leftRatio เป็น 0
        layoutFrame(0f, 340, 338);
        rowX = rX + 8;
        rowW = rW - 16;

        CraftOpsConfig.EmoteSection emote = CraftOpsConfig.get().emote;
        CraftOpsConfig.DebugSection debug = CraftOpsConfig.get().debug;

        for (int i = 0; i < ROW_COUNT; i++) {
            rowY[i] = cardY + 32 + i * PITCH;
        }

        // แถวที่เป็น toggle
        int[] toggleRows = {ROW_FOLDERS, ROW_DEBUG_SYNC_CLIENT, ROW_DEBUG_SYNC_SERVER, ROW_DEBUG_TIMING};
        boolean[] toggleValues = {emote.foldersEnabled, debug.syncClient, debug.syncServer, debug.timing};
        for (int k = 0; k < toggleRows.length; k++) {
            int row = toggleRows[k];
            KingdomButton b = new KingdomButton(rowX + rowW - TOGGLE_W - 2, rowY[row] + 2, TOGGLE_W, 14,
                    Component.literal(""), KingdomButton.Style.LIGHT, btn -> flipToggle(row));
            toggles[row] = addRenderableWidget(b);
            setToggle(row, toggleValues[k]);
        }

        // แถวที่เป็นช่องตัวเลข
        setField(ROW_FAST_PAGES, String.valueOf(emote.fastMenuPages), "\\d{0,2}");
        setField(ROW_CACHE, String.valueOf(emote.cachePageSize), "\\d{0,3}");
        setField(ROW_SYNC_DIST, String.valueOf(emote.syncDistance), "\\d{0,3}");
        setField(ROW_RENDER_DIST, String.valueOf((int) emote.renderDistance), "\\d{0,3}");

        addCloseButton();
        addRenderableWidget(new KingdomButton(rX, greenY, rW, 22, Component.translatable("crafops_fix.button.save"),
                KingdomButton.Style.GREEN, b -> save()));

        int gap = 6;
        int half = (rW - gap) / 2;
        addRenderableWidget(new KingdomButton(rX, bottomY, half, 20, Component.translatable("crafops_fix.button.cancel"),
                KingdomButton.Style.LIGHT, b -> onClose()));
        addRenderableWidget(new KingdomButton(rX + half + gap, bottomY, rW - half - gap, 20,
                Component.translatable("crafops_fix.button.defaults"), KingdomButton.Style.LIGHT, b -> applyDefaults()));

        setInitialFocus(fields[ROW_FAST_PAGES]);
    }

    private void setField(int row, String value, String pattern) {
        int boxX = rowX + LABEL_W;
        int boxW = rowW - LABEL_W - 4;
        EditBox f = new EditBox(font, boxX + 4, rowY[row] + (ROW_H - 8) / 2,
                boxW - 8, 10, Component.translatable(LABEL_KEYS[row]));
        f.setBordered(false);   // วาด renderFieldBox ไว้ข้างหลังเอง
        f.setMaxLength(6);
        f.setTextColor(TEXT_FIELD);
        f.setFilter(s -> s.matches(pattern));
        f.setValue(value);
        fields[row] = addRenderableWidget(f);
    }

    private void setToggle(int row, boolean on) {
        toggles[row].setMessage(Component.literal(on ? "ON" : "OFF"));
        toggles[row].setStyle(on ? KingdomButton.Style.GREEN : KingdomButton.Style.LIGHT);
    }

    private boolean isOn(int row) {
        return toggles[row].getMessage().getString().equals("ON");
    }

    private void flipToggle(int row) {
        setToggle(row, !isOn(row));
    }

    private void applyDefaults() {
        CraftOpsConfig.EmoteSection emote = new CraftOpsConfig.EmoteSection();
        CraftOpsConfig.DebugSection debug = new CraftOpsConfig.DebugSection();
        setToggle(ROW_FOLDERS, emote.foldersEnabled);
        setToggle(ROW_DEBUG_SYNC_CLIENT, debug.syncClient);
        setToggle(ROW_DEBUG_SYNC_SERVER, debug.syncServer);
        setToggle(ROW_DEBUG_TIMING, debug.timing);
        fields[ROW_FAST_PAGES].setValue(String.valueOf(emote.fastMenuPages));
        fields[ROW_CACHE].setValue(String.valueOf(emote.cachePageSize));
        fields[ROW_SYNC_DIST].setValue(String.valueOf(emote.syncDistance));
        fields[ROW_RENDER_DIST].setValue(String.valueOf((int) emote.renderDistance));
        status = "";
    }

    private void save() {
        int pages = parse(fields[ROW_FAST_PAGES], 1, 50);
        int cache = parse(fields[ROW_CACHE], 1, 200);
        int sync = parse(fields[ROW_SYNC_DIST], 1, 256);
        int render = parse(fields[ROW_RENDER_DIST], 1, 128);
        if (pages < 0 || cache < 0 || sync < 0 || render < 0) {
            status = Component.translatable("crafops_fix.status.invalid").getString();
            statusError = true;
            return;
        }

        CraftOpsConfig cfg = CraftOpsConfig.get();
        cfg.emote.foldersEnabled = isOn(ROW_FOLDERS);
        cfg.emote.fastMenuPages = pages;
        cfg.emote.cachePageSize = cache;
        cfg.emote.syncDistance = sync;
        cfg.emote.renderDistance = render;
        cfg.debug.syncClient = isOn(ROW_DEBUG_SYNC_CLIENT);
        cfg.debug.syncServer = isOn(ROW_DEBUG_SYNC_SERVER);
        cfg.debug.timing = isOn(ROW_DEBUG_TIMING);
        cfg.save();
        EmoteWheelPages.apply();

        status = Component.translatable("crafops_fix.status.saved").getString();
        statusError = false;
    }

    /** คืนค่าตัวเลขที่อยู่ในช่วง หรือ -1 ถ้าผิดรูปแบบ/นอกช่วง */
    private static int parse(EditBox field, int min, int max) {
        try {
            int v = Integer.parseInt(field.getValue().trim());
            return v < min || v > max ? -1 : v;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
        renderFrame(ctx);

        // พื้นหลังรอบแผงให้ความมืดเท่ากันทุกด้าน (ไม่ใช่ blur จริง) ไม่มีแถบสว่างด้านล่างแผง
        int outside = 0x55000000;
        ctx.fill(0, 0, width, frameY, outside);
        ctx.fill(0, frameY + frameH, width, height, outside);
        ctx.fill(0, frameY, frameX, frameY + frameH, outside);
        ctx.fill(frameX + frameW, frameY, width, frameY + frameH, outside);

        renderTitle(ctx, Component.translatable("screen.crafops_fix.emote_settings").getString());
        renderSubtitle(ctx, "EMOTE", TEXT_GREEN, "CONFIG", TEXT_GRAY);

        renderCard(ctx, rX, cardY, rW, cardH);
        ctx.drawString(font, Component.translatable("screen.crafops_fix.section_general"), rowX, cardY + 8, TEXT_WHITE, true);
        ctx.fill(rowX, cardY + 22, rowX + rowW, cardY + 23, DIVIDER);

        for (int i = 0; i < ROW_COUNT; i++) {
            int y = rowY[i];
            ctx.fill(rowX, y, rowX + rowW, y + ROW_H, ROW);
            ctx.fill(rowX + 5, y + ROW_H / 2 - 2, rowX + 8, y + ROW_H / 2 + 1, ROW_BULLET);
            ctx.drawString(font, Component.translatable(LABEL_KEYS[i]), rowX + 12, y + (ROW_H - 8) / 2, TEXT_GRAY, false);
            if (fields[i] != null) {
                renderFieldBox(ctx, rowX + LABEL_W, y + 2, rowX + rowW - 4, y + ROW_H - 2, fields[i].isFocused());
            }
        }

        if (!status.isEmpty()) {
            ctx.drawString(font, status, rowX, cardY + cardH - 12, statusError ? TEXT_ERROR : TEXT_GREEN, false);
        }

        super.render(ctx, mouseX, mouseY, delta);

        // คำอธิบายสั้นๆ เมื่อเอาเมาส์ชี้ที่แถว
        for (int i = 0; i < ROW_COUNT; i++) {
            if (inside(mouseX, mouseY, rowX, rowY[i], rowW, ROW_H)) {
                ctx.renderTooltip(font, List.of(Component.translatable(TOOLTIP_KEYS[i])), Optional.empty(), mouseX, mouseY);
                break;
            }
        }
    }
}
