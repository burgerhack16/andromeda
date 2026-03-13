package base.client.feature.impl.combat.velocities;

import base.client.Client;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;

public class VelocityMatrix {
    public VelocityMatrix() {
    }

    public static EventReceivePacketPre proccesPacket(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (!pc.LastGround) {
            PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
            pc.LastTpNum++;
            PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
            Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, true));
            PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, Helper.mc.player.horizontalCollision), 10, true);
            PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
            pc.LastTpNum++;
            PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
            Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, true));
            MoveUtil.setmotY(-0.078);
            MoveUtil.limit2speed(0.2);
            if (MoveUtil.getspeed2() < 0.2) {
                MoveUtil.strafe(0.1);
            }

            e.cancel();
        }

        return e;
    }
}
