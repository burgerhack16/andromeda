package base.client.helpers.utils;

import base.client.Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.tick.TickManager;

public class TimerUtil {
    static TickManager tm = MinecraftClient.getInstance().world.getTickManager();

    public TimerUtil() {
    }

    public static void setTickRate(float tickRate) {
        Client.timerspeed = tickRate / 20.0F;
    }

    public static float getTimerspeed() {
        return Client.timerspeed;
    }

    public static void reset() {
        setTimerspeed(1.0F);
    }

    public static void setTimerspeed(double timerspeed) {
        setTimerspeed((float)timerspeed);
    }

    public static void setTimerspeed(float timerspeed) {
        if (!(timerspeed < 0.01F)) {
            Client.timerspeed = timerspeed;
        }
    }
}
