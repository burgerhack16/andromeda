package base.client.feature.impl.movement.flights.vanilla;

import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.impl.movement.Flight;
import base.client.helpers.Helper;
import base.client.helpers.utils.MoveUtil;

public class MotionFlight {
    public MotionFlight() {
    }

    public static EventPreMotion onEventPreMotion(EventPreMotion e) {
        if (Flight.SpoofGround.isEnabled()) {
            e.setOnGround(true);
            Flight.groundstate = 2;
        }

        if (Flight.NoCliping.isEnabled()) {
            Helper.mc.player.noClip = true;
        }

        return e;
    }

    public static void onEventOnMovePost() {
        MoveUtil.ssmartstrafe(Helper.mc.player.isSprinting() ? (double)Flight.SHorSpeed.getValue() : (double)Flight.HorSpeed.getValue());
        MoveUtil.setmotY(0.0);
        if (MoveUtil.motYstate() > 0) {
            MoveUtil.setmotY((double)Flight.VerSpeed.getValue());
        }

        if (MoveUtil.motYstate() < 0) {
            MoveUtil.setmotY((double)(-Flight.VerSpeed.getValue()));
        }
    }
}
