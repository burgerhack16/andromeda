package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.item.Items;

public class YavnayaPilComponent extends AnarchyHelperComponent {
    public YavnayaPilComponent() {
        super("\u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c", "\u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c", Items.SUGAR);
    }

    @Override
    public int executeItem() {
        return super.simpleUse(this.getRenderingItem(), this.getItemName());
    }
}
