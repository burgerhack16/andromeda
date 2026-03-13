package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.render.EventCameraPosUpdate;
import base.client.feature.impl.visual.CameraNoClip;
import base.client.feature.impl.visual.PersonViewer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Inject(
            method = "clipToSpace",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onGetMaxZoom(float f, CallbackInfoReturnable<Float> cir) {
        if (Client.instance.featureManager.getModuleByClass(CameraNoClip.class).getState()) {
            cir.setReturnValue(this.shouldPV() ? PersonViewer.fovModifier.getValue() : f);
        }
    }

    @ModifyVariable(
            method = "clipToSpace",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private float modifyDist(float dist) {
        return this.shouldPV() ? PersonViewer.fovModifier.getValue() : dist;
    }

    @ModifyVariable(
            method = "setRotation",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private float modifyYaw(float yaw) {
        return this.shouldPV() ? yaw + PersonViewer.viewerYaw.getValue() : yaw;
    }

    @ModifyVariable(
            method = "setRotation",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 1
    )
    private float modifyPitch(float pitch) {
        return this.shouldPV() ? pitch + PersonViewer.viewerPitch.getValue() : pitch;
    }

    /**
     * Модифицируем позицию в методе setPos(Vec3d)
     * НЕ setPos(DDD) — там три отдельных double, а не Vec3d
     */
    @ModifyVariable(
            method = "setPos(Lnet/minecraft/util/math/Vec3d;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private Vec3d modifyPos(Vec3d pos) {
        EventCameraPosUpdate e = new EventCameraPosUpdate(pos);
        EventManager.call(e);
        return e.getPosition();
    }

    @Unique
    private boolean shouldPV() {
        return !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()
                && Client.instance.featureManager.getModuleByClass(PersonViewer.class).getState();
    }
}