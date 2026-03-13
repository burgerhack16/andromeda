package base.client.feature.impl.combat.velocities.grim;

import base.client.Client;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.impl.combat.Velocity;
import base.client.feature.impl.movement.Speed;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class VelocityGrim2372 {
    public VelocityGrim2372() {
    }

    public static EventReceivePacketPre proccesPacketPre(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == Velocity.mc.player.getId();
        if (iss12) {
            if (Client.instance.featureManager.getModuleByClass(Speed.class).getState()) {
                return e;
            }

            Velocity.ticks = MoveUtil.getspeed3() < 0.01 ? 1 : 3;
            e.cancel();
            Velocity.mc.player.swingHand(Hand.MAIN_HAND);
            if (MoveUtil.getspeed3() > 0.01) {
                PacketHelper.Values.sendPacket(new LookAndOnGround(pc.LastYaw, pc.LastPitch, false, false), 10, true);
                TimerUtil.setTimerspeed(0.4984);
            }

            PacketHelper.Values.sendPacket(
                new PlayerActionC2SPacket(
                    Action.STOP_DESTROY_BLOCK,
                    Velocity.mc.player.getBlockPos(),
                    Direction.UP,
                    Velocity.mc.world.getPendingUpdateManager().incrementSequence().getSequence()
                )
            );
            Velocity.mc.player.swingHand(Hand.MAIN_HAND);
        }

        return e;
    }

    public static void proccesMove() {
        PacketHelper.Values pc = Client.instance.packet;
        if (Velocity.ticks > 0) {
            if (Velocity.prevMot.equals(Vec3d.ZERO)) {
                Velocity.prevMot = Velocity.mc.player.getVelocity();
            }

            MoveUtil.stop3();
        } else if (!Velocity.prevMot.equals(Vec3d.ZERO)) {
            MoveUtil.stop3();
            TimerUtil.setTimerspeed(1.0F);
        }
    }

    public static EventSendPacketCancel proccesPacketsend(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket c03 = (PlayerMoveC2SPacket)e.getPacket();
            if (Velocity.ticks > 0) {
                Velocity.ticks--;
            }
        }

        return e;
    }

    public static void proccesPacketsend() {
        PacketHelper.Values pc = Client.instance.packet;
        if (Velocity.ticks > 0) {
            Velocity.mc.player.swingHand(Hand.MAIN_HAND);
            Vec3d vec = Velocity.mc.player.getRotationVector(Velocity.mc.player.getYaw(), Velocity.mc.player.getPitch());
            new BlockHitResult(vec, Velocity.mc.player.getHorizontalFacing(), Velocity.mc.player.getBlockPos(), true);
            PacketHelper.Values.sendPacket(
                new PlayerActionC2SPacket(
                    Action.STOP_DESTROY_BLOCK,
                    Velocity.mc.player.getBlockPos(),
                    Direction.UP,
                    Velocity.mc.world.getPendingUpdateManager().incrementSequence().getSequence()
                )
            );
            Velocity.mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
