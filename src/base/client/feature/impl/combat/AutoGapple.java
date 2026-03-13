package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class AutoGapple extends Module {
    public static NumberSetting health;
    private ModeSetting Mode = new ModeSetting("Mode", "MatrixDuels", () -> true, "MatrixDuels", "Default");
    private ModeSetting GroundCondition = new ModeSetting(
        "Ground Condition", "Always", () -> this.Mode.getCurrentMode().equals("MatrixDuels"), "Only Ground", "Only Air", "Always"
    );
    private boolean isActive;
    int index1;
    int index2;
    int newslot = 0;
    int oldslot = 0;

    public AutoGapple() {
        super(
            "AutoGApple",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0435\u0441\u0442 \u044f\u0431\u043b\u043e\u043a\u043e \u043f\u0440\u0438 \u043e\u043f\u0440\u0435\u0434\u043b\u0435\u043d\u043d\u043e\u043c \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435",
            Type.Combat
        );
        health = new NumberSetting("Health Amount", 15.0F, 1.0F, 20.0F, 1.0F, () -> true);
        this.addSettings(new Setting[]{this.Mode, health, this.GroundCondition});
    }

    @Override
    public void onEnable() {
        this.index1 = 0;
        this.index2 = 0;
        this.isActive = false;
        this.newslot = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onpem(EventPreMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.Mode.getCurrentMode().equals("Default")) {
            this.setSuffix((int)health.getValue() + "");
            if (mc.player == null) {
                return;
            }

            if (this.isGoldenApple(mc.player.getOffHandStack()) && mc.player.getHealth() <= health.getValue()) {
                this.isActive = true;
                mc.options.useKey.setPressed(true);
            } else if (this.isActive) {
                mc.options.useKey.setPressed(true);
                this.isActive = false;
            }
        } else if (this.Mode.getCurrentMode().equals("MatrixDuels")) {
            if (this.index1 == 10) {
                PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.newslot));
            }

            if (this.index1 == 9) {
                PacketHelper.Values.sendPacket(
                    new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch)
                );

                for (int j = 0; j < 35; j++) {
                    ACUtil.send117DuplPacket();
                }
            }

            if (this.index1 == 8) {
                PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.oldslot));
            }
        }
    }

    @EventTarget
    public void onpom(EventPostMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.Mode.getCurrentMode().equals("MatrixDuels")) {
            boolean boosted = false;
            if (this.isCondition(pc) && mc.player.getHealth() <= health.getValue() && this.index1 <= 6 && pc.airpackets < 20) {
                for (int i = 0; i < 9; i++) {
                    if (this.isGoldenApple(mc.player.getStackReference(i).get())) {
                        this.oldslot = mc.player.getInventory().getSelectedSlot();
                        this.newslot = i;
                        boosted = true;
                        this.index1 = 11;
                        break;
                    }
                }
            }

            if (this.index1 > 0) {
                this.index1--;
            }
        }
    }

    private boolean isGoldenApple(ItemStack itemStack) {
        return itemStack != null
            && !itemStack.isEmpty()
            && itemStack.getItem().toString().contains("gold")
            && itemStack.getItem().toString().contains("apple");
    }

    private boolean isCondition(PacketHelper.Values pc) {
        return this.GroundCondition.getCurrentMode().equals("Only Ground") && !pc.LastGround
            ? false
            : !this.GroundCondition.getCurrentMode().equals("Only Air") || !pc.LastGround;
    }
}
