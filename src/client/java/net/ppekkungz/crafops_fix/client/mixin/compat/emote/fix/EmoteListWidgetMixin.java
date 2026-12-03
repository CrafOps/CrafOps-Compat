package net.ppekkungz.crafops_fix.client.mixin.compat.emote.fix;

import io.github.kosmx.emotes.arch.gui.widgets.AbstractEmoteListWidget;
import io.github.kosmx.emotes.main.EmoteHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.client.emote.FolderEntry;
import net.ppekkungz.crafops_fix.client.emote.FolderHost;
import net.ppekkungz.crafops_fix.client.emote.FolderRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

// remap ต้องเปิดไว้ เพื่อให้ refmap แปลง descriptor ที่มี GuiGraphics (Minecraft class) เป็นชื่อ runtime
@Mixin(AbstractEmoteListWidget.class)
public abstract class EmoteListWidgetMixin<E extends AbstractEmoteListWidget.AbstractEmoteEntry<E>> extends ObjectSelectionList<E> implements FolderHost {

    @Shadow(remap = false) protected List<E> emotes;
    @Unique private String ef$folder = "";
    @Unique private List<AbstractEmoteListWidget.AbstractEmoteEntry<?>> ef$view = new ArrayList<>();
    @Unique private int ef$loaded = 0;
    @Unique private List<E> ef$cacheSrc = null;
    @Unique private String[] ef$names, ef$descs, ef$authors, ef$folders, ef$foldersLc;

    protected EmoteListWidgetMixin() { super(null, 0, 0, 0, 0, 0); } // ไม่ถูกเรียกจริง

    @Inject(method = "filter(Ljava/util/function/Supplier;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void ef$filter(Supplier<String> query, CallbackInfo ci) {
        ef$refreshCache();
        ef$rebuild(query.get());
        this.clearEntries();
        ef$loaded = 0;
        ef$loadMore();
        this.setScrollAmount(0);
        ci.cancel();
    }

    // ระบุ descriptor เพราะ renderThis มี overload (bridge) ทำให้ mixin หาเป้าหมายซ้ำได้
    @Inject(method = "renderThis(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void ef$onRender(GuiGraphics g, int mx, int my, float dt, CallbackInfo ci) {
        Object sel = this.getSelected();
        if (sel instanceof FolderEntry) this.setSelected(null);
        if (ef$loaded < ef$view.size()
                && this.getScrollAmount() >= this.getMaxScroll() - this.itemHeight * 3) {
            ef$loadMore();
        }
    }

    @Unique @Override
    public void ef$openFolder(String path) {
        ef$folder = path == null ? "" : path;
        ef$refreshCache();
        ef$rebuild("");
        this.clearEntries();
        ef$loaded = 0;
        ef$loadMore();
        this.setScrollAmount(0);
    }

    @Unique @SuppressWarnings("unchecked")
    private void ef$loadMore() {
        int end = Math.min(ef$loaded + CraftOpsConfig.get().emote.cachePageSize, ef$view.size());
        for (; ef$loaded < end; ef$loaded++) this.addEntry((E) (Object) ef$view.get(ef$loaded));
    }

    @Unique
    private void ef$refreshCache() {
        if (ef$cacheSrc == emotes) return;
        int n = emotes.size();
        ef$names = new String[n]; ef$descs = new String[n]; ef$authors = new String[n];
        ef$folders = new String[n]; ef$foldersLc = new String[n];
        for (int i = 0; i < n; i++) {
            EmoteHolder h = emotes.get(i).emote;
            ef$names[i] = h.name.getString().toLowerCase();
            ef$descs[i] = h.description.getString().toLowerCase();
            ef$authors[i] = h.author.getString().toLowerCase();
            ef$folders[i] = FolderRegistry.folderOf(h.getUuid());
            ef$foldersLc[i] = ef$folders[i].toLowerCase();
        }
        ef$cacheSrc = emotes;
    }

    @Unique
    private void ef$rebuild(String q) {
        List<AbstractEmoteListWidget.AbstractEmoteEntry<?>> view = new ArrayList<>();
        int n = emotes.size();
        if (!q.isEmpty()) {
            for (int i = 0; i < n; i++) {
                if (ef$names[i].contains(q) || ef$descs[i].contains(q)
                        || ef$authors[i].equals(q) || ef$foldersLc[i].contains(q)) {
                    view.add(emotes.get(i));
                }
            }
            ef$view = view;
            return;
        }
        for (int pass = 0; pass < 2; pass++) {
            view.clear();
            String prefix = ef$folder.isEmpty() ? "" : ef$folder + "/";
            TreeMap<String, int[]> subs = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            List<E> here = new ArrayList<>();
            boolean found = ef$folder.isEmpty();
            for (int i = 0; i < n; i++) {
                String f = ef$folders[i];
                if (f.equals(ef$folder)) { here.add(emotes.get(i)); found = true; }
                else if (!f.isEmpty() && f.startsWith(prefix)) {
                    String rest = f.substring(prefix.length());
                    int s = rest.indexOf('/');
                    subs.computeIfAbsent(s < 0 ? rest : rest.substring(0, s), k -> new int[1])[0]++;
                    found = true;
                }
            }
            if (!found) { ef$folder = ""; continue; }
            Minecraft mc = Minecraft.getInstance();
            if (!ef$folder.isEmpty()) {
                int i = ef$folder.lastIndexOf('/');
                view.add(new FolderEntry(mc, this, i < 0 ? "" : ef$folder.substring(0, i), FolderEntry.Kind.BACK, 0));
            }
            for (Map.Entry<String, int[]> e : subs.entrySet()) {
                view.add(new FolderEntry(mc, this, prefix + e.getKey(), FolderEntry.Kind.FOLDER, e.getValue()[0]));
            }
            view.addAll(here);
            break;
        }
        ef$view = view;
    }
}