package base.client.feature.impl.movement.flights.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.feature.impl.movement.Flight;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class MatrixTimerlessFlight {
    static boolean spoofingvanillahardflightcheck;

    public MatrixTimerlessFlight() {
    }

    public static void onenable() {
    }

    public static void onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        TimerUtil.setTimerspeed(Flight.LowTimer.getValue());
        MoveUtil.stop3();
        if (MoveUtil.getdir() != -1.0F) {
            if (Client.instance.featureManager.getModuleByClass(KillAuraNew.class).getState() && RotationUtils.lockedRots()) {
                pc.LastYaw = RotationUtils.lastyaw;
                pc.LastPitch = RotationUtils.lastpitch;
            }

            for (int i = 0; i < 6; i++) {
                PacketHelper.Values.sendPacket(new OnGroundOnly(false, Helper.mc.player.horizontalCollision), 10);
            }

            int tries = (int)Flight.TimerlessPackets.getValue();
            double mult1 = 0.3;

            for (int i = 0; i < tries; i++) {
                EntityUtil.dtp(xt * mult1, 0.0, zt * mult1);
                PacketHelper.Values.sendPacket(
                    new Full(
                        Helper.mc.player.getX(),
                        Helper.mc.player.getY(),
                        Helper.mc.player.getZ(),
                        pc.LastYaw,
                        pc.LastPitch,
                        false,
                        Helper.mc.player.horizontalCollision
                    ),
                    10
                );
            }

            pc.LastPosX = Helper.mc.player.getX();
            pc.LastPosY = Helper.mc.player.getY();
            pc.LastPosZ = Helper.mc.player.getZ();

            while (!Flight.CombatPackets.isEmpty()) {
                PacketHelper.Values.sendPacket(Flight.CombatPackets.pollFirst(), 5);
            }

            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(Helper.mc.player), 10);

            for (int i = 0; i < tries + 2; i++) {
                pc.LastTpNum++;
                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                Client.instance
                    .flagsch
                    .getFlags()
                    .addFirst(
                        new FlagHelper.SkippedFlag(
                            Helper.mc.player.getX(),
                            Helper.mc.player.getY(),
                            Helper.mc.player.getZ(),
                            pc.LastTpNum,
                            false,
                            false
                        )
                    );
            }

            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(Helper.mc.player), 10);
            EntityUtil.dtp(-xt * mult1 * (double)tries, 0.0, -zt * mult1 * (double)tries);

            for (int i = 0; i < tries; i++) {
                EntityUtil.dtp(xt * mult1, 0.0, zt * mult1);
                PacketHelper.Values.sendPacket(
                    new PositionAndOnGround(
                        Helper.mc.player.getX(),
                        Helper.mc.player.getY(),
                        Helper.mc.player.getZ(),
                        false,
                        Helper.mc.player.horizontalCollision
                    ),
                    10
                );
            }
        }
    }

    public static EventSendPacketBlink onEventSendPacketBlink(EventSendPacketBlink e) {
        if (e.getPermissionidstate() < 5 && (e.getPacket() instanceof PlayerInteractEntityC2SPacket || e.getPacket() instanceof HandSwingC2SPacket || e.getPacket() instanceof ClientCommandC2SPacket)
            )
         {
            e.cancel();
            Flight.CombatPackets.add(e.getPacket());
        }

        if (e.getPermissionidstate() < 5 && e.getPacket() instanceof PlayerMoveC2SPacket) {
            e.cancel();
        }

        return e;
    }
}
