package net.ppekkungz.crafops_fix.forge;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.ppekkungz.crafops_fix.client.emote.EmoteModule;
import net.ppekkungz.crafops_fix.client.figura.FiguraSyncModule;
import net.ppekkungz.crafops_fix.platform.ModPresence;

final class CrafopsCompatForgeClient {
    private CrafopsCompatForgeClient() { }

    static void init() {
        if (ModPresence.isLoaded("emotecraft")) {
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
                if (event.phase == TickEvent.Phase.END) {
                    EmoteModule.clientTick(Minecraft.getInstance());
                }
            });
        }
        if (ModPresence.isLoaded("figura")) {
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
                if (event.phase == TickEvent.Phase.END) {
                    FiguraSyncModule.clientTick(Minecraft.getInstance());
                }
            });
        }
    }
}
