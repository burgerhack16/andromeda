package base.mixin.client;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.impl.visual.Brightness;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({LightmapTextureManager.class})
public class LightTextureMixin {

    @Redirect(
            method = {"update"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/option/GameOptions;getGamma()Lnet/minecraft/client/option/SimpleOption;"
            )
    )
    private SimpleOption<Double> forceGamma(GameOptions instance) {
        Module nr = Client.instance.featureManager.getModuleByClass(Brightness.class);
        boolean bll = nr != null && nr.getState();
        return bll
                ? new SimpleOption<Double>(
                "options.gamma",
                SimpleOption.emptyTooltip(), // Заменили constantTooltip на emptyTooltip
                (text, value) -> net.minecraft.text.Text.literal("Gamma: 999.0"), // Упростили текст
                SimpleOption.DoubleSliderCallbacks.INSTANCE,
                999.0,
                value -> {}
        )
                : instance.getGamma();
    }
}