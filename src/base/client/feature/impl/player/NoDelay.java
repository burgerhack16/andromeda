package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;

public class NoDelay extends Module {
    BooleanSetting NoJumpDelay = new BooleanSetting("NoJumpDelay", true, () -> true);
    BooleanSetting NoLeftClickDelay = new BooleanSetting("NoLeftClickDelay", true, () -> true);
    BooleanSetting NoBlockHitDelay = new BooleanSetting("NoBlockHitDelay", true, () -> true);
    NumberSetting BlockHitMaxDelay = new NumberSetting("BlockHitMaxDelay", 1.0F, 0.0F, 4.0F, 1.0F, () -> true);

    public NoDelay() {
        super("NoDelay", "\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0443", Type.Player);
        this.addSettings(new Setting[]{this.NoJumpDelay, this.NoLeftClickDelay, this.NoBlockHitDelay, this.BlockHitMaxDelay});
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
    public void onUpdate(EventTick e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.NoJumpDelay.isEnabled()) {
            mc.player.jumpingCooldown = 0;
        }

        if (this.NoLeftClickDelay.isEnabled()) {
            mc.attackCooldown = 0;
        }

        if (this.NoBlockHitDelay.isEnabled()) {
            mc.interactionManager.blockBreakingCooldown = (int)Math.min((float)mc.interactionManager.blockBreakingCooldown, this.BlockHitMaxDelay.getValue());
        }
    }
}
