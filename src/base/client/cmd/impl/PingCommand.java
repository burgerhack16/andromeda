package base.client.cmd.impl;

import base.client.cmd.CommandAbstract;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.util.Formatting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public class PingCommand extends CommandAbstract {
    MinecraftClient mc = MinecraftClient.getInstance();

    public PingCommand() {
        super("ping", "ping", "\u00a76.ping" + Formatting.LIGHT_PURPLE + " \u00a73<nickname> | \u00a76.ping", "ping");
    }

    @Override
    public void execute(String... arguments) {
        try {
            if (arguments.length == 1) {
                ChatHelper.addChatMessage(
                    Formatting.GREEN
                        + "Your ping is: "
                        + Formatting.LIGHT_PURPLE
                        + this.mc.player.networkHandler.getPlayerListEntry(this.mc.player.getUuid()).getLatency()
                );
            } else if (arguments.length == 2) {
                PlayerListEntry pi = null;

                for (PlayerListEntry playerInfo : this.mc.player.networkHandler.getPlayerList()) {
                    if (playerInfo.getProfile().getName().toLowerCase().equals(arguments[1].toLowerCase())) {
                        pi = playerInfo;
                        break;
                    }
                }

                if (pi == null) {
                    ChatHelper.addChatMessage(Formatting.RED + "Can't find player data with nickname " + arguments[1]);
                } else {
                    ChatHelper.addChatMessage(
                        Formatting.AQUA + arguments[1] + Formatting.GREEN + " has ping: " + Formatting.LIGHT_PURPLE + pi.getLatency()
                    );
                }
            } else {
                ChatHelper.addChatMessage(this.getUsage());
            }
        } catch (Exception var5) {
            ChatHelper.addChatMessage("\u00a7cNo, no, no. Usage: " + this.getUsage());
        }
    }
}
