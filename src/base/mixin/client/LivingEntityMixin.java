package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.input.EventSprint;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.feature.impl.combat.Animations;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.MoveFix;
import base.client.feature.impl.movement.Sprint;
import base.client.feature.impl.movement.Step;
import base.client.feature.impl.visual.Optimizator;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public abstract class LivingEntityMixin {
    float yaw = 0.0F;
    float prevyaw = 0.0F;
    boolean cancelsprintevent = false;
    private static final Identifier SPRINTING_SPEED_MODIFIER_ID = Identifier.ofVanilla("sprinting");
    private static final EntityAttributeModifier SPRINTING_SPEED_BOOST = new EntityAttributeModifier(SPRINTING_SPEED_MODIFIER_ID, 0.3F, Operation.ADD_MULTIPLIED_TOTAL);

    public LivingEntityMixin() {
    }

    @Inject(
            method = {"getHandSwingDuration"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void forceSwingDuration(CallbackInfoReturnable<Integer> cir) {
        int anum = Animations.animspeed();
        if (anum != -1) {
            cir.setReturnValue(anum);
        }
    }

    @Inject(
            method = {"tickMovement"}, // Было aiStep
            at = {@At("RETURN")},
            cancellable = true
    )
    private void redirectApplyInput1(CallbackInfo ci) {
        if (MinecraftClient.getInstance().player != null && ((LivingEntity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
        }
    }

    @Inject(
            method = {"getStepHeight"}, // Было maxUpStep
            at = {@At("HEAD")},
            cancellable = true
    )
    private void overrideStepHeight(CallbackInfoReturnable<Float> cir) {
        if (MinecraftClient.getInstance().player != null
                && ((LivingEntity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()
                && Client.instance.featureManager.getModuleByClass(Step.class).getState()) {
            cir.setReturnValue(Step.stepHeight);
        }
    }

    @Inject(
            method = {"jump"}, // Было jumpFromGround
            at = {@At("HEAD")},
            cancellable = true
    )
    private void inject1(CallbackInfo cir) {
        if (MinecraftClient.getInstance().player != null && ((LivingEntity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            this.yaw = ((LivingEntity)(Object)this).getYaw();
            this.prevyaw = ((LivingEntity)(Object)this).getYaw();
            if (Client.instance.featureManager.getModuleByClass(Sprint.class).getState()
                    && Sprint.Mode.getCurrentMode().equals("AllDir")
                    && Sprint.acceptAllDir()) {
                this.yaw = MoveUtil.getdir();
            }

            EventOnJump event = new EventOnJump(
                    Client.instance.featureManager.getModuleByClass(Disabler.class).getState() && Disabler.Mode.getCurrentMode().equals("Matrix")
                            ? MoveUtil.getCurrMoveAngle()
                            : this.yaw
            );
            EventManager.call(event);
            if (event.isCanceled()) {
                cir.cancel();
                return;
            }

            this.yaw = event.getYaw();
            this.yaw = MoveFix.getfixedyaw(this.yaw);
            ((LivingEntity)(Object)this).setYaw(event.getYaw());
        }
    }

    @Inject(
            method = {"jump"}, // Было jumpFromGround
            at = {@At("TAIL")}
    )
    private void inject2(CallbackInfo cir) {
        if (MinecraftClient.getInstance().player != null && ((LivingEntity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            ((LivingEntity)(Object)this).setYaw(this.prevyaw);
        }
    }

    @Inject(
            method = {"isGlowing"}, // Было isCurrentlyGlowing
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onIsGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (Client.instance.featureManager.getModuleByClass(Optimizator.class).getState() && Optimizator.GlowCancel.getState()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = {"setSprinting"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void inject3(boolean sprinting, CallbackInfo cir) {
        if (MinecraftClient.getInstance().player != null && ((LivingEntity)(Object)this).getId() == MinecraftClient.getInstance().player.getId()) {
            if (this.cancelsprintevent) {
                this.cancelsprintevent = false;
                return;
            }

            EventSprint event = new EventSprint(sprinting);
            EventManager.call(event);
            if (event.isCancelled()) {
                cir.cancel();
                return;
            }

            if (Client.instance.featureManager.getModuleByClass(MoveFix.class).getState() && MoveFix.needspoofyaw && !MoveFix.lastcansprint) {
                event.setSprint(false);
            }

            if (event.isSprint() != sprinting) {
                this.cancelsprintevent = true;
                MinecraftClient.getInstance().player.setSprinting(event.isSprint());
                this.cancelsprintevent = false;
                cir.cancel();
            }
        }
    }
}