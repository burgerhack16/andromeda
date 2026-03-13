package base.client.feature.impl.player;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.items.EnchantmentUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.TimerHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.AirBlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;

public class AutoArmor extends Module {
    public static BooleanSetting openInventory;
    private final NumberSetting delay;
    public TimerHelper timerUtils = new TimerHelper();

    public AutoArmor() {
        super(
            "AutoArmor",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u043e\u0434\u0435\u0432\u0430\u0435\u0442 \u043b\u0443\u0447\u0448\u0443\u044e \u0431\u0440\u043e\u043d\u044e \u043d\u0430\u0445\u043e\u0434\u044f\u0449\u0438\u0435\u0441\u044f \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435",
            Type.Combat
        );
        this.delay = new NumberSetting("Equip Delay", 1.0F, 0.0F, 10.0F, 1.0F, () -> true);
        openInventory = new BooleanSetting("Open Inventory", true, () -> true);
        this.addSettings(new Setting[]{this.delay, openInventory});
    }

    public static boolean isNullOrEmpty(ItemStack stack) {
        return stack == null || stack.isEmpty();
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        this.setSuffix(this.delay.getValue() + "");
        if (mc.currentScreen instanceof InventoryScreen || !openInventory.isEnabled()) {
            if (!(mc.currentScreen instanceof GenericContainerScreen)) {
                ScreenHandler inventory = mc.player.currentScreenHandler;
                int[] bestArmorSlots = new int[4];
                int[] bestArmorValues = new int[4];
                int qi = 0;

                for (int type = 0; type < 4; type++) {
                    bestArmorValues[type] = -1;
                    bestArmorSlots[type] = -1;
                    ItemStack stack = EntityUtil.armorItemInSlot(type);
                    if (!isNullOrEmpty(stack) && !(stack.getItem() instanceof AirBlockItem)) {
                        Item item = stack.getItem();
                        bestArmorValues[type] = this.getArmorValue(item, stack);
                    }
                }

                for (int slot = 0; slot < 45; slot++) {
                    ItemStack stack = inventory.getSlot(slot).getStack();
                    if (!stack.isEmpty()
                        && !isNullOrEmpty(stack)
                        && stack.get(DataComponentTypes.EQUIPPABLE) != null
                        && ((EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE)).allows(EntityType.PLAYER)
                        && ((EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE)).slot().isArmorSlot()) {
                        Item item = stack.getItem();
                        int armorType = ((EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE)).slot().getEntitySlotId();
                        int armorValue = this.getArmorValue(item, stack);
                        if (armorValue > bestArmorValues[armorType]) {
                            bestArmorSlots[armorType] = slot;
                            bestArmorValues[armorType] = armorValue;
                        }
                    }
                }

                ArrayList<Integer> types = new ArrayList<>(Arrays.asList(0, 1, 2, 3));
                Collections.shuffle(types);

                for (int i : types) {
                    int j = bestArmorSlots[i];
                    if (j != -1) {
                        ItemStack oldArmor = EntityUtil.armorItemInSlot(i);
                        if (isNullOrEmpty(oldArmor) || EntityUtil.getFirstEmptyStack() != -1) {
                            if (j < 9) {
                                j += 36;
                            }

                            if (this.timerUtils.hasReached(this.delay.getValue() * 100.0F)) {
                                if (!isNullOrEmpty(oldArmor)) {
                                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 8 - i, 0, SlotActionType.QUICK_MOVE, mc.player);
                                }

                                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, j, 0, SlotActionType.QUICK_MOVE, mc.player);
                                this.timerUtils.reset();
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    private int getArmorValue(Item item, ItemStack stack) {
        AttributeModifiersComponent modifiers = (AttributeModifiersComponent)stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        double armorPoints = 0.0;
        double armorToughness = 0.0;

        for (Entry modi : modifiers.modifiers()) {
            if (modi.attribute().matches(EntityAttributes.ARMOR)) {
                armorPoints = modi.modifier().value();
            } else if (modi.attribute().matches(EntityAttributes.ARMOR_TOUGHNESS)) {
                armorToughness = modi.modifier().value();
            }
        }

        return (int)(armorPoints * 5.0 + (double)(EnchantmentUtil.getArmorEnchantmentScore(stack) * 3) + armorToughness);
    }
}
