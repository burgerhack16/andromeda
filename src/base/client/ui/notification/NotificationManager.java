package base.client.ui.notification;

import base.client.helpers.Helper;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.font.TextRenderer;

public class NotificationManager implements Helper {
    public static final List<Notification> notifications = new CopyOnWriteArrayList<>();

    public NotificationManager() {
    }

    public static void publicity(String title, String content, int second, NotificationType type) {
        TextRenderer fontRenderer = mc.textRenderer;
        notifications.add(new Notification(title, content, type, second * 1000, fontRenderer));
    }
}
