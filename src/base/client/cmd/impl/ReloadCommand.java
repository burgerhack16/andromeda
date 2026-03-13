package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.Module;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ColorSetting;
import base.client.feature.settings.impl.KeyBindSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.feature.settings.impl.StringSetting;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.util.Formatting;

public class ReloadCommand extends CommandAbstract {
    public ReloadCommand() {
        super("reload", "reload module settings", "\u00a76.reload " + Formatting.LIGHT_PURPLE + " <Module name>", "reload");
    }

    @Override
    public void execute(String... arguments) {
        try {
            if (arguments.length == 2) {
                String action = arguments[1].toLowerCase();
                if (action.equals("all")) {
                    for (Module module : Client.instance.featureManager.modules) {
                        for (Setting setting : module.getSettings()) {
                            if (setting instanceof NumberSetting set) {
                                set.setValueNumber(set.getDefvalue());
                            } else if (setting instanceof ModeSetting set) {
                                set.currentMode = set.defMode;
                            } else if (setting instanceof KeyBindSetting set) {
                                set.setKeyCode(0);
                            } else if (setting instanceof StringSetting set) {
                                set.currentText = set.getDefaultText();
                            } else if (setting instanceof BooleanSetting set) {
                                set.setState(set.isDefstate());
                            } else if (setting instanceof ColorSetting set) {
                                set.setColorValue(set.getDefcolor());
                            }
                        }

                        if (module.getState()) {
                            module.toggle();
                        }

                        module.setVisible(true);
                        module.setSuffixVisible(true);
                    }

                    ChatHelper.addChatMessage(Formatting.GREEN + "All modules reloaded");
                } else {
                    Module feature = Client.instance.featureManager.getModuleByPartialName(action);
                    if (feature == null) {
                        ChatHelper.addChatMessage(
                            Formatting.WHITE + "Module " + Formatting.RED + arguments[2] + Formatting.WHITE + " is undefined"
                        );
                        return;
                    }

                    for (Setting settingx : feature.getSettings()) {
                        if (settingx instanceof NumberSetting set) {
                            set.setValueNumber(set.getDefvalue());
                        } else if (settingx instanceof ModeSetting set) {
                            set.currentMode = set.defMode;
                        } else if (settingx instanceof KeyBindSetting set) {
                            set.setKeyCode(0);
                        } else if (settingx instanceof StringSetting set) {
                            set.currentText = set.getDefaultText();
                        } else if (settingx instanceof BooleanSetting set) {
                            set.setState(set.isDefstate());
                        } else if (settingx instanceof ColorSetting set) {
                            set.setColorValue(set.getDefcolor());
                        }
                    }

                    if (feature.getState()) {
                        feature.toggle();
                    }

                    feature.setVisible(true);
                    feature.setSuffixVisible(true);
                    ChatHelper.addChatMessage(
                        Formatting.WHITE + "Module " + Formatting.LIGHT_PURPLE + feature.getLabel() + " " + Formatting.GREEN + "successfully reloaded"
                    );
                }
            }
        } catch (Exception var8) {
        }
    }
}
