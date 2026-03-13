package base.client.helpers.impl.inventory;

import base.client.helpers.Helper;
import java.util.ArrayList;
import net.minecraft.item.AirBlockItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class InventoryUtil {
    public InventoryUtil() {
    }

    private ArrayList<Integer> getfreehotbarslots() {
        ArrayList<Integer> list = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            if (Helper.mc.player.getInventory().getStack(i).getItem() instanceof AirBlockItem) {
                list.add(i);
            }
        }

        return list;
    }

    public static int getfirstfreehotbarslot() {
        for (int i = 0; i < 9; i++) {
            if (Helper.mc.player.getInventory().getStack(i).getItem() instanceof AirBlockItem) {
                return i;
            }
        }

        return -1;
    }

    public static int getblockhotbarslot() {
        for (int i = 0; i < 9; i++) {
            if (Helper.mc.player.getInventory().getStack(i).getItem() instanceof BlockItem) {
                return i;
            }
        }

        return -1;
    }

    public static int upgetfirstfreeinventoryslot(ItemStack is) {
        for (int i = Helper.mc.player.currentScreenHandler.getStacks().size() - 1; i >= Helper.mc.player.currentScreenHandler.getStacks().size() - 36; i--) {
            ItemStack ins = Helper.mc.player.currentScreenHandler.getSlot(i).getStack();
            if (Item.getRawId(ins.getItem()) == Item.getRawId(is.getItem())
                && ins.getMaxCount() - ins.getCount() >= is.getCount()) {
                return i;
            }
        }

        for (int ix = Helper.mc.player.currentScreenHandler.getStacks().size() - 36; ix < Helper.mc.player.currentScreenHandler.getStacks().size(); ix++) {
            if (Helper.mc.player.currentScreenHandler.getSlot(ix).getStack().getItem() instanceof AirBlockItem) {
                return ix;
            }
        }

        return -1;
    }

    public static int downgetfirstfreeinventoryslot(ItemStack is) {
        for (int i = Helper.mc.player.currentScreenHandler.getStacks().size() - 1; i >= Helper.mc.player.currentScreenHandler.getStacks().size() - 36; i--) {
            ItemStack ins = Helper.mc.player.currentScreenHandler.getSlot(i).getStack();
            if (Item.getRawId(ins.getItem()) == Item.getRawId(is.getItem())
                && ins.getMaxCount() - ins.getCount() >= is.getCount()) {
                return i;
            }
        }

        for (int ix = Helper.mc.player.currentScreenHandler.getStacks().size() - 1; ix >= Helper.mc.player.currentScreenHandler.getStacks().size() - 36; ix--) {
            if (Helper.mc.player.currentScreenHandler.getSlot(ix).getStack().getItem() instanceof AirBlockItem) {
                return ix;
            }
        }

        return -1;
    }
}
