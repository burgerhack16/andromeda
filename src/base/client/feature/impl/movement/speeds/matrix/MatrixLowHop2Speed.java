package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.impl.movement.Step;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;

public class MatrixLowHop2Speed {
    static int index1;
    static int index2;
    static boolean jumping;

    public MatrixLowHop2Speed() {
    }

    public static void onenable() {
        jumping = false;
        index1 = 0;
        index2 = 0;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!jumping) {
            e.cancel();
        }

        return e;
    }

    public static void onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        double nx = pc.LastPosX + 1000.0 + Math.random() * 10000.0;
        double nz = pc.LastPosZ + 1000.0 + Math.random() * 10000.0;
        if (Step.isstepping()) {
            index1 = 0;
        } else {
            if (Helper.mc.player.verticalCollision && Helper.mc.player.isOnGround()) {
                index1 = 0;
            }

            if (index1 == 0) {
                double sp = MoveUtil.getspeed2();
                sjump();
                if (MoveUtil.getspeed2() < 0.4) {
                    MoveUtil.mult2ds(1.1);
                }
            }

            if (index1 == 2) {
                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                pc.LastTpNum++;
                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, Helper.mc.player.horizontalCollision), 10, true);
                PacketHelper.Values.sendPacket(new PositionAndOnGround(nx, pc.LastPosY, nz, pc.LastGround, Helper.mc.player.horizontalCollision), 10, true);
                pc.LastTpNum++;
                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                Helper.mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                MoveUtil.setmotY(-0.078);
                MoveUtil.limit2speed(0.2495);
            }

            index1++;
        }
    }

    private static void sjump() {
        jumping = true;
        Helper.mc.player.jump();
        jumping = false;
        index1 = 0;
    }
}
