package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.game.EventRunGameLoop;
import base.client.event.events.impl.game.EventShutdownClient;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.game.EventTickPost;
import base.client.event.events.impl.input.EventOnMouseLeftClick;
import base.client.feature.impl.visual.EntityESP;
import base.client.helpers.impl.render.ScreenHelper;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
public abstract class MinecraftMixin {
    private long tickstarttime = 0L;

    public MinecraftMixin() {
    }

    @Inject(
        method = {"stop"},
        at = {@At("HEAD")}
    )
    private void injectStop(CallbackInfo ci) {
        EventManager.call(new EventShutdownClient());
    }

    @Inject(
            method = {"render"},
            at = {@At("HEAD")}
    )
    private void hookRunGameLoopEvent(boolean tick, CallbackInfo ci) {
        EventManager.call(new EventRunGameLoop());
        this.tickstarttime = System.nanoTime();
    }

    // Вызывается в конце каждого кадра
    @Inject(
            method = {"render"},
            at = {@At("TAIL")}
    )
    private void hookRunGameLoop(boolean tick, CallbackInfo ci) {
        ScreenHelper.frameTime = (double)(System.nanoTime() - this.tickstarttime) / 1000000.0;
    }

    @Inject(
        method = {"tick()V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void tick(CallbackInfo ci) {
        EventTick eventTick = new EventTick();
        EventManager.call(eventTick);
        if (eventTick.isCanceled()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"tick()V"},
        at = {@At("TAIL")},
        cancellable = true
    )
    private void tickp(CallbackInfo ci) {
        EventTickPost eventTick = new EventTickPost();
        EventManager.call(eventTick);
    }

    @Inject(
            method = {"handleInputEvents"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void handleclick(CallbackInfo ci) {
        EventOnMouseLeftClick eventClick = new EventOnMouseLeftClick();
        EventManager.call(eventClick);
    }

    @Inject(
        method = {"hasOutline"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onShouldEntityAppearGlowing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (this.shouldApplyChams(entity)) {
            cir.setReturnValue(true);
        }
    }

    private boolean shouldApplyChams(Entity ent) {
        return Client.instance.featureManager.getModuleByClass(EntityESP.class).getState()
            && EntityESP.espMode.getCurrentMode().equals("Chams")
            && EntityESP.chamsMode.currentMode.equals("Outline")
            && (ent instanceof AbstractClientPlayerEntity || !EntityESP.OnlyPlayers.isEnabled())
            && (ent != MinecraftClient.getInstance().player || EntityESP.IncludeYourself.isEnabled());
    }
}
