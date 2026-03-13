package base.client.feature.impl.combat;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import java.util.List;
import java.util.Optional;
import net.minecraft.component.type.BlocksAttacksComponent;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BlocksAttacksComponent.DamageReduction;
import net.minecraft.component.type.BlocksAttacksComponent.ItemDamage;

public class SwordBlockHit extends Module {
    public SwordBlockHit() {
        super("SwordBlockHit", "\u0427\u0442\u043e\u0431\u044b \u0431\u043b\u043e\u043a\u0445\u0442\u0438\u0442\u044c", Type.Misc);
        this.addSettings(new Setting[0]);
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
    public void onUpdate(EventPreMotion e) {
        if (mc.player.getMainHandStack().isIn(ItemTags.SWORDS)) {
            BlocksAttacksComponent INSTANT_BLOCK = new BlocksAttacksComponent(
                0.0F,
                1.0F,
                List.of(new DamageReduction(90.0F, Optional.empty(), 100.0F, 0.0F)),
                ItemDamage.DEFAULT,
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
            );
            mc.player.getMainHandStack().set(DataComponentTypes.BLOCKS_ATTACKS, INSTANT_BLOCK);
        }
    }
}
