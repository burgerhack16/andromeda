package base.client.feature.impl.combat.anarchyhelper;

import base.client.helpers.Helper;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

public abstract class AnarchyHelperComponent implements Helper {
    private final String name;
    private final String itemName;
    private final Item renderingItem;

    public AnarchyHelperComponent(String name, String itemName, Item renderingItem) {
        this.name = name;
        this.itemName = itemName;
        this.renderingItem = renderingItem;
    }

    public abstract int executeItem();

    protected int simpleUse(Item item, String itemName) {
        int slot = -1488;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (itemStack.getItem() == item && itemStack.getItemName().getString().contains(itemName)) {
                slot = i;
                break;
            }
        }

        if (slot != -1488) {
            mc.interactionManager
                .clickSlot(mc.player.currentScreenHandler.syncId, slot, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player);
            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            mc.getNetworkHandler()
                .sendPacket(
                    new PlayerInteractItemC2SPacket(
                        Hand.MAIN_HAND,
                        mc.world.getPendingUpdateManager().incrementSequence().getSequence(),
                        mc.player.getYaw(),
                        mc.player.getPitch()
                    )
                );
        }

        return slot;
    }

    public String getName() {
        return this.name;
    }

    public String getItemName() {
        return this.itemName;
    }

    public Item getRenderingItem() {
        return this.renderingItem;
    }
}
