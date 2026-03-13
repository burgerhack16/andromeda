package base.client.feature.impl.movement.speeds.matrix;

import base.client.Client;
import base.client.feature.impl.movement.AirStuck;
import base.client.feature.impl.movement.TargetStrafe;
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

public class MatrixBasicSpeed {
    static int index1;

    public MatrixBasicSpeed() {
    }

    public static void onenable() {
        index1 = 0;
    }

    public static void onEventOnMovePost(double xt, double zt) {
        PacketHelper.Values pc = Client.instance.packet;
        BlockPos bp2 = new BlockPos(
            MinecraftClient.getInstance().player.getBlockX(),
            (int)(MinecraftClient.getInstance().player.getY() + 3.0),
            MinecraftClient.getInstance().player.getBlockZ()
        );
        BlockState bs2 = MinecraftClient.getInstance().world.getBlockState(bp2);
        Block bl2 = bs2.getBlock();
        if (!Helper.mc.player.isSneaking() && !Helper.mc.player.isTouchingWater()) {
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
    }
}
