package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.item.Items;

public class PlastComponent extends AnarchyHelperComponent {
    public PlastComponent() {
        super("\u041f\u043b\u0430\u0441\u0442", "\u041f\u043b\u0430\u0441\u0442", Items.DRIED_KELP);
    }

    @Override
    public int executeItem() {
        return super.simpleUse(this.getRenderingItem(), this.getItemName());
    }
}
