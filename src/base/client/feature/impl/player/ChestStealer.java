package base.client.feature.impl.player;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventRunGameLoop;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.inventory.InventoryUtil;
import base.client.helpers.utils.TimerHelper;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.AirBlockItem;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.CompassItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.component.DataComponentTypes;

public class ChestStealer extends Module {
    private final NumberSetting delay;
    private final NumberSetting startdelay;
    public TimerHelper timer = new TimerHelper();
    public TimerHelper conttimer = new TimerHelper();
    boolean wascontopened = false;
    public static BooleanSetting AutoClose = new BooleanSetting("AutoClose", true, () -> true);
    public static BooleanSetting IgnoreTrash = new BooleanSetting("IgnoreTrash", true, () -> true);
    ModeSetting ClickMode = new ModeSetting("Click Mode", "QuickMove", () -> true, "QuickMove", "DoubleClick", "Throw");

    public ChestStealer() {
        super(
            "ChestStealer",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0437\u0430\u0431\u0438\u0440\u0430\u0435\u0442 \u0432\u0435\u0449\u0438 \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u0432",
            Type.Player
        );
        this.startdelay = new NumberSetting("Start Delay", 0.0F, 0.0F, 500.0F, 1.0F, () -> true);
        this.delay = new NumberSetting("Delay", 10.0F, 0.0F, 300.0F, 1.0F, () -> true);
        this.addSettings(new Setting[]{this.ClickMode, this.startdelay, this.delay, IgnoreTrash, AutoClose});
    }

    @Override
    public void onEnable() {
        this.wascontopened = false;
        this.conttimer.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventRunGameLoop event) {
        this.setSuffix((int)this.delay.getValue() + "");
        float delay = this.delay.getValue();
        if (mc.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            if (!this.wascontopened) {
                this.conttimer.reset();
                this.wascontopened = true;
            }

            if (!this.conttimer.hasTimeElapsed((long)this.startdelay.getValue(), false)) {
                return;
            }

            GenericContainerScreenHandler container = (GenericContainerScreenHandler)mc.player.currentScreenHandler;
            if (this.isEmpty(container) && AutoClose.isEnabled()) {
                mc.player.closeHandledScreen();
            }

            boolean wasclick = false;

            for (int index = 0; index < container.getInventory().size(); index++) {
                if ((
                        IgnoreTrash.isEnabled()
                            ? this.isWhiteItem(container.getSlot(index).getStack())
                            : !(container.getInventory().getStack(index).getItem() instanceof AirBlockItem)
                    )
                    && this.timer.hasReached(delay)) {
                    String var6 = this.ClickMode.getCurrentMode();
                    switch (var6) {
                        case "QuickMove":
                            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, index, 0, SlotActionType.QUICK_MOVE, mc.player);
                            break;
                        case "DoubleClick":
                            ItemStack is = container.getInventory().getStack(index).copy();
                            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, index, 0, SlotActionType.PICKUP, mc.player);
                            mc.interactionManager
                                .clickSlot(
                                    mc.player.currentScreenHandler.syncId,
                                    InventoryUtil.downgetfirstfreeinventoryslot(is),
                                    0,
                                    SlotActionType.PICKUP,
                                    mc.player
                                );
                            break;
                        case "Throw":
                            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, index, 0, SlotActionType.PICKUP, mc.player);
                            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, index, 0, SlotActionType.THROW, mc.player);
                    }

                    this.timer.reset();
                }
            }
        } else {
            this.wascontopened = false;
        }
    }

    public boolean isWhiteItem(ItemStack itemStack) {
        return itemStack.get(DataComponentTypes.TOOL) != null
            || itemStack.getItem() instanceof EnderPearlItem
            || itemStack.isIn(ItemTags.SWORDS)
            || itemStack.get(DataComponentTypes.EQUIPPABLE) != null
                && ((EquippableComponent)itemStack.get(DataComponentTypes.EQUIPPABLE)).allows(EntityType.PLAYER)
            || itemStack.get(DataComponentTypes.FOOD) != null
            || itemStack.getItem() instanceof PotionItem
            || itemStack.getItem() instanceof BlockItem
            || itemStack.getItem() instanceof ArrowItem
            || itemStack.getItem() instanceof CompassItem;
    }

    private boolean isEmpty(GenericContainerScreenHandler container) {
        for (int index = 0; index < container.getInventory().size(); index++) {
            if (IgnoreTrash.isEnabled()) {
                if (container.getSlot(index).getStack() != null && this.isWhiteItem(container.getSlot(index).getStack())) {
                    return false;
                }
            } else if (!(container.getSlot(index).getStack().getItem() instanceof AirBlockItem)) {
                return false;
            }
        }

        return true;
    }
}
