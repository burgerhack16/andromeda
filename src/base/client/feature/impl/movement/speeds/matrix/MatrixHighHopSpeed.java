package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.impl.movement.AirStuck;
import base.client.feature.impl.movement.Step;
import base.client.feature.impl.movement.TargetStrafe;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;

public class MatrixHighHopSpeed {
    static int index1;
    static int index2;
    static int index3;
    static int groundstate;
    static boolean jumping;
    static boolean wasboost;

    public MatrixHighHopSpeed() {
    }

    public static void onenable() {
        groundstate = 0;
        jumping = false;
        index1 = 0;
        index2 = 0;
        index3 = 0;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!jumping) {
            e.cancel();
        }

        return e;
    }

    public static void onEventTick() {
        if (groundstate == 1) {
            Helper.mc.player.setOnGround(false);
            groundstate = 0;
        } else if (groundstate == 2) {
            Helper.mc.player.setOnGround(true);
            groundstate = 0;
        }
    }

    public static EventPreMotion onEventPreMotion(EventPreMotion e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        wasboost = false;
        if (Helper.mc.player.isOnGround() && Helper.mc.player.verticalCollision) {
            wasboost = true;
            index2 = 1;
            groundstate = 2;
            sjump();
            if (!ACUtil.matrixisusingitem() && !Helper.mc.player.isSneaking()) {
                MoveUtil.minsmartstrafe(0.3);
            }
        }

        if (!wasboost
            && ACUtil.ismatrixonground()
            && Helper.mc.player.getVelocity().getY() >= 0.0
            && (index2 != 1 || !pc.LastGround)
            && (!Helper.mc.player.horizontalCollision || index1 != 2 || MoveUtil.getspeed2() > 0.04)) {
            e.setOnGround(true);
            groundstate = 2;
            CombatUtil.fallDistance = 0.0F;
            jumping = true;
            Helper.mc.player.jump();
            if (!ACUtil.matrixisusingitem() && !Helper.mc.player.isSneaking()) {
                MoveUtil.minsmartstrafe(0.3);
            }

            jumping = false;
            index2++;
        }

        index1++;
        return e;
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        if (Step.isstepping()) {
            index1 = 0;
            return e;
        } else {
            if (index1 >= 2 && index1 <= 16 && !wasboost && !Helper.mc.player.isSneaking() && !Helper.mc.player.isTouchingWater()) {
                BlockPos bp2 = new BlockPos(
                    MinecraftClient.getInstance().player.getBlockX(),
                    (int)(MinecraftClient.getInstance().player.getY() + 3.0),
                    MinecraftClient.getInstance().player.getBlockZ()
                );
                BlockState bs2 = MinecraftClient.getInstance().world.getBlockState(bp2);
                Block bl2 = bs2.getBlock();
                if (!Helper.mc.player.horizontalCollision
                    && bl2 instanceof AirBlock
                    && pc.lastVeltimer.hasTimeElapsed(166L, false)
                    && !ACUtil.matrixboost2()
                    && MoveUtil.getspeed2() < 0.3
                    && MoveUtil.getspeed2() > 0.2
                    && MoveUtil.getdir() != -1.0F
                    && RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 44.0F) {
                    if (!(RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 130.0F)) {
                        MoveUtil.limit2speed(0.199);
                        MoveUtil.smartstrafe();
                    } else {
                        double bstn = 0.199;
                        if (MoveUtil.isdiag() || Client.instance.featureManager.getModuleByClass(TargetStrafe.class).getState()) {
                            bstn = 0.0;
                        }

                        MoveUtil.addmotX(xt * bstn);
                        MoveUtil.addmotZ(zt * bstn);
                    }
                }

                if ((!Helper.mc.player.verticalCollision || Helper.mc.player.isOnGround())
                    && !ACUtil.matrixisusingitem()
                    && pc.lastVeltimer.hasTimeElapsed(3000L, false)
                    && !Client.instance.featureManager.getModuleByClass(AirStuck.class).getState()
                    && bl2 instanceof AirBlock) {
                    MoveUtil.addmotY(-0.003);
                }
            }

            return e;
        }
    }

    private static void sjump() {
        jumping = true;
        Helper.mc.player.jump();
        jumping = false;
        index1 = 0;
    }
}
