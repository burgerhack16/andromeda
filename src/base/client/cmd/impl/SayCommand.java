package base.client.cmd.impl;

import base.client.cmd.CommandAbstract;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.client.MinecraftClient;

public class SayCommand extends CommandAbstract {
    MinecraftClient mc = MinecraftClient.getInstance();

    public SayCommand() {
        super("Say", "displays the original message", "say | <message>", "say");
    }

    @Override
    public void execute(String... args) {
        if (args.length > 1) {
            String ss = args[1];

            for (int i = 2; i < args.length; i++) {
                ss = ss + " " + args[i];
            }

            ChatHelper.noevent = true;
            MinecraftClient.getInstance().player.networkHandler.sendChatMessage(ss);
            ChatHelper.noevent = false;
        } else {
            ChatHelper.addChatMessage(this.getUsage());
        }
    }
}
