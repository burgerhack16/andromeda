package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.input.EventSprint;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.MoreKB;
import base.client.feature.impl.exploit.TeleportBack;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;

public class Sprint extends Module {
    public static ModeSetting Mode;
    public static ModeSetting AllDirCondition;
    public static BooleanSetting IgnoreFoodLevel;
    public static BooleanSetting IgnoreBlind;

    public Sprint() {
        super(
            "Sprint",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u043a\u043e\u043d\u0442\u0440\u043e\u043b\u0438\u0440\u043e\u0432\u0430\u0442\u044c \u0441\u043f\u0440\u0438\u043d\u0442",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Vanilla", () -> true, "NoSprint", "AllDir", "Vanilla", "Legit");
        AllDirCondition = new ModeSetting("AllDir Condition", "Always", () -> true, "Only Ground", "Only Air", "Always");
        IgnoreFoodLevel = new BooleanSetting("Ignore Food Level", false, () -> !Mode.getCurrentMode().equals("NoSprint"));
        IgnoreBlind = new BooleanSetting("Ignore Blind", false, () -> !Mode.getCurrentMode().equals("NoSprint"));
        this.addSettings(new Setting[]{Mode, AllDirCondition, IgnoreFoodLevel, IgnoreBlind});
    }

    @EventTarget
    public void onEMI(EventMoveInput e) {
        String var2 = Mode.getCurrentMode();
        switch (var2) {
            case "Legit":
            case "Vanilla":
            case "AllDir":
                if (e.isForward() && !e.isBackward() && !e.isSneak() && !MoreKB.issprintblocked) {
                    e.setSprint(true);
                }
        }
    }

    @EventTarget
    public void onSprint(EventSprint e) {
        if (!Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()) {
            if (Mode.getCurrentMode().equals("NoSprint")) {
                e.setSprint(false);
                if (!mc.player.isSprinting()) {
                    e.cancel();
                }
            } else if (Mode.getCurrentMode().equals("AllDir")) {
                if (!mc.player.isInSneakingPose() && acceptAllDir()) {
                    e.setSprint(true);
                }

                if (mc.player.isSprinting() == e.isSprint()) {
                    e.cancel();
                }
            } else if (Mode.getCurrentMode().equals("Vanilla")) {
                if (!mc.player.isInSneakingPose() && MoveUtil.getmf() > 0.0F) {
                    e.setSprint(true);
                }

                if (mc.player.isSprinting() == e.isSprint()) {
                    e.cancel();
                }
            }
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        if (Mode.getCurrentMode().equals("NoSprint")) {
            mc.player.setSprinting(false);
        } else if (Mode.getCurrentMode().equals("AllDir")) {
            if (!mc.player.isInSneakingPose() && acceptAllDir()) {
                mc.player.setSprinting(true);
            } else {
                mc.player.setSprinting(false);
            }
        } else if (Mode.getCurrentMode().equals("Vanilla")) {
            if (!mc.player.isInSneakingPose() && MoveUtil.getmf() > 0.0F) {
                mc.player.setSprinting(true);
            } else {
                mc.player.setSprinting(false);
            }
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
    }

    public static boolean canusesprint() {
        if (Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState() && TeleportBack.Mode.getCurrentMode().equals("Matrix")) {
            return false;
        } else if (!Client.instance.featureManager.getModuleByClass(Sprint.class).getState()) {
            return MoveUtil.getmf() > 0.0F;
        } else if (Mode.getCurrentMode().equals("NoSprint")) {
            return false;
        } else {
            return Mode.getCurrentMode().equals("AllDir") ? acceptAllDir() : MoveUtil.getmf() > 0.0F;
        }
    }

    public static boolean acceptAllDir() {
        if (Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState() && TeleportBack.Mode.getCurrentMode().equals("Matrix")) {
            return false;
        } else {
            PacketHelper.Values pc = Client.instance.packet;
            if (AllDirCondition.getCurrentMode().equals("Only Ground") && !pc.LastGround) {
                return MoveUtil.getmf() > 0.0F;
            } else {
                return AllDirCondition.getCurrentMode().equals("Only Air") && pc.LastGround
                    ? MoveUtil.getmf() > 0.0F
                    : MoveUtil.ismovingmfms() && Mode.getCurrentMode().equals("AllDir");
            }
        }
    }

    public static boolean canignoreFood() {
        return !Client.instance.featureManager.getModuleByClass(Sprint.class).getState() ? false : IgnoreFoodLevel.getState();
    }

    public static boolean canignoreBlind() {
        return !Client.instance.featureManager.getModuleByClass(Sprint.class).getState() ? false : IgnoreBlind.getState();
    }
}
