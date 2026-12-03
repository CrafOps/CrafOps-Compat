package net.ppekkungz.crafops_fix.client;

import net.fabricmc.api.ClientModInitializer;
import net.ppekkungz.crafops_fix.client.emote.EmoteModule;

public class CrafopsCompatClient implements ClientModInitializer {
    public static final String MOD_ID = "crafops_fix";

    @Override
    public void onInitializeClient() {
        // แต่ละโมดูลลงทะเบียนตัวเองที่นี่ ตอนนี้มีแค่ emote
        EmoteModule.init();

        System.out.println("CrafOps Compat Client Initialized");
    }
}
