package base.client.helpers.utils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot.Type;

public class EntityUtil {
    static MinecraftClient mc = MinecraftClient.getInstance();

    public EntityUtil() {
    }

    public static double getMinDistanceToEntity(Entity entity1, Entity entity2) {
        double distX1 = Math.abs(entity1.getBoundingBox().minX - entity2.getBoundingBox().minX);
        double distX2 = Math.abs(entity1.getBoundingBox().maxX - entity2.getBoundingBox().minX);
        double distY1 = Math.abs(entity1.getBoundingBox().minY - entity2.getBoundingBox().minY);
        double distY2 = Math.abs(entity1.getBoundingBox().maxY - entity2.getBoundingBox().minY);
        double distZ1 = Math.abs(entity1.getBoundingBox().minZ - entity2.getBoundingBox().minZ);
        double distZ2 = Math.abs(entity1.getBoundingBox().maxZ - entity2.getBoundingBox().minZ);
        double f = Math.min(distX1, distX2);
        double f1 = Math.min(distY1, distY2);
        double f2 = Math.min(distZ1, distZ2);
        return Math.sqrt((double)((float)(f * f + f1 * f1 + f2 * f2)));
    }

    public static double getMaxDistanceToEntity(Entity entity1, Entity entity2) {
        double distX = Math.max(
            Math.abs(entity1.getBoundingBox().maxX - entity2.getBoundingBox().minX),
            Math.abs(entity1.getBoundingBox().minX - entity2.getBoundingBox().maxX)
        );
        double distY = Math.max(
            Math.abs(entity1.getBoundingBox().maxY - entity2.getBoundingBox().minY),
            Math.abs(entity1.getBoundingBox().minY - entity2.getBoundingBox().maxY)
        );
        double distZ = Math.max(
            Math.abs(entity1.getBoundingBox().maxZ - entity2.getBoundingBox().minZ),
            Math.abs(entity1.getBoundingBox().minZ - entity2.getBoundingBox().maxZ)
        );
        return Math.sqrt(distX * distX + distY * distY + distZ * distZ);
    }

    public static int getArmorCount(LivingEntity entityIn) {
        int armors = 0;

        for (EquipmentSlot equipmentSlot : AttributeModifierSlot.ARMOR) {
            if (equipmentSlot.getType() == Type.HUMANOID_ARMOR) {
                ItemStack itemStack = entityIn.getEquippedStack(equipmentSlot);
                if (!itemStack.isEmpty()) {
                    armors++;
                }
            }
        }

        return armors;
    }

    public static boolean canBlock(boolean sword, boolean shield) {
        return canBlock(mc.player.getMainHandStack(), mc.player.getOffHandStack(), sword, shield);
    }

    public static boolean canBlock() {
        return canBlock(mc.player.getMainHandStack(), mc.player.getOffHandStack(), true, true);
    }

    public static boolean canBlock(ItemStack itemMain, ItemStack itemOff, boolean sword, boolean shield) {
        return itemMain.isIn(ItemTags.SWORDS) || itemOff.getItem() instanceof ShieldItem;
    }

    public static boolean canSeeEntityAtFov(Entity entityIn, float scope) {
        double diffX = entityIn.getX() - mc.player.getX();
        double diffZ = entityIn.getZ() - mc.player.getZ();
        float newYaw = (float)(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0);
        double difference = RotationUtils.yawdiff((double)newYaw, (double)mc.player.getYaw());
        return difference <= (double)scope;
    }

    public static void tp(Entity entityIn, double x, double y, double z) {
        entityIn.setPosition(x, y, z);
    }

    public static void tp(double x, double y, double z) {
        mc.player.setPosition(x, y, z);
    }

    public static void dtp(Entity entityIn, double dx, double dy, double dz) {
        entityIn.setPosition(entityIn.getX() + dx, entityIn.getY() + dy, entityIn.getZ() + dz);
    }

    public static void dtp(double dx, double dy, double dz) {
        mc.player.setPosition(mc.player.getX() + dx, mc.player.getY() + dy, mc.player.getZ() + dz);
    }

    public static void dtp(Vec3d dvec3) {
        dtp(dvec3.x, dvec3.y, dvec3.z);
    }

    public static void dtp(Entity entityIn, Vec3d dvec3) {
        dtp(entityIn, dvec3.x, dvec3.y, dvec3.z);
    }

