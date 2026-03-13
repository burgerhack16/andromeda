package base.client.feature.impl.movement.speeds.polar;

import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.helpers.Helper;
import base.client.helpers.utils.MoveUtil;

public class PolarBasicSpeed {
    static boolean jumping;
    static int index1;
    static int index2;

    public PolarBasicSpeed() {
    }

    public static void onenable() {
        jumping = false;
        index1 = 0;
        index2 = -1;
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        if (!Helper.mc.player.isUsingItem() && !Helper.mc.player.isSwimming() && !Helper.mc.player.isSneaking()) {
            double bstn = 0.00249;
            MoveUtil.addmotXZ(xt * bstn, zt * bstn);
            index1++;
            return e;
        } else {
            return e;
        }
    }
}
