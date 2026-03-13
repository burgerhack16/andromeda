package base.client.feature.impl.movement;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventCollideEntity;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.motion.EventPushOutOfBlocks;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.FluidBlock;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class NoClip extends Module {
    public NumberSetting verspeed;
    public NumberSetting horspeed;
    public ModeSetting Mode;
    int ticks = 0;
    int fallticks = 0;
    int upticks = 0;
    public static int groundstate = 0;

    public NoClip() {
        super(
            "NoClip",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u043e \u0437\u0430\u0431\u0438\u0440\u0430\u0442\u044c\u0441\u044f \u043f\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0430\u043c \u0438 \u043b\u0438\u0430\u043d\u0430\u043c",
            Type.Movement
        );
        this.Mode = new ModeSetting("Mode", "Matrix7.16.2", () -> true, "Matrix7.16.2", "Vanilla", "Intave");
        this.verspeed = new NumberSetting("Vertical Speed", 0.2F, 0.01F, 5.0F, 0.01F, () -> this.Mode.getCurrentMode().equals("Vanilla"));
        this.horspeed = new NumberSetting("Horizontal Speed", 0.2F, 0.01F, 5.0F, 0.01F, () -> this.Mode.getCurrentMode().equals("Vanilla"));
        this.addSettings(new Setting[]{this.Mode, this.verspeed, this.horspeed});
    }

    @EventTarget
    public void onCollide(EventCollideEntity event) {
        event.cancel();
    }

    @EventTarget
    public void onPush(EventPushOutOfBlocks event) {
        event.cancel();
    }

    @Override
    public void onEnable() {
        this.ticks = 0;
        this.fallticks = 0;
        this.upticks = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        MoveUtil.NoCliping = false;
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void Move(EventOnMovePost e) {
        this.setSuffix(this.Mode.getCurrentMode());
        String var2 = this.Mode.getCurrentMode();
        switch (var2) {
            case "Vanilla":
                MoveUtil.NoCliping = true;
                if (MoveUtil.motYstate() != 0) {
                    MoveUtil.setmotY(MoveUtil.motYstate() > 0 ? (double)this.verspeed.getValue() : (double)(-this.verspeed.getValue()));
                } else {
                    MoveUtil.setmotY(0.0);
                }

                MoveUtil.ssmartstrafe((double)this.horspeed.getValue());
                break;
            case "Matrix7.16.2":
                MoveUtil.NoCliping = false;
                if (this.ticks > 1) {
                    TimerUtil.setTimerspeed(2.0F);
                    this.ticks--;
                    MoveUtil.NoCliping = true;
                    MoveUtil.smartstrafe(0.1);
                    groundstate = 2;
                    MoveUtil.setmotY(0.0);
                } else if (this.ticks == 1) {
                    TimerUtil.setTimerspeed(1.0F);
                    this.ticks--;
                }

                if (this.fallticks == 2) {
                    ACUtil.send117DuplPacket();

                    for (int i = 0; i < 4; i++) {
                        EntityUtil.dtp(0.0, -0.06249, 0.0);
                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(pc.LastPosX, mc.player.getY(), pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                        );
                    }

                    PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                    TimerUtil.setTimerspeed(0.2F);
                    this.fallticks--;
                } else if (this.fallticks == 1) {
                    TimerUtil.setTimerspeed(1.0F);
                    this.fallticks--;
                }

                if (this.upticks == 2) {
                    MoveUtil.NoCliping = true;
                    this.upticks--;
                } else if (this.upticks == 1) {
                    this.upticks--;
                }

                if (MoveUtil.motYstate() == 0) {
                    if (MoveUtil.getdir() == -1.0F) {
                        return;
                    }

                    if (mc.player.horizontalCollision && mc.player.verticalCollision && this.ticks < 1) {
                        MoveUtil.NoCliping = true;
                        MoveUtil.smartstrafe(0.1);
                        groundstate = 2;
                        MoveUtil.setmotY(0.0);
                        this.ticks = 2;
                        this.fallticks = 0;
                        this.upticks = 0;
                    }
                } else if (MoveUtil.motYstate() == -1) {
                    if (mc.player.groundCollision && mc.player.isOnGround() && pc.lastTptimer.hasTimeElapsed(75L, false)) {
                        MoveUtil.stop3();
                        this.fallticks = 2;
                        this.upticks = 0;
                        this.ticks = 0;
                    }
                } else if (MoveUtil.motYstate() == 1) {
                    BlockPos sp = mc.player.getBlockPos();
                    Block elementCodec = mc.world.getBlockState(sp.down()).getBlock();
                    elementCodec = mc.world.getBlockState(sp).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.up()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    if (mc.player.groundCollision && mc.player.isOnGround() && pc.lastTptimer.hasTimeElapsed(75L, false)) {
                        this.fallticks = 0;
                        this.upticks = 2;
                        this.ticks = 0;
                        EntityUtil.dtp(0.0, 0.42, 0.0);
                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(pc.LastPosX, mc.player.getY(), pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                        );
                        EntityUtil.dtp(0.0, 0.333, 0.0);
                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(pc.LastPosX, mc.player.getY(), pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                        );
                        EntityUtil.dtp(0.0, 0.248, 0.0);
                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(pc.LastPosX, mc.player.getY(), pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                        );
                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                        MoveUtil.setmotY(0.165);
                        MoveUtil.stop2();
                    }
                }
                break;
            case "Intave":
                MoveUtil.NoCliping = false;
                if (MoveUtil.motYstate() == 0) {
                    if (!mc.world.getBlockState(mc.player.getBlockPos().up()).isAir()) {
                        PacketHelper.Values.sendPacket(
                            new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos().up(), Direction.UP), 10
                        );
                    }

                    if (!mc.world.getBlockState(mc.player.getBlockPos()).isAir()) {
                        PacketHelper.Values.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos(), Direction.UP), 10);
                    }

                    PacketHelper.Values.sendPacket(
                        new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos().down(), Direction.UP), 10
                    );
                    PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                    if (mc.player.isOnGround()) {
                    }
                } else if (MoveUtil.motYstate() < 0) {
                }
        }
    }

    @EventTarget
    public void ontick(EventTick event) {
        String var2 = this.Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case -1997372447:
                if (var2.equals("Matrix")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                }
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        String var2 = this.Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case 1897755483:
                if (var2.equals("Vanilla")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                }
        }
    }
}
