package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.Module;
import base.client.feature.impl.LockedModule;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.utils.KeyUtil;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import net.minecraft.util.Formatting;

public class BindCommand extends CommandAbstract {
    public BindCommand() {
        super(
            "bind",
            "bind",
            "\u00a76.bind"
                + Formatting.LIGHT_PURPLE
                + " add \u00a73<name> \u00a73<key> | \u00a76.bind "
                + Formatting.LIGHT_PURPLE
                + "remove \u00a73<name> \u00a73<key>",
            "\u00a76.bind"
                + Formatting.LIGHT_PURPLE
                + " add \u00a73<name> \u00a73<key> | \u00a76.bind"
                + Formatting.LIGHT_PURPLE
                + "remove \u00a73<name> <key> | \u00a76.bind"
                + Formatting.LIGHT_PURPLE
                + "clear",
            "bind",
            "b"
        );
    }

    @Override
    public void execute(String... arguments) {
        try {
            if (arguments.length == 4) {
                String moduleName = arguments[2];
                String bind = arguments[3].toUpperCase();
                Module feature = Client.instance.featureManager.getModuleByPartialName(moduleName);
                if (feature == null) {
                    ChatHelper.addChatMessage(Formatting.WHITE + "Module " + Formatting.RED + arguments[2] + Formatting.WHITE + " is undefined");
                    return;
                }

                if (feature instanceof LockedModule) {
                    ChatHelper.addChatMessage(Formatting.RED + feature.getLabel() + Formatting.WHITE + " keybind cannot be edited");
                    NotificationManager.publicity(
                        "Bind Manager",
                        Formatting.RED + feature.getLabel() + Formatting.WHITE + " keybind cannot be edited",
                        4,
                        NotificationType.ERROR
                    );
                    return;
                }

                String var5 = arguments[1].toLowerCase();
                switch (var5) {
                    case "add":
                        feature.setBind(KeyUtil.StringToKey(bind).getCode());
                        ChatHelper.addChatMessage(
                            Formatting.GREEN
                                + feature.getLabel()
                                + Formatting.WHITE
                                + " keybind was set on key "
                                + Formatting.RED
                                + "\""
                                + bind
                                + "\""
                        );
                        NotificationManager.publicity(
                            "Bind Manager",
                            Formatting.GREEN + feature.getLabel() + Formatting.WHITE + " was set on key " + Formatting.RED + "\"" + bind + "\"",
                            4,
                            NotificationType.SUCCESS
                        );
                        break;
                    case "remove":
                    case "clear":
                        feature.setBind(0);
                        ChatHelper.addChatMessage(Formatting.GREEN + feature.getLabel() + Formatting.WHITE + " keybind was cleared");
                        NotificationManager.publicity(
                            "Bind Manager",
                            Formatting.GREEN
                                + feature.getLabel()
                                + Formatting.WHITE
                                + " bind was deleted from key "
                                + Formatting.RED
                                + "\""
                                + bind
                                + "\"",
                            4,
                            NotificationType.SUCCESS
                        );
                }
            } else if (arguments.length == 3) {
                if (arguments[1].equals("clear") && arguments[2].equals("all")) {
                    for (Module module : Client.instance.featureManager.modules) {
                        module.setBind(0);
                    }

                    ChatHelper.addChatMessage(Formatting.GREEN + "All keybinds cleared");
                    return;
                }

                String moduleNamex = arguments[1];
                String bindx = arguments[2].toUpperCase();
                Module featurex = Client.instance.featureManager.getModuleByPartialName(moduleNamex);
                if (featurex == null) {
                    ChatHelper.addChatMessage(Formatting.WHITE + "Module " + Formatting.RED + arguments[1] + Formatting.WHITE + " is undefined");
                    return;
                }

                if (featurex instanceof LockedModule) {
                    ChatHelper.addChatMessage(Formatting.RED + featurex.getLabel() + Formatting.WHITE + " keybind cannot be edited");
                    NotificationManager.publicity(
                        "Bind Manager",
                        Formatting.RED + featurex.getLabel() + Formatting.WHITE + " keybind cannot be edited",
                        4,
                        NotificationType.ERROR
                    );
                    return;
                }

                String var16 = arguments[2].toLowerCase();
                switch (var16) {
                    case "remove":
                    case "clear":
                        featurex.setBind(0);
                        ChatHelper.addChatMessage(Formatting.GREEN + featurex.getLabel() + Formatting.WHITE + " keybind was cleared");
                        NotificationManager.publicity(
                            "Bind Manager",
                            Formatting.GREEN
                                + featurex.getLabel()
                                + Formatting.WHITE
                                + " bind was deleted from key "
                                + Formatting.RED
                                + "\""
                                + bindx
                                + "\"",
                            4,
                            NotificationType.SUCCESS
                        );
                        return;
                    default:
                        featurex.setBind(KeyUtil.StringToKey(bindx).getCode());
                        ChatHelper.addChatMessage(
                            Formatting.GREEN
                                + featurex.getLabel()
                                + Formatting.WHITE
                                + " keybind was set on key "
                                + Formatting.RED
                                + "\""
                                + bindx
                                + "\""
                        );
                        NotificationManager.publicity(
                            "Bind Manager",
                            Formatting.GREEN + featurex.getLabel() + Formatting.WHITE + " was set on key " + Formatting.RED + "\"" + bindx + "\"",
                            4,
                            NotificationType.SUCCESS
                        );
                }
            } else if (arguments.length == 2) {
                if (arguments[1].equals("clearall")) {
                    for (Module module : Client.instance.featureManager.modules) {
                        module.setBind(0);
                    }

                    ChatHelper.addChatMessage(Formatting.GREEN + "All keybinds cleared");
                } else {
                    Module featurexx = Client.instance.featureManager.getModuleByLabel(arguments[1]);
                    featurexx.setBind(0);
                    ChatHelper.addChatMessage(Formatting.GREEN + featurexx.getLabel() + Formatting.WHITE + " keybind was cleared");
                }
            } else {
                ChatHelper.addChatMessage(this.getUsage());
            }
        } catch (Exception var7) {
        }
    }
}
