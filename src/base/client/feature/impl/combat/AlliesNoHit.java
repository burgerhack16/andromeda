package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;

public class AlliesNoHit extends Module {
    public BooleanSetting Teams = new BooleanSetting("Teams", true, () -> true);
    public BooleanSetting Bots = new BooleanSetting("Bots", true, () -> true);
    public BooleanSetting Friends = new BooleanSetting("Friends", true, () -> true);
    public BooleanSetting CancelUselessSwing = new BooleanSetting("Cancel Useless Swing", true, () -> true);
    boolean cancelswing = false;

    public AlliesNoHit() {
        super(
            "AlliesNoHit",
            "\u041d\u0435 \u0434\u0430\u0451\u0442 \u0441\u043e\u0432\u0435\u0440\u0448\u0438\u0442\u044c \u043d\u0435\u0436\u0435\u043b\u0430\u0442\u0435\u043b\u044c\u043d\u044b\u0439 \u0443\u0434\u0430\u0440",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.Teams, this.Bots, this.Friends, this.CancelUselessSwing});
    }

    @Override
    public void onEnable() {
        this.cancelswing = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel e) {
        if (e.getPacket() instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            Entity ent = mc.world.getEntityById(ac2.getEntityId());
            if (action.getType().equals(InteractType.ATTACK)
                && ent instanceof LivingEntity
                && (
                    this.Friends.isEnabled() && Client.instance.friendManager.isFriend(ent.getName().getString())
                        || this.Bots.isEnabled() && AntiBot.isBotList(ent.getUuid())
                        || this.Teams.isEnabled() && mc.player.getScoreboardTeam() == ent.getScoreboardTeam()
                )) {
                if (this.CancelUselessSwing.isEnabled()) {
                    this.cancelswing = true;
                }

                e.cancel();
            }
        } else if (e.getPacket() instanceof HandSwingC2SPacket) {
            if (this.cancelswing) {
                e.cancel();
                this.cancelswing = false;
            }
        } else {
            this.cancelswing = false;
        }
    }
}
