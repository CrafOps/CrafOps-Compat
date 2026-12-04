package net.ppekkungz.crafops_fix.client.emote;

import io.github.kosmx.emotes.arch.gui.widgets.AbstractEmoteListWidget;
import io.github.kosmx.emotes.main.EmoteHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class FolderEntry extends AbstractEmoteListWidget.AbstractEmoteEntry<FolderEntry> {
    public enum Kind { FOLDER, BACK }
    private static ItemStack CHEST, ARROW;

    private final FolderHost host;
    private final String path;
    private final Kind kind;
    private final int count;

    public FolderEntry(Minecraft client, FolderHost host, String path, Kind kind, int count) {
        // EmoteHolder หลอก ใช้แค่เติมให้ constructor แม่ (โฟลเดอร์ไม่เคยถูกเลือกเป็น emote)
        super(client, new EmoteHolder.Empty(UUID.nameUUIDFromBytes(
                ("emotefolders:" + kind + ":" + path).getBytes(StandardCharsets.UTF_8))));
        this.host = host; this.path = path; this.kind = kind; this.count = count;
    }

    @Override protected void onPressed() { host.ef$openFolder(path); }

    @Override public Component getNarration() { return Component.literal(path.isEmpty() ? "/" : path); }

    @Override
    public void render(GuiGraphics g, int index, int y, int x, int w, int h,
                       int mouseX, int mouseY, boolean hovered, float delta) {
        if (hovered) g.fill(x - 1, y - 1, x + w - 9, y + h + 1, 0x80424242);
        if (CHEST == null) { CHEST = new ItemStack(Items.CHEST); ARROW = new ItemStack(Items.ARROW); }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(2f, 2f, 1f);                       // ไอคอน 16px -> 32px
        g.renderItem(kind == Kind.BACK ? ARROW : CHEST, 0, 0);
        g.pose().popPose();
        Font font = Minecraft.getInstance().font;
        if (kind == Kind.BACK) {
            g.drawString(font, "..  (back)", x + 38, y + 1, 0xFFFFFF);
            g.drawString(font, path.isEmpty() ? "/" : path, x + 38, y + 12, 0x808080);
        } else {
            String name = path.substring(path.lastIndexOf('/') + 1);
            g.drawString(font, Component.literal(name).withStyle(ChatFormatting.GOLD), x + 38, y + 1, 0xFFFFFF);
            g.drawString(font, count + (count == 1 ? " emote" : " emotes"), x + 38, y + 12, 0x808080);
        }
    }
}