package base.client.cmd.impl;

import base.client.cmd.CommandAbstract;
import base.client.event.EventManager;
import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.helpers.Helper;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.utils.WorldToScreenUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector2f;

public class GpsCommand extends CommandAbstract {
    private final List<GpsCommand.GPSPoint> points = new ArrayList<>();

    public GpsCommand() {
        super("Gps", "\u0441\u0442\u0430\u0432\u0438\u0442 GPS ZOMBI \u043d\u0430 \u043a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b", ".gps", "gps");
    }

    @Override
    public void execute(String... args) {
        switch (args.length) {
            case 2:
                if (args[1].equalsIgnoreCase("clear")) {
                    this.points.removeIf(pointx -> {
                        pointx.onDelete();
                        return true;
                    });
                    ChatHelper.addChatMessage(
                        "\u0432\u0441\u0435 \u0442\u043e\u0447\u043a\u0438 gps \u0431\u044b\u043b\u0438 \u0443\u0434\u0430\u043b\u0435\u043d\u044b"
                    );
                }
                break;
            case 3:
                if (args[1].equalsIgnoreCase("remove")) {
                    this.points
                        .removeIf(
                            pointx -> {
                                if (pointx.getName().equalsIgnoreCase(args[2])) {
                                    pointx.onDelete();
                                    ChatHelper.addChatMessage(
                                        "\u0443\u0434\u0430\u043b\u0435\u043d\u0430 \u0442\u043e\u0447\u043a\u0430 \u0441 \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u0435\u043c "
                                            + pointx.getName()
                                    );
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        );
                }
            case 4:
            default:
                break;
            case 5:
                if (args[1].equalsIgnoreCase("add")) {
                    GpsCommand.GPSPoint point = new GpsCommand.GPSPoint(
                        args[2], new Vec3d(Double.parseDouble(args[3]), 1488.0, Double.parseDouble(args[4])), false
                    );
                    this.points.add(point);
                    ChatHelper.addChatMessage(
                        "\u0434\u043e\u0431\u0430\u0432\u043b\u0435\u043d\u0430 \u0442\u043e\u0447\u043a\u0430 \u0441 \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u0435\u043c "
                            + point.getName()
                    );
                }
                break;
            case 6:
                if (args[1].equalsIgnoreCase("add")) {
                    GpsCommand.GPSPoint point = new GpsCommand.GPSPoint(
                        args[2], new Vec3d(Double.parseDouble(args[3]), Double.parseDouble(args[4]), Double.parseDouble(args[5])), true
                    );
                    this.points.add(point);
                    ChatHelper.addChatMessage(
                        "\u0434\u043e\u0431\u0430\u0432\u043b\u0435\u043d\u0430 \u0442\u043e\u0447\u043a\u0430 \u0441 \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u0435\u043c "
                            + point.getName()
                    );
                }
        }
    }

    public static class GPSPoint implements Helper {
        private final String name;
        private final Vec3d pos;
        private final boolean hasY;

        public GPSPoint(String name, Vec3d pos, boolean hasY) {
            this.name = name;
            this.pos = pos;
            this.hasY = hasY;
            EventManager.register(this);
        }

        public void onDelete() {
            EventManager.unregister(this);
        }

        private Vector2f getPos() {
            Vector2f pos = WorldToScreenUtil.calculateScreenPos(this.pos);
            return pos == null ? null : new Vector2f(pos.x, this.hasY ? pos.y : (float)mc.getWindow().getFramebufferHeight() / 2.0F);
        }

        @EventTarget
        public void onRenderGui(EventRenderGui e) {
            Vector2f pos = this.getPos();
            DrawContext dc = e.dc();
            if (pos != null) {
                double xdiff = mc.player.getX() - this.pos.x;
                double zdiff = mc.player.getZ() - this.pos.z;
                double getDistance = this.hasY ? Math.sqrt(mc.player.squaredDistanceTo(this.pos)) : Math.hypot(xdiff, zdiff);
                String distanceString = (int)Math.round(getDistance) + "m";
                int sizeX = Math.max(mc.textRenderer.getWidth(distanceString), mc.textRenderer.getWidth(this.name));
                int sizeY = 20;
                int halfSizeX = sizeX / 2;
                dc.fill(
                    Math.round(pos.x - (float)halfSizeX - 2.0F),
                    Math.round(pos.y),
                    Math.round(pos.x + (float)halfSizeX + 2.0F),
                    Math.round(pos.y + (float)sizeY + 4.0F),
                    Color.black.getRGB()
                );
                dc.drawTextWithShadow(mc.textRenderer, this.name, Math.round(pos.x), Math.round(pos.y + 2.0F), -1);
                dc.drawTextWithShadow(mc.textRenderer, distanceString, Math.round(pos.x), Math.round(pos.y + 2.0F + 12.0F), -1);
            }
        }

        public String getName() {
            return this.name;
        }
    }
}
