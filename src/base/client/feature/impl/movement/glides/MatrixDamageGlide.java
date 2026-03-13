package base.client.feature.impl.movement.glides;

import base.client.Client;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.Glide;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;

public class MatrixDamageGlide {
    public MatrixDamageGlide() {
    }

    public static void onEventOnMovePost(double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        if (Glide.index2 == 1) {
            if (pc.lastVeltimer.hasTimeElapsed(1300L, false) && Glide.index1 > 4) {
                Glide.index2 = 0;
            }

            MoveUtil.setmotY(-1.0E-5);
            if (Glide.index6 == 1) {
                Glide.index6--;
                TimerUtil.setTimerspeed(1.0F);
            }
        }

        if (!Glide.Ver188MM.isEnabled() && (double)CombatUtil.fallDistance > 2.9 && Glide.index2 == 0) {
            CombatUtil.resetfd();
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
            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(Helper.mc.player), 10);
            PacketHelper.Values.sendPacket(
                new PositionAndOnGround(
                    Helper.mc.player.getX(),
                    Helper.mc.player.getY(),
                    Helper.mc.player.getZ(),
                    true,
                    Helper.mc.player.horizontalCollision
                ),
                10
            );
            if (Disabler.notimerbalance()) {
                TimerUtil.setTimerspeed(0.31);
            }

            Glide.index7 = 3;
            Glide.index2 = 1;
            Glide.index6 = 1;
            Glide.index1 = 0;
        }

        Glide.index1++;
    }

    public static EventPreMotion onEventPreMotion(EventPreMotion e) {
        if (Glide.Ver188MM.isEnabled() && (double)CombatUtil.fallDistance > 2.9 && Glide.index2 == 0) {
            CombatUtil.resetfd();
            PacketHelper.Values.sendPacket(new PositionAndOnGround(e.getPosX(), e.getPosY(), e.getPosZ(), true, Helper.mc.player.horizontalCollision), 10, true);
            PacketHelper.Values.sendPacket(new PositionAndOnGround(e.getPosX(), e.getPosY(), e.getPosZ(), false, Helper.mc.player.horizontalCollision), 10, true);
            if (Disabler.notimerbalance()) {
                TimerUtil.setTimerspeed(0.31);
            }

            Glide.index7 = 3;
            Glide.index2 = 1;
            Glide.index6 = 1;
            Glide.index1 = 0;
        }

        if (Glide.index7 > 0) {
            Glide.index7--;
            e.setYaw(Helper.pc.LastYaw);
            e.setPitch(Helper.pc.LastPitch);
        }

        return e;
    }
}
