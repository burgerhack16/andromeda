package base.client.feature.impl.movement.flights.grim;

import base.client.Client;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.movement.Flight;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class GrimFlightGlide {
    static double currentspeed = 0.0;

    public GrimFlightGlide() {
    }

    public static void onenable() {
        currentspeed = 0.0;
    }

    public static EventPreMotion onEventPreMotion(EventPreMotion e) {
        if (Flight.index7 == 0) {
            return e;
        } else {
            PacketHelper.Values pc = Client.instance.packet;
            if (Flight.index2 == 1) {
                e.setYaw(pc.LastYaw);
                e.setPitch(pc.LastPitch);
            } else {
                e.setPitch((float)((double)pc.LastPitch + Math.random() * 0.001));
                e.setYaw((float)((double)pc.LastYaw + Math.random() * 0.001));
            }

            return e;
        }
    }

    public static void onEventOnMovePost() {
        PacketHelper.Values pc = Client.instance.packet;
        double maxsprintspeed = 0.300999;
        if (Flight.index7 == 0) {
            if (Helper.mc.player.verticalCollision && ACUtil.isground()) {
                PacketHelper.Values.sendPacket(new OnGroundOnly(false, Helper.mc.player.horizontalCollision), 10, true);
                PacketHelper.Values.sendPacket(new OnGroundOnly(true, Helper.mc.player.horizontalCollision), 10, true);
                TimerUtil.setTimerspeed(0.29);
                Flight.index1 = 1;
                Flight.jump();
                MoveUtil.addmotY(0.03);
            } else if ((double)CombatUtil.fallDistance > 0.1 && pc.lastTptimer.hasTimeElapsed(100L, false)) {
                Flight.index7 = 1;
                currentspeed = Helper.mc.player.isSprinting() ? 0.28 : 0.22;
                if (MoveUtil.getdir() == -1.0F) {
                    currentspeed = 0.01;
                }
            } else if (Flight.index1 == 1) {
                Flight.index1 = 0;
                MoveUtil.addmotY(0.03);
                TimerUtil.setTimerspeed(1.0F);
            }
        }

        if (Flight.index7 != 0) {
            if (Flight.index6 > 20 && ACUtil.ismatrixonground() && Flight.index2 == 2) {
                Module md = Client.instance.featureManager.getModuleByClass(Flight.class);
                md.toggle();
                MoveUtil.stop3();
            } else {
                if (Flight.index1 % 2 == 0 && Flight.index2 == 0) {
                    MoveUtil.stop3();
                    PacketHelper.Values.sendPacket(new OnGroundOnly(true, Helper.mc.player.horizontalCollision), 10, true);
                    long deltatime = System.currentTimeMillis() - Flight.flyTimer.getLastMS();
                    Flight.flyTimer.reset();
                    CombatUtil.resetfd();
                    Flight.index1 = 0;
                    Flight.index2 = 1;
                    Flight.index4 = 0;
                    TimerUtil.setTimerspeed(1.0F);
                    if (Flight.index3 >= 60) {
                        Flight.index3 = 0;
                        TimerUtil.setTimerspeed(0.499);
                        Flight.index4 = 1;
                    }

                    Flight.index3++;
                } else if (Flight.index2 == 2) {
                    long deltatime = System.currentTimeMillis() - Flight.flyTimer.getLastMS();
                    if (MoveUtil.getdir() == -1.0F) {
                        currentspeed = Math.max(currentspeed - 0.04, 0.01);
                    } else if (RotationUtils.yawdiff(pc.LastYaw, Helper.mc.player.getYaw()) < 1.0F) {
                        if (Helper.mc.player.isSprinting()) {
                            currentspeed = Math.min(currentspeed + 0.005, maxsprintspeed);
                            currentspeed = Math.max(currentspeed, 0.2);
                        } else {
                            currentspeed = Math.min(currentspeed + 0.005, 0.2499);
                            currentspeed = Math.max(currentspeed, 0.15);
                        }
                    }

                    Flight.index3++;
                    Flight.index2 = 0;
                    Flight.index1 = -1;
                    MoveUtil.minstrafe(currentspeed);
                    if (Flight.index4 == 0 && currentspeed >= maxsprintspeed) {
                        MoveUtil.addmotY(9.98E-4);
                    }
                } else {
                    Flight.index1 = -1;
                    MoveUtil.stop3();
                    Flight.index5++;
                }

                Flight.index6++;
                Flight.index1++;
            }
        }
    }

    public static EventSendPacketCancel onEventSendPacketCancel(EventSendPacketCancel e) {
        if (Flight.index7 == 0) {
            return e;
        } else {
            if (e.getPacket() instanceof PlayerMoveC2SPacket && Flight.index2 == 1 && Flight.index4 != 1) {
                e.cancel();
            }

            return e;
        }
    }

    public static EventReceivePacketPre onEventReceivePacketPre(EventReceivePacketPre e) {
        if (Flight.index7 == 0) {
            return e;
        } else {
            Packet<?> packetp = e.getPacket();
            if (packetp instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == Helper.mc.player.getId() && Flight.index2 == 1) {
                EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
                e.cancel();
                Flight.index2 = 2;
            }

            if (packetp instanceof PlayerPositionLookS2CPacket) {
                PlayerPositionLookS2CPacket var3 = (PlayerPositionLookS2CPacket)e.getPacket();
            }

            return e;
        }
    }
}
