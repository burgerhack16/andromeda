package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.item.BowItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class FastBow extends Module {
    ModeSetting Mode = new ModeSetting("Mode", "NewPacket", () -> true, "Vanilla", "NewPacket");
    BooleanSetting AutoShot = new BooleanSetting("AutoShot", true, () -> true);
    NumberSetting PacketCount = new NumberSetting("Packet Count", 20.0F, 1.0F, 40.0F, 1.0F, () -> true);
    NumberSetting MinPower = new NumberSetting("MinPower", 40.0F, 5.0F, 60.0F, 1.0F, () -> this.AutoShot.isEnabled());
    ModeSetting GroundCondition = new ModeSetting("Ground Condition", "Always", () -> true, "Only Ground", "Only Air", "Always");

    public FastBow() {
        super(
            "FastBow",
            "\u041f\u0440\u0438 \u0437\u0430\u0436\u0430\u0442\u0438\u0438 \u043d\u0430 \u041f\u041a\u041c \u0438\u0433\u0440\u043e\u043a \u0431\u044b\u0441\u0442\u0440\u043e \u0441\u0442\u0440\u0435\u043b\u044f\u0435\u0442 \u0438\u0437 \u043b\u0443\u043a\u0430",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.Mode, this.PacketCount, this.AutoShot, this.MinPower, this.GroundCondition});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        if ((float)mc.player.getItemUseTime() >= this.MinPower.getValue() && this.AutoShot.isEnabled()) {
            PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
            mc.player.clearActiveItem();
        }
    }

    @EventTarget
    public void onUpdate(EventPostMotion event) {
        String mode = this.Mode.getOptions();
        this.setSuffix(mode);
        PacketHelper.Values pc = Client.instance.packet;
        if (this.isCondition(pc) && mc.player.isUsingItem()) {
            int amount = (int)Math.min(this.MinPower.getValue() - (float)mc.player.getItemUseTime(), (float)((int)this.PacketCount.getValue()));
            if (mode.equals("NewPacket")) {
                for (int i = 0; i < amount; i++) {
                    ACUtil.send117DuplPacket();
                    mc.player.itemUseTimeLeft--;
                }
            } else if (mode.equals("Vanilla")) {
                for (int i = 0; i < amount; i++) {
                    PacketHelper.Values.sendPacket(new OnGroundOnly(pc.LastGround, mc.player.horizontalCollision), 10);
                    mc.player.itemUseTimeLeft--;
                }
            }
        }
    }

    private boolean isCondition(PacketHelper.Values pc) {
        if (!(mc.player.getStackInHand(mc.player.getActiveHand()).getItem() instanceof BowItem)) {
            return false;
        } else {
            return this.GroundCondition.getCurrentMode().equals("Only Ground") && !ACUtil.isground()
                ? false
                : !this.GroundCondition.getCurrentMode().equals("Only Air") || !ACUtil.isground();
        }
    }
}
