package base.client.feature.impl.movement.speeds.other;

import base.client.event.events.impl.motion.EventOnJump;
import base.client.feature.impl.movement.Speed;
import base.client.helpers.Helper;
import base.client.helpers.utils.MoveUtil;

public class OtherSimpleHopSpeed {
    public OtherSimpleHopSpeed() {
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!Speed.jumping) {
            e.cancel();
        }

        return e;
    }

    public static void onEventOnMovePost(double xt, double zt) {
        if (Helper.mc.player.isOnGround() && Helper.mc.player.verticalCollision) {
            Speed.sjump();
            if (Speed.VerGroundModify.isEnabled()) {
                String var7 = Speed.HopVMode.getCurrentMode();
                switch (var7) {
                    case "Boost":
                        MoveUtil.addmotY((double)Speed.HopVBst.getValue());
                        break;
                    case "Mult":
                        MoveUtil.setmotY(Helper.mc.player.getVelocity().y * (double)Speed.HopVMult.getValue());
                }
            }

            if (Speed.HorGroundModify.isEnabled()) {
                String var8 = Speed.HopHMode.getCurrentMode();
                switch (var8) {
                    case "Strafe":
                        MoveUtil.smartstrafe((double)Speed.HopStrafe.getValue());
                        break;
                    case "MotionBoost":
                        MoveUtil.addmotXZ((double)Speed.HopBst.getValue() * xt, (double)Speed.HopBst.getValue() * zt);
                        break;
                    case "MotionMult":
                        MoveUtil.mult2ds((double)Speed.HopMult.getValue());
                }
            }
        } else {
            String var4 = Speed.HopHMode.getCurrentMode();
            switch (var4) {
                case "Strafe":
                    MoveUtil.smartstrafe((double)Speed.HopStrafe.getValue());
                    break;
                case "MotionBoost":
                    MoveUtil.addmotXZ((double)Speed.HopBst.getValue() * xt, (double)Speed.HopBst.getValue() * zt);
                    break;
                case "MotionMult":
                    MoveUtil.mult2ds((double)Speed.HopMult.getValue());
            }

            var4 = Speed.HopVMode.getCurrentMode();
            switch (var4) {
                case "Boost":
                    MoveUtil.addmotY((double)Speed.HopVBst.getValue());
                    break;
                case "Mult":
                    MoveUtil.setmotY(Helper.mc.player.getVelocity().y * (double)Speed.HopVMult.getValue());
            }
        }
    }
}
