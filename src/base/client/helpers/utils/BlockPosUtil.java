package base.client.helpers.utils;

import base.client.Client;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

public class BlockPosUtil {
    public BlockPosUtil() {
    }

    public static boolean placecheck(Direction dir, Vec3d locat, double diff) {
        Direction newdir = dir.getOpposite();
        if (newdir.equals(Direction.UP)) {
            return true;
        } else if (newdir.equals(Direction.DOWN)) {
            return true;
        } else {
            if (newdir.equals(Direction.WEST)) {
                if (Client.instance.packet.LastPosX - locat.x > diff) {
                    return true;
                }
            } else if (newdir.equals(Direction.EAST)) {
                if (locat.x - Client.instance.packet.LastPosX > diff) {
                    return true;
                }
            } else if (newdir.equals(Direction.NORTH)) {
                if (Client.instance.packet.LastPosZ - locat.z > diff) {
                    return true;
                }
            } else if (newdir.equals(Direction.SOUTH) && locat.z - Client.instance.packet.LastPosZ > diff) {
                return true;
            }

            return false;
        }
    }

    public static BlockPos checkforplaceableblock(BlockPos p, boolean up) {
        if (!placeableblock(p)) {
            return null;
        } else {
            BlockPos beast = p.east();
            BlockPos bdown = p.down();
            BlockPos bnorth = p.north();
            BlockPos bwest = p.west();
            BlockPos bsouth = p.south();
            BlockPos bup = p.up();
            if (!placeableblock(beast)) {
                return beast;
            } else if (!placeableblock(bwest)) {
                return bwest;
            } else if (!placeableblock(bnorth)) {
                return bnorth;
            } else if (!placeableblock(bsouth)) {
                return bsouth;
            } else if (!placeableblock(bdown)) {
                return bdown;
            } else {
                return up && !placeableblock(bup) ? bup : null;
            }
        }
    }

    public static Vec3d fixvec(Vec3d vc3, Direction npd) {
        npd = npd.getOpposite();
        if (npd == Direction.UP) {
            vc3 = new Vec3d(vc3.x, (double)Math.round(vc3.y), vc3.z);
        } else if (npd == Direction.DOWN) {
            vc3 = new Vec3d(vc3.x, (double)Math.round(vc3.y), vc3.z);
        } else if (npd == Direction.EAST) {
            vc3 = new Vec3d((double)Math.round(vc3.x), vc3.y, vc3.z);
        } else if (npd == Direction.WEST) {
            vc3 = new Vec3d((double)Math.round(vc3.x), vc3.y, vc3.z);
        } else if (npd == Direction.NORTH) {
            vc3 = new Vec3d(vc3.x, vc3.y, (double)Math.round(vc3.z));
        } else if (npd == Direction.SOUTH) {
            vc3 = new Vec3d(vc3.x, vc3.y, (double)Math.round(vc3.z));
        }

        return vc3;
    }

    public static Direction getDirection(BlockPos oldp, BlockPos newp) {
        if (newp.getY() > oldp.getY()) {
            return Direction.DOWN;
        } else if (newp.getY() < oldp.getY()) {
            return Direction.UP;
        } else if (newp.getX() > oldp.getX()) {
            return Direction.WEST;
        } else if (newp.getX() < oldp.getX()) {
            return Direction.EAST;
        } else if (newp.getZ() > oldp.getZ()) {
            return Direction.NORTH;
        } else {
            return newp.getZ() < oldp.getZ() ? Direction.SOUTH : null;
        }
    }

    public static boolean placeableblock(BlockPos p) {
        return MinecraftClient.getInstance().world.getBlockState(p).isAir()
            || !MinecraftClient.getInstance().world.getBlockState(p).getFluidState().isEmpty();
    }

    public static BlockPos generateBlock(BlockPos p, Direction dir) {
        if (dir == Direction.DOWN) {
            return p.down();
        } else if (dir == Direction.UP) {
            return p.up();
        } else if (dir == Direction.EAST) {
            return p.east();
        } else if (dir == Direction.WEST) {
            return p.west();
        } else if (dir == Direction.NORTH) {
            return p.north();
        } else {
            return dir == Direction.SOUTH ? p.south() : p;
        }
    }
}