    public static boolean isEating(LivingEntity entityIn) {
        return entityIn.isUsingItem()
            && entityIn.getActiveItem().get(DataComponentTypes.FOOD) != null
            && ((FoodComponent)entityIn.getActiveItem().get(DataComponentTypes.FOOD)).saturation() > 0.0F;
    }

    public static boolean isDrinking(LivingEntity entityIn) {
        return entityIn.isUsingItem() && entityIn.getActiveItem().getItem() instanceof PotionItem;
    }

    public static boolean isConsuming(LivingEntity entityIn) {
        return entityIn.isUsingItem()
            && (
                entityIn.getActiveItem().getItem() instanceof PotionItem
                    || entityIn.getActiveItem().get(DataComponentTypes.FOOD) != null
                        && ((FoodComponent)entityIn.getActiveItem().get(DataComponentTypes.FOOD)).saturation() > 0.0F
            );
    }

    public static boolean hasSpeedPotion(LivingEntity entityIn) {
        if (mc.player.getStatusEffects().size() > 0) {
            for (StatusEffectInstance mobeffectinstance : mc.player.getStatusEffects()) {
                if (mobeffectinstance.getEffectType().equals(StatusEffects.SPEED)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static ItemStack armorItemInSlot(int slot) {
        int qi = 0;

        for (EquipmentSlot equipmentSlot : AttributeModifierSlot.ARMOR) {
            if (equipmentSlot.getType() == Type.HUMANOID_ARMOR) {
                ItemStack itemStack = mc.player.getEquippedStack(equipmentSlot);
                if (!itemStack.isEmpty() && qi == slot) {
                    return itemStack;
                }

                qi++;
            }
        }

        return null;
    }

    public static int getFirstEmptyStack() {
        for (int i = 0; i < mc.player.currentScreenHandler.slots.size(); i++) {
            if (((Slot)mc.player.currentScreenHandler.slots.get(i)).getStack().isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    public static boolean circlintersect(LivingEntity entity1, double radius1, LivingEntity entity2, double radius2) {
        double dx = entity2.getX() - entity1.getX();
        double dz = entity2.getZ() - entity1.getZ();
        double getDistance = Math.sqrt(dx * dx + dz * dz);
        double nx = dx / getDistance;
        double nz = dz / getDistance;
        double keyCodec = (radius1 * radius1 - radius2 * radius2 + getDistance * getDistance) / (2.0 * getDistance);
        double h = Math.sqrt(radius1 * radius1 - keyCodec * keyCodec);
        double p3x = entity1.getX() + keyCodec * nx;
        double p3z = entity1.getZ() + keyCodec * nz;
        double intersection1x = p3x - h * nz;
        double intersection1z = p3z + h * nx;
        double intersection2x = p3x + h * nz;
        double intersection2z = p3z - h * nx;
        return false;
    }

    public static List<Vec3d> findIntersectionPoints(double x1, double z1, double r1, double x2, double z2, double r2) {
        List<Vec3d> points = new ArrayList<>();
        double dx = x2 - x1;
        double dz = z2 - z1;
        double getDistance = Math.sqrt(dx * dx + dz * dz);
        if (!(getDistance > r1 + r2) && !(getDistance < Math.abs(r1 - r2))) {
            double nx = dx / getDistance;
            double nz = dz / getDistance;
            double keyCodec = (r1 * r1 - r2 * r2 + getDistance * getDistance) / (2.0 * getDistance);
            double h = Math.sqrt(r1 * r1 - keyCodec * keyCodec);
            double p3x = x1 + keyCodec * nx;
            double p3z = z1 + keyCodec * nz;
            points.add(new Vec3d(p3x - h * nz, 0.0, p3z + h * nx));
            if (h > 0.0) {
                points.add(new Vec3d(p3x + h * nz, 0.0, p3z - h * nx));
            }

            return points;
        } else {
            return points;
        }
    }

    public static float getIntersectionYaw(Vec3d playerPos, Vec3d entityPos, double playerRadius, double entityRadius, boolean spinRight) {
        List<Vec3d> intersections = findIntersectionPoints(
            playerPos.x, playerPos.z, playerRadius, entityPos.x, entityPos.z, entityRadius
        );
        if (intersections.size() < 2) {
            return -1.0F;
        } else {
            Vec3d baseDirection = entityPos.subtract(playerPos).normalize();
            Vec3d toPoint1 = intersections.get(0).subtract(playerPos).normalize();
            Vec3d toPoint2 = intersections.get(1).subtract(playerPos).normalize();
            double cross1 = baseDirection.x * toPoint1.z - baseDirection.z * toPoint1.x;
            double cross2 = baseDirection.x * toPoint2.z - baseDirection.z * toPoint2.x;
            Vec3d selectedPoint = spinRight == cross1 > cross2 ? intersections.get(0) : intersections.get(1);
            Vec3d direction = selectedPoint.subtract(playerPos);
            double x = direction.x;
            double z = direction.z;
            float yaw = (float)Math.toDegrees(Math.atan2(-x, z));
            return (yaw + 360.0F) % 360.0F;
        }
    }

    public static double getXZIntersectionLength(Box aabb1, Box aabb2) {
        double xOverlap = Math.max(0.0, Math.min(aabb1.maxX, aabb2.maxX) - Math.max(aabb1.minX, aabb2.minX));
        double zOverlap = Math.max(0.0, Math.min(aabb1.maxZ, aabb2.maxZ) - Math.max(aabb1.minZ, aabb2.minZ));
        return Math.sqrt(xOverlap * xOverlap + zOverlap * zOverlap);
    }

    public static double[] getXZIntersection(Box aabb1, Box aabb2) {
        double xOverlap = Math.max(0.0, Math.min(aabb1.maxX, aabb2.maxX) - Math.max(aabb1.minX, aabb2.minX));
        double zOverlap = Math.max(0.0, Math.min(aabb1.maxZ, aabb2.maxZ) - Math.max(aabb1.minZ, aabb2.minZ));
        return new double[]{xOverlap, zOverlap};
    }

    public static double getMaxXZIntersection(Box aabb1, Box aabb2) {
        if (!intersectsXZ(aabb1, aabb2)) {
            return 0.0;
        } else {
            double xOverlap = Math.min(aabb1.maxX, aabb2.maxX) - Math.max(aabb1.minX, aabb2.minX);
            double zOverlap = Math.min(aabb1.maxZ, aabb2.maxZ) - Math.max(aabb1.minZ, aabb2.minZ);
            return Math.max(xOverlap, zOverlap);
        }
    }

    public static double getTotalXZIntersectionLength(Box aabb1, Box aabb2) {
        if (!intersectsXZ(aabb1, aabb2)) {
            return 0.0;
        } else {
            double xOverlap = Math.min(aabb1.maxX, aabb2.maxX) - Math.max(aabb1.minX, aabb2.minX);
            double zOverlap = Math.min(aabb1.maxZ, aabb2.maxZ) - Math.max(aabb1.minZ, aabb2.minZ);
            return Math.sqrt(xOverlap * xOverlap + zOverlap * zOverlap);
        }
    }

    public static boolean intersectsXZ(Box aabb1, Box aabb2) {
        return aabb1.minX < aabb2.maxX
            && aabb1.maxX > aabb2.minX
            && aabb1.minZ < aabb2.maxZ
            && aabb1.maxZ > aabb2.minZ;
    }

    public static double getTotalXYZIntersectionLength(Box aabb1, Box aabb2) {
        if (!intersectsXYZ(aabb1, aabb2)) {
            return 0.0;
        } else {
            double xOverlap = Math.min(aabb1.maxX, aabb2.maxX) - Math.max(aabb1.minX, aabb2.minX);
            double yOverlap = Math.min(aabb1.maxY, aabb2.maxY) - Math.max(aabb1.minY, aabb2.minY);
            double zOverlap = Math.min(aabb1.maxZ, aabb2.maxZ) - Math.max(aabb1.minZ, aabb2.minZ);
            return Math.sqrt(xOverlap * xOverlap + yOverlap * yOverlap + zOverlap * zOverlap);
        }
    }

    public static boolean intersectsXYZ(Box aabb1, Box aabb2) {
        return aabb1.minX < aabb2.maxX
            && aabb1.maxX > aabb2.minX
            && aabb1.minY < aabb2.maxY
            && aabb1.maxY > aabb2.minY
            && aabb1.minZ < aabb2.maxZ
            && aabb1.maxZ > aabb2.minZ;
    }
}
