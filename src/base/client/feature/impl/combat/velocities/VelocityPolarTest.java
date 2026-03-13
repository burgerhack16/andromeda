package base.client.feature.impl.combat.velocities;

import base.client.Client;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.impl.combat.Velocity;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

public class VelocityPolarTest {
    public VelocityPolarTest() {
    }

    public static EventReceivePacketPost proccesPacket(EventReceivePacketPost e) {
        return e;
    }

    public static EventReceivePacketPre proccesPacketPre(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
            Vec3d savedmot = Velocity.mc.player.getVelocity();
            MoveUtil.setmotXYZ(s12.getVelocityX(), s12.getVelocityY(), s12.getVelocityZ());
            if (!Velocity.isgoodmotion() && MoveUtil.getspeed2() > 0.1 && Velocity.polarticks > 70 && !Velocity.mc.player.isOnGround()) {
                Velocity.polarticks = 0;
                e.cancel();
            }

            MoveUtil.setmotXYZ(savedmot);
        }

        return e;
    }

    public static void proccesMove(double yawt, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        boolean wasjump = false;
        if (Velocity.mc.player.verticalCollision
            && Velocity.mc.player.isOnGround()
            && Velocity.mc.player.isSprinting()
            && !Velocity.veltimer.hasTimeElapsed(60L, false)
            && Math.random() > 0.5) {
            Velocity.mc.player.jump();
            wasjump = true;
        }

        if (!Velocity.isgoodmotion()) {
        }

        Velocity.polarticks++;
    }
}
