package base.client.helpers.impl.render.render3d;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.OptionalDouble;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderPhase.LineWidth;

public class RenderPresets {
    public static Snippet TWLINES_SNIPPET;
    public static RenderPipeline TWLINES;
    public static RenderLayer TWLines;

    public RenderPresets() {
    }

    public static void init() {
        TWLINES_SNIPPET = RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_PROJECTION_FOG_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
            .withVertexShader("core/rendertype_lines")
            .withFragmentShader("core/rendertype_lines")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_COLOR_NORMAL, DrawMode.LINES)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .buildSnippet();
        TWLINES = RenderPipelines.register(RenderPipeline.builder(new Snippet[]{TWLINES_SNIPPET}).withLocation("pipeline/lines").build());
        TWLines = RenderLayer.of(
            "thlines",
            15360000,
            TWLINES,
            MultiPhaseParameters.builder()
                .lineWidth(new LineWidth(OptionalDouble.empty()))
                .layering(RenderPhase.VIEW_OFFSET_Z_LAYERING)
                .target(RenderPhase.ITEM_ENTITY_TARGET)
                .build(false)
        );
    }
}
