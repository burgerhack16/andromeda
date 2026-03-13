package base.client.feature.impl.movement.speeds.grim;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.feature.impl.movement.Speed;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class GrimGroundSpeed {
    public GrimGroundSpeed() {
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        double bstn = Speed.GrimGroundNoAir.isEnabled() ? 0.0 : 0.03;
        if (Speed.index1 % 2 == 0 || ACUtil.isground()) {
            bstn = 0.0855;
        }

        if (Speed.index1 > 1 && MoveUtil.getspeed2() > bstn) {
            MoveUtil.addmotXZ(xt * bstn, zt * bstn);
        }

        Speed.index1++;
        return e;
    }

    public static EventPostMotion onEventPostMotion(EventPostMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (!ACUtil.isground()) {
            Speed.index1 = 1;
        }

        if (Speed.index1 % 2 == 0 || ACUtil.isground()) {
            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(Helper.mc.player, Mode.START_FALL_FLYING, 0), 10, true);
            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(Helper.mc.player, Mode.START_FALL_FLYING, 0), 10, true);
        }

        return e;
    }

    public static EventReceivePacketPost onEventReceivePacketPost(EventReceivePacketPost e) {
        if (e.getPacket() instanceof PlayerPositionLookS2CPacket) {
            if (Speed.index1 % 2 == 1 && ACUtil.isground() && (!MoveUtil.motYstateh() || Helper.mc.player.verticalCollision)) {
                Speed.index1++;
            }

            TimerUtil.setTimerspeed(1.0F);
        }

        return e;
    }

    private static void sjump() {
        Speed.jumping = true;
        Helper.mc.player.jump();
        Speed.jumping = false;
    }
}
