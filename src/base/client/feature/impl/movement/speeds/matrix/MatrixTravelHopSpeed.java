package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.Speed;
import base.client.feature.impl.movement.Step;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;

public class MatrixTravelHopSpeed {
    static boolean jumping;
    static int index1;
    static int index2;

    public MatrixTravelHopSpeed() {
    }

    public static void onenable() {
        jumping = false;
        index1 = 0;
        index2 = -1;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!jumping) {
            e.cancel();
        }

        return e;
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        if (Step.isstepping()) {
            index1 = 0;
            return e;
        } else {
            if (Helper.mc.player.verticalCollision && Helper.mc.player.isOnGround()) {
                sjump();
            }

            if (index1 < 13 && index1 >= 1) {
                double yawt = Math.toRadians((double)MoveUtil.getdir());
                xt = -Math.sin(yawt);
                zt = Math.cos(yawt);
                if (MoveUtil.getdir() == -1.0F) {
                    xt = 0.0;
                    zt = 0.0;
                }

                double mult = 0.06249;
                if (xt != 0.0 || zt != 0.0) {
                    for (int i = 0; (float)i < Speed.THP.getValue(); i++) {
                        Helper.mc
                            .player
                            .setPosition(
                                Helper.mc.player.getX() + xt * mult,
                                Helper.mc.player.getY(),
                                Helper.mc.player.getZ() + zt * mult
                            );
                        Disabler.savedabusepacket--;
                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(Helper.mc.player), 10);
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(
                                Helper.mc.player.getX(),
                                Helper.mc.player.getY(),
                                Helper.mc.player.getZ(),
                                Helper.mc.player.isOnGround(),
                                false
                            ),
                            10,
                            true
                        );
                    }

                    pc.LastPosX = Helper.mc.player.getX();
                    pc.LastPosY = Helper.mc.player.getY();
                    pc.LastPosZ = Helper.mc.player.getZ();
                }
            }

            index1++;
            return e;
        }
    }

    public static EventReceivePacketPre onReceivePacketPost(EventReceivePacketPre e) {
        boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == Helper.mc.player.getId();
        if (iss12) {
            e.cancel();
        }

        return e;
    }

    public static EventSendPacketCancel onEventSendPacketCancel(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (packetp instanceof LookAndOnGround c05) {
            e.cancel();
        } else if (packetp instanceof Full c06) {
            e.cancel();
            PacketHelper.Values.sendPacket(new PositionAndOnGround(c06.x, c06.y, c06.z, c06.onGround, c06.horizontalCollision));
        }

        if (packetp instanceof PlayerInteractItemC2SPacket c082) {
            e.setPacket(new PlayerInteractItemC2SPacket(c082.getHand(), c082.getSequence(), pc.LastYaw, pc.LastPitch));
        }

        return e;
    }

    private static void sjump() {
        jumping = true;
        Helper.mc.player.jump();
        jumping = false;
        index1 = 0;
    }
}
