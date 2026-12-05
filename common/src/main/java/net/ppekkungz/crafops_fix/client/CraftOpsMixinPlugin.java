package net.ppekkungz.crafops_fix.client;

import net.ppekkungz.crafops_fix.platform.ModPresence;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** เปิด mixin ของแต่ละโมดูลเฉพาะเมื่อมอดเป้าหมายติดตั้งอยู่ ทำให้ทุกมอดเป็นตัวเลือก */
public class CraftOpsMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".compat.emote.")) return ModPresence.isLoaded("emotecraft");
        if (mixinClassName.contains(".compat.figura.")) return ModPresence.isLoaded("figura");
        return true;
    }

    @Override public void onLoad(String mixinPackage) { }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
}
