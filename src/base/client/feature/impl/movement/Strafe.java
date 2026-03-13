package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;

public class Strafe extends Module {
    public ModeSetting Mode = new ModeSetting("Mode", "Vanilla", () -> true, "Vanilla", "Matrix", "Grim", "None");
    public ModeSetting strafeDirection = new ModeSetting("Direction", "MoveKeys", () -> true, "Yaw", "MoveKeys");
    public NumberSetting StrafePercnt = new NumberSetting("Strafe %", 100.0F, 0.0F, 100.0F, 1.0F, () -> this.Mode.getCurrentMode().equals("Vanilla"));
    public BooleanSetting MatrixCollide = new BooleanSetting("Matrix Collide", "For 1.9+ servers", false, () -> this.Mode.getCurrentMode().equals("Matrix"));
    public BooleanSetting MatrixAdditional = new BooleanSetting(
        "Matrix Additional", "Additional reasons", false, () -> this.Mode.getCurrentMode().equals("Matrix")
    );
    double prevMotx = 0.0;
    double prevMotz = 0.0;
    double airticks;
    boolean prevStrafe = false;

    public Strafe() {
        super("Strafe", "\u0422\u044b \u043c\u043e\u0436\u0435\u0448\u044c \u0441\u0442\u0440\u0435\u0439\u0444\u0438\u0442\u044c\u0441\u044f", Type.Movement);
        this.addSettings(new Setting[]{this.Mode, this.strafeDirection, this.StrafePercnt, this.MatrixCollide, this.MatrixAdditional});
    }

