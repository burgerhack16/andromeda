package base.client.feature.impl.movement;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;

public class TargetStrafe extends Module {
    static boolean spinright = false;
    public static boolean lastneedspoof = false;
    public static float lastyawspoof = 0.0F;
    public static ModeSetting Mode;
    public static NumberSetting MinRange;
    public static NumberSetting MaxRange;

    public TargetStrafe() {
        super(
            "TargetStrafe",
            "\u0421\u0442\u0440\u0435\u0439\u0444\u0438\u0442 \u0432\u043e\u043a\u0440\u0443\u0433 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0435\u0439",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Strafe", () -> true, "TargetCenter", "Strafe");
        MinRange = new NumberSetting("Min Range", 1.5F, 0.1F, 6.0F, 0.01F, () -> Mode.getCurrentMode().equals("Strafe"));
        MaxRange = new NumberSetting("Max Range", 3.0F, 0.1F, 12.0F, 0.01F, () -> Mode.getCurrentMode().equals("Strafe"));
        this.addSettings(new Setting[]{Mode, MinRange, MaxRange});
    }

    @Override
    public void onEnable() {
        spinright = false;
        lastneedspoof = false;
        lastyawspoof = 0.0F;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        lastneedspoof = false;
        lastyawspoof = 0.0F;
        super.onDisable();
    }

    public static void updatets(Entity entity) {
        if (!Client.instance.featureManager.getModuleByClass(TargetStrafe.class).getState()) {
            lastneedspoof = false;
            lastyawspoof = 0.0F;
        } else {
            String var1 = Mode.getCurrentMode();
            switch (var1) {
                case "TargetCenter":
                    if (entity != null) {
                        lastneedspoof = true;
                        lastyawspoof = RotationUtils.getRotationToEntity(entity).getX();
                    } else {
                        lastneedspoof = false;
                        lastyawspoof = 0.0F;
                    }
                    break;
                case "Strafe":
                    if (entity != null && entity.isAlive()) {
                        float rot2 = RotationUtils.addyaw(getRotationsNoMot4(entity)[0], 180.0F);
                        if (EntityUtil.getMinDistanceToEntity(entity, mc.player) < (double)MaxRange.getValue()) {
                            float diryaw = getRotationsNoMot4(entity)[0];
                            double bestdist = (double)MinRange.getValue();
                            float diffyaw = 90.0F;
                            if (EntityUtil.getMinDistanceToEntity(entity, mc.player) > (double)MinRange.getValue()) {
                                diffyaw = 45.0F;
                            } else if (EntityUtil.getMinDistanceToEntity(entity, mc.player) < (double)MinRange.getValue()) {
                                diffyaw = 125.0F;
                            }

                            if (spinright) {
                                diffyaw *= -1.0F;
                            }

                            Vec3d newpos2 = mc.player
                                .getPos()
                                .add(
                                    mc.player.getVelocity().x, mc.player.getVelocity().y, mc.player.getVelocity().z
                                );
                            double yawt = Math.toRadians((double)mc.player.getYaw());
                            yawt = Math.toRadians((double)lastyawspoof);
                            double xt = -Math.sin(yawt);
                            double zt = Math.cos(yawt);
                            double mult1 = Math.min(MoveUtil.getspeed2() * 1.1, 0.8);
                            Vec3d newpos = mc.player.getPos().add(xt * mult1, mc.player.getVelocity().y, zt * mult1);
                            BlockPos bp = new BlockPos((int)newpos.x, (int)newpos.y + 1, (int)newpos.z);
                            BlockPos bp2 = new BlockPos((int)newpos.x, (int)(newpos.y + 2.5), (int)newpos.z);
                            BlockState bs = MinecraftClient.getInstance().world.getBlockState(bp);
                            BlockState bs2 = MinecraftClient.getInstance().world.getBlockState(bp2);
                            Block bl = bs.getBlock();
                            Block bl2 = bs.getBlock();
                            boolean badvoid = true;

                            for (int i = bp.getY(); i > bp.getY() - 5; i--) {
                                BlockState bs3 = MinecraftClient.getInstance()
                                    .world
                                    .getBlockState(new BlockPos((int)newpos.x, i, (int)newpos.z));
                                Block bl3 = bs3.getBlock();
                                if (!(bl3 instanceof AirBlock)) {
                                    badvoid = false;
                                    break;
                                }
                            }

                            if (!(bl instanceof AirBlock)
                                || !(bl2 instanceof AirBlock)
                                || badvoid && (!ACUtil.matrixisvoidcheck() || !((double)CombatUtil.fallDistance > 2.5))
                                || mc.player.horizontalCollision) {
                                spinright = !spinright;
                                diffyaw *= -1.0F;
                            }

                            float nye = EntityUtil.getIntersectionYaw(
                                new Vec3d(mc.player.getX(), 0.0, mc.player.getZ()),
                                new Vec3d(entity.getX(), 0.0, entity.getZ()),
                                MoveUtil.getspeed2(),
                                (double)MinRange.getValue(),
                                spinright
                            );
                            if (nye != -1.0F) {
                                lastyawspoof = nye;
                            } else {
                                lastyawspoof = RotationUtils.addyaw(diryaw, diffyaw);
                            }

                            lastneedspoof = true;
                            double var30 = MoveUtil.getspeed2();
                        } else {
                            lastyawspoof = 0.0F;
                            spinright = false;
                            lastneedspoof = false;
                        }
                    } else {
                        lastneedspoof = false;
                        spinright = false;
                    }
            }
        }
    }

    public void update() {
    }

    public static float[] getRotationsNoMot3(Entity e) {
        double yawt = Math.toRadians((double)RotationUtils.addyaw(e.getYaw(), 180.0F));
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        float ybest = (float)e.getY();
        float eyes = (float)(mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()));
        if ((float)e.getBoundingBox().maxY < eyes) {
            ybest = (float)e.getBoundingBox().maxY;
        } else if ((float)e.getBoundingBox().minY > eyes) {
            ybest = (float)e.getBoundingBox().minY;
        } else {
            ybest = (float)(mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()));
        }

        float deltaX = (float)(e.getX() + e.getVelocity().getX() + xt * (double)MinRange.getValue() - mc.player.getX());
        float deltaY = (float)(
            (double)ybest + e.getVelocity().getY() - (mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()))
        );
        float deltaZ = (float)(e.getZ() + e.getVelocity().getZ() + zt * (double)MinRange.getValue() - mc.player.getZ());
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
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

        return new float[]{yaw, pitch};
    }

    public static float[] getRotationsNoMot4(Entity e) {
        float deltaX = (float)(e.getX() - mc.player.getX());
        float deltaY = (float)(e.getY() + 1.0 - (mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose())));
        float deltaZ = (float)(e.getZ() - mc.player.getZ());
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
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

        return new float[]{yaw, pitch};
    }

    public static float[] getRotationsMot1(Entity e) {
        float deltaX = (float)(e.getX() + e.getVelocity().getX() - mc.player.getX() + e.getVelocity().getX());
        float deltaY = (float)(
            e.getY()
                + 1.0
                + e.getVelocity().getY()
                - (mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()) + e.getVelocity().getY())
        );
        float deltaZ = (float)(e.getZ() + e.getVelocity().getZ() - mc.player.getZ() + e.getVelocity().getZ());
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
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

        return new float[]{yaw, pitch};
    }
}
