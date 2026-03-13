package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventOnStopUsingItem;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.EntityUtil;

public class SmartReselect extends Module {
    int prevslot1 = 0;
    int prevslot = 0;

    public SmartReselect() {
        super(
            "SmartReselect",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442 \u043d\u0443\u0436\u043d\u044b\u0439 \u0441\u043b\u043e\u0442 \u043f\u043e\u0441\u043b\u0435 \u0438\u0441\u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u043d\u0438\u044f \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430",
            Type.Player
        );
    }

    @Override
    public void onEnable() {
        PacketHelper.Values pc = Client.instance.packet;
        this.prevslot = -1;
        this.prevslot1 = pc.prevslotid;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.prevslot1 != mc.player.getInventory().getSelectedSlot()) {
            this.prevslot = this.prevslot1;
        }

        this.prevslot1 = mc.player.getInventory().getSelectedSlot();
    }

    @EventTarget
    public void onusing(EventOnStopUsingItem event) {
        if (this.prevslot != -1 && EntityUtil.isDrinking(mc.player) || EntityUtil.isEating(mc.player)) {
            mc.player.getInventory().setSelectedSlot(this.prevslot);
        }
    }
}
