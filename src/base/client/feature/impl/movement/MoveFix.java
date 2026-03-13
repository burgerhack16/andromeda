package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMove;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.util.math.MathHelper;

public class MoveFix extends Module {
    boolean lastpacketyaw = false;
    public static boolean needspoofyaw = false;
    public static float RealYaw = 0.0F;
    public static boolean lastcansprint = false;
    public static ModeSetting MoveMode = new ModeSetting("Type", "Self", () -> true, "Target", "Self");
    public static ModeSetting SMode = new ModeSetting("Sprint Mode", "Correct", () -> true, "Correct", "AllDir", "NoSprint");

    public MoveFix() {
        super("MoveFix", "\u0424\u0438\u043a\u0441\u0438\u0442 \u0434\u0430", Type.Movement);
        this.addSettings(new Setting[]{MoveMode, SMode});
    }

    @EventTarget
    @Override
    public void onEnable() {
        if (mc.player != null) {
            RealYaw = mc.player.getYaw();
        }

        needspoofyaw = false;
        lastcansprint = false;
        this.lastpacketyaw = false;
        super.onEnable();
    }

    @EventTarget
    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void eoj(EventOnJump e) {
        if (needspoofyaw) {
            e.setYaw(getfixedyaw(e.getYaw()));
        }
    }

    @EventTarget
    public void eom(EventOnMove e) {
        if (needspoofyaw) {
            e.setYaw(getfixedyaw(e.getYaw()));
        }
    }

    @EventTarget
    public void emi(EventMoveInput e) {
        if (needspoofyaw) {
            int states = calcmovementinput();
            boolean mfda = e.getfor() != 0.0F;
            boolean msda = e.getstrafe() != 0.0F;
            if (!mfda && !msda) {
                e.forward = false;
                e.backward = false;
                e.left = false;
                e.right = false;
            } else {
                if (states == 10) {
                    e.forward = false;
                    e.backward = true;
                    e.left = false;
                    e.right = false;
                }

                if (states == 0) {
                    e.forward = true;
                    e.backward = false;
                    e.left = false;
                    e.right = false;
                }

                if (states == -1) {
                    e.forward = true;
                    e.backward = false;
                    e.left = false;
                    e.right = true;
                }

                if (states == 1) {
                    e.forward = true;
                    e.backward = false;
                    e.left = true;
                    e.right = false;
                }

                if (states == -2) {
                    e.forward = false;
                    e.backward = false;
                    e.left = false;
                    e.right = true;
                }

                if (states == 2) {
                    e.forward = false;
                    e.backward = false;
                    e.left = true;
                    e.right = false;
                }

                if (states == -3) {
                    e.forward = false;
                    e.backward = true;
                    e.left = false;
                    e.right = true;
                }

                if (states == 3) {
                    e.forward = false;
                    e.backward = true;
                    e.left = true;
                    e.right = false;
                }
            }
        }
    }

    public static int calcmovementinput() {
        int states = 0;
        float startfloat = MoveUtil.getdir();
        if (MoveUtil.getdir() == -1.0F) {
            startfloat = mc.player.getYaw();
        }

        if (MoveMode.getCurrentMode().equals("Target")) {
            startfloat = RealYaw;
        }

        boolean nextcansprint = true;
        float bestdir = MathHelper.wrapDegrees(RealYaw);
        float ryaw = MathHelper.wrapDegrees(RealYaw);
        float val = 45.0F;
        float result1 = RotationUtils.addyaw(ryaw, val);
        float result2 = RotationUtils.yawdiff(startfloat, result1);
        double bestdiff = 9999.0;
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = true;
            states = 1;
        }

        val = -45.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = true;
            states = -1;
        }

        val = 90.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = false;
            states = 2;
        }

        val = 135.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = false;
            states = 3;
        }

        val = -90.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = false;
            states = -2;
        }

        val = -135.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = false;
            states = -3;
        }

        val = 0.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = true;
            states = 0;
        }

        val = -180.0F;
        result1 = RotationUtils.addyaw(ryaw, val);
        result2 = RotationUtils.yawdiff(startfloat, result1);
        if ((double)result2 < bestdiff) {
            bestdiff = (double)result2;
            nextcansprint = false;
            states = 10;
        }

        if (SMode.getCurrentMode().equals("NoSprint")) {
            lastcansprint = false;
        } else if (SMode.getCurrentMode().equals("Correct")) {
            if (!nextcansprint && mc.player.isSprinting()) {
                mc.player.setSprinting(false);
            }

            lastcansprint = nextcansprint;
        } else if (SMode.getCurrentMode().equals("AllDir")) {
            lastcansprint = true;
        }

        return states;
    }

    public static float getfixedyaw(float prevyaw) {
        if (!Client.instance.featureManager.getModuleByClass(MoveFix.class).getState()) {
            return prevyaw;
        } else {
            return needspoofyaw ? RealYaw : prevyaw;
        }
    }
}
