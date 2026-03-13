package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;

public class DeathTP extends Module {
    public ModeSetting mode = new ModeSetting("Mode", "Polar", () -> true, "Polar");
    public NumberSetting health = new NumberSetting("Health", 4.0F, 1.0F, 20.0F, 1.0F, () -> true);
    Vec3d lastPos = new Vec3d(0.0, 0.0, 0.0);

    public DeathTP() {
        super(
            "DeathTP",
            "\u0422\u0435\u043b\u0435\u043f\u043e\u0440\u0442\u0438\u0440\u0443\u0435\u0442 \u0432\u0430\u0441 \u043d\u0430 \u043c\u0435\u0441\u0442\u043e \u0441\u043c\u0435\u0440\u0442\u0438",
            Type.Player
        );
        this.addSettings(new Setting[]{this.mode, this.health});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        TimerUtil.setTimerspeed(1.0F);
    }

    @EventTarget
    public void oemp(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof HealthUpdateS2CPacket p && p.getHealth() <= 0.0F) {
            PacketHelper.Values.sendPacket(
                new PositionAndOnGround(mc.player.getX(), mc.player.getY() + 10.0, mc.player.getZ(), false, false)
            );
            PacketHelper.Values.sendPacket(
                new PositionAndOnGround(mc.player.getX(), mc.player.getY() + 10.0, mc.player.getZ(), false, false)
            );
            PacketHelper.Values.sendPacket(
                new PositionAndOnGround(mc.player.getX(), mc.player.getY() + 10.0, mc.player.getZ(), false, false)
            );
            mc.player.setPosition(mc.player.getX(), mc.player.getY() + 10.0, mc.player.getZ());
        }
    }
}
