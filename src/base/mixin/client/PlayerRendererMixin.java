package base.mixin.client;

import net.minecraft.client.render.entity.PlayerEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public abstract class PlayerRendererMixin {

    public PlayerRendererMixin() {
    }

    @Inject(
            method = {"renderLabelIfPresent"}, // Было renderNameTag
            at = {@At("HEAD")}
    )
    private void beforeRender(CallbackInfo ci) { // Убрал static, миксины к инстанс-методам не должны быть static
    }

    @Inject(
            method = {"renderLabelIfPresent"},
            at = {@At("RETURN")}
    )
    private void afterRender(CallbackInfo ci) {
    }
}