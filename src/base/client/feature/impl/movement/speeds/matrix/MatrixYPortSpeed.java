package base.client.feature.impl.movement.speeds.matrix;

import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.impl.movement.Step;
import base.client.helpers.Helper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;

public class MatrixYPortSpeed {
    static boolean jumping;
    static int index1;

    public MatrixYPortSpeed() {
    }

    public static void onenable() {
        jumping = false;
        index1 = 0;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!jumping) {
            e.cancel();
        }

        return e;
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        if (Step.isstepping()) {
            index1 = 0;
            return e;
        } else if (Helper.mc.player.isSwimming()) {
            return e;
        } else {
            if (Helper.mc.player.isOnGround()) {
                sjump();
                MoveUtil.smartstrafe();
            } else if (!Helper.mc.player.isUsingItem() && !Helper.mc.player.isSneaking()) {
                if (index1 == 1) {
                    MoveUtil.minsmartstrafe(0.2499);
                }

                if (index1 > 1 && index1 < 5 && !ACUtil.matrixboost2()) {
                    if (MoveUtil.getspeed2() > 0.2
                        && MoveUtil.getspeed2() < 0.25
                        && MoveUtil.getdir() != -1.0F
                        && RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) < 22.0F) {
                        double prevmot = MoveUtil.getspeed2();
                        MoveUtil.maximize2speed(0.2495, 1.0015);
                    } else if (MoveUtil.getspeed2() < 0.3
                        && MoveUtil.getspeed2() > 0.2
                        && MoveUtil.getdir() != -1.0F
                        && RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 44.0F) {
                        if (RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 130.0F) {
                            double bstn = 0.1999;
                            if (MoveUtil.isdiag()) {
                                bstn = 0.0;
                            }

                            MoveUtil.addmotX(xt * bstn);
                            MoveUtil.addmotZ(zt * bstn);
                        } else {
                            MoveUtil.limit2speed(0.1999);
                            MoveUtil.smartstrafe();
                        }
                    }
                }

                if (index1 == 1) {
                    MoveUtil.smartstrafe();
                } else if (index1 == 5) {
                    MoveUtil.limit2speed(0.08);
                    MoveUtil.setmotY(-0.95);
                    MoveUtil.smartstrafe();
                } else if (index1 == 6) {
                    MoveUtil.smartstrafe(0.2499);
                }
            }

            index1++;
            return e;
        }
    }

    private static void sjump() {
        jumping = true;
        Helper.mc.player.jump();
        jumping = false;
        index1 = 0;
    }
}
