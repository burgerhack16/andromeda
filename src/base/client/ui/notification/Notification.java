package base.client.ui.notification;

import base.client.helpers.Helper;
import base.client.helpers.impl.render.ScreenHelper;
import base.client.helpers.utils.TimerHelper;
import net.minecraft.client.util.Window;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

public class Notification implements Helper {
    private final ScreenHelper screenHelper;
    private final TextRenderer font;
    private final String title;
    private final String content;
    private final int time;
    private final NotificationType type;
    private final TimerHelper timer;

    public Notification(String title, String content, NotificationType type, int second, TextRenderer font) {
        this.title = title;
        this.content = content;
        this.time = second;
        this.type = type;
        this.timer = new TimerHelper();
        this.font = font;
        Window sr = MinecraftClient.getInstance().getWindow();
        this.screenHelper = new ScreenHelper((float)(sr.getFramebufferWidth() - this.getWidth() + this.getWidth()), (float)(sr.getFramebufferHeight() - 60));
    }

    public int getWidth() {
        return Math.max(100, Math.max(this.font.getWidth(this.title), this.font.getWidth(this.content)) + 40);
    }

    public String getTitle() {
        return this.title;
    }

    public String getContent() {
        return this.content;
    }

    public int getTime() {
        return this.time;
    }

    public NotificationType getType() {
        return this.type;
    }

    public TimerHelper getTimer() {
        return this.timer;
    }

    public ScreenHelper getTranslate() {
        return this.screenHelper;
    }
}
