package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.render.EventRender3D;
import base.client.feature.impl.visual.EntityESP;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.ObjectAllocator;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class LevelRendererMixin {

    @Inject(
            method = "render",
            at = @At("RETURN")
    )
    private void onRenderLevelLast(
            ObjectAllocator allocator,
            RenderTickCounter tickCounter,
            boolean renderBlockOutline,
            Camera camera,
            Matrix4f positionMatrix,
            Matrix4f projectionMatrix,
            GpuBufferSlice fog,
            Vector4f fogColor,
            boolean shouldRenderSky,
            CallbackInfo ci
    ) {
        EventRender3D event = new EventRender3D(camera, tickCounter.getTickProgress(true), positionMatrix, projectionMatrix, null);
        EventManager.call(event);
    }

    @Inject(
            method = "renderEntity",
            at = @At("HEAD")
    )
    private void onRenderEntityHead(
            Entity entity, double d, double e, double f, float g, MatrixStack poseStack, VertexConsumerProvider multiBufferSource, CallbackInfo ci
    ) {
        if (this.shouldApplyChams(entity)) {
            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, -1000000.0F);
            GL11.glDisable(2884);
        }
    }

    @Inject(
            method = "renderEntity",
            at = @At("RETURN")
    )
    private void onRenderEntityReturn(
            Entity entity, double d, double e, double f, float g, MatrixStack poseStack, VertexConsumerProvider multiBufferSource, CallbackInfo ci
    ) {
        if (this.shouldApplyChams(entity)) {
            GL11.glEnable(2884);
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glDisable(32823);
        }
    }

    @Unique
    private boolean shouldApplyChams(Entity ent) {
        return Client.instance.featureManager.getModuleByClass(EntityESP.class).getState()
                && EntityESP.espMode.getCurrentMode().equals("Chams")
                && EntityESP.chamsMode.currentMode.equals("OutRender")
                && (ent instanceof AbstractClientPlayerEntity || !EntityESP.OnlyPlayers.isEnabled())
                && (ent != MinecraftClient.getInstance().player || EntityESP.IncludeYourself.isEnabled());
    }
}