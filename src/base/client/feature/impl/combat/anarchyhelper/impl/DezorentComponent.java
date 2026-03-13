package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.item.Items;

public class DezorentComponent extends AnarchyHelperComponent {
    public DezorentComponent() {
        super(
            "\u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f",
            "\u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f",
            Items.ENDER_EYE
        );
    }

    @Override
    public int executeItem() {
        return super.simpleUse(this.getRenderingItem(), this.getItemName());
    }
}
