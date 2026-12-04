package net.ppekkungz.crafops_fix.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.ppekkungz.crafops_fix.client.emote.ClientEmoteSync;
import net.ppekkungz.crafops_fix.client.emote.EmoteModule;
import net.ppekkungz.crafops_fix.emote.EmoteSyncChannels;
import net.ppekkungz.crafops_fix.emote.SyncReply;

public class CrafopsCompatFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // หน้าตั้งค่าเปิดจากปุ่มโลโก้บน emote wheel (ไม่มี keybind)
        EmoteModule.init();

        ClientPlayNetworking.registerGlobalReceiver(EmoteSyncChannels.REPLY, (client, handler, buf, sender) -> {
            // อ่าน buffer บน network thread แล้วย้ายไป client thread
            SyncReply reply = SyncReply.read(buf);
            client.execute(() -> ClientEmoteSync.apply(reply));
        });
    }
}
