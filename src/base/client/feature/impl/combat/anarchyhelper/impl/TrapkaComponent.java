package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.item.Items;

public class TrapkaComponent extends AnarchyHelperComponent {
    public TrapkaComponent() {
        super("\u0422\u0440\u0430\u043f\u043a\u0430", "\u0422\u0440\u0430\u043f\u043a\u0430", Items.NETHERITE_SCRAP);
    }

    @Override
    public int executeItem() {
        return super.simpleUse(this.getRenderingItem(), this.getItemName());
    }
}
