package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.Module;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.util.Formatting;
import net.minecraft.client.MinecraftClient;

public class HideCommand extends CommandAbstract {
    MinecraftClient mc = MinecraftClient.getInstance();

    public HideCommand() {
        super("hide", "hide", "hide | <module>", "hide");
    }

    @Override
    public void execute(String... args) {
        if (args.length == 2) {
            if (args[0].toLowerCase().equals("hide")) {
                Module feature = Client.instance.featureManager.getModuleByPartialName(args[1]);
                if (feature == null) {
                    ChatHelper.addChatMessage(Formatting.RED + args[1] + Formatting.WHITE + " not found");
                } else {
                    ChatHelper.addChatMessage(
                        Formatting.WHITE
                            + "Module "
                            + Formatting.BLUE
                            + feature.getLabel()
                            + (feature.isHidden() ? Formatting.GREEN + " is hidden" : Formatting.GREEN + " was hidden")
                    );
                    feature.setHidden(true);
                }
            }
        } else {
            ChatHelper.addChatMessage(this.getUsage());
        }
    }
}
