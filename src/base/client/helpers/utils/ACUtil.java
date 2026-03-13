package base.client.helpers.utils;

import base.client.Client;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FluidBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;

public class ACUtil {
    public ACUtil() {
    }

    public static boolean ismatrixonground() {
        if (MinecraftClient.getInstance().player.verticalCollision && MinecraftClient.getInstance().player.isOnGround()) {
            return true;
        } else {
            for (int i = 0; i <= 10; i++) {
                BlockPos bp = new BlockPos(
                    MinecraftClient.getInstance().player.getBlockX(),
                    (int)(MinecraftClient.getInstance().player.getY() - (double)i * 0.1),
                    MinecraftClient.getInstance().player.getBlockZ()
                );
                BlockState bs = MinecraftClient.getInstance().world.getBlockState(bp);
                Block bl = bs.getBlock();
                if (!(bl instanceof AirBlock) && !bs.isFullCube(MinecraftClient.getInstance().world, bp)) {
                    break;
                }

                if (!(bl instanceof AirBlock)) {
                    return true;
                }
            }

            return false;
        }
    }

    public static boolean ismatrixonground2() {
        for (int i = 0; i <= 10; i++) {
            BlockPos bp = new BlockPos(
                MinecraftClient.getInstance().player.getBlockX(),
                (int)(MinecraftClient.getInstance().player.getY() - (double)i * 0.1),
                MinecraftClient.getInstance().player.getBlockZ()
            );
            BlockState bs = MinecraftClient.getInstance().world.getBlockState(bp);
            Block bl = bs.getBlock();
            if (!(bl instanceof AirBlock)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isground() {
        BlockPos bp = new BlockPos(
            MinecraftClient.getInstance().player.getBlockX(),
            (int)Math.floor(MinecraftClient.getInstance().player.getY() - 0.001),
            MinecraftClient.getInstance().player.getBlockZ()
        );
        BlockState bs = MinecraftClient.getInstance().world.getBlockState(bp);
        return !bs.isAir() && !(bs.getBlock() instanceof FluidBlock);
    }

    public static boolean matrixisvoidcheck() {
        if (MinecraftClient.getInstance().player.isOnGround()) {
            return false;
        } else {
            for (int i = MinecraftClient.getInstance().player.getBlockY(); i > 0; i--) {
                BlockState bs = MinecraftClient.getInstance()
                    .world
                    .getBlockState(new BlockPos(MinecraftClient.getInstance().player.getBlockX(), i, MinecraftClient.getInstance().player.getBlockZ()));
                Block bl = bs.getBlock();
                if (!(bl instanceof AirBlock)) {
                    return false;
                }
            }

            return true;
        }
    }

    public static double matrixisvoidcheckblocks() {
        if (MinecraftClient.getInstance().player.isOnGround()) {
            return (double)MinecraftClient.getInstance().player.getBlockY();
        } else {
            for (int i = MinecraftClient.getInstance().player.getBlockY(); i > 0; i--) {
                BlockState bs = MinecraftClient.getInstance()
                    .world
                    .getBlockState(new BlockPos(MinecraftClient.getInstance().player.getBlockX(), i, MinecraftClient.getInstance().player.getBlockZ()));
                Block bl = bs.getBlock();
                if (!(bl instanceof AirBlock)) {
                    return (double)i;
                }
            }

            return -1.0;
        }
    }

    public static double[] matrixgetpredictsetback() {
        PacketHelper.Values pc = Client.instance.packet;
        return !ismatrixonground() && matrixisvoidcheck()
            ? new double[]{pc.LastPosX, pc.LastPosY > -10.0 ? -10.0 : pc.LastPosY, pc.LastPosZ}
            : new double[]{pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ};
    }

    public static boolean matrixisusingitem() {
        boolean using = MinecraftClient.getInstance().player.isUsingItem();
        PacketHelper.Values pc = Client.instance.packet;
        if (pc.ticknotusingitem < 3) {
            using = true;
        }

        return using;
    }

    public static double getmatrixbasicspeed() {
        return 0.1999;
    }

    public static double findnearestgroundY10() {
        for (int i = 0; i <= 100; i++) {
            BlockPos bp = new BlockPos(
                MinecraftClient.getInstance().player.getBlockX(),
                (int)(MinecraftClient.getInstance().player.getY() - (double)i * 0.1),
                MinecraftClient.getInstance().player.getBlockZ()
            );
            BlockState bs = MinecraftClient.getInstance().world.getBlockState(bp);
            Block bl = bs.getBlock();
            if (!(bl instanceof AirBlock)) {
                return (double)bp.getY();
            }
        }

        return -1.0;
    }

    public static boolean matrixboost2() {
        double minspeed = getmatrixbasicspeed();
        if (MoveUtil.getspeed2() < minspeed) {
            MoveUtil.smartstrafe(minspeed);
            return true;
        } else {
            return false;
        }
    }

    public static float[] GCDFix(float prevyaw, float prevpitch, float newyaw, float newpitch) {
        float f = (float)((Double)MinecraftClient.getInstance().options.getMouseSensitivity().getValue() * 0.6F + 0.2F);
        float gcd = f * f * f * 1.2F;
        float deltaYaw = newyaw - prevyaw;
        float deltaPitch = newpitch - prevyaw;
        float fixedDeltaYaw = deltaYaw - deltaYaw % gcd;
        float fixedDeltaPitch = deltaPitch - deltaPitch % gcd;
        float fixedYaw = prevyaw + fixedDeltaYaw;
        float fixedPitch = prevyaw + fixedDeltaPitch;
        return new float[]{fixedYaw, fixedPitch};
    }

    public static float getMouseGCD() {
        return (float)(Math.pow((Double)MinecraftClient.getInstance().options.getMouseSensitivity().getValue() * 0.6F + 0.2F, 3.0) * 1.2F);
    }

    public static void sendOffsetPosition(double offset) {
        sendOffsetPosition(offset, MinecraftClient.getInstance().player.getPos());
    }

    public static void sendOffsetPosition(double offset, Vec3d pos) {
        PacketHelper.Values pc = Client.instance.packet;
        PlayerMoveC2SPacket duplc04 = new PositionAndOnGround(pos.x, pos.y + offset, pos.z, false, MinecraftClient.getInstance().player.horizontalCollision);
        PacketHelper.Values.sendPacket(duplc04, 10);
    }

    public static void send117DuplPacket() {
        PacketHelper.Values pc = Client.instance.packet;
        send117DuplPacket(pc.LastYaw, pc.LastPitch);
    }

    public static void send117DuplPacket(float yaw, float pitch) {
        PacketHelper.Values pc = Client.instance.packet;
        int ap = pc.airpackets;
        PlayerMoveC2SPacket duplc06 = new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, yaw, pitch, pc.LastGround, MinecraftClient.getInstance().player.horizontalCollision);
        PacketHelper.Values.sendPacket(duplc06, 10);
        if (!pc.LastGround && ap == pc.airpackets) {
            pc.airpackets++;
        }
    }

    public static Full matrixflagpacket() {
        return new Full(0.0, 0.0, 0.0, 0.0F, 0.0F, false, false);
    }
}
