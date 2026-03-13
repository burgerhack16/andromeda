package base.mixin.client;

import base.client.Client;
import base.client.feature.impl.combat.KeepSprint;
import base.client.feature.impl.combat.Reach;
import base.client.feature.impl.player.NoSlowBreak;
import base.client.helpers.utils.MoveUtil;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({PlayerEntity.class})
public abstract class PlayerMixin {
    boolean skipsprint = false;

    public PlayerMixin() {
    }

    @Redirect(
            method = {"attack"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V",
                    ordinal = 0
            )
    )
    private void redirectSetVelocity(PlayerEntity instance, Vec3d velocity) {
        if (this.skipsprint) {
            this.skipsprint = false;
        } else {
            if (Client.instance.featureManager.getModuleByClass(KeepSprint.class).getState()) {
                this.skipsprint = true;
                KeepSprint.modifysprint(false, true);
                this.skipsprint = false;
            } else {
                MoveUtil.mult2ds(0.6);
            }
        }
    }

    @Redirect(
            method = {"attack"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V",
                    ordinal = 0
            )
    )
    private void redirectSetSprinting(PlayerEntity instance, boolean elementCodec) {
        if (this.skipsprint) {
            this.skipsprint = false;
        } else {
            if (Client.instance.featureManager.getModuleByClass(KeepSprint.class).getState()) {
                this.skipsprint = true;
                KeepSprint.modifysprint(true, false);
                this.skipsprint = false;
            } else {
                this.skipsprint = true;
                MinecraftClient.getInstance().player.setSprinting(false);
                this.skipsprint = false;
            }
        }
    }

    @Redirect(
            method = {"getBlockBreakingSpeed"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isSubmergedIn(Lnet/minecraft/registry/tag/TagKey;)Z"
            )
    )
    private boolean ignoreWaterCheck(PlayerEntity instance, TagKey tagKey) {
        return instance.isSubmergedIn(FluidTags.WATER)
                && Client.instance.featureManager.getModuleByClass(NoSlowBreak.class).getState()
                && NoSlowBreak.water.isEnabled();
    }

    @Redirect(
            method = {"getBlockBreakingSpeed"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isOnGround()Z"
            )
    )
    private boolean ignoreOnGroundCheck(PlayerEntity instance) {
        return instance.isOnGround() || Client.instance.featureManager.getModuleByClass(NoSlowBreak.class).getState() && NoSlowBreak.air.isEnabled();
    }

    @ModifyReturnValue(
            method = {"getBlockInteractionRange"},
            at = {@At("RETURN")}
    )
    private double modifyBlockInteractionRange(double original) {
        return Reach.getinteractrange(original);
    }

    @ModifyReturnValue(
            method = {"getEntityInteractionRange"},
            at = {@At("RETURN")}
    )
    private double modifyEntityInteractionRange(double original) {
        return Reach.getattackrange(original);
    }
}