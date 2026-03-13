package base.client.feature.impl.movement.speeds.grim;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.feature.impl.movement.Speed;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class GrimLowHopSpeed {
    static int index1;
    static int boostTick;
    static int flagskip;
    static int stage;

    public GrimLowHopSpeed() {
    }

    public static void onenable() {
        Speed.jumping = false;
        index1 = 0;
        boostTick = 0;
        stage = 0;
        flagskip = 0;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!Speed.jumping) {
            e.cancel();
        }

        return e;
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        if (Helper.mc.player.verticalCollision && ACUtil.isground() && index1 > 2) {
            boostTick++;
            index1 = 0;
            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(Helper.mc.player, Mode.START_FALL_FLYING), 10, true);
            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(Helper.mc.player, Mode.START_FALL_FLYING, 0), 10, true);
            flagskip++;
        }

        if (index1 == 1 && boostTick > 0) {
            sjump();
            MoveUtil.addmotY(-0.03);
            double bst = 0.085;
            MoveUtil.addmotX(xt * bst);
            MoveUtil.addmotZ(zt * bst);
        }

        if (index1 == 2 && boostTick > 0) {
            MoveUtil.addmotY(-0.0199);
            double bst = 0.03;
            MoveUtil.addmotX(xt * bst);
            MoveUtil.addmotZ(zt * bst);
        }

        index1++;
        return e;
    }

    public static EventReceivePacketPost onEventReceivePacketPost(EventReceivePacketPost e) {
        if (e.getPacket() instanceof PlayerPositionLookS2CPacket && flagskip > 0) {
            flagskip = 0;
        }

        return e;
    }

    private static void sjump() {
        Speed.jumping = true;
        Helper.mc.player.jump();
        Speed.jumping = false;
    }
}
