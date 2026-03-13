package base.client.feature.impl.minigames;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.client.MinecraftClient;

public class BWJoinHelper extends Module {
    private boolean skipmess = false;
    public ModeSetting serverMode = new ModeSetting("Server Mode", "ForsCraft", () -> true, "ForsCraft");
    public static BooleanSetting CancelMessage;

    public BWJoinHelper() {
        super(
            "BWJoinHelper",
            "\u041f\u043e\u043c\u043e\u0433\u0430\u0435\u0442 \u043f\u0440\u043e\u0441\u0442\u043e \u043d\u0430\u043f\u0438\u0441\u0430\u0432 \u043d\u043e\u043c\u0435\u0440 \u0430\u0440\u0435\u043d\u044b \u0437\u0430\u0439\u0442\u0438 \u043d\u0430 \u043d\u0435\u0451",
            Type.Minigames
        );
        CancelMessage = new BooleanSetting("Cancel Message", false, () -> true);
        this.addSettings(new Setting[]{this.serverMode, CancelMessage});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel event) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = event.getPacket();
        if (packetp instanceof ChatMessageC2SPacket) {
            if (this.skipmess) {
                return;
            }

            if (this.serverMode.getCurrentMode().equals("ForsCraft")) {
                ChatMessageC2SPacket sPacketChat = (ChatMessageC2SPacket)event.getPacket();
                String rawMessage = sPacketChat.chatMessage();
                if (rawMessage.startsWith("/") || rawMessage.length() > 6) {
                    return;
                }

                String number = "";

                for (int i = rawMessage.length() - 1; i >= 0 && Character.isDigit(rawMessage.charAt(i)); i--) {
                    number = rawMessage.charAt(i) + number;
                }

                if (number.length() > 0 && number.length() < 3) {
                    this.skipmess = true;
                    MinecraftClient.getInstance().player.networkHandler.sendChatMessage("/bw rjoin BW-" + number);
                    this.skipmess = false;
                    if (CancelMessage.isEnabled()) {
                        event.cancel();
                    }
                }
            }
        }
    }
}
