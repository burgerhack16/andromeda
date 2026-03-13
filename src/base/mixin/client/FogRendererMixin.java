package base.mixin.client;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.impl.visual.NoRender;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class FogRendererMixin {
    public FogRendererMixin() {
    }

    @Inject(
            method = "getSubmersionType",
            at = @At("RETURN"),
            cancellable = true
    )
    private void overrideSubmersionType(CallbackInfoReturnable<CameraSubmersionType> cir) {
        CameraSubmersionType fogType = cir.getReturnValue();
        Module nr = Client.instance.featureManager.getModuleByClass(NoRender.class);

        if (nr != null && nr.getState()) {
            if ((fogType == CameraSubmersionType.LAVA && NoRender.lava.isEnabled()) ||
                    (fogType == CameraSubmersionType.WATER && NoRender.water.isEnabled())) {
                cir.setReturnValue(CameraSubmersionType.NONE); // Отключаем эффект тумана
            }
        }
    }
}