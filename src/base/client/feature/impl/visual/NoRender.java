package base.client.feature.impl.visual;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class NoRender extends Module {
    public static BooleanSetting hurt;
    public static BooleanSetting pumpkin;
    public static BooleanSetting blindness;
    public static BooleanSetting nausea;
    public static BooleanSetting fire;
    public static BooleanSetting water;
    public static BooleanSetting lava;

    public NoRender() {
        super(
            "NoRender",
            "\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u043e\u043f\u0440\u0435\u0434\u043b\u0435\u043d\u043d\u044b\u0435 \u044d\u043b\u0435\u043c\u0435\u043d\u0442\u044b \u0440\u0435\u043d\u0434\u0435\u0440\u0430 \u0432 \u0438\u0433\u0440\u0435",
            Type.Visuals
        );
        hurt = new BooleanSetting("HurtCamera", true, () -> true);
        pumpkin = new BooleanSetting("Pumpkin", true, () -> true);
        blindness = new BooleanSetting("Blindness Effect", true, () -> true);
        nausea = new BooleanSetting("Nausea Effect", true, () -> true);
        fire = new BooleanSetting("Fire HUD", true, () -> true);
        water = new BooleanSetting("UnderWater Vision", true, () -> true);
        lava = new BooleanSetting("UnderLava Vision", true, () -> true);
        this.addSettings(new Setting[]{hurt, pumpkin, blindness, nausea, fire, water, lava});
    }

    @EventTarget
    public void update(EventPreMotion eventMove) {
        if (mc.player != null) {
            for (StatusEffectInstance mobeffectinstance : mc.player.getStatusEffects()) {
                if (mobeffectinstance.getEffectType().equals(StatusEffects.BLINDNESS) && blindness.isEnabled()) {
                    mc.player.removeStatusEffect(StatusEffects.BLINDNESS);
                }

                if (mobeffectinstance.getEffectType().equals(StatusEffects.NAUSEA) && nausea.isEnabled()) {
                    mc.player.removeStatusEffect(StatusEffects.NAUSEA);
                }
            }
        }
    }
}
