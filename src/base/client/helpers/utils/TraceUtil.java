package base.client.helpers.utils;

import base.client.Client;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.entity.Entity;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class TraceUtil {
    static MinecraftClient mc = MinecraftClient.getInstance();

    public TraceUtil() {
    }

    public static boolean KillauraTraceFind(double range, float yaw, float pitch, Entity tar, double addsize, int points) {
        if (tar == null) {
            return false;
        } else {
            double yawt = Math.toRadians((double)(yaw % 360.0F));
            double pitcht = Math.toRadians((double)pitch);
            double mult = 1.0 / (double)points;
            double xt = -Math.sin(yawt) * mult;
            double zt = Math.cos(yawt) * mult;
            double yt = -Math.sin(pitcht) * mult;
            boolean find = false;

            for (double q = 0.0; q <= range * (double)points; q++) {
                double renderposX = mc.player.getX() + xt * q;
                double renderposY = mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()) + yt * q;
                double renderposZ = mc.player.getZ() + zt * q;
                Box ab = tar.getBoundingBox();
                double lenx = (double)tar.getWidth() + addsize;
                double lenz = (double)tar.getWidth() + addsize;
                ab = ab.stretch(0.0, addsize, 0.0);
                double height = 0.2;
                if (mc.world.getBlockState(new BlockPos((int)renderposX, (int)renderposY, (int)renderposZ)) != null
                    && !(mc.world.getBlockState(new BlockPos((int)renderposX, (int)renderposY, (int)renderposZ)).getBlock() instanceof AirBlock)) {
                    return false;
                }

                if (ab.intersects(new Vec3d(renderposX, renderposY, renderposZ), new Vec3d(renderposX, renderposY, renderposZ))) {
                    return true;
                }
            }

            return false;
        }
    }

    public static boolean isLookingAtEntity(float yaw, float pitch, float xExp, float yExp, float zExp, Entity entity, double range) {
        Vec3d src = mc.player.getEyePos();
        Vec3d vectorForRotation = entity.getRotationVector(pitch, yaw);
        Vec3d dest = src.add(vectorForRotation.x * range, vectorForRotation.y * range, vectorForRotation.z * range);
        HitResult hitResult = mc.player.raycast(range, 1.0F, false);
        return hitResult == null ? false : entity.getBoundingBox().stretch((double)xExp, (double)yExp, (double)zExp).intersects(src, dest);
    }

    public static HitResult ClientpickNew(double d, float f, boolean bl, float yaw, float pitch) {
        PacketHelper.Values pc = Client.instance.packet;
        Vec3d vec3 = new Vec3d(pc.LastPosX, pc.LastPosY + (double)mc.player.getStandingEyeHeight(), pc.LastPosZ);
        Vec3d vec32 = vec3.add(mc.player.getRotationVector(pitch, yaw).multiply(mc.player.getBlockInteractionRange()));
        return mc.player
            .getWorld()
            .raycast(new RaycastContext(vec3, vec32, ShapeType.OUTLINE, bl ? FluidHandling.ANY : FluidHandling.NONE, mc.player));
    }

    public static final Vec3d getViewVector3(float yaw, float pitch) {
        return mc.player.getRotationVector(pitch, yaw);
    }
}
