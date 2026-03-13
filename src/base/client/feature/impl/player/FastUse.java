package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventRunGameLoop;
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
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class FastUse extends Module {
    TimerHelper timerr = new TimerHelper();
    private ModeSetting Mode = new ModeSetting("Mode", "DuplPacket2", () -> true, "DuplPacket", "Polar", "DuplPacket2", "Vanilla", "AAC", "NCP", "CEPacket");
    private NumberSetting PacketCount = new NumberSetting(
        "Packet Count",
        5.0F,
        0.0F,
        40.0F,
        1.0F,
        () -> !this.Mode.getCurrentMode().equals("NCP") && !this.Mode.getCurrentMode().equals("AAC") && !this.Mode.getCurrentMode().equals("Polar")
    );
    private NumberSetting MinUseDuration = new NumberSetting(
        "MinUseDuration",
        0.0F,
        0.0F,
        35.0F,
        1.0F,
        () -> !this.Mode.getCurrentMode().equals("NCP") && !this.Mode.getCurrentMode().equals("AAC") && !this.Mode.getCurrentMode().equals("Polar")
    );
    private ModeSetting GroundCondition = new ModeSetting("Ground Condition", "Always", () -> true, "Only Ground", "Only Air", "Always");
    private ModeSetting MoveCondition = new ModeSetting("Move Condition", "Always", () -> true, "Only Moving", "Only NoMove", "Always");
    public BooleanSetting AutoComplete = new BooleanSetting("AutoComplete", true, () -> true);
    public BooleanSetting Drinks = new BooleanSetting("Drinks", true, () -> true);
    public BooleanSetting Food = new BooleanSetting("Food", true, () -> true);

    public FastUse() {
        super(
            "FastUse",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u043e \u0438\u0441\u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u0442\u044c \u0435\u0434\u0443",
            Type.Player
        );
        this.addSettings(
            new Setting[]{
                this.Mode, this.PacketCount, this.MinUseDuration, this.AutoComplete, this.GroundCondition, this.MoveCondition, this.Drinks, this.Food
            }
        );
    }

    @EventTarget
    public void onUpdatee(EventPreMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (mc.player.itemUseTimeLeft <= 0 && this.AutoComplete.isEnabled() && mc.player.isUsingItem()) {
            PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN), 10, true);
            mc.player.clearActiveItem();
        }
    }

    @EventTarget
    public void onTad(EventRunGameLoop e) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = this.Mode.getCurrentMode();
        byte var4 = -1;
        switch (var3.hashCode()) {
            case 77295390:
                if (var3.equals("Polar")) {
                    var4 = 0;
                }
            default:
                switch (var4) {
                    case 0:
                        if (this.timerr.hasTimeElapsed(44L, true)) {
                            if (!this.isCondition(pc)) {
                                return;
                            } else {
                                float py = pc.LastYaw;
                                float pp = pc.LastPitch;
                                ACUtil.send117DuplPacket(
                                    (float)((double)pc.LastYaw + 1.0E-4 * Math.random()), (float)((double)pc.LastPitch + 1.0E-4 * Math.random())
                                );
                                ACUtil.send117DuplPacket(py, pp);
                                ACUtil.send117DuplPacket(
                                    (float)((double)pc.LastYaw + 1.0E-4 * Math.random()), (float)((double)pc.LastPitch + 1.0E-4 * Math.random())
                                );
                                ACUtil.send117DuplPacket(py, pp);
                                mc.player.itemUseTimeLeft--;
                            }
                        }
                }
        }
    }

    @EventTarget
    public void onUpdate(EventPostMotion event) {
        String mode = this.Mode.getCurrentMode();
        this.setSuffix(mode);
        PacketHelper.Values pc = Client.instance.packet;
        int amount = Math.min(mc.player.itemUseTimeLeft, (int)this.PacketCount.getValue());
        switch (mode) {
            case "NCP":
                if (14 < mc.player.getItemUseTime() && this.isCondition(pc)) {
                    for (int i = 0; i < amount; i++) {
                        PacketHelper.Values.sendPacket(new OnGroundOnly(pc.LastGround, mc.player.horizontalCollision), 10);
                        mc.player.itemUseTimeLeft--;
                    }

                    mc.player.clearActiveItem();
                }
                break;
            case "AAC":
                if (this.isCondition(pc)) {
                    TimerUtil.setTimerspeed(1.21987F);
                } else if (TimerUtil.getTimerspeed() == 1.21987F) {
                    TimerUtil.reset();
                }
                break;
            case "DuplPacket2":
                if (this.MinUseDuration.getValue() > (float)mc.player.getItemUseTime() || !this.isCondition(pc)) {
                    return;
                }

                for (int i = 0; i < amount; i++) {
                    ACUtil.send117DuplPacket((float)((double)pc.LastYaw + 1.0E-4 * Math.random()), (float)((double)pc.LastPitch + 1.0E-4 * Math.random()));
                    mc.player.itemUseTimeLeft--;
                }
                break;
            case "DuplPacket":
                if (this.MinUseDuration.getValue() > (float)mc.player.getItemUseTime() || !this.isCondition(pc)) {
                    return;
                }

                for (int i = 0; i < amount; i++) {
                    ACUtil.send117DuplPacket();
                    mc.player.itemUseTimeLeft--;
                }
                break;
            case "Vanilla":
                if (this.MinUseDuration.getValue() > (float)mc.player.getItemUseTime() || !this.isCondition(pc)) {
                    return;
                }

                for (int i = 0; i < amount; i++) {
                    PacketHelper.Values.sendPacket(new OnGroundOnly(pc.LastGround, mc.player.horizontalCollision), 10);
                    mc.player.itemUseTimeLeft--;
                }
                break;
            case "CEPacket":
                if (this.MinUseDuration.getValue() > (float)mc.player.getItemUseTime() || !this.isCondition(pc)) {
                    return;
                }

                for (int i = 0; i < amount; i++) {
                    PacketHelper.Values.sendPacket(
                        new PlayerInteractItemC2SPacket(
                            Hand.MAIN_HAND,
                            mc.world.getPendingUpdateManager().incrementSequence().getSequence(),
                            (float)((double)pc.LastYaw + 1.0E-4 * Math.random()),
                            (float)((double)pc.LastPitch + 1.0E-4 * Math.random())
                        ),
                        10
                    );
                    mc.player.itemUseTimeLeft--;
                    pc.airpackets++;
                }
        }
    }

    private boolean isCondition(PacketHelper.Values pc) {
        if (!EntityUtil.isEating(mc.player) && !EntityUtil.isDrinking(mc.player)) {
            return false;
        } else if (this.GroundCondition.getCurrentMode().equals("Only Ground") && !ACUtil.isground()) {
            return false;
        } else if (this.GroundCondition.getCurrentMode().equals("Only Air") && ACUtil.isground()) {
            return false;
        } else if (this.MoveCondition.getCurrentMode().equals("Only Moving") && MoveUtil.getspeed2() <= 0.001) {
            return false;
        } else if (this.MoveCondition.getCurrentMode().equals("Only NoMove") && MoveUtil.getspeed2() > 0.001) {
            return false;
        } else {
            return !this.Drinks.isEnabled() && EntityUtil.isEating(mc.player) ? false : this.Food.isEnabled() || !EntityUtil.isDrinking(mc.player);
        }
    }

    @Override
    public void onEnable() {
        this.timerr.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        super.onDisable();
    }
}
