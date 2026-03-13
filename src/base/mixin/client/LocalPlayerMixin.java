package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.game.EventOnSprint;
import base.client.event.events.impl.game.EventOnStopUsingItem;
import base.client.event.events.impl.motion.EventMovePreModify;
import base.client.event.events.impl.motion.EventOnSlow;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.motion.EventPushOutOfBlocks;
import base.client.event.events.impl.packet.EventSendSprintUpdatePacket;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.FastSneak;
import base.client.feature.impl.movement.NoSlow;
import base.client.feature.impl.movement.Sprint;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {ClientPlayerEntity.class},
        priority = 2000
)
public abstract class LocalPlayerMixin {
    float yaw = 0.0F;
    float pitch = 0.0F;
    double posx = 0.0;
    double posy = 0.0;
    double posz = 0.0;
    boolean onground = false;
    boolean colhor = false;
    boolean wassprint = false;
    private static final Identifier SNEAKING_SPEED_MODIFIER_ID = Identifier.ofVanilla("sneakingsp");
    private static final EntityAttributeModifier SNEAKING_SPEED_BOOST = new EntityAttributeModifier(SNEAKING_SPEED_MODIFIER_ID, 0.3F, Operation.ADD_MULTIPLIED_TOTAL);

    public LocalPlayerMixin() {
    }

    @Shadow
    public abstract boolean isUsingItem();

