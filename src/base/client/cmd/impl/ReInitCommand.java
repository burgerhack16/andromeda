package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.client.MinecraftClient;

public class ReInitCommand extends CommandAbstract {
    MinecraftClient mc = MinecraftClient.getInstance();

    public ReInitCommand() {
        super(
            "ReInit",
            "\u041f\u0435\u0440\u0435\u0437\u0430\u0433\u0440\u0443\u0436\u0430\u0435\u0442 \u043c\u043e\u0434\u0443\u043b\u0438 \u0432 \u0447\u0438\u0442\u0435",
            ".reinit",
            "ri",
            "reinit"
        );
    }

    @Override
    public void execute(String... args) {
        if (args.length <= 1) {
            Client.instance.featureManager.initModules();
            Client.instance.configManager.loadConfig(Client.instance.configname);
            ChatHelper.addChatMessage("Modules reloaded");
        }
    }
}
