package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.feature.Module;
import base.client.feature.impl.visual.NoRender;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public class GuiMixin {

    public GuiMixin() {
    }

    @Inject(
            method = {"render"},
            at = {@At("TAIL")}
    )
    public void renderHudHook(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        EventManager.call(new EventRenderGui(context, tickCounter));
    }

    // Заменил Redirect на чистый Inject для отмены рендера тыквы
    @Inject(
            method = {"renderOverlay"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void cancelPumpkinOverlay(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (texture.getPath().contains("pumpkinblur")) {
            Module nr = Client.instance.featureManager.getModuleByClass(NoRender.class);
            if (nr != null && nr.getState() && NoRender.pumpkin.isEnabled()) {
                ci.cancel(); // Отменяем рендер тыквы
            }
        }
    }
}