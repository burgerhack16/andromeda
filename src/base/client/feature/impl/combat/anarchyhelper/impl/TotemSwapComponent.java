package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

public class TotemSwapComponent extends AnarchyHelperComponent {
    public TotemSwapComponent() {
        super("TotemSwap", "\u0422\u0430\u043b\u0438\u0441\u043c\u0430\u043d \u041a\u0440\u0443\u0448\u0438\u0442\u0435\u043b\u044f", Items.TOTEM_OF_UNDYING);
    }

    @Override
    public int executeItem() {
        int krushSlot = -1488;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (itemStack.getItem() == this.getRenderingItem() && itemStack.getItemName().toString().contains(this.getItemName())) {
                krushSlot = i;
                break;
            }
        }

        if (krushSlot == -1488) {
            return krushSlot;
        } else {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, krushSlot, 40, SlotActionType.SWAP, mc.player);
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
            return -1337;
        }
    }
}
