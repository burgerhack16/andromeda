package base.client.helpers;

import base.client.Client;
import base.client.helpers.impl.packet.PacketHelper;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;

public interface Helper {
    PacketHelper.Values pc = Client.instance.packet;
    MinecraftClient mc = MinecraftClient.getInstance();
    Random random = new Random();
    InGameHud gui = new InGameHud(mc);
}
