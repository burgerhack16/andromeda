package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.Packet;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class FastBreak extends Module {
    int index1 = 0;
    int index2;
    double indexd1;
    double indexd2;
    public BlockState elementCodec;
    public BlockPos bp;
    public double blockdamage = 0.0;
    public double maxdamage = 0.0;
    public int ticks = 0;
    boolean skippacket = false;
    NumberSetting multVT = new NumberSetting("Boost With Tool", "100 is instant, 0 has no effect", 40.0F, 0.0F, 100.0F, 1.0F, () -> true);
    NumberSetting multVWT = new NumberSetting("Boost Without Tool", "100 is instant, 0 has no effect", 40.0F, 0.0F, 100.0F, 1.0F, () -> true);
    BooleanSetting ABB = new BooleanSetting("Abort Break Bypass", false, () -> true);
    BooleanSetting AnimPacketBy = new BooleanSetting("Matrix Bypass", true, () -> true);
    NumberSetting APBC = new NumberSetting("Matrix Packets", 2.0F, 0.0F, 10.0F, 1.0F, () -> this.AnimPacketBy.isEnabled());
    BooleanSetting MB = new BooleanSetting("Multiple breaks", false, () -> true);
    NumberSetting MBP = new NumberSetting("Multiple break packets", 10.0F, 0.0F, 100.0F, 1.0F, () -> this.MB.isEnabled());
    BooleanSetting AddPackBy = new BooleanSetting("Addition bypass", false, () -> true);
    NumberSetting AddPack = new NumberSetting("Addition Packets", 2.0F, 0.0F, 10.0F, 1.0F, () -> this.AddPackBy.isEnabled());
    BooleanSetting StartBreakingBy = new BooleanSetting("StartBreaking bypass", false, () -> true);

    public FastBreak() {
        super(
            "FastBreak",
            "\u043f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u043e\u043b\u0435\u0435 \u0431\u044b\u0441\u0442\u0440\u043e \u043b\u043e\u043c\u0430\u0442\u044c \u0431\u043b\u043e\u043a\u0438",
            Type.Player
        );
        this.addSettings(
            new Setting[]{
                this.multVT, this.multVWT, this.MB, this.MBP, this.AnimPacketBy, this.APBC, this.ABB, this.AddPackBy, this.AddPack, this.StartBreakingBy
            }
        );
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        this.skippacket = false;
        this.index1 = 0;
        this.blockdamage = 0.0;
        super.onEnable();
    }

    @EventTarget
    public void onUpdate(EventTick event) {
        this.setSuffix((int)this.multVT.getValue() + "% : " + (int)this.multVWT.getValue() + "%");
        PacketHelper.Values pc = Client.instance.packet;
        if (mc.interactionManager.currentBreakingProgress > 0.0F) {
            if (this.AddPackBy.isEnabled()) {
                for (int i = 0; (float)i < this.AddPack.getValue(); i++) {
                    ACUtil.send117DuplPacket();
                }
            }

            if (this.AnimPacketBy.isEnabled()) {
                for (int i = 0; (float)i < this.APBC.getValue(); i++) {
                    PacketHelper.Values.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                }
            }

            this.ticks++;
            this.blockdamage = (double)this.elementCodec.calcBlockBreakingDelta(mc.player, mc.player.getWorld(), this.bp);
            this.maxdamage = (double)(1.0F / this.elementCodec.calcBlockBreakingDelta(mc.player, mc.player.getWorld(), this.bp));
            double tboost = (double)(1.0F - this.multVT.getValue() / 100.0F);
            double notboost = (double)(1.0F - this.multVWT.getValue() / 100.0F);
            if (mc.player.getMainHandStack().get(DataComponentTypes.TOOL) != null
                && ((ToolComponent)mc.player.getMainHandStack().get(DataComponentTypes.TOOL)).defaultMiningSpeed() > 0.0F) {
                if ((double)mc.interactionManager.currentBreakingProgress >= tboost) {
                    mc.interactionManager.currentBreakingProgress = 2.0F;
                    mc.interactionManager.updateBlockBreakingProgress(mc.interactionManager.currentBreakingPos, Direction.UP);
                }
            } else if ((double)mc.interactionManager.currentBreakingProgress >= notboost) {
                mc.interactionManager.currentBreakingProgress = 2.0F;
                mc.interactionManager.updateBlockBreakingProgress(mc.interactionManager.currentBreakingPos, Direction.UP);
            }
        } else {
            this.blockdamage = 0.0;
            this.ticks = 0;
            this.maxdamage = 0.0;
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (!e.isCancelled() && e.getPacket() instanceof PlayerActionC2SPacket && !this.skippacket) {
            PlayerActionC2SPacket c07 = (PlayerActionC2SPacket)packetp;
            if (c07.getAction() == Action.START_DESTROY_BLOCK && this.StartBreakingBy.isEnabled()) {
                this.skippacket = true;
                PacketHelper.Values.sendPacket(c07);
                this.skippacket = false;
            }

            if (c07.getAction() == Action.STOP_DESTROY_BLOCK && this.ABB.isEnabled()) {
                this.skippacket = true;
                PacketHelper.Values.sendPacket(
                    new PlayerActionC2SPacket(
                        Action.ABORT_DESTROY_BLOCK,
                        new BlockPos(c07.getPos().getX(), c07.getPos().getY() + 1, c07.getPos().getZ()),
                        c07.getDirection()
                    )
                );
                this.skippacket = false;
            }

            if (c07.getAction() == Action.STOP_DESTROY_BLOCK && this.MB.isEnabled()) {
                for (int i = 0; (float)i < this.MBP.getValue(); i++) {
                    this.skippacket = true;
                    PacketHelper.Values.sendPacket(c07);
                    this.skippacket = false;
                }
            }

            if (c07.getAction() == Action.START_DESTROY_BLOCK) {
                this.elementCodec = mc.world.getBlockState(c07.getPos());
                this.bp = c07.getPos();
                this.blockdamage = 0.0;
                this.ticks = 0;
                this.maxdamage = 0.0;
            }
        }
    }
}
