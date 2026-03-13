package base.mixin.client;

import base.client.event.EventManager;
import base.client.event.events.impl.input.EventKeyPress;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Keyboard.class})
public abstract class KeyboardHandlerMixin {
    public KeyboardHandlerMixin() {
    }

    @Inject(
            method = {"onKey"},
            at = {@At("HEAD")}
    )
    private void injectKeyEvent(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        boolean whitelist = MinecraftClient.getInstance().currentScreen == null;
        if (whitelist) {
            if (action == 1) { // 1 = GLFW_PRESS
                EventKeyPress eventPost = new EventKeyPress(key);
                EventManager.call(eventPost);
            }
        }
    }
}