    @Override
    public void onEnable() {
        this.prevMotx = 0.0;
        this.prevStrafe = false;
        this.prevMotz = 0.0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void MovePost(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        this.setSuffix(this.Mode.getCurrentMode());
        double yawt = 0.0;
        float fyaw = 0.0F;
        float playerdir = MinecraftClient.getInstance().player.getYaw();
        float mvdir = MoveUtil.getdir();
        boolean gooddir = RotationUtils.yawdiff(mvdir, pc.LastYaw) < 5.0F;
        String derictionMode = this.strafeDirection.getCurrentMode();
        switch (derictionMode) {
            case "Yaw":
                fyaw = playerdir;
                break;
            case "MoveKeys":
                fyaw = mvdir == -1.0F ? playerdir : mvdir;
        }

        yawt = Math.toRadians((double)fyaw);
        if (this.Mode.getCurrentMode().equals("Grim")) {
            this.airticks++;
            if (!mc.player.isInFluid()
                && mc.world
                        .getBlockState(
                            new BlockPos(mc.player.getBlockX(), (int)Math.floor(mc.player.getY() - 0.5), mc.player.getBlockZ())
                        )
                        .getBlock()
                        .getSlipperiness()
                    == 0.6F
                && !Client.instance.featureManager.getModuleByClass(Speed.class).getState()
                && mvdir != -1.0F) {
                float deltaYaw = RotationUtils.yawdiff(mc.player.getYaw(), pc.LastYaw);
                if (mc.player.isOnGround() && !mc.player.isUsingItem()) {
                    boolean isjump = MoveUtil.motYstateh() && gooddir && this.airticks > 9.0;
                    double psp = Math.sqrt(this.prevMotx * this.prevMotx + this.prevMotz * this.prevMotz);
                    double grimeasyvalue2 = mc.player.isSprinting() ? 0.2 : 0.183;
                    if (isjump && mc.player.isSprinting() && MoveUtil.getspeed2() < 0.41) {
                        double speed = MoveUtil.getspeed2();
                        MoveUtil.minsmartstrafe(0.41);
                        MoveUtil.strafewdir(MoveUtil.getspeed2(), fyaw);
                        this.prevMotx = mc.player.getVelocity().getX();
                        this.prevMotz = mc.player.getVelocity().getZ();
                        if (mc.player.verticalCollision && mc.player.isOnGround()) {
                            this.airticks = 0.0;
                        }

                        return;
                    }

                    if (psp > 0.07 && MoveUtil.getspeed2() < grimeasyvalue2) {
                        double speed = MoveUtil.getspeed2();
                        MoveUtil.minsmartstrafe(grimeasyvalue2);
                        MoveUtil.smartstrafe(MoveUtil.getspeed2(), MoveFix.getfixedyaw(playerdir));
                    }

                    this.prevMotx = mc.player.getVelocity().getX();
                    this.prevMotz = mc.player.getVelocity().getZ();
                    if (mc.player.verticalCollision && mc.player.isOnGround()) {
                        this.airticks = 0.0;
                    }

                    return;
                }

                this.prevMotx = mc.player.getVelocity().getX();
                this.prevMotz = mc.player.getVelocity().getZ();
                if (mc.player.verticalCollision && mc.player.isOnGround()) {
                    this.airticks = 0.0;
                }

                return;
            }

            this.prevMotx = mc.player.getVelocity().getX();
            this.prevMotz = mc.player.getVelocity().getZ();
            if (mc.player.verticalCollision && mc.player.isOnGround()) {
                this.airticks = 0.0;
            }

            return;
        } else if (this.Mode.getCurrentMode().equals("Vanilla")) {
            float deltaYawx = RotationUtils.yawdiff(mc.player.getYaw(), pc.LastYaw);
            double horval = (double)(100.0F / this.StrafePercnt.getValue());
            double speed = MoveUtil.getspeed2();
            MoveUtil.strafewdir(speed * horval, fyaw);
        } else if (this.Mode.getCurrentMode().equals("Matrix")) {
            if (FastClimb.strafefastladdermatrixexempt) {
                FastClimb.strafefastladdermatrixexempt = false;
                return;
            }

            double deltamove = Math.sqrt(
                (mc.player.getVelocity().getX() - this.prevMotx) * (mc.player.getVelocity().getX() - this.prevMotx)
                    + (mc.player.getVelocity().getZ() - this.prevMotz) * (mc.player.getVelocity().getZ() - this.prevMotz)
            );
            float deltaYawx = RotationUtils.yawdiff(mc.player.getYaw(), pc.LastYaw);
            if (MoveUtil.getmf() != 0.0F && MoveUtil.getms() != 0.0F) {
                boolean var43 = true;
            } else {
                boolean var10000 = false;
            }

            double diff = 0.0;
            boolean findcoll = false;

            for (Entity target : this.getTargets()) {
                if (mc.player.getBoundingBox().intersects(target.getBoundingBox())) {
                    findcoll = true;
                    break;
                }
            }

            double xt = -Math.sin(yawt);
            double zt = Math.cos(yawt);
            if (MoveUtil.getdir() == -1.0F) {
                xt = 0.0;
                zt = 0.0;
            }

            if (xt == 0.0 && zt == 0.0) {
                return;
            }

            float deltaYawmove = RotationUtils.yawdiff(MoveUtil.getdir(), pc.LastYaw);
            boolean speedpot = false;
            if (mc.player.getStatusEffects().size() > 0) {
                for (StatusEffectInstance mobeffectinstance : mc.player.getStatusEffects()) {
                    if (mobeffectinstance.getEffectType().equals(StatusEffects.SPEED)) {
                        speedpot = true;
                    }
                }
            }

            boolean notoppos = deltaYawmove < 80.0F;
            if (LongJump.timerfromlastflaglong.hasTimeElapsed(1600L, false)
                && (!this.MatrixCollide.isEnabled() || !findcoll)
                && !(MoveUtil.getspeed2() < 0.2)
                && !(MoveUtil.getspeed2() > 0.35)
                && (
                    !notoppos
                        || !this.MatrixAdditional.isEnabled()
                        || !ACUtil.ismatrixonground()
                        || mc.player.isOnGround()
                        || mc.world
                            .getBlockState(
                                new BlockPos(
                                    (int)(mc.player.getX() + mc.player.getVelocity().getX()),
                                    (int)(mc.player.getY() + mc.player.getVelocity().getY()),
                                    (int)(mc.player.getZ() + mc.player.getVelocity().getZ())
                                )
                            )
                            .getBlock() instanceof AirBlock
                        || !(this.airticks > 8.0)
                        || !(this.airticks < 12.0)
                )
                && (this.airticks != 0.0 || mc.player.isOnGround() || !notoppos || !this.MatrixAdditional.isEnabled())
                && (!mc.player.isOnGround() || !pc.lastVeltimer.hasTimeElapsed(100L, false))
                && (!mc.player.horizontalCollision || !notoppos || !this.MatrixAdditional.isEnabled())
                && !speedpot) {
                this.prevStrafe = false;
            } else {
                this.prevStrafe = true;
                double horval = 1.0;
                double bxt = MoveUtil.getspeed2() * horval * xt;
                double bzt = MoveUtil.getspeed2() * horval * zt;
                MoveUtil.mult2ds(1.0 - horval);
                MoveUtil.addmotX(bxt);
                MoveUtil.addmotZ(bzt);
            }

            this.prevMotx = mc.player.getVelocity().getX();
            this.prevMotz = mc.player.getVelocity().getZ();
            this.airticks++;
            if (mc.player.verticalCollision && mc.player.isOnGround()) {
                this.airticks = 0.0;
            }
        }
    }

    List<Entity> getTargets() {
        List<Entity> targets = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
            .filter(LivingEntity.class::isInstance)
            .collect(Collectors.toList());
        return targets.stream()
            .filter(entity -> entity != null && entity.getId() != mc.player.getId() && entity instanceof LivingEntity && entity.isAlive())
            .collect(Collectors.toList());
    }
}
