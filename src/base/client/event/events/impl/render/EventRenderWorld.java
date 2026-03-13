package base.client.event.events.impl.render;

import base.client.event.events.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.RenderTickCounter;

public record EventRenderWorld(MatrixStack matrixStack, RenderTickCounter renderTickCounter) implements Event {
}
