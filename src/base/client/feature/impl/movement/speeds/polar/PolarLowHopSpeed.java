package base.client.feature.impl.movement.speeds.polar;

import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.helpers.Helper;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;

public class PolarLowHopSpeed {
    static boolean jumping;
    static int index1;
    static int index2;

    public PolarLowHopSpeed() {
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
        if (!Helper.mc.player.isUsingItem() && !Helper.mc.player.isSwimming() && !Helper.mc.player.isSneaking()) {
            if (Helper.mc.player.isOnGround()) {
                if (index2 == 0) {
                    sjump();
                }

                MoveUtil.addmotY(-0.00249);
                index2++;
            } else {
                index2 = 0;
                if (index1 > 8
                    && !(
                        MinecraftClient.getInstance()
                            .world
                            .getBlockState(
                                new BlockPos(
                                    MinecraftClient.getInstance().player.getBlockX(),
                                    (int)(MinecraftClient.getInstance().player.getY() + Helper.mc.player.getVelocity().getY()),
                                    MinecraftClient.getInstance().player.getBlockZ()
                                )
                            )
                            .getBlock() instanceof AirBlock
                    )) {
                }

                if (index1 < 6) {
                    MoveUtil.addmotY(-0.00249);
                } else {
                    double bstn = 0.00249;
                    bstn = 0.00249;
                    MoveUtil.addmotX(xt * bstn);
                    MoveUtil.addmotZ(zt * bstn);
                }

                index1++;
            }

            return e;
        } else {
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
