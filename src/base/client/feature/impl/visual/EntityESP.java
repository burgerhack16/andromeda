package base.client.feature.impl.visual;

import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderBlockEntities;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ColorSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.client.ClientHelper;
import base.client.helpers.impl.render.PaletteHelper;
import base.client.helpers.impl.render.render3d.RenderPresets;
import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexRendering;

public class EntityESP extends Module {
    public static ColorSetting colorEsp;
    public static BooleanSetting OnlyPlayers;
    public static BooleanSetting IncludeYourself;
    public static ModeSetting espMode;
    public static ModeSetting chamsMode;
    public static ModeSetting colorMode;

    public EntityESP() {
        super(
            "EntityESP",
            "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u0438\u0433\u0440\u043e\u043a\u043e\u0432 \u0447\u0435\u0440\u0435\u0437 \u0441\u0442\u0435\u043d\u044b",
            Type.Visuals
        );
        espMode = new ModeSetting("ESP Mode", "Box", () -> true, "Box", "2D", "Chams");
        chamsMode = new ModeSetting("Chams Mode", "Outline", () -> espMode.getCurrentMode().equals("Chams"), "Outline", "OutRender");
        colorMode = new ModeSetting(
            "Color Box Mode",
            "Custom",
            () -> espMode.currentMode.equals("Box") || espMode.currentMode.equals("2D") || espMode.currentMode.equals("Glow"),
            "Astolfo",
            "Rainbow",
            "Client",
            "Custom"
        );
        colorEsp = new ColorSetting(
            "ESP Color",
            new Color(16777215).getRGB(),
            () -> !colorMode.currentMode.equals("Client")
                    && (espMode.currentMode.equals("2D") || espMode.currentMode.equals("Box") || espMode.currentMode.equals("Glow"))
        );
        OnlyPlayers = new BooleanSetting("Only Players", true, () -> true);
        IncludeYourself = new BooleanSetting("Include Yourself", false, () -> true);
        this.addSettings(new Setting[]{espMode, chamsMode, colorMode, colorEsp, OnlyPlayers, IncludeYourself});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onRender3D(EventRenderBlockEntities e) {
        if (this.getState()) {
            int color = 0;
            String partialTickss = colorMode.currentMode;
            switch (partialTickss) {
                case "Client":
                    color = ClientHelper.getClientColor().getRGB();
                    break;
                case "Custom":
                    color = colorEsp.getColorValue();
                    break;
                case "Astolfo":
                    color = PaletteHelper.astolfo(10).getRGB();
                    break;
                case "Rainbow":
                    color = PaletteHelper.rainbow(300, 1.0F, 1.0F).getRGB();
            }

            if (espMode.currentMode.equals("Box")) {
                float partialTicks = (float)MinecraftClient.getInstance().getRenderTime();
                Color cl = new Color(color);
                MatrixStack poseStack = new MatrixStack();
                Vec3d cameraPos = e.getCamera().getPos();
                poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

                for (Entity ent : mc.world.getEntities()) {
                    if ((ent instanceof AbstractClientPlayerEntity || !OnlyPlayers.isEnabled()) && (ent != MinecraftClient.getInstance().player || IncludeYourself.isEnabled())) {
                        VertexConsumer vertexConsumer = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers().getBuffer(RenderPresets.TWLines);
                        double x = ent.lastRenderX + (ent.getX() - ent.lastRenderX) * (double)e.getPartial();
                        double y = ent.lastRenderY + (ent.getY() - ent.lastRenderY) * (double)e.getPartial();
                        double z = ent.lastRenderZ + (ent.getZ() - ent.lastRenderZ) * (double)e.getPartial();
                        Box AABB = ent.getBoundingBox();
                        Box aabb2 = new Box(
                            AABB.minX - ent.getX() + x - 0.05,
                            AABB.minY - ent.getY() + y,
                            AABB.minZ - ent.getZ() + z - 0.05,
                            AABB.maxX - ent.getX() + x + 0.05,
                            AABB.maxY - ent.getY() + y + 0.15,
                            AABB.maxZ - ent.getZ() + z + 0.05
                        );
                        poseStack.push();
                        VertexRendering.drawBox(
                            poseStack,
                            vertexConsumer,
                            aabb2,
                            (float)cl.getRed() / 255.0F,
                            (float)cl.getGreen() / 255.0F,
                            (float)cl.getBlue() / 255.0F,
                            (float)cl.getAlpha() / 255.0F
                        );
                        poseStack.pop();
                    }
                }
            }
        }
    }

    public static void test1() {
    }

    public static void test2() {
    }

    public static void test3() {
    }

    public static void test4() {
    }
}
