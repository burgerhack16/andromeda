package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.render.EventRenderWorld;
import base.client.feature.Module;
import base.client.feature.impl.visual.NoRender;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public class GameRendererMixin {
    private RenderTickCounter renderTickCounter;

    public GameRendererMixin() {
    }

    @Inject(
            method = {"render"},
            at = {@At("HEAD")}
    )
    private void setDeltaTracker(RenderTickCounter renderTickCounter, boolean elementCodec, CallbackInfo ci) {
        this.renderTickCounter = renderTickCounter;
    }

    @Inject(
            method = {"renderWorld"}, // Было renderLevel
            at = {@At("TAIL")}
    )
    private void onRenderLevelEnd(RenderTickCounter deltaTracker, CallbackInfo ci, @Local(ordinal = 2) Matrix4f matrix4f) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.multiplyPositionMatrix(matrix4f);
        EventManager.call(new EventRenderWorld(matrixStack, this.renderTickCounter));
    }

    @Inject(
            method = {"tiltViewWhenHurt"}, // Было bobHurt
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onBobHurt(MatrixStack poseStack, float partialTick, CallbackInfo ci) {
        Module nr = Client.instance.featureManager.getModuleByClass(NoRender.class);
        if (nr != null && nr.getState() && NoRender.hurt.isEnabled()) {
            ci.cancel();
        }
    }
}