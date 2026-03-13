package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventLook;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventOnMouseLeftClick;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMove;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendSprintUpdatePacket;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.rotation.Rotation;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerHelper;
import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class KillAura extends Module {
    private LivingEntity target;
    public float lastYaw;
    public float lastPitch;
    private float lyd;
    private float lpd;
    private float nextFallDistance = 0.0F;
    private int ticks;
    private long index2 = 0L;
    private final TimerHelper timerHelper = new TimerHelper();
    ModeSetting mode = new ModeSetting("Mode", "Polar", () -> true, "Polar", "Intave", "TestNoise", "Vanilla");
    NumberSetting fluctuateSpeed = new NumberSetting("FluctuateSpeed", 5.0F, 0.1F, 20.0F, 1.0F, () -> true);
    ModeSetting clickStyle = new ModeSetting("ClickStyle", "1.9+", () -> true, "1.9+", "1.8-");
    BooleanSetting randomizeFallDistance = new BooleanSetting("Randomize fall distance", false, () -> true);
    BooleanSetting forceCritIfBlindness = new BooleanSetting("Force crit if blindness", true, () -> true);
    NumberSetting minCps = new NumberSetting("minCps", 5.0F, 1.0F, 20.0F, 1.0F, () -> this.clickStyle.getCurrentMode().equalsIgnoreCase("1.8-"));
    NumberSetting maxCps = new NumberSetting("maxCps", 15.0F, 1.0F, 20.0F, 1.0F, () -> this.clickStyle.getCurrentMode().equalsIgnoreCase("1.8-"));

    public KillAura() {
        super(
            "KillAura",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0431\u044c\u0435\u0442 \u0438 \u0446\u0435\u043b\u0438\u0442\u044c\u0441\u044f \u043d\u0430 \u043f\u0440\u043e\u0442\u0438\u0432\u043d\u0438\u043a\u0430 ",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.mode, this.fluctuateSpeed, this.randomizeFallDistance, this.clickStyle, this.minCps, this.maxCps});
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastYaw = mc.player.getYaw();
        this.lastPitch = mc.player.getPitch();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.target = null;
    }

    @EventTarget
    public void onRender(EventRenderGui e) {
        assert mc.player != null;

        assert mc.world != null;

        if (this.clickStyle.getCurrentMode().equalsIgnoreCase("1.8-") && this.timerHelper.hasTimeElapsed(this.index2, true)) {
            this.ticks++;
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        assert mc.player != null;

        assert mc.world != null;

        this.updateTarget();
        if (this.target != null) {
            this.updateVariables();
            this.updateRotation();
        }
    }

    @EventTarget
    public void onClick(EventOnMouseLeftClick e) {
        assert mc.player != null;

        assert mc.world != null;

        String var2 = this.clickStyle.getCurrentMode();
        switch (var2) {
            case "1.9+":
                if (this.canHit()) {
                    this.nextFallDistance = this.randomizeFallDistance.getState() ? random.nextFloat(0.5F) : 0.0F;
                    if (mc.targetedEntity == this.target) {
                        mc.doAttack();
                        this.ticks = 3;
                    } else if (this.ticks > 0) {
                        this.ticks--;
                        mc.doAttack();
                    }
                }
                break;
            case "1.8-":
                if (this.ticks != 0) {
                    for (int i = 0; i < this.ticks; i++) {
                        mc.doAttack();
                        this.index2 = this.updateDelay(this.index2);
                    }

                    this.ticks = 0;
                }
        }
    }

    @EventTarget
    public void onSprint(EventSendSprintUpdatePacket e) {
        assert mc.player != null;

        assert mc.world != null;

        if (this.clickStyle.getCurrentMode().equalsIgnoreCase("1.9+") && this.canHit()) {
            mc.player.setSprinting(false);
        }
    }

    @EventTarget
    public void onMotion(EventPreMotion e) {
        if (this.target != null) {
            e.setYaw(this.lastYaw);
            e.setPitch(this.lastPitch);
        }
    }

    @EventTarget
    public void onLook(EventLook e) {
        if (this.target != null) {
            e.setYaw(this.lastYaw);
            e.setPitch(this.lastPitch);
        }
    }

    @EventTarget
    public void onMoveFix(EventOnMove e) {
        if (this.target != null) {
            e.setYaw(this.lastYaw);
        }
    }

    @EventTarget
    public void onJump(EventOnJump e) {
        if (this.target != null) {
            e.setYaw(this.lastYaw);
        }
    }

    private void updateTarget() {
        assert mc.player != null;

        assert mc.world != null;

        this.target = null;
        float bestFov = Float.MAX_VALUE;

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
                && !Client.instance.friendManager.isFriend(player.getName().getString())
                && !Client.instance.friendManager.isFriend(player.getName().getString())) {
                double blockDistance = mc.player.getEyePos().distanceTo(player.getEyePos());
                if (!(blockDistance > 6.0)) {
                    float fov = Math.abs(RotationUtils.getFovToEntity(player));
                    if (!(fov >= bestFov)) {
                        this.target = player;
                        bestFov = fov;
                    }
                }
            }
        }
    }

    private void updateRotation() {
        assert mc.player != null;

        assert mc.world != null;

        String var1 = this.mode.getCurrentMode();
        switch (var1) {
            case "Polar": {
                Box box = this.target.getBoundingBox().shrink(0.1, 0.1, 0.1);
                float normalizedLastYaw = MathHelper.wrapDegrees(this.lastYaw);
                float normalizedLastPitch = MathHelper.wrapDegrees(this.lastPitch);
                Vec3d[] points = new Vec3d[]{
                    new Vec3d(box.minX, box.minY, box.minZ),
                    new Vec3d(box.maxX, box.minY, box.minZ),
                    new Vec3d(box.minX, box.maxY, box.minZ),
                    new Vec3d(box.minX, box.minY, box.maxZ),
                    new Vec3d(box.maxX, box.maxY, box.minZ),
                    new Vec3d(box.maxX, box.minY, box.maxZ),
                    new Vec3d(box.minX, box.maxY, box.maxZ),
                    new Vec3d(box.maxX, box.maxY, box.maxZ)
                };
                List<Rotation> rotations = Arrays.stream(points).map(RotationUtils::getRotationToPos).toList();
                Rotation minRotation = new Rotation(
                    (float)rotations.stream().mapToDouble(Rotation::getX).min().orElse((double)normalizedLastYaw),
                    (float)rotations.stream().mapToDouble(Rotation::getY).min().orElse((double)normalizedLastPitch)
                );
                Rotation maxRotation = new Rotation(
                    (float)rotations.stream().mapToDouble(Rotation::getX).max().orElse((double)normalizedLastYaw),
                    (float)rotations.stream().mapToDouble(Rotation::getY).max().orElse((double)normalizedLastPitch)
                );
                Rotation randomOffset = new Rotation(
                    random.nextFloat(-this.fluctuateSpeed.getValue(), this.fluctuateSpeed.getValue()),
                    random.nextFloat(-this.fluctuateSpeed.getValue(), this.fluctuateSpeed.getValue())
                );
                if (MoveUtil.getspeed3() == 0.0) {
                    randomOffset.setX(0.0F);
                    randomOffset.setY(0.0F);
                }

                Rotation needRotation = new Rotation(
                    Math.clamp(normalizedLastYaw + randomOffset.getX(), minRotation.getX(), maxRotation.getX()),
                    Math.clamp(normalizedLastPitch + randomOffset.getY(), minRotation.getY(), maxRotation.getY())
                );
                Rotation delta = new Rotation(
                    MathHelper.wrapDegrees(needRotation.getX() - normalizedLastYaw + this.lyd * 0.5F),
                    MathHelper.wrapDegrees(needRotation.getY() - normalizedLastPitch + this.lpd * 0.5F)
                );
                Rotation speed = new Rotation(10.0F + random.nextFloat(15.0F), 5.0F + random.nextFloat(15.0F));
                delta.setX(Math.clamp(delta.getX(), -speed.getX(), speed.getX()));
                delta.setY(Math.clamp(delta.getY(), -speed.getY(), speed.getY()));
                float gcd = RotationUtils.getMouseGCD();
                delta.setX((float)Math.round(delta.getX() / gcd) * gcd);
                delta.setY((float)Math.round(delta.getY() / gcd) * gcd);
                this.lyd = delta.getX();
                this.lpd = delta.getY();
                this.lastYaw = this.lastYaw + delta.getX();
                this.lastPitch = Math.clamp(this.lastPitch + delta.getY(), -90.0F, 90.0F);
                break;
            }
            case "Vanilla": {
                Vec3d eyePos = mc.player.getEyePos();
                Box hitAABB = this.target.getBoundingBox().shrink(0.1, 0.1, 0.1);
                Vec3d perfectVec = new Vec3d(
                    Math.clamp(eyePos.x, hitAABB.minX, hitAABB.maxX),
                    Math.clamp(eyePos.y, hitAABB.minY, hitAABB.maxY),
                    Math.clamp(eyePos.x, hitAABB.minZ, hitAABB.maxZ)
                );
                Rotation needRotation = RotationUtils.getRotation(perfectVec);
                Rotation delta = new Rotation(
                    MathHelper.wrapDegrees(needRotation.getX() - this.lastYaw), MathHelper.wrapDegrees(needRotation.getY() - this.lastPitch)
                );
                float gcd = RotationUtils.getMouseGCD();
                delta.setX((float)Math.round(delta.getX() / gcd) * gcd);
                delta.setY((float)Math.round(delta.getY() / gcd) * gcd);
                this.lastYaw = this.lastYaw + delta.getX();
                this.lastPitch = Math.clamp(this.lastPitch + delta.getY(), -90.0F, 90.0F);
            }
        }
    }

    private void updateVariables() {
    }

    public long updateDelay(long index2) {
        int currentCps = Math.round(1000.0F / (float)index2);
        int nextCps = currentCps + (random.nextBoolean() ? -1 : 1);
        nextCps = (int)Math.clamp((float)nextCps, this.minCps.getValue(), this.maxCps.getValue());
        return 1000L / (long)nextCps;
    }

    private boolean canCrit() {
        return mc.player == null
            ? false
            : CombatUtil.fallDistance > this.nextFallDistance
                    && !mc.player.isOnGround()
                    && !mc.player.isClimbing()
                    && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                    && !mc.player.isTouchingWater()
                    && !mc.player.hasPassengers()
                || mc.player.hasStatusEffect(StatusEffects.BLINDNESS) && this.forceCritIfBlindness.getState();
    }

    private boolean canHit() {
        assert mc.player != null;

        assert mc.world != null;

        return this.canCrit() && (double)mc.player.getAttackCooldownProgress(0.5F) > 0.9;
    }

    public LivingEntity getTarget() {
        return this.target;
    }
}
