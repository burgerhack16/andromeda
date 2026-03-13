package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventOnSprint;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.input.EventSprint;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.math.MathematicHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.TimerHelper;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class MoreKB extends Module {
    public TimerHelper timerr;
    int index1;
    int index2;
    int index3;
    int state = 0;
    float yawf2;
    float pitchf2;
    boolean actkb = false;
    boolean wassprintreset = false;
    public static boolean issprintblocked = false;
    int attacktick = 0;
    int mkdelay = 0;
    int mkstartdelay = 0;
    public NumberSetting HurtTime = new NumberSetting("HurtTime", 10.0F, 1.0F, 10.0F, 1.0F, () -> true);
    public NumberSetting Chance = new NumberSetting("Chance", 100.0F, 1.0F, 100.0F, 1.0F, () -> true);
    public static BooleanSetting ReverseKB = new BooleanSetting("Reverse", false, () -> true);
    public static NumberSetting ReverseAngle = new NumberSetting("Angle", 90.0F, -180.0F, 180.0F, 1.0F, () -> ReverseKB.isEnabled());
    public NumberSetting MinDelay;
    public NumberSetting MaxDelay;
    public NumberSetting MinStartDelay;
    public NumberSetting MaxStartDelay;
    ModeSetting Mode = new ModeSetting(
        "Mode", "PacketSimple", () -> true, "PacketSimple", "PacketDouble", "PacketHidden", "SprintReset", "WStop", "STap", "None"
    );
    public static BooleanSetting OnlyInSprint;
    public static BooleanSetting HasSprintOnAttack;
    public static BooleanSetting CorrectSprint;

    public MoreKB() {
        super(
            "MoreKB",
            "\u0412\u044b \u043e\u0442\u043a\u0438\u0434\u044b\u0432\u0430\u0435\u0442\u0435 \u043f\u0440\u043e\u0442\u0438\u0432\u043d\u0438\u043a\u0430 \u0431\u043e\u043b\u0435\u0435 \u044d\u0444\u0444\u0435\u043a\u0442\u0438\u0432\u043d\u043e",
            Type.Combat
        );
        OnlyInSprint = new BooleanSetting(
            "Only In Sprint",
            false,
            () -> this.Mode.getCurrentMode().equals("SprintReset") || this.Mode.getCurrentMode().equals("WStop") || this.Mode.getCurrentMode().equals("STap")
        );
        HasSprintOnAttack = new BooleanSetting(
            "HasSprintOnAttack",
            true,
            () -> this.Mode.getCurrentMode().equals("SprintReset") || this.Mode.getCurrentMode().equals("WStop") || this.Mode.getCurrentMode().equals("STap")
        );
        CorrectSprint = new BooleanSetting(
            "CorrectSprint",
            "\u0421\u043f\u0440\u0438\u043d\u0442\u0438\u0442\u044c\u0441\u044f \u0442\u043e\u043b\u044c\u043a\u043e \u0435\u0441\u043b\u0438 \u0437\u0430\u0436\u0430\u0442\u0430 \u043a\u043b\u0430\u0432\u0438\u0448\u0430 \u0432\u043f\u0435\u0440\u0451\u0434",
            true,
            () -> true
        );
        this.MinDelay = new NumberSetting(
            "Min Delay",
            2.0F,
            1.0F,
            7.0F,
            1.0F,
            () -> this.Mode.getCurrentMode().equals("SprintReset") || this.Mode.getCurrentMode().equals("WStop") || this.Mode.getCurrentMode().equals("STap")
        );
        this.MaxDelay = new NumberSetting(
            "Max Delay",
            2.0F,
            1.0F,
            7.0F,
            1.0F,
            () -> this.Mode.getCurrentMode().equals("SprintReset") || this.Mode.getCurrentMode().equals("WStop") || this.Mode.getCurrentMode().equals("STap")
        );
        this.MinStartDelay = new NumberSetting(
            "Min Start Delay",
            0.0F,
            0.0F,
            7.0F,
            1.0F,
            () -> this.Mode.getCurrentMode().equals("SprintReset") || this.Mode.getCurrentMode().equals("WStop") || this.Mode.getCurrentMode().equals("STap")
        );
        this.MaxStartDelay = new NumberSetting(
            "Max Start Delay",
            1.0F,
            0.0F,
            7.0F,
            1.0F,
            () -> this.Mode.getCurrentMode().equals("SprintReset") || this.Mode.getCurrentMode().equals("WStop") || this.Mode.getCurrentMode().equals("STap")
        );
        this.timerr = new TimerHelper();
        this.addSettings(
            new Setting[]{
                this.Mode,
                this.MinDelay,
                this.MaxDelay,
                this.MinStartDelay,
                this.MaxStartDelay,
                OnlyInSprint,
                HasSprintOnAttack,
                ReverseKB,
                ReverseAngle,
                this.HurtTime,
                this.Chance
            }
        );
    }

    @Override
    public void onEnable() {
        this.updatedelay();
        issprintblocked = false;
        this.wassprintreset = false;
        this.actkb = false;
        this.index2 = 0;
        this.index1 = 0;
        this.state = 0;
        this.attacktick = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        issprintblocked = false;
        super.onDisable();
    }

    @EventTarget
    public void onEMI(EventMoveInput eventMove) {
        if (this.state > 0) {
            String var2 = this.Mode.getCurrentMode();
            switch (var2) {
                case "WStop":
                    eventMove.setfor(0.0F);
                    mc.player.setSprinting(false);
                    eventMove.setSprint(false);
                    issprintblocked = true;
                    break;
                case "STap":
                    eventMove.setfor(-1.0F);
                    mc.player.setSprinting(false);
                    eventMove.setSprint(false);
                    issprintblocked = true;
            }

            this.state--;
        } else {
            issprintblocked = false;
        }
    }

    @EventTarget
    public void onPrePacket(EventSendPacketCancel event) {
        if (!event.isCancelled() && event.getPacket() instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            Entity ent = mc.world.getEntityById(ac2.getEntityId());
            if (action.getType().equals(InteractType.ATTACK) && ent instanceof LivingEntity) {
                this.wassprintreset = mc.player.isSprinting();
                if (this.isgoodtimer((LivingEntity)ent) && (mc.player.input.playerInput.forward() || CorrectSprint.isEnabled())) {
                    if (this.Mode.getCurrentMode().equals("PacketDouble")) {
                        if (mc.player.isSprinting()) {
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                        }

                        PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                        PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                        PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                        mc.player.setSprinting(true);
                    } else if (!this.Mode.getCurrentMode().equals("PacketSimple")) {
                        if (this.Mode.getCurrentMode().equals("PacketHidden")) {
                            if (mc.player.isSprinting()) {
                                PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                            }

                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_RIDING_JUMP));
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                            mc.player.setSprinting(true);
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_RIDING_JUMP));
                        } else if (this.Mode.getCurrentMode().equals("Legit")) {
                        }
                    } else {
                        if (mc.player.isSprinting() || !OnlyInSprint.isEnabled()) {
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                        }

                        PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                        mc.player.setSprinting(true);
                    }

                    if (ReverseKB.isEnabled()) {
                        this.yawf2 = pc.LastYaw;
                        this.pitchf2 = pc.LastPitch;
                        ACUtil.send117DuplPacket(pc.LastYaw + ReverseAngle.getValue(), pc.LastPitch);
                    }
                }
            }
        }
    }

    @EventTarget
    public void onSprint(EventSprint event) {
        if (this.Mode.getCurrentMode().equals("SprintReset")) {
        }
    }

    @EventTarget
    public void onSprint(EventOnSprint event) {
        if (this.Mode.getCurrentMode().equals("SprintReset") && this.state > 0) {
            this.state--;
            event.setsprint(false);
        }

        if (issprintblocked) {
            event.setsprint(false);
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        this.setSuffix(this.Mode.getCurrentMode());
        if (pc.lastattackentity != null
            && pc.lastattackentity instanceof LivingEntity
            && this.isgoodtimer((LivingEntity)pc.lastattackentity)
            && (mc.player.input.playerInput.forward() || CorrectSprint.isEnabled())) {
            if (this.Mode.getCurrentMode().equals("SprintReset")
                && pc.attackticks >= this.mkstartdelay
                && pc.attackticks < 2 + this.mkstartdelay
                && (mc.player.isSprinting() || !OnlyInSprint.isEnabled())
                && (this.wassprintreset || !HasSprintOnAttack.isEnabled())) {
                this.state = this.mkdelay;
                this.updatedelay();
                this.updatestartdelay();
            }

            if (this.Mode.getCurrentMode().equals("WStop")
                && pc.attackticks >= this.mkstartdelay
                && pc.attackticks < 2 + this.mkstartdelay
                && (mc.player.isSprinting() || !OnlyInSprint.isEnabled())
                && (this.wassprintreset || !HasSprintOnAttack.isEnabled())) {
                this.state = this.mkdelay;
                this.updatedelay();
                this.updatestartdelay();
            }

            if (this.Mode.getCurrentMode().equals("STap")
                && pc.attackticks >= this.mkstartdelay
                && pc.attackticks < 2 + this.mkstartdelay
                && (mc.player.isSprinting() || !OnlyInSprint.isEnabled())
                && (this.wassprintreset || !HasSprintOnAttack.isEnabled())) {
                this.state = this.mkdelay;
                this.updatedelay();
                this.updatestartdelay();
            }
        }
    }

    @EventTarget
    public void onPostPacket(EventSendPacketPost event) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = event.getPacket();
        if (packetp instanceof PlayerInteractEntityC2SPacket && this.actkb) {
            if (ReverseKB.isEnabled()) {
                ACUtil.send117DuplPacket(this.yawf2, this.pitchf2);
            }

            this.actkb = false;
        }
    }

    boolean isgoodtimer(LivingEntity e) {
        return (float)e.hurtTime > this.HurtTime.getValue() ? false : Math.random() * 100.0 < (double)this.Chance.getValue();
    }

    public void updatedelay() {
        this.mkdelay = (int)MathematicHelper.randomizeFloat(this.MinDelay.getValue(), this.MaxDelay.getValue());
    }

    public void updatestartdelay() {
        this.mkstartdelay = (int)MathematicHelper.randomizeFloat(this.MinStartDelay.getValue(), this.MaxStartDelay.getValue());
    }
}
