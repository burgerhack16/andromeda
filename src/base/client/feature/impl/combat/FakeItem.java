package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.TimerHelper;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.item.AirBlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;

public class FakeItem extends Module {
    public TimerHelper timerr;
    int index1;
    int index2;
    int index3;
    float yawf2;
    float pitchf2;
    public NumberSetting FirstItem = new NumberSetting("First Slot", 1.0F, 0.0F, 9.0F, 1.0F, () -> true);
    public NumberSetting SecondItem;
    public NumberSetting relodaticks;
    public NumberSetting relodams;
    public NumberSetting tickstochange;
    public ModeSetting SSMode = new ModeSetting("Second Slot Mode", "Effective", () -> true, "Static", "Effective");

    public FakeItem() {
        super(
            "FakeItem",
            "\u0417\u0430\u043c\u0435\u043d\u044f\u0435\u0442 \u043f\u0440\u0435\u0434\u043c\u0435\u0442 \u0432 \u0440\u0443\u043a\u0435 \u043d\u0430 \u043d\u0443\u0436\u043d\u044b\u0439 \u0438 \u043e\u0431\u0440\u0430\u0442\u043d\u043e",
            Type.Combat
        );
        this.SecondItem = new NumberSetting("Second Slot", 4.0F, 1.0F, 9.0F, 1.0F, () -> this.SSMode.getCurrentMode().equals(this.SSMode.getCurrentMode()));
        this.relodaticks = new NumberSetting("Reload Ticks", 0.0F, 0.0F, 60.0F, 1.0F, () -> true);
        this.relodams = new NumberSetting("Reload ms", 1000.0F, 0.0F, 1500.0F, 50.0F, () -> true);
        this.tickstochange = new NumberSetting("Change Time Ticks", 0.0F, 0.0F, 20.0F, 1.0F, () -> true);
        this.timerr = new TimerHelper();
        this.addSettings(new Setting[]{this.FirstItem, this.SSMode, this.SecondItem, this.tickstochange, this.relodams});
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
    public void onPrePacket(EventSendPacketCancel event) {
        if (!event.isCancelled()) {
            Packet<?> packetp = event.getPacket();
            if (packetp instanceof UpdateSelectedSlotC2SPacket && (float)this.index1 < this.tickstochange.getValue() && this.index2 != 0) {
                event.setCancelled(true);
            }

            if (packetp instanceof PlayerInteractEntityC2SPacket c02) {
                ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
                InteractTypeHandler action = ac2.getAction();
                if (action.getType().equals(InteractType.ATTACK)
                    && this.timerr.hasTimeElapsed((long)this.relodams.getValue(), false)
                    && ((float)mc.player.getInventory().getSelectedSlot() == this.FirstItem.getValue() - 1.0F || this.FirstItem.getValue() == 0.0F)
                    && this.isValid()) {
                    this.index1 = 0;
                    PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.getsecondslot()));
                    this.timerr.reset();
                    this.index2 = 1;
                }
            }
        }
    }

    @EventTarget
    public void onPostPacket(EventSendPacketPost event) {
        Packet<?> packetp = event.getPacket();
        if (packetp instanceof PlayerInteractEntityC2SPacket) {
            PacketHelper.Values pc = Client.instance.packet;
            if (this.tickstochange.getValue() == 0.0F && this.index2 == 1) {
                if (this.FirstItem.getValue() != 0.0F) {
                    mc.player.getInventory().setSelectedSlot((int)(this.FirstItem.getValue() - 1.0F));
                    this.index3 = (int)(this.FirstItem.getValue() - 1.0F);
                } else {
                    this.index3 = mc.player.getInventory().getSelectedSlot();
                }

                PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.index3));
                this.index2 = 0;
                this.timerr.reset();
            }
        }
    }

    @EventTarget
    public void onPostPacket(EventPreMotion event) {
        if (this.isValid()) {
            PacketHelper.Values pc = Client.instance.packet;
            if ((float)this.index1 == this.tickstochange.getValue() && this.index2 == 1) {
                if (this.FirstItem.getValue() != 0.0F) {
                    mc.player.getInventory().setSelectedSlot((int)(this.FirstItem.getValue() - 1.0F));
                    this.index3 = (int)(this.FirstItem.getValue() - 1.0F);
                } else {
                    this.index3 = mc.player.getInventory().getSelectedSlot();
                }

                PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.index3));
                this.index2 = 0;
                this.timerr.reset();
            }

            this.index1++;
        }
    }

    boolean isValid() {
        int slot = this.getsecondslot();
        if (slot == -1 || mc.player == null || mc.player.getInventory().getSelectedSlot() == slot) {
            return false;
        } else {
            return this.FirstItem.getValue() == 0.0F && mc.player.getInventory().getSelectedSlot() != slot
                ? true
                : this.FirstItem.getValue() != (float)(slot + 1)
                    && mc.player.getInventory().getStack(slot) != null
                    && !(mc.player.getInventory().getStack(slot).getItem() instanceof AirBlockItem);
        }
    }

    int getsecondslot() {
        if (this.SSMode.getCurrentMode().equals("Static")) {
            return (int)(this.SecondItem.getValue() - 1.0F);
        } else {
            return this.SSMode.getCurrentMode().equals("Effective") ? this.findKnockbackOrFireAspectInHotbar() : -1;
        }
    }

    int findKnockbackOrFireAspectInHotbar() {
        ItemStack currentItem = mc.player.getInventory().getSelectedStack();
        boolean currentHasEnchant = this.hasKnockbackOrFireAspect(currentItem);

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if ((!currentHasEnchant || !ItemStack.areItemsEqual(currentItem, stack)) && this.hasKnockbackOrFireAspect(stack)) {
                return i;
            }
        }

        return -1;
    }

    boolean hasKnockbackOrFireAspect(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        } else {
            ItemEnchantmentsComponent enchants = (ItemEnchantmentsComponent)stack.get(DataComponentTypes.ENCHANTMENTS);
            if (enchants != null && !enchants.isEmpty()) {
                for (Entry<RegistryEntry<Enchantment>> entry : enchants.getEnchantmentEntries()) {
                    Enchantment enchant = (Enchantment)((RegistryEntry)entry.getKey()).value();
                    if (enchant.equals(Enchantments.KNOCKBACK) || enchant.equals(Enchantments.FIRE_ASPECT)) {
                        return true;
                    }
                }

                return false;
            } else {
                return false;
            }
        }
    }
}
