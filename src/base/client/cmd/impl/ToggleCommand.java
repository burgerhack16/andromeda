package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.Module;
import base.client.feature.impl.LockedModule;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import net.minecraft.util.Formatting;

public class ToggleCommand extends CommandAbstract {
    public ToggleCommand() {
        super("toggle", "toggle", "toggle | <module>", "t", "toggle");
    }

    @Override
    public void execute(String... args) {
        if (args.length == 2) {
            Module feature = Client.instance.featureManager.getModuleByPartialName(args[1]);
            if (feature == null) {
                ChatHelper.addChatMessage(Formatting.RED + args[1] + Formatting.WHITE + " not found");
                return;
            }

            if (feature instanceof LockedModule) {
                ChatHelper.addChatMessage(Formatting.RED + feature.getLabel() + Formatting.WHITE + " cannot be enabled/disabled");
                NotificationManager.publicity(
                    Formatting.RED + feature.getLabel(), Formatting.WHITE + "Cannot be enabled/disabled", 4, NotificationType.ERROR
                );
                return;
            }

            ChatHelper.addChatMessage(
                Formatting.WHITE
                    + "Module "
                    + Formatting.BLUE
                    + feature.getLabel()
                    + (feature.getState() ? Formatting.RED + " was disabled" : Formatting.GREEN + " was enabled")
            );
            feature.toggle();
        } else {
            ChatHelper.addChatMessage(this.getUsage());
        }
    }
}
