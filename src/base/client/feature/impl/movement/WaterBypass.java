package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;

public class WaterBypass extends Module {
    int index1 = 0;
    double lastmot = 0.0;
    private float acceleration = 0.0F;
    boolean lastinwater = false;
    int packetticks = 0;
    public static ModeSetting Mode;

    public WaterBypass() {
        super(
            "WaterBypass",
            "\u0423\u0441\u043a\u043e\u0440\u0435\u043d\u0438\u0435 \u0432\u043e \u0432\u0440\u0435\u043c\u044f \u043f\u043b\u0430\u0432\u043f\u043b\u0432\u0430",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "PolarNew", () -> true, "PolarNew", "Funtime", "Matrix");
        this.addSettings(new Setting[]{Mode});
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        this.packetticks = 0;
        this.index1 = 0;
        this.lastmot = 0.0;
        super.onEnable();
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        double pitcht = Math.toRadians((double)mc.player.getPitch());
        double yt = -Math.sin(pitcht);
        String var13 = Mode.getCurrentMode();
        switch (var13) {
            case "Funtime":
                if (mc.player.isSwimming()) {
                    if (mc.player.isOnGround()) {
                        mc.player.jump();
                        MoveUtil.setmotY(0.001);
                    } else if (MoveUtil.getspeed2() > 0.0) {
                        double speed = 0.0175;
                        MoveUtil.addmotX(xt * speed);
                        MoveUtil.addmotZ(zt * speed);
                        this.index1 = 1;
                    }
                }
                break;
            case "Matrix":
                if (mc.player.isTouchingWater() && (xt != 0.0 || zt != 0.0)) {
                    double speed = mc.player.isOnGround() ? 0.015 : 0.0199;
                    MoveUtil.addmotX(xt * speed);
                    MoveUtil.addmotZ(zt * speed);
                    this.index1 = 1;
                }
                break;
            case "PolarNew":
                if (mc.player.isTouchingWater()) {
                    if (!this.lastinwater) {
                        MoveUtil.addmotY(0.062);
                    } else if (MoveUtil.motYstate() > 0) {
                        MoveUtil.addmotY(0.04);
                    } else if (MoveUtil.motYstate() < 0) {
                        MoveUtil.addmotY(-0.05);
                    }
                } else if (this.lastinwater) {
                    MoveUtil.addmotXZ(xt * 0.03, zt * 0.03);
                }

                this.lastinwater = mc.player.isTouchingWater();
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        String var2 = Mode.getCurrentMode();
        switch (var2) {
            case "Funtime":
                if (mc.player.isSwimming() && !mc.player.isOnGround() && MoveUtil.getspeed2() > 0.0) {
                    if (this.packetticks == 0) {
                        this.packetticks = 3;
                        Vec3d vec = mc.player.getRotationVector(mc.player.getYaw(), mc.player.getPitch());
                        BlockHitResult blockHitResult = new BlockHitResult(vec, mc.player.getHorizontalFacing(), mc.player.getBlockPos(), true);
                        PacketHelper.Values.sendPacket(
                            new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, blockHitResult, mc.world.getPendingUpdateManager().incrementSequence().getSequence())
                        );
                    } else if (this.packetticks > 0) {
                        this.packetticks--;
                    }
                }
                break;
            case "Matrix":
                if (mc.player.isTouchingWater()) {
                    PacketHelper.Values vec = Client.instance.packet;
                }
        }
    }
}
