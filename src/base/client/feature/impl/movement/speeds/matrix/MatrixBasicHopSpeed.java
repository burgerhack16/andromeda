package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.impl.combat.Criticals;
import base.client.feature.impl.movement.AirStuck;
import base.client.feature.impl.movement.Sprint;
import base.client.feature.impl.movement.Step;
import base.client.feature.impl.player.Scaffold;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;

public class MatrixBasicHopSpeed {
    static boolean jumping;
    static int index1;
    static int index2;

    public MatrixBasicHopSpeed() {
    }

    public static void onenable() {
        jumping = false;
        index1 = 0;
        index2 = -1;
    }

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (!jumping) {
            e.cancel();
        }

        return e;
    }

    public static EventOnMovePost onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        if (!Scaffold.isTowering()
            && !Step.isstepping()
            && !Helper.mc.player.isSwimming()
            && (!(MoveUtil.getmf() < 0.0F) || !Client.instance.featureManager.getModuleByClass(Sprint.class).getState() || !Sprint.acceptAllDir())) {
            BlockPos bp = new BlockPos(
                MinecraftClient.getInstance().player.getBlockX(),
                (int)(MinecraftClient.getInstance().player.getY() + 3.0),
                MinecraftClient.getInstance().player.getBlockZ()
            );
            BlockState bs = MinecraftClient.getInstance().world.getBlockState(bp);
            Block bl = bs.getBlock();
            boolean vel = pc.lastVeltimer.hasTimeElapsed(0L, false);
            vel = true;
            boolean usingitem = ACUtil.matrixisusingitem();
            boolean critallowed = pc.lastC02timer.hasTimeElapsed(110L, false) || !Client.instance.featureManager.getModuleByClass(Criticals.class).getState();
            if (!Helper.mc.player.isOnGround() && (!pc.LastGround || !Helper.mc.player.verticalCollision)) {
                if (!usingitem
                    && !Helper.mc.player.isInSneakingPose()
                    && !Helper.mc.player.horizontalCollision
                    && bl instanceof AirBlock
                    && vel
                    && critallowed
                    && !ACUtil.matrixboost2()) {
                    if (!usingitem
                        && MoveUtil.getspeed2() < 0.3
                        && MoveUtil.getspeed2() > 0.2
                        && MoveUtil.getdir() != -1.0F
                        && RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 44.0F) {
                        if (RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 130.0F) {
                            double bstn = 0.199;
                            MoveUtil.addmotX(xt * bstn);
                            MoveUtil.addmotZ(zt * bstn);
                        } else if (!usingitem) {
                            MoveUtil.limit2speed(0.199);
                            MoveUtil.smartstrafe();
                        }
                    } else if (!usingitem && MoveUtil.getspeed2() > 0.2 && MoveUtil.getspeed2() < 0.2495) {
                        MoveUtil.maximize2speed(0.2495, 1.0015);
                    }
                }
            } else if (vel) {
                sjump();
                if (!ACUtil.matrixisusingitem()
                    && !Helper.mc.player.isSneaking()
                    && critallowed
                    && !Helper.mc.player.horizontalCollision
                    && bl instanceof AirBlock
                    && vel) {
                    if (MoveUtil.getspeed2() < 0.2) {
                        MoveUtil.minsmartstrafe(0.2495);
                    } else if (MoveUtil.getspeed2() < 0.45 && index2 == 0) {
                        MoveUtil.mult2ds(1.07);
                    }
                }
            }

            if (Helper.mc.player.getVelocity().y > -0.5
                && (!Helper.mc.player.verticalCollision || Helper.mc.player.isOnGround())
                && !ACUtil.matrixisusingitem()
                && pc.lastVeltimer.hasTimeElapsed(3000L, false)
                && pc.lastC02timer.hasTimeElapsed(3000L, false)
                && !Client.instance.featureManager.getModuleByClass(AirStuck.class).getState()
                && bl instanceof AirBlock) {
                MoveUtil.addmotY(-0.003);
            }

            index2 = Helper.mc.player.verticalCollision ? 1 : 0;
            index1++;
            return e;
        } else {
            index1 = 0;
            jumping = false;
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
