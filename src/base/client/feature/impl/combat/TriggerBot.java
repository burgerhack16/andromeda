package base.client.feature.impl.combat;

import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventOnMouseLeftClick;
import base.client.feature.Module;
import base.client.feature.impl.Type;

public class TriggerBot extends Module {
    public TriggerBot() {
        super(
            "TriggerBot",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0431\u044c\u0435\u0442 \u043b\u044e\u0434\u0435\u0439 \u043a\u043e\u0433\u0434\u0430 \u0446\u0435\u043b\u0438\u0448\u044c\u0441\u044f \u043d\u0430 \u043d\u0438\u0445",
            Type.Combat
        );
    }

    @EventTarget
    public void onClick(EventOnMouseLeftClick e) {
        if (mc.targetedEntity != null && (double)mc.player.getAttackCooldownProgress(0.5F) > 0.9) {
            mc.doAttack();
        }
    }
}
