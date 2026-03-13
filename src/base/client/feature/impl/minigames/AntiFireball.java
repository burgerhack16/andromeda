package base.client.feature.impl.minigames;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.MoreKB;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.TimerHelper;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.entity.projectile.AbstractFireballEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;

public class AntiFireball extends Module {
    boolean state = false;
    float prevyaw = 0.0F;
    float prevpitch = 0.0F;
    TimerHelper timerr = new TimerHelper();
    NumberSetting Distance = new NumberSetting("Distance", 5.0F, 0.0F, 10.0F, 0.1F, () -> true);
    NumberSetting Delay = new NumberSetting("Delay", 100.0F, 0.0F, 1000.0F, 10.0F, () -> true);
    BooleanSetting ReverseKB = new BooleanSetting(
        "Reverse", false, () -> !Client.instance.featureManager.getModuleByClass(MoreKB.class).getState() || !MoreKB.ReverseKB.isEnabled()
    );
    NumberSetting ReversePitch = new NumberSetting("Reverse Pitch", 90.0F, -90.0F, 90.0F, 1.0F, () -> this.ReverseKB.isVisible() && this.ReverseKB.isEnabled());

    public AntiFireball() {
        super(
            "AntiFireball",
            "\u041e\u0442\u0442\u0430\u043b\u043a\u0438\u0432\u0430\u0435\u0442 \u0444\u0430\u0435\u0440\u0431\u043e\u043b\u044b",
            Type.Minigames
        );
        this.addSettings(new Setting[]{this.Distance, this.Delay, this.ReverseKB, this.ReversePitch});
    }

    @Override
    public void onEnable() {
        this.state = false;
        this.prevyaw = 0.0F;
        this.prevpitch = 0.0F;
        this.timerr.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        if (this.timerr.hasTimeElapsed((long)this.Delay.getValue(), true)) {
            List<Entity> targets = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
                .filter(LivingEntity.class::isInstance)
                .collect(Collectors.toList());
            targets = targets.stream()
                .filter(
                    entity -> entity != null
                            && entity instanceof AbstractFireballEntity
                            && EntityUtil.getMinDistanceToEntity(mc.player, entity) < (double)this.Distance.getValue()
                )
                .collect(Collectors.toList());
            targets.sort(Comparator.comparingDouble(entity -> EntityUtil.getMinDistanceToEntity(mc.player, entity)));

            for (int qqi = 0; qqi < targets.size(); qqi++) {
                mc.interactionManager.attackEntity(mc.player, targets.get(qqi));
            }

            if (this.ReverseKB.isEnabled()) {
                PacketHelper.Values pc = Client.instance.packet;
                this.state = true;
                this.prevyaw = pc.LastYaw;
                this.prevpitch = pc.LastPitch;
                PlayerMoveC2SPacket duplc06 = new Full(
                    pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastYaw, this.ReversePitch.getValue(), pc.LastGround, mc.player.horizontalCollision
                );
                PacketHelper.Values.sendPacket(duplc06, 10);
            }
        }
    }

    @EventTarget
    public void onPostUpdate(EventPostMotion event) {
        if (this.state) {
            PacketHelper.Values pc = Client.instance.packet;
            PlayerMoveC2SPacket duplc06 = new Full(
                pc.LastPosX, (double)this.prevyaw, (double)this.prevpitch, pc.LastYaw, this.ReversePitch.getValue(), pc.LastGround, mc.player.horizontalCollision
            );
            PacketHelper.Values.sendPacket(duplc06, 10);
            this.state = false;
        }
    }
}
