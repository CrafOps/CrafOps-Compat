package net.ppekkungz.crafops_fix.client.mixin.compat.emote.fix;

import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.client.emote.FolderLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.nio.file.WatchService;

@Mixin(targets = "io.github.kosmx.emotes.main.screen.EmoteMenu$ChangeListener", remap = false)
public abstract class ChangeListenerMixin {
    @Shadow
    @Final
    private WatchService watcher;

    @Inject(method = "<init>(Ljava/nio/file/Path;)V", at = @At("RETURN"))
    private void craftops$watchSubfolders(Path path, CallbackInfo ci) {
        if (CraftOpsConfig.get().emote.foldersEnabled) {
            FolderLoader.watch(path, watcher);
        }
    }
}
