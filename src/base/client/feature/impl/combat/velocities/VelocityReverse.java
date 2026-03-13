package base.client.feature.impl.combat.velocities;

import base.client.feature.impl.combat.Velocity;
import base.client.helpers.utils.MoveUtil;

public class VelocityReverse {
    public VelocityReverse() {
    }

    public static void proccesMove(double yawt, double xt, double zt) {
        if ((float)Velocity.ticksfromkb == Velocity.revtick.getValue()) {
            MoveUtil.mult2ds((double)Velocity.revmult.getValue());
            if (Velocity.reverseStrafe.isEnabled()) {
                MoveUtil.smartstrafe();
            } else {
                MoveUtil.mult2ds(-1.0);
            }

            if (Velocity.mc.player.getVelocity().getY() > 0.1 && Velocity.mc.player.fallDistance > 0.0 && Velocity.DownMR.isEnabled()) {
                MoveUtil.setmotY(-0.001);
            }
        }
    }
}
