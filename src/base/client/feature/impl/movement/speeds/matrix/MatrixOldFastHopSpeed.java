package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.impl.movement.LongJump;
import base.client.feature.impl.movement.Speed;
import base.client.feature.impl.movement.Step;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class MatrixOldFastHopSpeed {
    static int index1;
    static int index2;
    static int groundstate;

    public MatrixOldFastHopSpeed() {
    }

    public static void onenable() {
        groundstate = 0;
        index1 = 0;
        index2 = 0;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        e.cancel();
        return e;
    }

    public static void onEventTick() {
        Helper.mc.player.setOnGround(false);
    }

    public static void onEventOnMovePost(double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        double mult = 1.999;
        if (Helper.mc.player.verticalCollision && pc.LastGround) {
            if (Step.isstepping()) {
                return;
            }

            if (Speed.NGSpeedBypass.isEnabled()) {
                PacketHelper.Values.sendPacket(new OnGroundOnly(false, Helper.mc.player.horizontalCollision), 10, true);
            }

            pc.LastGPosX = pc.LastPosX;
            pc.LastGPosY = pc.LastPosY;
            pc.LastGPosZ = pc.LastPosZ;
            PacketHelper.Values.sendPacket(
                new PositionAndOnGround(pc.LastPosX + xt * mult, pc.LastPosY + 0.42, pc.LastPosZ + zt * mult, false, Helper.mc.player.horizontalCollision), 10, true
            );
            if (Speed.Ver188MM.isEnabled()) {
                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, false, Helper.mc.player.horizontalCollision), 10, true);
                Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, true, false));
            } else {
                pc.LastTpNum++;
                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, true, false));
            }

            LongJump.timerfromlastflaglong.reset();
            Helper.mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
            index2 = 1;
            MoveUtil.smartstrafe((double)Speed.mfhspeed.getValue());
            MoveUtil.setmotY(0.4234);
            index1 = 0;
            TimerUtil.setTimerspeed(Speed.LowTimer.getValue());
        }

        if (index1 >= 1 && index1 <= 12) {
            MoveUtil.addmotY(0.003);
        }

        index1++;
    }

    public static EventReceivePacketPre onReceivePacketPost(EventReceivePacketPre e) {
        boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == Helper.mc.player.getId();
        if (iss12) {
            e.cancel();
        }

        return e;
    }
}
