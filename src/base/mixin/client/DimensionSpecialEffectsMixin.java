package base.mixin.client;

import net.minecraft.client.render.DimensionEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionEffects.class)
public abstract class DimensionSpecialEffectsMixin {

    @Inject(
            method = "shouldBrightenLighting",
            at = @At("HEAD"),
            cancellable = true
    )
    private void forceBrightLightmapAlwaysTrue(CallbackInfoReturnable<Boolean> cir) {
        // Пустой метод — ничего не делает
        // Если нужно форсить true, раскомментируй:
        // cir.setReturnValue(true);
    }
}