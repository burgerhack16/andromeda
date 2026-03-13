package base.client.feature.impl.player;

import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.feature.Module;
import base.client.feature.impl.Type;

public class AutoJump extends Module {
    public AutoJump() {
        super("AutoJump", "\u0410\u0432\u0442\u043e \u043f\u0440\u044b\u0436\u043e\u043a", Type.Player);
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onMoveButton(EventMoveInput e) {
        e.setJump(true);
    }
}
