package base.client.feature.impl.misc;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.utils.TimerHelper;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import net.minecraft.util.Arm;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;

public class HandDerp extends Module {
    boolean starthandright = false;
    public TimerHelper ttimer = new TimerHelper();
    public NumberSetting delay;
    public ModeSetting eventMode = new ModeSetting("Mode", "OnAttack", () -> true, "OnAttack", "OnDelay");
    boolean lastright = false;

    public HandDerp() {
        super(
            "HandDerp",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u043e \u0432\u0438\u0437\u0443\u0430\u043b\u044c\u043d\u043e \u043c\u0435\u043d\u044f\u0442\u044c \u043f\u0440\u0430\u0432\u0443\u044e \u0438 \u043b\u0435\u0432\u0443\u044e \u0440\u0443\u043a\u0443",
            Type.Misc
        );
        this.delay = new NumberSetting("delay", 50.0F, 10.0F, 1000.0F, 10.0F, () -> this.eventMode.getCurrentMode().equals("OnDelay"));
        this.addSettings(new Setting[]{this.eventMode, this.delay});
    }

    @Override
    public void onEnable() {
        this.ttimer.reset();
        this.lastright = ((Arm)mc.options.getMainArm().getValue()).equals(Arm.RIGHT);
        this.starthandright = ((Arm)mc.options.getMainArm().getValue()).equals(Arm.RIGHT);
        super.onEnable();
    }

    @Override
    public void onDisable() {
        boolean realright = ((Arm)mc.options.getMainArm().getValue()).equals(Arm.RIGHT);
        if (realright != this.starthandright) {
            this.changehand();
        }

        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion eventUpdate) {
        if (this.eventMode.getCurrentMode().equals("OnDelay") && this.ttimer.hasTimeElapsed((long)this.delay.getValue(), true)) {
            this.changehand();
        }
    }

    @EventTarget
    public void onSendPacket(EventSendPacketPost event) {
        if (event.getPacket() instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            if (action.getType().equals(InteractType.ATTACK)) {
                this.changehand();
            }
        }
    }

    private void changehand() {
        SimpleOption<Arm> mainHandOption = MinecraftClient.getInstance().options.getMainArm();
        mainHandOption.setValue(((Arm)mainHandOption.getValue()).getOpposite());
        MinecraftClient.getInstance().options.write();
        this.lastright = !this.lastright;
    }
}
