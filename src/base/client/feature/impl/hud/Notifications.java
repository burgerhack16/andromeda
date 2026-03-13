package base.client.feature.impl.hud;

import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.render.RectHelper;
import base.client.helpers.impl.render.ScreenHelper;
import base.client.ui.notification.Notification;
import base.client.ui.notification.NotificationManager;
import java.awt.Color;
import net.minecraft.client.util.Window;
import net.minecraft.util.Formatting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

public class Notifications extends Module {
    public static BooleanSetting state;
    NumberSetting Size = new NumberSetting("Size", 3.0F, 0.5F, 10.0F, 0.25F, () -> true);
    NumberSetting MinGap = new NumberSetting("MinGap", 200.0F, 0.0F, 1000.0F, 1.0F, () -> true);
    NumberSetting Gap = new NumberSetting("Gap", 20.0F, 0.0F, 1000.0F, 1.0F, () -> true);

    public Notifications() {
        super(
            "Notifications",
            "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u043d\u0435\u043e\u0431\u0445\u043e\u0434\u0438\u043c\u0443\u044e \u0438\u043d\u0444\u043e\u0440\u043c\u0430\u0446\u0438\u044e \u043e \u043c\u043e\u0434\u0443\u043b\u044f\u0445",
            Type.Hud
        );
        state = new BooleanSetting("Module State", true, () -> true);
        this.addSettings(new Setting[]{state, this.Size, this.MinGap, this.Gap});
    }

    @EventTarget
    private void onRenderWorld(EventRenderGui e) {
        DrawContext context = e.dc();
        TextRenderer font = mc.textRenderer;
        if (!NotificationManager.notifications.isEmpty()) {
            Window window = mc.getWindow();
            int srScaledHeight = window.getScaledHeight();
            double sc = (double)(this.Size.getValue() / (float)window.getScaleFactor());
            int scaledWidth = (int)((double)window.getScaledWidth() + 10.0 * sc);
            int y = (int)((double)srScaledHeight - 60.0 * sc);

            for (Notification notification : NotificationManager.notifications) {
                ScreenHelper screenHelper = notification.getTranslate();
                int textWidth = font.getWidth(notification.getContent());
                float gapp = Math.min(this.MinGap.getValue() - (float)((notification.getWidth() + textWidth) / 2), this.Gap.getValue());
                if (gapp < 0.0F) {
                    gapp = 0.0F;
                }

                int width = (int)((double)((float)((notification.getWidth() + textWidth) / 2) + gapp) * sc);
                if (!notification.getTimer().hasReached((float)(notification.getTime() - 100))) {
                    screenHelper.calculateCompensation((float)(scaledWidth - width), (float)y, 0.12F, 5.0F);
                } else {
                    screenHelper.calculateCompensation((float)scaledWidth, screenHelper.getY(), 0.12F, 5.0F);
                    if (notification.getTimer().getTime() > (long)(notification.getTime() + 500)) {
                        NotificationManager.notifications.remove(notification);
                    }
                }

                float translateX = screenHelper.getX();
                float translateY = screenHelper.getY();
                Matrix3x2fStack matrices = context.getMatrices();
                matrices.pushMatrix();
                matrices.scale((float)sc);
                RectHelper.drawRect(
                    context,
                    (double)translateX / sc,
                    (double)translateY / sc,
                    (double)scaledWidth / sc,
                    ((double)translateY + 28.0 * sc) / sc,
                    new Color(35, 34, 34).getRGB()
                );
                RectHelper.drawRect(
                    context,
                    (double)translateX / sc,
                    (double)translateY / sc,
                    ((double)translateX - 2.0 * sc) / sc,
                    ((double)translateY + 28.0 * sc) / sc,
                    notification.getType().getColor()
                );
                context.drawTextWithShadow(
                    font,
                    Formatting.BOLD + notification.getTitle(),
                    (int)(((double)translateX + 5.0 * sc) / sc),
                    (int)(((double)translateY + 4.0 * sc) / sc),
                    -1
                );
                context.drawTextWithShadow(
                    font,
                    notification.getContent(),
                    (int)(((double)translateX + 5.0 * sc) / sc),
                    (int)(((double)translateY + 15.0 * sc) / sc),
                    new Color(245, 245, 245).getRGB()
                );
                matrices.popMatrix();
                if (NotificationManager.notifications.size() > 1) {
                    y = (int)((double)y - 35.0 * sc);
                }
            }
        }
    }
}
