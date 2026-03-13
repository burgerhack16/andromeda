package base.client.feature.impl.combat.velocities;

import base.client.Client;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.impl.combat.Velocity;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

public class VelocityMotMatrix {
    public VelocityMotMatrix() {
    }

    public static EventReceivePacketPre proccesPacket(EventReceivePacketPre e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
        double bstn1 = 0.0;
        pc.lastVeltimer.reset();
        e.cancel();
        Velocity.prevMot = Helper.mc.player.getVelocity();
        double prevSpeed = MoveUtil.getspeed2();
        if (Helper.mc.player.isOnGround() && ACUtil.isground() ? MoveUtil.motYstateh() : MoveUtil.getspeed2() > 0.2) {
        }

        Velocity.ticks = 20;
        return e;
    }

    public static void proccesMove() {
        double yawt = Math.toRadians((double)Helper.mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (Velocity.ticks == 20) {
            if (Helper.mc.player.getVelocity().y > 0.0 && CombatUtil.fallDistance > 0.0F) {
            }

            if (Helper.mc.player.getVelocity().y < 0.0 && CombatUtil.fallDistance > 0.0F) {
            }
        }

        if (Helper.pc.airpackets > 1 && Velocity.ticks > 18 && MoveUtil.getspeed2() > 0.25) {
            MoveUtil.addmotXZ(xt * 0.009, zt * 0.009);
        }

        if (Velocity.ticks > 0) {
            Velocity.ticks--;
        }
    }
}
