package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.game.EventBlockBreaking;
import base.client.feature.impl.exploit.PacketFixer;
import base.client.feature.impl.player.NoSlowBreak;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class MixinMultiPlayerGameMode {
    public MixinMultiPlayerGameMode() {
    }

    @Inject(
            method = {"interactBlock"}, // Было useItemOn
            at = {@At("HEAD")},
            cancellable = true
    )
    public void modifyUseItemOn(ClientPlayerEntity localPlayer, Hand interactionHand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> cir) {
        ClientPlayerInteractionManager instance = (ClientPlayerInteractionManager)(Object)this;
        if (!MinecraftClient.getInstance().world.getWorldBorder().contains(blockHitResult.getBlockPos()) && PacketFixer.CancelMissPlacement.isEnabled()) {
            cir.setReturnValue(ActionResult.FAIL);
        }

        if (MinecraftClient.getInstance().player.getMainHandStack().getItem() instanceof BlockItem
                && PacketFixer.CancelMissPlacement.isEnabled()
                && Client.instance.featureManager.getModuleByClass(PacketFixer.class).getState()) {
            MutableObject<ActionResult> mutableObject = new MutableObject<>();
            mutableObject.setValue(instance.interactBlockInternal(localPlayer, interactionHand, blockHitResult));
            if (((ActionResult)mutableObject.getValue()).isAccepted()) {
                instance.sendSequencedPacket(MinecraftClient.getInstance().world, i -> new PlayerInteractBlockC2SPacket(interactionHand, blockHitResult, i));
                cir.setReturnValue((ActionResult)mutableObject.getValue());
            } else {
                cir.setReturnValue(ActionResult.FAIL);
            }
        }
    }

    @Inject(
            method = {"updateBlockBreakingProgress"}, // Было continueDestroyBlock
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;syncSelectedSlot()V",
                    shift = Shift.AFTER
            )}
    )
    private void onContinueDestroyBlock(BlockPos blockPos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        EventBlockBreaking eventBlockInteract = new EventBlockBreaking();
        EventManager.call(eventBlockInteract);
    }

    @Redirect(
            method = {"updateBlockBreakingProgress"}, // Было continueDestroyBlock
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;isCurrentlyBreaking(Lnet/minecraft/util/math/BlockPos;)Z"
            )
    )
    private boolean forceSameDestroyTarget(ClientPlayerInteractionManager instance, BlockPos blockPos) {
        ItemStack itemStack = MinecraftClient.getInstance().player.getMainHandStack();
        return blockPos.equals(MinecraftClient.getInstance().interactionManager.currentBreakingPos)
                && (
                ItemStack.areItemsAndComponentsEqual(itemStack, MinecraftClient.getInstance().interactionManager.selectedStack)
                        || Client.instance.featureManager.getModuleByClass(NoSlowBreak.class).getState() && NoSlowBreak.HC.isEnabled()
        );
    }
}