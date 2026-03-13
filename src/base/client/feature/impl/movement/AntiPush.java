package base.client.feature.impl.movement;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventCollideEntity;
import base.client.event.events.impl.motion.EventPushOutOfBlocks;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;

public class AntiPush extends Module {
    public static BooleanSetting entities;
    public static BooleanSetting blocks;

    public AntiPush() {
        super(
            "AntiPush",
            "\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u043e\u0442\u0442\u0430\u043b\u043a\u0438\u0432\u0430\u043d\u0438\u0435 \u043e\u0442 \u0438\u0433\u0440\u043e\u043a\u043e\u0432, \u0431\u043b\u043e\u043a\u043e\u0432",
            Type.Movement
        );
        entities = new BooleanSetting("Entity", true, () -> true);
        blocks = new BooleanSetting("Blocks", true, () -> true);
        this.addSettings(new Setting[]{entities, blocks});
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @EventTarget
    public void onCollide(EventCollideEntity event) {
        if (entities.isEnabled()) {
            event.cancel();
        }
    }

    @EventTarget
    public void onPush(EventPushOutOfBlocks event) {
        if (blocks.isEnabled()) {
            event.cancel();
        }
    }
}
