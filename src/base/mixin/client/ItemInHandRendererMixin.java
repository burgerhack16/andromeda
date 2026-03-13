package base.mixin.client;

import base.client.Client;
import base.client.feature.impl.combat.Animations;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.helpers.Helper;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Shadow
    private float lastEquipProgressMainHand;

    @Shadow
    private float equipProgressMainHand;

    @Shadow
    public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext renderMode, MatrixStack matrices, VertexConsumerProvider vertexConsumer, int light);

    @Shadow
    protected abstract void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress);

    /**
     * Инжектимся в renderFirstPersonItem - там есть player, item, и вся логика рендеринга предметов
     *
     * Сигнатура метода в 1.21.7:
     * private void renderFirstPersonItem(AbstractClientPlayerEntity player, float tickProgress, float pitch,
     *                                     Hand hand, float swingProgress, ItemStack item, float equipProgress,
     *                                     MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light)
     */
    @Inject(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
                    ordinal = 2  // Третий вызов applyEquipOffset - это case BLOCK
            ),
            cancellable = true
    )
    private void onBlockAnimation(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        // Проверяем что это блокирование и НЕ щит
        if (item.getUseAction() != UseAction.BLOCK || item.getItem() instanceof ShieldItem) {
            return;
        }

        // Проверяем что модуль включён и все условия соблюдены
        if (!shouldApplyCustomAnimation(item)) {
            return;
        }

        boolean isRightHand = (hand == Hand.MAIN_HAND) == (player.getMainArm() == Arm.RIGHT);
        Arm arm = isRightHand ? Arm.RIGHT : Arm.LEFT;
        int side = isRightHand ? 1 : -1;

        HeldItemRenderer instance = (HeldItemRenderer)(Object)this;

        // Применяем кастомную анимацию
        Animations.generateswing(
                instance,
                equipProgress,
                swingProgress,
                matrices,
                side,
                arm,
                tickProgress,
                this.lastEquipProgressMainHand,
                this.equipProgressMainHand,
                isRightHand
        );

        // Рендерим предмет
        this.renderItem(
                player,
                item,
                isRightHand ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                matrices,
                vertexConsumers,
                light
        );

        matrices.pop();
        ci.cancel();
    }

    @Unique
    private boolean shouldApplyCustomAnimation(ItemStack item) {
        Animations animModule = (Animations) Client.instance.featureManager.getModuleByClass(Animations.class);

        if (!animModule.getState() || !Animations.animation.isEnabled()) {
            return false;
        }

        // Проверка на необходимость таргета
        if (Animations.needtarget.isEnabled()) {
            KillAuraNew killAura = (KillAuraNew) Client.instance.featureManager.getModuleByClass(KillAuraNew.class);
            if (!killAura.getState()
                    || KillAuraNew.lasttarget == null
                    || MinecraftClient.getInstance().player == null
                    || MinecraftClient.getInstance().player.distanceTo(KillAuraNew.lasttarget) > KillAuraNew.range.getValue()) {
                return false;
            }
        }

        // Проверка на "только мечи"
        if (Animations.onlysword.isEnabled()) {
            if (Helper.mc.player == null || !Helper.mc.player.getMainHandStack().isIn(ItemTags.SWORDS)) {
                return false;
            }
        }

        return true;
    }

    @Inject(
            method = "applyEquipOffset",
            at = @At("TAIL")
    )
    private void onApplyEquipOffset(MatrixStack poseStack, Arm humanoidArm, float equipProgress, CallbackInfo ci) {
        Animations animModule = (Animations) Client.instance.featureManager.getModuleByClass(Animations.class);

        if (animModule.getState()) {
            if (Animations.smallItem.isEnabled()) {
                poseStack.scale(0.7F, 0.7F, 0.7F);
            } else if (Animations.swordAnim.currentMode.equals("Custom")) {
                float scale = Animations.scale.getValue();
                poseStack.scale(scale, scale, scale);
            }
        }
    }
}