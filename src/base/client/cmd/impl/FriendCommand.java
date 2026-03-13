package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import net.minecraft.util.Formatting;
import net.minecraft.client.MinecraftClient;

public class FriendCommand extends CommandAbstract {
    MinecraftClient mc = MinecraftClient.getInstance();

    public FriendCommand() {
        super(
            "friend",
            "friend list",
            "\u00a76.friend"
                + Formatting.LIGHT_PURPLE
                + " add \u00a73<nickname> | \u00a76.friend"
                + Formatting.LIGHT_PURPLE
                + " del \u00a73<nickname> | \u00a76.friend"
                + Formatting.LIGHT_PURPLE
                + " list | \u00a76.friend"
                + Formatting.LIGHT_PURPLE
                + " clear",
            "friend"
        );
    }

    @Override
    public void execute(String... arguments) {
        try {
            if (arguments.length > 1) {
                if (arguments[0].equalsIgnoreCase("friend")) {
                    if (arguments[1].equalsIgnoreCase("add")) {
                        String name = arguments[2];
                        if (name.equals(MinecraftClient.getInstance().player.getName())) {
                            ChatHelper.addChatMessage(Formatting.RED + "You can't add yourself!");
                            NotificationManager.publicity("Friend Manager", "You can't add yourself!", 4, NotificationType.ERROR);
                            return;
                        }

                        if (!Client.instance.friendManager.isFriend(name)) {
                            Client.instance.friendManager.addFriend(name);
                            ChatHelper.addChatMessage(
                                "Friend " + Formatting.GREEN + name + Formatting.WHITE + " successfully added to your friend list!"
                            );
                            NotificationManager.publicity(
                                "Friend Manager",
                                "Friend " + Formatting.RED + name + Formatting.WHITE + " added to your friend list!",
                                4,
                                NotificationType.SUCCESS
                            );
                        }
                    }

                    if (arguments[1].equalsIgnoreCase("del") || arguments[1].equalsIgnoreCase("remove")) {
                        String namex = arguments[2];
                        if (Client.instance.friendManager.isFriend(namex)) {
                            Client.instance.friendManager.removeFriend(namex);
                            ChatHelper.addChatMessage("Friend " + Formatting.RED + namex + Formatting.WHITE + " deleted from your friend list!");
                            NotificationManager.publicity(
                                "Friend Manager",
                                "Friend " + Formatting.RED + namex + Formatting.WHITE + " deleted from your friend list!",
                                4,
                                NotificationType.SUCCESS
                            );
                        }
                    }

                    if (arguments[1].equalsIgnoreCase("clear")) {
                        if (Client.instance.friendManager.getFriends().isEmpty()) {
                            ChatHelper.addChatMessage(Formatting.RED + "Your friend list is empty!");
                            NotificationManager.publicity("Friend Manager", "Your friend list is empty!", 4, NotificationType.ERROR);
                            return;
                        }

                        Client.instance.friendManager.getFriends().clear();
                        ChatHelper.addChatMessage("Your " + Formatting.GREEN + "friend list " + Formatting.WHITE + "was cleared!");
                        NotificationManager.publicity(
                            "Friend Manager",
                            "Your " + Formatting.GREEN + "friend list " + Formatting.WHITE + "was cleared!",
                            4,
                            NotificationType.SUCCESS
                        );
                    }

                    if (arguments[1].equalsIgnoreCase("list")) {
                        if (Client.instance.friendManager.getFriends().isEmpty()) {
                            ChatHelper.addChatMessage(Formatting.RED + "Your friend list is empty!");
                            NotificationManager.publicity("Friend Manager", "Your friend list is empty!", 4, NotificationType.ERROR);
                            return;
                        }

                        Client.instance
                            .friendManager
                            .getFriends()
                            .forEach(friend -> ChatHelper.addChatMessage(Formatting.GREEN + "Friend list: " + Formatting.RED + friend.getName()));
                    }
                }
            } else {
                ChatHelper.addChatMessage(this.getUsage());
            }
        } catch (Exception var3) {
            ChatHelper.addChatMessage("\u00a7cNo, no, no. Usage: " + this.getUsage());
        }
    }
}
