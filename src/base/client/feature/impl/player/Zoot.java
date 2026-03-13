package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class Zoot extends Module {
    private ModeSetting PacketMode = new ModeSetting("Packet Mode", "NewPacket", () -> true, "NewPacket", "Vanilla");
    private NumberSetting PacketCount = new NumberSetting("Packet Count", 8.0F, 0.0F, 40.0F, 1.0F, () -> true);
    private NumberSetting BadPotionMaxDuration = new NumberSetting("Bad Potion Duration", 60.0F, 0.0F, 600.0F, 1.0F, () -> true);
    private BooleanSetting OnFire = new BooleanSetting("On Fire", true, () -> true);
    private BooleanSetting OnBadPotion = new BooleanSetting("On Bad Potion", false, () -> true);
    private BooleanSetting OnPositivePotion = new BooleanSetting("Save Positive Potion", false, () -> true);
    private ModeSetting GroundCondition = new ModeSetting("Ground Condition", "Always", () -> true, "Only Ground", "Only Air", "Always");

    public Zoot() {
        super(
            "Zoot",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u0435\u0435 \u0438\u0437\u0431\u0430\u0432\u0438\u0442\u044c\u0441\u044f \u043e\u0442 \u043d\u0435\u0433\u0430\u0442\u0438\u0432\u043d\u044b\u0445 \u0441\u043e\u0441\u0442\u043e\u044f\u043d\u0438\u0439",
            Type.Player
        );
        this.addSettings(
            new Setting[]{
                this.PacketMode, this.GroundCondition, this.PacketCount, this.OnPositivePotion, this.OnFire, this.OnBadPotion, this.BadPotionMaxDuration
            }
        );
    }

    @EventTarget
    public void onUpdate(EventPostMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.needboost(pc)) {
            String var3 = this.PacketMode.getCurrentMode();
            switch (var3) {
                case "NewPacket":
                    for (int i = 0; (float)i < this.PacketCount.getValue(); i++) {
                        ACUtil.send117DuplPacket();
                        mc.player.itemUseTimeLeft--;
                    }
                    break;
                case "Vanilla":
                    for (int i = 0; (float)i < this.PacketCount.getValue(); i++) {
                        PlayerMoveC2SPacket duplc03 = new OnGroundOnly(pc.LastGround, mc.player.horizontalCollision);
                        PacketHelper.Values.sendPacket(duplc03, 10);
                        mc.player.itemUseTimeLeft--;
                    }
            }
        }
    }

    private boolean isCondition(PacketHelper.Values pc) {
        if (!EntityUtil.isEating(mc.player) && !EntityUtil.isDrinking(mc.player)) {
            return false;
        } else {
            return this.GroundCondition.getCurrentMode().equals("Only Ground") && !pc.LastGround
                ? false
                : !this.GroundCondition.getCurrentMode().equals("Only Air") || !pc.LastGround;
        }
    }

    private boolean needboost(PacketHelper.Values pc) {
        this.isCondition(pc);
        int bpsz = 0;
        int ppsz = 0;
        if (mc.player.getStatusEffects().size() > 0) {
            for (StatusEffectInstance mobeffectinstance : mc.player.getStatusEffects()) {
                if (((StatusEffect)mobeffectinstance.getEffectType().value()).getCategory().equals(StatusEffectCategory.BENEFICIAL)) {
                    ppsz++;
                } else if ((float)(mobeffectinstance.getDuration() / 20) <= this.BadPotionMaxDuration.getValue()) {
                    bpsz++;
                }
            }
        }

        return this.OnPositivePotion.isEnabled() && ppsz > 0
            ? false
            : mc.player.isOnFire() && !mc.player.isInLava() && this.OnFire.isEnabled() && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                || bpsz > 0 && this.OnBadPotion.isEnabled();
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        super.onDisable();
    }
}
