package base.mixin.client;

import base.client.Client;
import net.minecraft.client.render.RenderTickCounter.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;

@Mixin(Dynamic.class)
public class TickDynamicMixin {
    @Shadow
    private float dynamicDeltaTicks;
    @Shadow
    private float tickProgress;
    @Shadow
    private long lastTimeMillis;
    @Final
    @Shadow
    private float tickTime;
    @Final
    @Shadow
    private FloatUnaryOperator targetMillisPerTick;

    @Inject(
            method = "beginRenderTick(J)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void beginRenderTickHook(long timeMillis, CallbackInfoReturnable<Integer> cir) {
        if (Client.timerspeed != 1.0F) {
            this.dynamicDeltaTicks = (float)(timeMillis - this.lastTimeMillis) / this.targetMillisPerTick.apply(this.tickTime) * Client.timerspeed;
            this.lastTimeMillis = timeMillis;
            this.tickProgress = this.tickProgress + this.dynamicDeltaTicks;
            int i = (int) this.tickProgress;
            this.tickProgress -= (float) i;
            cir.setReturnValue(i);
        }
    }
}