package base.client.feature.impl.misc;

import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.feature.settings.impl.StringSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import net.minecraft.util.Formatting;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

public class AutoAuth extends Module {
    public static ModeSetting RegisterMode = new ModeSetting("Register Mode", "register", () -> true, "register", "reg");
    public static NumberSetting PasswordCount = new NumberSetting("Password Count", 1.0F, 1.0F, 4.0F, 1.0F, () -> true);
    public static StringSetting password = new StringSetting("Password", "regpass123", () -> true);

    public AutoAuth() {
        super(
            "AutoAuth",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0440\u0435\u0433\u0435\u0441\u0442\u0440\u0438\u0440\u0443\u0435\u0442\u0441\u044f \u0438 \u043b\u043e\u0433\u0438\u043d\u0438\u0442\u0441\u044f \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0430\u0445",
            Type.Player
        );
        this.addSettings(new Setting[]{RegisterMode, password, PasswordCount});
    }

    @EventTarget
    public void onSendPacket(EventReceivePacketPre event) {
        Packet<?> packetp = event.getPacket();
        if (packetp instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket sPacketChat = (GameMessageS2CPacket)event.getPacket();
            String rawMessage = sPacketChat.content().getString();
            if (rawMessage.contains("/reg")
                || rawMessage.contains("/register")
                || rawMessage.contains("\u0417\u0430\u0440\u0435\u0433\u0438\u0441\u0442\u0440\u0438\u0440\u0443\u0439\u0442\u0435\u0441\u044c")) {
                String pass = "";

                for (int i = 0; (float)i < PasswordCount.getValue(); i++) {
                    pass = pass + " " + password.getCurrentText();
                }

                PacketHelper.Values.sendSilentChat("/register" + pass);
                ChatHelper.addChatMessage("Your password: " + Formatting.RED + password.getCurrentText());
                NotificationManager.publicity("AutoAuth", "You are successfully registered!", 4, NotificationType.SUCCESS);
            } else if (rawMessage.contains("\u0410\u0432\u0442\u043e\u0440\u0438\u0437\u0443\u0439\u0442\u0435\u0441\u044c") || rawMessage.contains("/l")) {
                String pass = "";

                for (int i = 0; (float)i < PasswordCount.getValue(); i++) {
                    pass = pass + " " + password.getCurrentText();
                }

                PacketHelper.Values.sendSilentChat("/login" + pass);
                NotificationManager.publicity("AutoAuth", "You are successfully login!", 4, NotificationType.SUCCESS);
            }
        }
    }
}
