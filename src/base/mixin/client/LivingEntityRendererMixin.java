package base.mixin.client;

import base.client.Client;
import base.client.feature.impl.player.FreeCam;
import base.client.feature.impl.visual.ClientRotations;
import base.client.feature.impl.visual.EntityESP;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    private LivingEntity currentEntity;
    public float prevYaw = 0.0F;
    public float prevPitch = 0.0F;

    @Inject(
            method = {"updateRenderState"},
            at = {@At("HEAD")}
    )
    private void onUpdateRenderState(T livingEntity, S livingEntityRenderState, float deltaTickResidual, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player != null && livingEntity.getId() == MinecraftClient.getInstance().player.getId()) {
            if (Client.instance.featureManager.getModuleByClass(ClientRotations.class).getState()) {
                if (!Client.instance.featureManager.getModuleByClass(FreeCam.class).getState()) {
                    if (!(MinecraftClient.getInstance().currentScreen instanceof InventoryScreen)) {
                        PacketHelper.Values pc = Client.instance.packet;
                        if (ClientRotations.visualYaw.isEnabled()) {
                            float newyaw = RotationUtils.lerpAngle(deltaTickResidual, this.prevYaw, pc.LastYaw);
                            livingEntity.lastHeadYaw = newyaw;
                            livingEntity.headYaw = newyaw;
                            if (ClientRotations.bodyLockYaw.isEnabled()) {
                                livingEntity.bodyYaw = newyaw;
                            }

                            this.prevYaw = newyaw;
                        }
                    }
                }
            }
        }
    }

    @Inject(
            method = {"updateRenderState"},
            at = {@At("TAIL")}
    )
    private void onUpdateRenderStatePost(T livingEntity, S livingEntityRenderState, float deltaTickResidual, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player != null && livingEntity.getId() == MinecraftClient.getInstance().player.getId()) {
            if (Client.instance.featureManager.getModuleByClass(ClientRotations.class).getState()) {
                if (!Client.instance.featureManager.getModuleByClass(FreeCam.class).getState()) {
                    if (!(MinecraftClient.getInstance().currentScreen instanceof InventoryScreen)) {
                        if (ClientRotations.visualPitch.isEnabled()) {
                            PacketHelper.Values pc = Client.instance.packet;
                            livingEntityRenderState.pitch = pc.LastPitch;
                            if (livingEntityRenderState.flipUpsideDown) {
                                livingEntityRenderState.pitch *= -1.0F;
                            }

                            this.prevPitch = pc.LastPitch;
                        }

                        this.currentEntity = livingEntity;
                    }
                }
            }
        }
    }
}