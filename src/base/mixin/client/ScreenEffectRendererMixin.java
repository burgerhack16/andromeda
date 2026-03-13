package base.mixin.client;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.impl.visual.NoRender;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class ScreenEffectRendererMixin {

    // renderUnderwaterOverlay ИМЕЕТ MinecraftClient как первый параметр
    @Inject(
            method = "renderUnderwaterOverlay",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void skipRenderWater(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        Module nr = Client.instance.featureManager.getModuleByClass(NoRender.class);
        if (nr != null && nr.getState() && NoRender.water.isEnabled()) {
            ci.cancel();
        }
    }

    // renderFireOverlay НЕ ИМЕЕТ MinecraftClient
    @Inject(
            method = "renderFireOverlay",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void skipRenderFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        Module nr = Client.instance.featureManager.getModuleByClass(NoRender.class);
        if (nr != null && nr.getState() && NoRender.fire.isEnabled()) {
            ci.cancel();
        }
    }
}