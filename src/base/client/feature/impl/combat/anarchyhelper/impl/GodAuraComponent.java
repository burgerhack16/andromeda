package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.item.Items;

public class GodAuraComponent extends AnarchyHelperComponent {
    public GodAuraComponent() {
        super("\u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430", "\u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430", Items.PHANTOM_MEMBRANE);
    }

    @Override
    public int executeItem() {
        return super.simpleUse(this.getRenderingItem(), this.getItemName());
    }
}
