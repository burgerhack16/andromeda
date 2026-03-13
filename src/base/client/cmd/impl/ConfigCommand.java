package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.settings.config.Config;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.managers.ConfigManager;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import net.minecraft.util.Formatting;

public class ConfigCommand extends CommandAbstract {
    public ConfigCommand() {
        super("config", "configurations", "\u00a76.config" + Formatting.LIGHT_PURPLE + " save | load | delete \u00a73<name>", "config", "cfg");
    }

    @Override
    public void execute(String... args) {
        try {
            if (args.length >= 2) {
                String upperCase = args[1].toUpperCase();
                if (args.length == 3) {
                    switch (upperCase) {
                        case "LOAD":
                            if (Client.instance.configManager.loadConfig(args[2])) {
                                Client.instance.configname = args[2];
                                ChatHelper.addChatMessage(
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "loaded config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "loaded config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\"",
                                    4,
                                    NotificationType.SUCCESS
                                );
                            } else {
                                ChatHelper.addChatMessage(
                                    Formatting.RED + "Failed " + Formatting.WHITE + "load config: " + Formatting.RED + "\"" + args[2] + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.RED + "Failed " + Formatting.WHITE + "load config: " + Formatting.RED + "\"" + args[2] + "\"",
                                    4,
                                    NotificationType.ERROR
                                );
                            }
                            break;
                        case "SAVE":
                            if (Client.instance.configManager.saveConfig(args[2])) {
                                Client.instance.configname = args[2];
                                ChatHelper.addChatMessage(
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "saved config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "saved config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\"",
                                    4,
                                    NotificationType.SUCCESS
                                );
                                ConfigManager.getLoadedConfigs().clear();
                                Client.instance.configManager.load();
                            } else {
                                ChatHelper.addChatMessage(
                                    Formatting.RED + "Failed " + Formatting.WHITE + "to save config: " + Formatting.RED + "\"" + args[2] + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.RED + "Failed " + Formatting.WHITE + "to save config: " + Formatting.RED + "\"" + args[2] + "\"",
                                    4,
                                    NotificationType.ERROR
                                );
                            }
                            break;
                        case "DELETE":
                            if (Client.instance.configManager.deleteConfig(args[2])) {
                                ChatHelper.addChatMessage(
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "deleted config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "deleted config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\"",
                                    4,
                                    NotificationType.SUCCESS
                                );
                            } else {
                                ChatHelper.addChatMessage(
                                    Formatting.RED
                                        + "Failed "
                                        + Formatting.WHITE
                                        + "to delete config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.RED
                                        + "Failed "
                                        + Formatting.WHITE
                                        + "to delete config: "
                                        + Formatting.RED
                                        + "\""
                                        + args[2]
                                        + "\"",
                                    4,
                                    NotificationType.ERROR
                                );
                            }
                    }
                } else if (args.length == 2) {
                    String var3 = upperCase.toLowerCase();
                    switch (var3) {
                        case "list":
                            ChatHelper.addChatMessage(Formatting.DARK_GRAY + "Configs:");

                            for (Config config : Client.instance.configManager.getContents()) {
                                ChatHelper.addChatMessage(
                                    (Client.instance.configname.equals(config.getName()) ? Formatting.GREEN : Formatting.RED) + config.getName()
                                );
                            }
                            break;
                        case "save":
                            if (Client.instance.configManager.saveConfig(Client.instance.configname)) {
                                ChatHelper.addChatMessage(
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "saved config: "
                                        + Formatting.RED
                                        + "\""
                                        + Client.instance.configname
                                        + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.GREEN
                                        + "Successfully "
                                        + Formatting.WHITE
                                        + "saved config: "
                                        + Formatting.RED
                                        + "\""
                                        + Client.instance.configname
                                        + "\"",
                                    4,
                                    NotificationType.SUCCESS
                                );
                                ConfigManager.getLoadedConfigs().clear();
                                Client.instance.configManager.load();
                            } else {
                                ChatHelper.addChatMessage(
                                    Formatting.RED
                                        + "Failed "
                                        + Formatting.WHITE
                                        + "to save config: "
                                        + Formatting.RED
                                        + "\""
                                        + Client.instance.configname
                                        + "\""
                                );
                                NotificationManager.publicity(
                                    "Config",
                                    Formatting.RED
                                        + "Failed "
                                        + Formatting.WHITE
                                        + "to save config: "
                                        + Formatting.RED
                                        + "\""
                                        + Client.instance.configname
                                        + "\"",
                                    4,
                                    NotificationType.ERROR
                                );
                            }
                            break;
                        case "reload":
                            boolean bl = Client.instance.configManager.loadConfig(Client.instance.configname);
                            if (bl) {
                                ChatHelper.addChatMessage(Formatting.GREEN + "Config successfully reloaded");
                                NotificationManager.publicity("Config", Formatting.GREEN + "Successfully reloaded", 4, NotificationType.SUCCESS);
                            } else {
                                ChatHelper.addChatMessage(Formatting.RED + "Failed to reload config");
                                NotificationManager.publicity("Config", Formatting.GREEN + "Failed to reload", 4, NotificationType.ERROR);
                            }
                    }
                }
            } else {
                ChatHelper.addChatMessage(this.getUsage());
            }
        } catch (Exception var7) {
            var7.printStackTrace();
        }
    }
}
