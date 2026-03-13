package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.TimerHelper;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;

public class MoreSwing extends Module {
    TimerHelper combatstarted = new TimerHelper();
    ModeSetting Mode = new ModeSetting("Mode", "EnemyInRadius", () -> true, "Stable", "EnemyInRadius", "OnAttack", "InCombat");
    NumberSetting Swings = new NumberSetting("Swings", 1.0F, 1.0F, 10.0F, 1.0F, () -> this.Mode.currentMode.equals("Stable"));
    NumberSetting Radius = new NumberSetting("Radius", 6.0F, 1.0F, 12.0F, 1.0F, () -> this.Mode.currentMode.equals("EnemyInRadius"));
    NumberSetting CombatMS = new NumberSetting("CombatMS", 2000.0F, 0.0F, 10000.0F, 50.0F, () -> this.Mode.currentMode.equals("InCombat"));
    ModeSetting swingMode = new ModeSetting("Swing Mode", "Default", () -> true, "Default", "Packet");
    ModeSetting AInteractionHand = new ModeSetting("InteractionHand", "Right", () -> true, "Right", "Left");

    public MoreSwing() {
        super(
            "MoreSwing",
            "\u0411\u0435\u0441\u043a\u043e\u043d\u0435\u0447\u043d\u043e\u0435 \u0437\u043e\u043b\u043e\u0442\u043e\u0435 \u0432\u0440\u0430\u0449\u0435\u043d\u0438\u0435",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.Mode, this.swingMode, this.AInteractionHand, this.Swings, this.Radius, this.CombatMS});
    }

    @Override
    public void onEnable() {
        this.combatstarted.lastMS += 50000L;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onPrePacket(EventSendPacketCancel event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (!event.isCancelled() && event.getPacket() instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            Entity ent = mc.world.getEntityById(ac2.getEntityId());
            if (action.getType().equals(InteractType.ATTACK) && ent instanceof LivingEntity) {
                this.combatstarted.reset();
            }
        }
    }

    @EventTarget
    public void onPrePacket(EventSendPacketPost event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (event.getPacket() instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            Entity ent = mc.world.getEntityById(ac2.getEntityId());
            if (action.getType().equals(InteractType.ATTACK) && ent instanceof LivingEntity && this.Mode.getCurrentMode().equals("OnAttack")) {
                this.proccesswing();
            }
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        this.setSuffix(this.Mode.getCurrentMode());
        String var3 = this.Mode.getCurrentMode();
        switch (var3) {
            case "Stable":
                this.proccesswing();
                break;
            case "InCombat":
                if (!this.combatstarted.hasTimeElapsed((long)this.CombatMS.getValue(), false)) {
                    this.proccesswing();
                }
                break;
            case "EnemyInRadius":
                List<Entity> targets = this.getTargets();
                if (targets.size() > 0) {
                    this.proccesswing();
                }
        }
    }

    private void proccesswing() {
        Hand hand = Hand.MAIN_HAND;
        if (this.AInteractionHand.getCurrentMode().equals("Left")) {
            hand = Hand.OFF_HAND;
        }

        if (this.swingMode.getCurrentMode().equals("Packet")) {
            for (int i = 0; (float)i < this.Swings.getValue(); i++) {
                mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
            }
        } else if (this.swingMode.getCurrentMode().equals("Default")) {
            for (int i = 0; (float)i < this.Swings.getValue(); i++) {
                mc.player.swingHand(hand);
            }
        }
    }

    List<Entity> getTargets() {
        List<Entity> targets = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
            .filter(LivingEntity.class::isInstance)
            .collect(Collectors.toList());
        return targets.stream()
            .filter(
                entity -> entity != null
                        && entity.getId() != mc.player.getId()
                        && entity instanceof LivingEntity
                        && !AntiBot.isBotList(entity.getUuid())
                        && Client.instance.friendManager.isFriend(entity.getName().getString())
                        && mc.player.distanceTo(entity) < this.Radius.getValue()
                        && entity.isAlive()
            )
            .collect(Collectors.toList());
    }
}