    @Inject(
            method = {"sendMovementPackets"}, // Было sendPosition
            at = {@At("HEAD")},
            cancellable = true
    )
    private void sendMovementPackets(CallbackInfo ci) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        this.yaw = player.getYaw();
        this.pitch = player.getPitch();
        this.posx = player.getX();
        this.posy = player.getY();
        this.posz = player.getZ();
        this.onground = player.isOnGround();
        this.colhor = player.horizontalCollision;
        EventPreMotion eventPre = new EventPreMotion(
                player.getX(),
                player.getY(),
                player.getZ(),
                player.getYaw(),
                player.getPitch(),
                player.isOnGround(),
                player.horizontalCollision
        );
        EventManager.call(eventPre);
        EventMovePreModify eventPrepost = new EventMovePreModify();
        EventManager.call(eventPrepost);
        player.setYaw(eventPre.getYaw());
        player.setPitch(eventPre.getPitch());
        player.setPosition(eventPre.getPosX(), eventPre.getPosY(), eventPre.getPosZ());
        player.setOnGround(eventPre.isOnGround());
        player.horizontalCollision = eventPre.isHorcol();
    }

    @Inject(
            at = {@At("TAIL")},
            method = {"sendMovementPackets"} // Было sendPosition
    )
    private void injectEventPostMotion(CallbackInfo info) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        player.setYaw(this.yaw);
        player.setPitch(this.pitch);
        player.setPosition(this.posx, this.posy, this.posz);
        player.setOnGround(this.onground);
        player.horizontalCollision = this.colhor;
        EventPostMotion eventPost = new EventPostMotion();
        EventManager.call(eventPost);
    }

    @Inject(
            method = {"tickMovement"},
            at = {@At("HEAD")} // Просто ставим в самое начало метода, это безопасно
    )
    private void beforeJumpableVehicleCheck(CallbackInfo ci) {
        ClientPlayerEntity player = ((ClientPlayerEntity)(Object)this);
        EventOnSprint evs = new EventOnSprint(player.isSprinting());
        EventManager.call(evs);
        player.setSprinting(evs.issprint());
    }

    @Inject(
            method = {"pushOutOfBlocks"}, // Было moveTowardsClosestSpace
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onMoveTowardsClosestSpace(double d, double e, CallbackInfo ci) {
        EventPushOutOfBlocks evs = new EventPushOutOfBlocks();
        EventManager.call(evs);
        if (evs.isCanceled()) {
            ci.cancel();
        }
    }

    @Inject(
            method = {"tickMovement"}, // Было applyInput
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onApplyInput(CallbackInfo ci) {
        ClientPlayerEntity player = ((ClientPlayerEntity)(Object)this);
        if (MinecraftClient.getInstance().cameraEntity == player && player.input.playerInput != null) {
            float f1 = KeyboardInput.getMovementMultiplier(player.input.playerInput.forward(), player.input.playerInput.backward());
            float g1 = KeyboardInput.getMovementMultiplier(player.input.playerInput.left(), player.input.playerInput.right());

            if (Client.instance.featureManager.getModuleByClass(Disabler.class).getState() && Disabler.Mode.getCurrentMode().equals("Matrix")) {
                Vec2f vec2 = new Vec2f(g1, f1).normalize().multiply(0.98F);
                if (player.isUsingItem() && player.getVehicle() == null) {
                    EventOnSlow event = new EventOnSlow(0.2F);
                    EventManager.call(event);
                    vec2 = vec2.multiply(event.mult);
                }

                if (player.shouldSlowDown()) {
                    float f = Client.instance.featureManager.getModuleByClass(FastSneak.class).getState()
                            ? FastSneak.mult.getValue()
                            : (float)player.getAttributeValue(EntityAttributes.SNEAKING_SPEED);
                    vec2 = vec2.multiply(f);
                }

                player.sidewaysSpeed = vec2.x;
                player.forwardSpeed = vec2.y;
                player.setJumping(player.input.playerInput.jump());
                player.lastRenderYaw = player.renderYaw;
                player.lastRenderPitch = player.renderPitch;
                player.renderPitch = player.renderPitch + (player.getPitch() - player.renderPitch) * 0.5F;
                player.renderYaw = player.renderYaw + (player.getYaw() - player.renderYaw) * 0.5F;
            }
        }
    }

    @Inject(
            method = {"clearActiveItem"}, // Было stopUsingItem()V
            at = {@At("HEAD")}
    )
    private void injectHelloAtStart(CallbackInfo ci) {
        EventOnStopUsingItem event = new EventOnStopUsingItem();
        EventManager.call(event);
    }

    @Inject(
            method = {"tickMovement"}, // Было aiStep
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;setSprinting(Z)V",
                    shift = Shift.BEFORE
            )}
    )
    private void beforeSprintCheck(CallbackInfo ci) {
        this.wassprint = (((ClientPlayerEntity)(Object)this)).isSprinting();
    }

    @Inject(
            method = {"tickMovement"}, // Было aiStep
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;setSprinting(Z)V",
                    shift = Shift.AFTER
            )}
    )
    private void afterSprintCheck(CallbackInfo ci) {
        if (this.wassprint) {
            ClientPlayerEntity player = ((ClientPlayerEntity)(Object)this);
            boolean nosprint = Client.instance.featureManager.getModuleByClass(Sprint.class).getState() && Sprint.Mode.getCurrentMode().equals("NoSprint");
            if (nosprint) {
                player.setSprinting(false);
            } else {
                boolean fastsneak = Client.instance.featureManager.getModuleByClass(FastSneak.class).getState() && MoveUtil.getspeed2() > 0.03;
                boolean isnoslow = Client.instance.featureManager.getModuleByClass(NoSlow.class).getState()
                        && NoSlow.AllowSprint.isEnabled()
                        && MoveUtil.getspeed2() > 0.03;
                player.setSprinting(
                        !player.isGliding()
                                && !player.hasStatusEffect(StatusEffects.BLINDNESS)
                                && !Sprint.canignoreBlind()
                                && (!player.shouldSlowDown() || fastsneak)
                                && (!player.hasPassengers() || player.getVehicle() != null && player.getVehicle().getType() == EntityType.CAMEL)
                                && (!player.isUsingItem() || isnoslow || player.hasPassengers() || player.isSubmergedInWater())
                                && Sprint.canusesprint()
                                && (
                                player.hasVehicle()
                                        || (float)player.getHungerManager().getFoodLevel() > 6.0F
                                        || Sprint.canignoreFood()
                                        || player.getAbilities().allowFlying
                        )
                                && (!player.horizontalCollision || player.collidedSoftly)
                );
            }
        }
    }

    @Inject(
            method = {"sendMovementPackets"}, // Было sendIsSprintingIfNeeded
            at = {@At("HEAD")},
            cancellable = true
    )
    public void sprintPacketEvent(CallbackInfo ci) {
        EventSendSprintUpdatePacket event = new EventSendSprintUpdatePacket();
        EventManager.call(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}