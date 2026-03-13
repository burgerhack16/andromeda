package base.client.feature.impl.movement.speeds.other;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.feature.impl.movement.Speed;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;

public class OtherGroundSpeed {
    public OtherGroundSpeed() {
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        e.cancel();
        return e;
    }

    public static void onEventOnMovePost(double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        if (Helper.mc.player.isOnGround() && Helper.mc.player.verticalCollision) {
            String var5 = Speed.GrMode.getCurrentMode();
            switch (var5) {
                case "Strafe":
                    MoveUtil.smartstrafe((double)Speed.GroundStrafe.getValue());
                    break;
                case "MotionBoost":
                    MoveUtil.addmotXZ((double)Speed.GroundBst.getValue() * xt, (double)Speed.GroundBst.getValue() * zt);
                    break;
                case "MotionMult":
                    MoveUtil.mult2ds((double)Speed.GroundMult.getValue());
            }
        }
    }
}
