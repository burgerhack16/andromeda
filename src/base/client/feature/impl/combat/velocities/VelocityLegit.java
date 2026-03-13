package base.client.feature.impl.combat.velocities;

import base.client.Client;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.impl.combat.Velocity;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

public class VelocityLegit {
    public VelocityLegit() {
    }

    public static EventReceivePacketPost proccesPacket(EventReceivePacketPost e) {
        boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == Velocity.mc.player.getId();
        if (iss12 && Velocity.modifynexts12) {
            MoveUtil.mult2ds(0.6);
        }

        return e;
    }

    public static EventReceivePacketPre proccesPacketPre(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket
            && Velocity.DoubleReduce.isEnabled()
            && Velocity.DRM.getCurrentMode().equals("Simple2")
            && !pc.lastC02timer.hasTimeElapsed((long)Velocity.LTimeFromLastAttack.getValue(), false)) {
            EntityVelocityUpdateS2CPacket packetp = (EntityVelocityUpdateS2CPacket)e.getPacket();
            double lastMotX = Velocity.mc.player.getVelocity().getX();
            double lastMotY = Velocity.mc.player.getVelocity().getY();
            double lastMotZ = Velocity.mc.player.getVelocity().getZ();
            MoveUtil.setmotXYZ(lastMotX, lastMotY, lastMotZ);
            if (!Velocity.isgoodmotion()) {
                Velocity.modifynexts12 = true;
            }
        }

        return e;
    }

    public static void proccesMove(double yawt, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        boolean wasjump = false;
        if (Velocity.LegitJump.isEnabled()
            && Velocity.mc.player.verticalCollision
            && Velocity.mc.player.isOnGround()
            && Velocity.mc.player.isSprinting()
            && !Velocity.veltimer.hasTimeElapsed(60L, false)
            && Velocity.legitjump()) {
            wasjump = true;
        }

        if (!Velocity.isgoodmotion()) {
            if (!wasjump
                && Velocity.DoubleReduce.isEnabled()
                && Velocity.DRM.getCurrentMode().equals("Simple1")
                && !Velocity.veltimer.hasTimeElapsed((long)Velocity.LTimeFromKB.getValue(), false)
                && !pc.lastC02timer.hasTimeElapsed((long)Velocity.LTimeFromLastAttack.getValue(), false)) {
                MoveUtil.mult2ds((double)Velocity.LegitReduceMult.getValue());
            }

            if (Velocity.LegitTimer.isEnabled()) {
                if ((float)Velocity.ticksfromkb <= Velocity.LegitTimerTicks.getValue() - 1.0F) {
                    TimerUtil.setTimerspeed(Velocity.LegitTimerVal.getValue());
                } else if ((float)Velocity.ticksfromkb > Velocity.LegitTimerTicks.getValue() - 1.0F
                    && TimerUtil.getTimerspeed() == Velocity.LegitTimerVal.getValue()) {
                    TimerUtil.setTimerspeed(1.0F);
                }
            }
        }

        if (Velocity.LegitTimer.isEnabled()
            && (float)Velocity.ticksfromkb > Velocity.LegitTimerTicks.getValue() - 1.0F
            && TimerUtil.getTimerspeed() == Velocity.LegitTimerVal.getValue()) {
            TimerUtil.setTimerspeed(1.0F);
        }
    }
}
