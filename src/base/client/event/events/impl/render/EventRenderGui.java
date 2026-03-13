package base.client.event.events.impl.render;

import base.client.event.events.Event;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public record EventRenderGui(DrawContext dc, RenderTickCounter rtc) implements Event {
}
