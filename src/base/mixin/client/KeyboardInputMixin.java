package base.mixin.client;

import base.client.event.EventManager;
import base.client.event.events.impl.input.EventMoveInput;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTick(CallbackInfo ci) {
        KeyboardInput input = (KeyboardInput)(Object)this;

        EventMoveInput event = new EventMoveInput(
                input.playerInput.forward(),
                input.playerInput.backward(),
                input.playerInput.left(),
                input.playerInput.right(),
                input.playerInput.jump(),
                input.playerInput.sneak(),
                input.playerInput.sprint()
        );
        EventManager.call(event);

        input.playerInput = new PlayerInput(
                event.isForward(),
                event.isBackward(),
                event.isLeft(),
                event.isRight(),
                event.isJump(),
                event.isSneak(),
                event.isSprint()
        );
    }
}