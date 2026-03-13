package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventLook;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.TeleportBack;
import base.client.feature.impl.movement.Flight;
import base.client.feature.impl.movement.LongJump;
import base.client.feature.impl.movement.MoveFix;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.math.MathematicHelper;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.util.Hand;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class Breaker extends Module {
    public TimerHelper waitforbrek = new TimerHelper();
    public TimerHelper lastBreak = new TimerHelper();
    boolean findblock = false;
    int frozenticks = 0;
    int index1 = 0;
    boolean activatemovefix = false;
    public static NumberSetting rad;
    private final ModeSetting mode;
    private final ModeSetting bypass;
    Vec3d savedMot = new Vec3d(0.0, 0.0, 0.0);
    private int xPos;
    private int yPos;
    private int zPos;
    public Block prevblock = null;
    public BlockPos lastbp = BlockPos.ORIGIN;
    public BlockPos mlastbp = BlockPos.ORIGIN;
    private final NumberSetting brde;
    private final NumberSetting matrixmaxwait;
    public static float lastyaw = 0.0F;
    public static float lastpitch = 0.0F;

    public Breaker() {
        super(
            "Breaker",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0440\u0443\u0448\u0438\u0442 \u043a\u0440\u043e\u0432\u0430\u0442\u0438 \u0441\u043a\u0432\u043e\u0437\u044c \u0431\u043b\u043e\u043a\u0438",
            Type.Player
        );
        this.mode = new ModeSetting("Block", "Bed", () -> true, "Bed");
        this.bypass = new ModeSetting("Bypass", "Matrix1", () -> true, "Matrix1", "Matrix2", "None");
        rad = new NumberSetting("Radius", 4.0F, 1.0F, 6.0F, 0.5F, () -> true);
        this.brde = new NumberSetting("Delay", 1000.0F, 0.0F, 5000.0F, 1.0F, () -> true);
        this.matrixmaxwait = new NumberSetting("Matrix1 Wait", 500.0F, 0.0F, 100.0F, 1.0F, () -> this.bypass.getCurrentMode().equals("Matrix1"));
        this.addSettings(new Setting[]{this.mode, this.bypass, rad, this.brde, this.matrixmaxwait});
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        MoveUtil.isFreezing = false;
        if (this.activatemovefix) {
            this.activatemovefix = false;
            MoveFix.needspoofyaw = false;
            MoveFix.RealYaw = lastyaw;
        }

        super.onDisable();
    }

    @Override
    public void onEnable() {
        MoveUtil.isFreezing = false;
        this.activatemovefix = false;
        this.resetBlockData();
        super.onEnable();
    }

    @EventTarget
    public void onTick(EventTick e) {
        float radius = rad.getValue();
        PacketHelper.Values pc = Client.instance.packet;
        if (this.findblock) {
            if (MathematicHelper.getVecDist(this.lastbp.toCenterPos(), mc.player.getPos()) > (double)radius) {
                this.resetBlockData();
            }

            BlockState bss = mc.world.getBlockState(this.lastbp);
            this.prevblock = bss.getBlock();
            if (!this.goodBlock(this.prevblock)) {
                if (!this.bypass.getCurrentMode().equals("Matrix1") || this.waitforbrek.hasTimeElapsed((long)this.matrixmaxwait.getValue(), false)) {
                    MoveUtil.isFreezing = false;
                    this.resetBlockData();
                }
            } else {
                this.waitforbrek.reset();
            }
        }

        if (!this.findblock) {
            if (this.lastBreak.hasTimeElapsed((long)this.brde.getValue(), false)) {
                for (int x = (int)(-radius); (float)x < radius; x++) {
                    for (int y = (int)radius; (float)y > -radius; y--) {
                        for (int z = (int)(-radius); (float)z < radius; z++) {
                            this.xPos = (int)Math.floor(mc.player.getX() + (double)x);
                            this.yPos = (int)Math.floor(mc.player.getY() + (double)y);
                            this.zPos = (int)Math.floor(mc.player.getZ() + (double)z);
                            BlockPos blockPos = new BlockPos(this.xPos, this.yPos, this.zPos);
                            if (!(MathematicHelper.getVecDist(blockPos.toCenterPos(), mc.player.getEyePos()) > (double)radius)
                                && (!this.bypass.getCurrentMode().equals("Matrix1") || !this.mlastbp.equals(blockPos))) {
                                BlockState bs = mc.world.getBlockState(blockPos);
                                Block block = bs.getBlock();
                                if (this.goodBlock(block)) {
                                    this.resetBlockData();
                                    this.mlastbp = blockPos;
                                    this.lastbp = blockPos;
                                    this.prevblock = block;
                                    this.findblock = true;
                                    if (this.findblock) {
                                        break;
                                    }
                                }
                            }
                        }

                        if (this.findblock) {
                            break;
                        }
                    }

                    if (this.findblock) {
                        break;
                    }
                }
            }
        } else {
            this.lastBreak.reset();
        }

        if (!this.findblock) {
            if (this.activatemovefix) {
                this.activatemovefix = false;
                MoveFix.needspoofyaw = false;
                MoveFix.RealYaw = lastyaw;
            }
        } else {
            String var11 = this.bypass.getCurrentMode();
            switch (var11) {
                case "None":
                    this.activatemovefix = true;
                    float[] rotations = RotationUtils.getRotationVector(
                        new Vec3d(this.lastbp.toCenterPos().x, this.lastbp.toCenterPos().y + 0.5, this.lastbp.toCenterPos().z),
                        false,
                        0.0F,
                        0.0F,
                        360.0F
                    );
                    lastyaw = rotations[0];
                    lastpitch = rotations[1];
                    MoveFix.needspoofyaw = true;
                    MoveFix.RealYaw = lastyaw;
                    mc.interactionManager.updateBlockBreakingProgress(this.lastbp, Direction.UP);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    break;
                case "Matrix1":
                    if (MoveUtil.isFreezing) {
                        mc.interactionManager.updateBlockBreakingProgress(this.lastbp, Direction.UP);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        if (mc.interactionManager.currentBreakingProgress > 0.0F) {
                            mc.interactionManager.currentBreakingProgress = 2.0F;

                            for (int i = 0; i < 30; i++) {
                                mc.player.swingHand(Hand.MAIN_HAND);
                            }

                            mc.interactionManager.updateBlockBreakingProgress(this.lastbp, Direction.UP);
                            this.resetBlockData();
                        }
                    } else if (!mc.interactionManager.isBreakingBlock()
                        && mc.player.verticalCollision
                        && !Client.instance.featureManager.getModuleByClass(LongJump.class).getState()
                        && !Client.instance.featureManager.getModuleByClass(Flight.class).getState()
                        && (
                            !Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()
                                || !TeleportBack.Mode.getCurrentMode().equals("Matrix")
                        )) {
                        mc.player.jump();
                    }
                    break;
                case "Matrix2":
                    if (this.index1 > 0) {
                        if (this.index1 == 1) {
                            PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.lastbp, Direction.DOWN), 10, true);
                            PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, BlockPos.ORIGIN, Direction.DOWN), 10, true);
                        } else if (this.index1 == 3) {
                            ChatHelper.addChatMessage("hi");
                            PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.lastbp, Direction.UP), 10, true);
                        }

                        this.index1++;
                    } else if (!mc.interactionManager.isBreakingBlock() && mc.player.verticalCollision) {
                        mc.player.jump();
                    }
            }
        }
    }

    @EventTarget
    public void onMotion(EventPreMotion e) {
        if (this.findblock) {
            String var2 = this.bypass.getCurrentMode();
            byte var3 = -1;
            switch (var2.hashCode()) {
                case 2433880:
                    if (var2.equals("None")) {
                        var3 = 0;
                    }
                default:
                    switch (var3) {
                        case 0:
                            e.setYaw(lastyaw);
                            e.setPitch(lastpitch);
                    }
            }
        }
    }

    @EventTarget
    public void onLook(EventLook e) {
        if (this.findblock) {
            String var2 = this.bypass.getCurrentMode();
            byte var3 = -1;
            switch (var2.hashCode()) {
                case 2433880:
                    if (var2.equals("None")) {
                        var3 = 0;
                    }
                default:
                    switch (var3) {
                        case 0:
                            e.setYaw(lastyaw);
                            e.setPitch(lastpitch);
                    }
            }
        }
    }

    @EventTarget
    public void onMove(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = this.bypass.getCurrentMode();
        switch (var3) {
            case "None":
            default:
                break;
            case "Matrix1":
                if (!MoveUtil.isFreezing
                    && this.goodBlock(this.prevblock)
                    && Math.abs(mc.player.getVelocity().y) < 0.4
                    && !ACUtil.ismatrixonground()) {
                    this.savedMot = mc.player.getVelocity();
                    MoveUtil.isFreezing = true;
                }

                if (MoveUtil.isFreezing) {
                    MoveUtil.stop3();
                    if (!this.goodBlock(this.prevblock)) {
                        if (this.waitforbrek.hasTimeElapsed((long)this.matrixmaxwait.getValue(), false)) {
                            MoveUtil.isFreezing = false;
                            MoveUtil.setmotXYZ(this.savedMot.x, this.savedMot.y, this.savedMot.z);
                            MoveUtil.limit2speed(0.2);
                        }
                    } else {
                        this.waitforbrek.reset();
                    }
                }
                break;
            case "Matrix2":
                if (this.index1 == 0 && this.goodBlock(this.prevblock) && mc.player.getVelocity().y < 0.0) {
                    this.index1 = 1;
                }
        }
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel event) {
        if (MoveUtil.isFreezing) {
            if (event.getPacket() instanceof PlayerMoveC2SPacket) {
                event.setCancelled(true);
            }

            if (event.getPacket() instanceof ClientCommandC2SPacket) {
                event.setCancelled(true);
            }
        }
    }

    private void resetBlockData() {
        lastyaw = 0.0F;
        lastpitch = 0.0F;
        this.waitforbrek.reset();
        this.lastBreak.reset();
        this.findblock = false;
        this.index1 = 0;
        this.lastbp = BlockPos.ORIGIN;
        this.frozenticks = 0;
        this.prevblock = null;
    }

    private boolean goodBlock(Block bl) {
        String var2 = this.mode.getOptions();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case 66657:
                if (var2.equals("Bed")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                        if (bl instanceof BedBlock) {
                            return true;
                        }
                    default:
                        return false;
                }
        }
    }
}
