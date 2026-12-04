package net.ppekkungz.crafops_fix.client.mixin.compat.emote.fix;

import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.UUIDMap;
import io.github.kosmx.emotes.server.serializer.EmoteSerializer;
import net.ppekkungz.crafops_fix.config.CraftOpsConfig;
import net.ppekkungz.crafops_fix.client.emote.ExternalEmoteCache;
import net.ppekkungz.crafops_fix.client.emote.FolderLoader;
import net.ppekkungz.crafops_fix.client.emote.FolderRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.util.List;

@Mixin(value = EmoteSerializer.class, remap = false)
public abstract class EmoteSerializerMixin {
    private static long craftops$startNanos;

    @Inject(method = "serializeEmotes", at = @At("HEAD"))
    private static void craftops$head(UUIDMap<KeyframeAnimation> emotes, File externalEmotes, CallbackInfo ci) {
        if (FolderLoader.isRoot(externalEmotes)) {
            craftops$startNanos = System.nanoTime();
            FolderRegistry.clear();
        }
    }

    @Inject(method = "serializeEmotes", at = @At("RETURN"))
    private static void craftops$tail(UUIDMap<KeyframeAnimation> emotes, File dir, CallbackInfo ci) {
        if (FolderLoader.isRoot(dir)) {
            long subStart = System.nanoTime();
            if (CraftOpsConfig.get().emote.foldersEnabled) {
                FolderLoader.loadSubfolders(emotes, dir);
            }
            long end = System.nanoTime();
            if (CraftOpsConfig.get().debug.timing) {
                System.out.println("[CrafOps timing] serializeEmotes total=" + ms(end - craftops$startNanos)
                        + "ms, subfolders=" + ms(end - subStart) + "ms, count=" + emotes.size());
            }
        }
    }

    // EmoteCraft อ่านไฟล์ในโฟลเดอร์หลักใหม่ทุกครั้งที่เปิดหน้า emote จึงข้ามการอ่านถ้าไฟล์ไม่เปลี่ยน
    @Inject(method = "serializeExternalEmote", at = @At("HEAD"), cancellable = true)
    private static void craftops$cachedExternal(File file, CallbackInfoReturnable<List<KeyframeAnimation>> cir) {
        List<KeyframeAnimation> cached = ExternalEmoteCache.get(file);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "serializeExternalEmote", at = @At("RETURN"))
    private static void craftops$storeExternal(File file, CallbackInfoReturnable<List<KeyframeAnimation>> cir) {
        if (!cir.isCancelled() && cir.getReturnValue() != null) {
            ExternalEmoteCache.put(file, cir.getReturnValue());
        }
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000L;
    }
}
