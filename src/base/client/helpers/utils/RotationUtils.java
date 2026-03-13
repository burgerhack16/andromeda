package base.client.helpers.utils;

import base.client.helpers.Helper;
import base.client.helpers.impl.math.DeltaRotation;
import base.client.helpers.impl.math.MathematicHelper;
import base.client.helpers.impl.rotation.Rotation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class RotationUtils implements Helper {
    public static float lastyaw = 0.0F;
    public static float lastpitch = 0.0F;
    public static boolean lockedrots = false;

    public RotationUtils() {
    }

    public static boolean lockedRots() {
        return lockedrots;
    }

    public static float[] getRotationVector(Vec3d vec, boolean randomRotation, float yawRandom, float pitchRandom, float speedRotation) {
        Vec3d eyesPos = mc.player.getEyePos();
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - (mc.player.getY() + (double)mc.player.getStandingEyeHeight() + 0.5);
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float randomYaw = 0.0F;
        if (randomRotation) {
            randomYaw = MathematicHelper.randomizeFloat(-yawRandom, yawRandom);
        }

        float randomPitch = 0.0F;
        if (randomRotation) {
            randomPitch = MathematicHelper.randomizeFloat(-pitchRandom, pitchRandom);
        }

        float yaw = (float)(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0) + randomYaw;
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ))) + randomPitch;
        float var20 = ACUtil.GCDFix(mc.player.getYaw(), mc.player.getYaw(), yaw, pitch)[0];
        pitch = ACUtil.GCDFix(mc.player.getYaw(), mc.player.getYaw(), yaw, pitch)[1];
        pitch = Math.clamp(pitch, -90.0F, 90.0F);
        yaw = updateRotation(mc.player.getYaw(), var20, speedRotation);
        pitch = updateRotation(mc.player.getPitch(), pitch, speedRotation);
        return new float[]{yaw, pitch};
    }

    public static float updateRotation(float current, float newValue, float speed) {
        float f = MathematicHelper.wrapDegrees(newValue - current);
        if (f > speed) {
            f = speed;
        }

        if (f < -speed) {
            f = -speed;
        }

        return current + f;
    }

    public static float lerpAngle(float delta, float start, float end) {
        start = MathHelper.wrapDegrees(start);
        end = MathHelper.wrapDegrees(end);
        float shortestAngle = MathHelper.wrapDegrees(end - start);
        return start + delta * shortestAngle;
    }

    public static float todeffyaw(float yaw) {
        float var2;
        if (yaw < 0.0F) {
            var2 = yaw * -1.0F;
            var2 += 180.0F;
        } else {
            var2 = 180.0F - yaw;
        }

        if (var2 < 0.0F) {
            var2 *= -1.0F;
            var2 %= 360.0F;
            var2 = 360.0F - var2;
        }

        return var2 % 360.0F;
    }

    public static float tomineyaw(float yaw) {
        yaw = mody(yaw);
        if (yaw < 0.0F) {
            yaw = 360.0F - yaw * -1.0F;
        }

        float yawn;
        if (yaw <= 180.0F) {
            yawn = 180.0F - yaw;
        } else {
            yawn = yaw - 180.0F;
            yawn *= -1.0F;
        }

        return yawn % 360.0F;
    }

    public static float getRotToPos(double PosX, double PosZ) {
        float deltaX = (float)(PosX - MinecraftClient.getInstance().player.getX());
        float deltaZ = (float)(PosZ - MinecraftClient.getInstance().player.getZ());
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        if (deltaX < 0.0F && deltaZ < 0.0F) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        } else if (deltaX > 0.0F && deltaZ < 0.0F) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        }

        if (yaw < -360.0F) {
            yaw += 360.0F;
        }

        if (yaw > 360.0F) {
            yaw -= 360.0F;
        }

        return yaw;
    }

    public static float getFovToEntity(Entity entity) {
        double diffX = entity.getX() - mc.player.getX();
        double diffZ = entity.getZ() - mc.player.getZ();
        return MathHelper.wrapDegrees((float)(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0) - mc.player.getYaw());
    }

    public static Rotation getRotationToEntity(Entity entity) {
        double diffX = entity.getX() - mc.player.getX();
        double diffY = entity.getY() - mc.player.getY();
        double diffZ = entity.getZ() - mc.player.getZ();
        double getDistance = Math.sqrt(mc.player.squaredDistanceTo(diffX, diffY, diffZ));
        float yaw = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0);
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, getDistance)));
        return new Rotation(yaw, (float)Math.toDegrees((double)pitch));
    }

    public static Rotation getRotationToPos(Vec3d pos) {
        Vec3d eyes = mc.player.getEyePos();
        Vec3d diff = pos.subtract(eyes);
        double getDistance = eyes.distanceTo(pos);
        float yaw = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
        float pitch = (float)(-Math.toDegrees(Math.atan2(diff.y, diff.horizontalLength())));
        return new Rotation(yaw, pitch);
    }

    public static float pitchdiff(float pitch1, float pitch2) {
        return Math.abs(pitch1 - pitch2);
    }

    public static double yawdiff(double yaw1, double yaw2) {
        float yaw360 = (float)(Math.abs(yaw1 - yaw2) % 360.0);
        if (yaw360 > 180.0F) {
            yaw360 = 360.0F - yaw360;
        }

        return (double)yaw360;
    }

    public static float yawdiff(float yaw1, float yaw2) {
        float yaw360 = (float)((double)Math.abs(yaw1 - yaw2) % 360.0);
        if (yaw360 > 180.0F) {
            yaw360 = 360.0F - yaw360;
        }

        return yaw360;
    }

    public static float getMouseGCD() {
        double d = (Double)mc.options.getMouseSensitivity().getValue() * 0.6F + 0.2F;
        double e = d * d * d;
        double f = e * 8.0;
        return (float)f * 0.15F;
    }

    public static float yawdeffdiff(float yaw1, float yaw2) {
        yaw1 = mody(yaw1);
        if (yaw1 < 0.0F) {
            yaw1 = 360.0F - yaw1 * -1.0F;
        }

        yaw2 = mody(yaw2);
        if (yaw2 < 0.0F) {
            yaw2 = 360.0F - yaw2 * -1.0F;
        }

        float ans1 = Math.abs(yaw1 - yaw2);
        float fyawto360 = Math.min(360.0F - yaw1, yaw1);
        float syawto360 = Math.min(360.0F - yaw2, yaw2);
        float ans2 = Math.abs(fyawto360 + syawto360);
        return Math.min(ans1, ans2);
    }

    public static float addpitch(float pitch1, float pitch2, float value, boolean over) {
        float absvalue = Math.abs(value);
        if (pitch1 > pitch2) {
            if (over && pitch1 - value < pitch2) {
                pitch1 = pitch2;
            } else {
                pitch1 -= value;
            }
        } else if (over && pitch1 + value > pitch2) {
            pitch1 = pitch2;
        } else {
            pitch1 += value;
        }

        return pitch1;
    }

    public static float addyaw(float yaw1, float yaw2, float value, boolean over, boolean rotlimitfix) {
        float resultuaw = tomineyaw(adddeffyaw(todeffyaw(yaw1), todeffyaw(yaw2), value, over));
        float lastyawdiff = yawdiff(yaw1, resultuaw);
        if ((double)Math.abs(yawdiff(addyaw(yaw1, lastyawdiff), resultuaw)) > 0.001) {
            lastyawdiff *= -1.0F;
        }

        return rotlimitfix ? yaw1 - lastyawdiff : tomineyaw(adddeffyaw(todeffyaw(yaw1), todeffyaw(yaw2), value, over));
    }

    public static float addyaw(float yaw1, float yaw2, float value, boolean over) {
        return tomineyaw(adddeffyaw(todeffyaw(yaw1), todeffyaw(yaw2), value, over));
    }

    public static float addyaw(float yaw1, float value) {
        return tomineyaw(adddeffyaw(todeffyaw(yaw1), value));
    }

    public static float addyawWithDeffArg(float yaw1, float yaw2, float value, boolean over) {
        return tomineyaw(adddeffyaw(yaw1, yaw2, value, over));
    }

    public static float addyawWithDeffArg(float yaw1, float value) {
        return tomineyaw(adddeffyaw(yaw1, value));
    }

    public static float adddeffyaw(float yaw1, float yaw2, float value, boolean over) {
        yaw1 = mody(yaw1);
        if (yaw1 < 0.0F) {
            yaw1 = 360.0F - yaw1 * -1.0F;
        }

        yaw2 = mody(yaw2);
        if (yaw2 < 0.0F) {
            yaw2 = 360.0F - yaw2 * -1.0F;
        }

        value = mody(value);
        if (over && yawdeffdiff(yaw1, yaw2) <= value) {
            return yaw2;
        } else if (yaw1 >= yaw2) {
            float ans1 = Math.abs(yaw1 - yaw2);
            float fyawto360 = 360.0F - yaw1;
            if (yaw1 <= 180.0F) {
                fyawto360 = yaw1;
            }

            float syawto360 = 360.0F - yaw2;
            if (yaw2 <= 180.0F) {
                syawto360 = yaw2;
            }

            float ans2 = Math.abs(fyawto360 + syawto360);
            float ans = 0.0F;
            if (ans1 <= ans2) {
                ans = yaw1 - value;
                ans = mody(ans);
                if (ans < 0.0F) {
                    ans = 360.0F - ans * -1.0F;
                }

                return ans;
            } else {
                ans = yaw1 + value;
                ans = mody(ans);
                if (ans < 0.0F) {
                    ans = 360.0F - ans * -1.0F;
                }

                return ans;
            }
        } else {
            float ans1x = Math.abs(yaw1 - yaw2);
            float fyawto360x = 360.0F - yaw1;
            if (yaw1 <= 180.0F) {
                fyawto360x = yaw1;
            }

            float syawto360x = 360.0F - yaw2;
            if (yaw2 <= 180.0F) {
                syawto360x = yaw2;
            }

            float ans2 = Math.abs(fyawto360x + syawto360x);
            float ans = 0.0F;
            if (ans1x < ans2) {
                ans = yaw1 + value;
                ans = mody(ans);
                if (ans < 0.0F) {
                    ans = 360.0F - ans * -1.0F;
                }

                return ans;
            } else {
                ans = yaw1 - value;
                ans = mody(ans);
                if (ans < 0.0F) {
                    ans *= -1.0F;
                    ans = 360.0F - ans;
                }

                return ans;
            }
        }
    }

    public static float adddeffyaw(float yaw1, float value) {
        yaw1 = mody(yaw1);
        if (yaw1 < 0.0F) {
            yaw1 = 360.0F - yaw1 * -1.0F;
        }

        value = mody(value);
        float ans = yaw1 + value;
        ans = mody(ans);
        if (ans < 0.0F) {
            ans = 360.0F - ans * -1.0F;
        }

        return ans % 360.0F;
    }

    public static float mody(float yaw) {
        boolean min = yaw < 0.0F;
        float ans = yaw % 360.0F;
        return min ? ans : ans;
    }

    public static boolean canVectorBeSeen(Vec3d vector) {
        Vec3d vec3d = mc.player.getEyePos();
        return mc.world.raycast(new RaycastContext(vec3d, vector, ShapeType.OUTLINE, FluidHandling.ANY, mc.player)).getType()
            != Type.BLOCK;
    }

    public static Rotation getRotation(Vec3d to) {
        Vec3d diff = to.subtract(mc.player.getEyePos());
        float getDistance = (float)Math.hypot(diff.x, diff.z);
        return new Rotation(
            MathHelper.wrapDegrees((float)(Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0)),
            (float)(-Math.toDegrees(Math.atan2(diff.y, (double)getDistance)))
        );
    }

    public static Vec3d getVectorFromRotation(Rotation rotation) {
        float yawCos = MathHelper.cos(-rotation.getY() * (float) (Math.PI / 180.0) - (float) Math.PI);
        float yawSin = MathHelper.sin(-rotation.getY() * (float) (Math.PI / 180.0) - (float) Math.PI);
        float pitchCos = -MathHelper.cos(-rotation.getX() * (float) (Math.PI / 180.0));
        float pitchSin = MathHelper.sin(-rotation.getX() * (float) (Math.PI / 180.0));
        return new Vec3d((double)(yawSin * pitchCos), (double)pitchSin, (double)(yawCos * pitchCos));
    }

    public static Vec3d getNearestVec(Box box, Rotation currentRotation) {
        List<Vec3d> visiblePoints = new ArrayList<>();

        for (double x = box.minX; x <= box.maxX; x += 0.025) {
            for (double y = box.minY; y <= box.maxY; y += 0.025) {
                for (double z = box.minZ; z <= box.maxZ; z += 0.025) {
                    Vec3d temp = new Vec3d(x, y, z);
                    if (canVectorBeSeen(temp)) {
                        visiblePoints.add(temp);
                    }
                }
            }
        }

        if (visiblePoints.isEmpty()) {
            return getVectorFromRotation(currentRotation);
        } else {
            Vec3d lastPoint = visiblePoints.get(0);

            for (Vec3d point : visiblePoints) {
                DeltaRotation currentDelta = new DeltaRotation(currentRotation, getRotation(lastPoint));
                DeltaRotation tempDelta = new DeltaRotation(currentRotation, getRotation(point));
                if (!(Math.hypot((double)currentDelta.getX(), (double)currentDelta.getY()) < Math.hypot((double)tempDelta.getX(), (double)tempDelta.getY()))) {
                    lastPoint = point;
                }
            }

            return lastPoint;
        }
    }
}
