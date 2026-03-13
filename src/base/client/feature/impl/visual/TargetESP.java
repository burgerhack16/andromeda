package base.client.feature.impl.visual;

import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.event.events.impl.render.EventRenderWorld;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

public class TargetESP extends Module {
    private final KillAuraNew killAura;
    private final ModeSetting mode = new ModeSetting("Mode", "Sigma", () -> true, "Sigma", "Nurik", "Sigma2");
    private final BooleanSetting changeColor = new BooleanSetting("ChangeColorToHit", true, () -> true);
    private final NumberSetting speed = new NumberSetting("Speed", 2.0F, 0.1F, 5.0F, 0.1F, () -> true);
    private final NumberSetting length = new NumberSetting("Length", 0.7F, 0.1F, 2.0F, 0.1F, () -> true);
    private final Identifier govno = Identifier.of("andromeda", "images/target.png");
    private final List<TargetESP.Test> poses = new ArrayList<>();

    public TargetESP(KillAuraNew killAura) {
        super(
            "TargetESP",
            "\u041f\u0410\u041a\u0410\u0417\u042b\u0412\u0410\u0415\u0422 \u0413\u0414\u0418 \u0427\u0418\u041b\u0410\u0412\u0418\u041a \u041d\u0410\u0412\u0415\u0420\u041d\u0410\u0415",
            Type.Visuals
        );
        this.addSettings(new Setting[]{this.mode, this.changeColor, this.speed, this.length});
        this.killAura = killAura;
    }

    @EventTarget
    private void onRenderWorld(EventRenderWorld e) {
        LivingEntity target = (LivingEntity)this.killAura.getTarget();
    }

    @EventTarget
    public void onRenderGui(EventRenderGui e) {
        LivingEntity target = (LivingEntity)this.killAura.getTarget();
        if (target != null) {
            ;
        }
    }

    private static record Test(float value, long time) {
    }
}
