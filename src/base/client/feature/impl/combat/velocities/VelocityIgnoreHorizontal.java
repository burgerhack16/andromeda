package base.client.feature.impl.combat.velocities;

import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.impl.combat.Velocity;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.client.MinecraftClient;

public class VelocityIgnoreHorizontal {
    public VelocityIgnoreHorizontal() {
    }

    public static EventReceivePacketPre proccesPacket(EventReceivePacketPre e) {
        EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
        MoveUtil.setmotY(s12.getVelocityY());
        e.cancel();
        return e;
    }

    public static void proccesMove(double yawt, double xt, double zt) {
        if ((float)Velocity.ticksfromkb < Velocity.BstTicks.getValue()) {
            if (Velocity.BstMode.getCurrentMode().equals("Mult")) {
                MoveUtil.mult2ds((double)Velocity.MultBst.getValue());
            } else {
                yawt = Math.toRadians((double)MinecraftClient.getInstance().player.getYaw());
                yawt = Math.toRadians((double)MoveUtil.getdir());
                xt = -Math.sin(yawt);
                zt = Math.cos(yawt);
                if (MoveUtil.getdir() == -1.0F) {
                    xt = 0.0;
                    zt = 0.0;
                }

                double mult = (double)Velocity.MotionBst.getValue();
                MoveUtil.addmotX(xt * mult);
                MoveUtil.addmotZ(zt * mult);
            }
        }
    }
}
