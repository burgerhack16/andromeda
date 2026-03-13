package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.utils.KeyUtil;
import base.client.macro.Macro;
import net.minecraft.util.Formatting;

public class MacroCommand extends CommandAbstract {
    public MacroCommand() {
        super(
            "macros",
            "macro",
            "\u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " add \u00a73<key> /home_home | \u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " remove \u00a73<key> | \u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " clear \u00a73| \u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " list",
            "\u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " add \u00a73<key> </home_home> | \u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " remove \u00a73<key> | \u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " clear | \u00a76.macro"
                + Formatting.LIGHT_PURPLE
                + " list",
            "macro"
        );
    }

    @Override
    public void execute(String... arguments) {
        try {
            if (arguments.length > 1) {
                if (arguments[0].equals("macro")) {
                    if (arguments[1].equals("add")) {
                        StringBuilder command = new StringBuilder();

                        for (int i = 3; i < arguments.length; i++) {
                            command.append(arguments[i]).append(" ");
                        }

                        Client.instance.macroManager.addMacro(new Macro(KeyUtil.StringToKey(arguments[2].toUpperCase()).getCode(), command.toString()));
                        ChatHelper.addChatMessage(
                            Formatting.GREEN
                                + "Added macros for key"
                                + Formatting.RED
                                + " \""
                                + arguments[2].toUpperCase()
                                + Formatting.RED
                                + "\" "
                                + Formatting.WHITE
                                + "with value "
                                + Formatting.RED
                                + command
                        );
                    }

                    if (arguments[1].equals("clear")) {
                        if (Client.instance.macroManager.getMacros().isEmpty()) {
                            ChatHelper.addChatMessage(Formatting.RED + "Your macros list is empty!");
                            return;
                        }

                        Client.instance.macroManager.getMacros().clear();
                        ChatHelper.addChatMessage(Formatting.GREEN + "Your macros list " + Formatting.WHITE + " successfully cleared!");
                    }

                    if (arguments[1].equals("remove")) {
                        Client.instance.macroManager.deleteMacroByKey(KeyUtil.StringToKey(arguments[2].toUpperCase()).getCode());
                        ChatHelper.addChatMessage(
                            Formatting.GREEN
                                + "Macro "
                                + Formatting.WHITE
                                + "was deleted from key "
                                + Formatting.RED
                                + "\""
                                + arguments[2].toUpperCase()
                                + "\""
                        );
                    }

                    if (arguments[1].equals("list")) {
                        if (Client.instance.macroManager.getMacros().isEmpty()) {
                            ChatHelper.addChatMessage(Formatting.RED + "Your macros list is empty!");
                            return;
                        }

                        Client.instance
                            .macroManager
                            .getMacros()
                            .forEach(
                                macro -> ChatHelper.addChatMessage(
                                        Formatting.GREEN
                                            + "Macros list: "
                                            + Formatting.WHITE
                                            + "Macros Name: "
                                            + Formatting.RED
                                            + macro.getValue()
                                            + Formatting.WHITE
                                            + ", Macro Bind: "
                                            + Formatting.RED
                                            + KeyUtil.KeyToString(macro.getKey())
                                    )
                            );
                    }
                }
            } else {
                ChatHelper.addChatMessage(this.getUsage());
            }
        } catch (Exception var4) {
        }
    }
}
