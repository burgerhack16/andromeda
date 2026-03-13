package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.util.Formatting;
import net.minecraft.client.MinecraftClient;

public class RenameCommand extends CommandAbstract {
    MinecraftClient mc = MinecraftClient.getInstance();

    public RenameCommand() {
        super("Rename", "rename client", "rename | <name>", "rename");
    }

    @Override
    public void execute(String... args) {
        if (args.length == 2) {
            ChatHelper.addChatMessage(
                "\u041a\u043b\u0438\u0435\u043d\u0442 \u043f\u0435\u0440\u0435\u0438\u043c\u0435\u043d\u043e\u0432\u0430\u043d \u0432 "
                    + Formatting.BLUE
                    + args[1]
            );
            Client.clientName = args[1];
        } else {
            ChatHelper.addChatMessage(this.getUsage());
        }
    }
}
