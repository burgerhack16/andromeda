package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;

public class MatrixBoostHopSpeed {
    static boolean jumping;
    static int index1;
    static int index2;

    public MatrixBoostHopSpeed() {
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
        if (Helper.mc.player.isSwimming()) {
            return e;
        } else {
            if (Helper.mc.player.isOnGround()) {
                sjump();
                if (!Helper.mc.player.isUsingItem() && !Helper.mc.player.isSneaking()) {
                    if (MoveUtil.getspeed2() > 3.1 && MoveUtil.getspeed2() < 3.3) {
                        MoveUtil.minsmartstrafe(0.395);
                    } else if (MoveUtil.getspeed2() < 0.2) {
                        MoveUtil.minsmartstrafe(0.3);
                    }
                }
            } else if (!Helper.mc.player.isUsingItem() && !Helper.mc.player.isSneaking()) {
                if (ACUtil.ismatrixonground()
                    && !Helper.mc.player.isOnGround()
                    && !(
                        Helper.mc
                            .world
                            .getBlockState(
                                new BlockPos(
                                    (int)(Helper.mc.player.getX() + Helper.mc.player.getVelocity().getX()),
                                    (int)(Helper.mc.player.getY() + Helper.mc.player.getVelocity().getY()),
                                    (int)(Helper.mc.player.getZ() + Helper.mc.player.getVelocity().getZ())
                                )
                            )
                            .getBlock() instanceof AirBlock
                    )
                    && MoveUtil.getspeed2() > 0.2) {
                    MoveUtil.mult2ds(1.999);
                } else if (MoveUtil.getspeed2() < 0.2) {
                    MoveUtil.minsmartstrafe(0.1999);
                } else if (MoveUtil.getspeed2() > 0.2
                    && MoveUtil.getspeed2() < 0.25
                    && MoveUtil.getdir() != -1.0F
                    && RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) < 22.0F) {
                    double prevmot = MoveUtil.getspeed2();
                    MoveUtil.maximize2speed(0.2495, 1.0015);
                } else if (MoveUtil.getspeed2() < 0.3
                    && MoveUtil.getspeed2() > 0.2
                    && MoveUtil.getdir() != -1.0F
                    && RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 44.0F) {
                    if (RotationUtils.yawdiff(MoveUtil.getdir(), MoveUtil.getmovedir()) > 130.0F) {
                        double bstn = 0.1999;
                        if (MoveUtil.isdiag()) {
                            bstn = 0.0;
                        }

                        MoveUtil.addmotX(xt * bstn);
                        MoveUtil.addmotZ(zt * bstn);
                    } else {
                        MoveUtil.limit2speed(0.1999);
                        MoveUtil.smartstrafe();
                    }
                }
            }

            if (!Helper.mc.player.verticalCollision || Helper.mc.player.isOnGround()) {
                MoveUtil.addmotY(-0.003);
            }

            index1++;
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
