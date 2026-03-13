package base.client.feature.impl.combat.anarchyhelper.impl;

import base.client.feature.impl.combat.anarchyhelper.AnarchyHelperComponent;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

public class FastEXPComponent extends AnarchyHelperComponent {
    public FastEXPComponent() {
        super("Fast EXP", "Experience bottle", Items.EXPERIENCE_BOTTLE);
    }

    @Override
    public int executeItem() {
        int slot = -1488;
        ItemStack bottleStack = null;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (itemStack.getItem() == this.getRenderingItem()) {
                slot = i;
                bottleStack = itemStack;
                break;
            }
        }

        if (slot != -1488) {
            mc.interactionManager
                .clickSlot(mc.player.currentScreenHandler.syncId, slot, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player);
            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));

            for (int ix = 0; ix < bottleStack.getCount(); ix++) {
                mc.getNetworkHandler()
                    .sendPacket(
                        new PlayerInteractItemC2SPacket(
                            Hand.MAIN_HAND,
                            mc.world.getPendingUpdateManager().incrementSequence().getSequence(),
                            mc.player.getYaw(),
                            mc.player.getPitch()
                        )
                    );
                mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            }
        }

        return slot;
    }
}
