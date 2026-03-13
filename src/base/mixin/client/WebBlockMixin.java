package base.mixin.client;

import base.client.helpers.utils.MoveUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CobwebBlock.class)
public abstract class WebBlockMixin {

    @Inject(
            method = "onEntityCollision",
            at = @At("TAIL")
    )
    private void onEntityInside(
            BlockState state,
            World world,
            BlockPos pos,
            Entity entity,
            EntityCollisionHandler collisionHandler, // <-- добавь этот параметр
            CallbackInfo ci
    ) {
        MoveUtil.lastInWeb = true;
    }
}