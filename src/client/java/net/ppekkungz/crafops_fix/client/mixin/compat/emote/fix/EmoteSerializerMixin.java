package net.ppekkungz.crafops_fix.client.mixin.compat.emote.fix;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.UUIDMap;
import io.github.kosmx.emotes.server.serializer.EmoteSerializer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.client.emote.FolderLoader;
import net.ppekkungz.crafops_fix.client.emote.FolderRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(value = EmoteSerializer.class, remap = false)
public abstract class EmoteSerializerMixin {
    @Inject(method = "serializeEmotes", at = @At("HEAD"))
    private static void craftops$head(UUIDMap<KeyframeAnimation> emotes, File externalEmotes, CallbackInfo ci) {
        if (FolderLoader.isRoot(externalEmotes)) {
            FolderRegistry.clear();
        }
    }

    @Inject(method = "serializeEmotes", at = @At("RETURN"))
    private static void craftops$tail(UUIDMap<KeyframeAnimation> emotes, File dir, CallbackInfo ci) {
        if (CraftOpsConfig.get().emote.foldersEnabled && FolderLoader.isRoot(dir)) {
            FolderLoader.loadSubfolders(emotes, dir);
        }
    }
}
