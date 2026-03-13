package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.util.PlayerInput;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;

public class FastSneak extends Module {
    public static NumberSetting mult;
    public static ModeSetting Bypass;
    boolean wassprint = false;
    boolean wassneak = false;

    public FastSneak() {
        super(
            "FastSneak",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u0435\u0435 \u0434\u0432\u0438\u0433\u0430\u0442\u044c\u0441\u044f \u0432\u043f\u0440\u0438\u0441\u044f\u0434\u0435",
            Type.Movement
        );
        mult = new NumberSetting("Mult", 0.5F, 0.0F, 1.0F, 0.01F, () -> true);
        Bypass = new ModeSetting("Bypass", "None", () -> true, "None", "Packet");
        this.addSettings(new Setting[]{mult, Bypass});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        if (Bypass.getCurrentMode().equals("Packet")) {
            PacketHelper.Values pc = Client.instance.packet;
            if (mc.player.isInSneakingPose()) {
                PlayerInput ff = mc.player.input.playerInput;
                PacketHelper.Values.sendPacket(
                    new PlayerInputC2SPacket(new PlayerInput(ff.forward(), ff.backward(), ff.left(), ff.right(), ff.jump(), true, ff.sprint()))
                );
            }
        }

        super.onDisable();
    }

    @EventTarget
    public void onSendPacketre(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        boolean issneak = mc.player.isInSneakingPose();
        if (!e.isCancelled() && packetp instanceof PlayerMoveC2SPacket && Bypass.getCurrentMode().equals("Packet")) {
            if (issneak) {
                PlayerInput ff = mc.player.input.playerInput;
                PacketHelper.Values.sendPacket(
                    new PlayerInputC2SPacket(new PlayerInput(ff.forward(), ff.backward(), ff.left(), ff.right(), ff.jump(), false, ff.sprint()))
                );
                this.wassneak = false;
            } else if (this.wassneak) {
                PlayerInput ff = mc.player.input.playerInput;
                PacketHelper.Values.sendPacket(
                    new PlayerInputC2SPacket(new PlayerInput(ff.forward(), ff.backward(), ff.left(), ff.right(), ff.jump(), false, ff.sprint()))
                );
                this.wassneak = false;
            }
        }
    }

    @EventTarget
    public void onSendPacketost(EventSendPacketPost e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        boolean issneak = mc.player.isInSneakingPose();
        if (packetp instanceof PlayerMoveC2SPacket && Bypass.getCurrentMode().equals("Packet") && issneak) {
            PlayerInput ff = mc.player.input.playerInput;
            PacketHelper.Values.sendPacket(
                new PlayerInputC2SPacket(new PlayerInput(ff.forward(), ff.backward(), ff.left(), ff.right(), ff.jump(), true, ff.sprint()))
            );
            this.wassneak = true;
        }
    }

    @EventTarget
    public void onMInput(EventMoveInput event) {
        if (this.state) {
            ;
        }
    }
}
