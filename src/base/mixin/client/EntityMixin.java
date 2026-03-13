package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.game.EventLook;
import base.client.event.events.impl.motion.EventCollideEntity;
import base.client.event.events.impl.motion.EventOnMove;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventStep;
import base.client.feature.impl.exploit.Disabler;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public abstract class EntityMixin {
    public EntityMixin() {
    }

    @Redirect(
            method = {"updateVelocity"}, // Было moveRelative
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;movementInputToVelocity(Lnet/minecraft/util/math/Vec3d;FF)Lnet/minecraft/util/math/Vec3d;"
            )
    )
    private Vec3d redirectMovementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
        if (MinecraftClient.getInstance().player != null && ((Entity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            EventOnMove event = new EventOnMove(
                    Client.instance.featureManager.getModuleByClass(Disabler.class).getState() && Disabler.Mode.getCurrentMode().equals("Matrix")
                            ? MoveUtil.getCurrMoveAngle()
                            : yaw,
                    speed
            );
            EventManager.call(event);
            yaw = event.getYaw();
            speed = event.getSpeed();
        }

        return Entity.movementInputToVelocity(movementInput, speed, yaw);
    }

    @Inject(
            method = {"adjustMovementForCollisions"}, // Было collide
            at = {@At("HEAD")}
    )
    private void modifyCollisionForHigherStep(Vec3d vec3, CallbackInfoReturnable<Vec3d> cir) {
        if (MinecraftClient.getInstance().player != null && ((Entity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            EventStep event = new EventStep();
            EventManager.call(event);
        }
    }

    @Inject(
            method = {"move"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onMove(MovementType moverType, Vec3d vec3, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player != null
                && ((Entity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()
                && MoveUtil.NoCliping) {
            MinecraftClient.getInstance().player.noClip = true;
        }
    }

    @Inject(
            method = {"updateVelocity"}, // Было moveRelative
            at = {@At("TAIL")}
    )
    private void inject2(float speed, Vec3d movementInput, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player != null && ((Entity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            EventOnMovePost event = new EventOnMovePost();
            EventManager.call(event);
            if (Client.instance.featureManager.getModuleByClass(Disabler.class).getState()
                    && Disabler.MTNS.isVisible()
                    && Disabler.MTNS.isEnabled()
                    && (TimerUtil.getTimerspeed() > 1.0F || Disabler.savedabusepacket < 0)
                    && Disabler.notimerbalance()) {
                MoveUtil.limit2speed(0.1995);
                if (TimerUtil.getTimerspeed() > 1.0F) {
                    Disabler.savedabusepacket = -2;
                }
            }
        }
    }

    @Inject(
            method = {"pushAwayFrom"}, // Было push
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onPush(Entity entity, CallbackInfo ci) {
        EventCollideEntity event = new EventCollideEntity();
        EventManager.call(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }

    // Перенес в конец метода move, так надежнее
    @Inject(
            method = {"move"},
            at = {@At("TAIL")}
    )
    private void hookPlayerUtil(MovementType movementType, Vec3d movement, CallbackInfo ci) {
        if ((Object)this instanceof ClientPlayerEntity player) {
            boolean onGround = player.isOnGround();
            if (!onGround && !(movement.y >= 0.0)) {
                CombatUtil.fallDistance = CombatUtil.fallDistance - (float)movement.y;
            } else {
                CombatUtil.fallDistance = 0.0F;
            }

            if (onGround) {
                CombatUtil.ofallDistance = 0.0F;
            } else if (movement.y <= 0.0) {
                CombatUtil.ofallDistance = CombatUtil.ofallDistance - (float)movement.y;
            }

            if (player.isGliding()) {
                CombatUtil.resetfd();
            }
        }
    }

    @Inject(
            method = {"getRotationVector(FF)Lnet/minecraft/util/math/Vec3d;"}, // Было calculateViewVector
            at = {@At("HEAD")},
            cancellable = true
    )
    private void inject2(float pitch, float yaw, CallbackInfoReturnable<Vec3d> cir) {
        if (MinecraftClient.getInstance().player != null && ((Entity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            EventLook event = new EventLook(yaw, pitch);
            EventManager.call(event);
            yaw = event.getYaw();
            pitch = event.getPitch();
        }

        float f = pitch * (float) (Math.PI / 180.0);
        float g = -yaw * (float) (Math.PI / 180.0);
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        cir.setReturnValue(new Vec3d((double)(i * j), (double)(-k), (double)(h * j)));
    }
}