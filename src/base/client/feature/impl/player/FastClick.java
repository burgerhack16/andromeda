package base.client.feature.impl.player;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import net.minecraft.item.AirBlockItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.FireChargeItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.SnowballItem;

public class FastClick extends Module {
    int index1 = 0;
    public BooleanSetting IgnoreEmptyInteractionHand = new BooleanSetting("Ignore EmptyInteractionHand", true, () -> true);
    public BooleanSetting IgnoreBlock = new BooleanSetting("Ignore Block", false, () -> true);
    public BooleanSetting IgnoreFireCharge = new BooleanSetting("Ignore FireCharge", true, () -> true);
    public BooleanSetting IgnoreEnderPearl = new BooleanSetting("Ignore EnderPearl", true, () -> true);
    public BooleanSetting IgnoreFishingRod = new BooleanSetting("Ignore FishingRod", true, () -> true);
    public BooleanSetting IgnoreSwords = new BooleanSetting("Ignore Swords", true, () -> true);
    public BooleanSetting IgnoreSnowballs = new BooleanSetting("Ignore Snowballs", true, () -> true);
    public BooleanSetting IgnoreEggs = new BooleanSetting("Ignore Eggs", true, () -> true);
    public static NumberSetting delay = new NumberSetting("Delay", 1.0F, 0.0F, 10.0F, 1.0F, () -> true);

    public FastClick() {
        super(
            "FastClick",
            "\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0443 \u043d\u0430 \u043a\u043b\u0438\u043a\u0438",
            Type.Player
        );
        this.addSettings(
            new Setting[]{
                delay,
                this.IgnoreEmptyInteractionHand,
                this.IgnoreBlock,
                this.IgnoreFireCharge,
                this.IgnoreFishingRod,
                this.IgnoreEnderPearl,
                this.IgnoreSwords,
                this.IgnoreSnowballs,
                this.IgnoreEggs
            }
        );
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        mc.itemUseCooldown = 0;
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        if (this.getState()) {
            if (this.isValid() && this.index1 >= (int)delay.getValue()) {
                mc.itemUseCooldown = 0;
                this.index1 = 0;
            }

            this.index1++;
        }
    }

    boolean isValid() {
        if (this.IgnoreEmptyInteractionHand.isEnabled() && mc.player.getMainHandStack().getItem() instanceof AirBlockItem) {
            return false;
        } else if (this.IgnoreBlock.isEnabled() && mc.player.getMainHandStack().getItem() instanceof BlockItem) {
            return false;
        } else if (this.IgnoreFireCharge.isEnabled() && mc.player.getMainHandStack().getItem() instanceof FireChargeItem) {
            return false;
        } else if (this.IgnoreEnderPearl.isEnabled() && mc.player.getMainHandStack().getItem() instanceof EnderPearlItem) {
            return false;
        } else if (this.IgnoreFishingRod.isEnabled() && mc.player.getMainHandStack().getItem() instanceof FishingRodItem) {
            return false;
        } else {
            return this.IgnoreSnowballs.isEnabled() && mc.player.getMainHandStack().getItem() instanceof SnowballItem
                ? false
                : !this.IgnoreEggs.isEnabled() || !(mc.player.getMainHandStack().getItem() instanceof EggItem);
        }
    }
}
