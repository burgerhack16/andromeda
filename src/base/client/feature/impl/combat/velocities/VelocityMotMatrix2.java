package base.client.feature.impl.combat.velocities;

import base.client.Client;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

public class VelocityMotMatrix2 {
    public VelocityMotMatrix2() {
    }

    public static EventReceivePacketPre proccesPacket(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
        double bstn1 = 0.05;
        if (!(s12.getVelocityY() < 0.1) && !(s12.getVelocityY() > 0.5) && !(Math.abs(s12.getVelocityX()) > 1.0) && !(Math.abs(s12.getVelocityZ()) > 1.0)
            || Helper.mc.player.isOnGround() && Helper.mc.player.verticalCollision) {
            MoveUtil.setmotY(s12.getVelocityY());
            e.cancel();
        } else {
            e.cancel();
        }

        return e;
    }
}
