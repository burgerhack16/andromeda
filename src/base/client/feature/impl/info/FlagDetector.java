package base.client.feature.impl.info;

import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.util.Formatting;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

public class FlagDetector extends Module {
    public static ModeSetting messageSuffix = new ModeSetting(
        "Message Suffix", "Default", () -> true, "Default", "FlagStep", "Detected", "Detectado", "Erkannt"
    );
    public static BooleanSetting HideSkippedFlags = new BooleanSetting("Hide Skipped Flags", true, () -> true);
    public static BooleanSetting ShowTpPos = new BooleanSetting("Show Tp Pos", true, () -> true);
    public static BooleanSetting ShowTpId = new BooleanSetting("Show Tp Id", false, () -> true);
    public static BooleanSetting ShowFlagCount = new BooleanSetting("Show Flag Count", false, () -> true);
    public static int flagcounter = 0;

    public FlagDetector() {
        super(
            "FlagDetector",
            "\u041f\u043e\u0434\u0441\u0447\u0438\u0442\u044b\u0432\u0430\u0435\u0442 \u0447\u0438\u0441\u043b\u043e \u0444\u043b\u0430\u0433\u043e\u0432",
            Type.Info
        );
        this.addSettings(new Setting[]{messageSuffix, ShowTpPos, ShowTpId, HideSkippedFlags, ShowFlagCount});
    }

    @Override
    public void onEnable() {
        flagcounter = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            PlayerPositionLookS2CPacket packetIn = (PlayerPositionLookS2CPacket)event.getPacket();
            if (!HideSkippedFlags.isEnabled()) {
                ChatHelper.addChatMessage(generatemessage(packetIn));
            }
        }
    }

    public static String generatemessage(PlayerPositionLookS2CPacket s08) {
        flagcounter++;
        String mess = messageSuffix.getCurrentMode();

        Object suffix = switch (mess) {
            case "FlagStep" -> "\u0424\u043b\u0430\u0433 \u0437\u0430 \u0448\u0430\u0433 \u043d\u0430";
            case "Detected" -> "Flag Detected";
            case "Detectado" -> "La ca\u00edda detectado";
            case "Erkannt" -> "R\u00fcckschlag erkannt";
            default -> "\u0424\u043b\u0430\u0433 \u043d\u0430";
        };
        if (ShowTpPos.isEnabled() || ShowTpId.isEnabled() || ShowFlagCount.isEnabled()) {
            suffix = suffix + ": ";
        }

        mess = Formatting.WHITE.toString() + suffix;
        if (ShowTpPos.isEnabled()) {
            mess = mess
                + Formatting.GREEN
                + s08.change().position().x
                + " "
                + Formatting.GREEN
                + s08.change().position().y
                + " "
                + Formatting.GREEN
                + s08.change().position().z;
        }

        if (ShowTpId.isEnabled()) {
            mess = mess + " " + Formatting.GREEN + s08.teleportId();
        }

        if (ShowFlagCount.isEnabled()) {
            mess = mess + " " + Formatting.GREEN + flagcounter;
        }

        return mess;
    }
}
