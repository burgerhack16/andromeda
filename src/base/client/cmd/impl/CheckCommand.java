package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.Module;
import base.client.feature.impl.client.CommandSettings;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ColorSetting;
import base.client.feature.settings.impl.KeyBindSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.feature.settings.impl.StringSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.utils.KeyUtil;
import java.awt.Color;
import java.util.Comparator;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.util.Formatting;

public class CheckCommand extends CommandAbstract {
    public CheckCommand() {
        super("check", "check module/settings", "\u00a76.check " + Formatting.LIGHT_PURPLE + " <Module name>", "check");
    }

    @Override
    public void execute(String... arguments) {
        try {
            String action = arguments[1].toLowerCase();
            if (action.equals("all")) {
                CopyOnWriteArrayList<Module> originalOrder = new CopyOnWriteArrayList<>(Client.instance.featureManager.getModuleList());
                Client.instance.featureManager.getModuleList().sort(Comparator.comparing(Module::getLabel));

                for (Module feature : Client.instance.featureManager.modules) {
                    String ena = feature.getState() ? Formatting.GREEN + "enabled" : Formatting.RED + "disabled";
                    String vis = feature.isVisible() ? Formatting.GREEN + "visible" : Formatting.RED + "hidden";
                    String svis = feature.isSuffixVisible() ? Formatting.GREEN + "visible" : Formatting.RED + "hidden";

                    ChatHelper.addChatMessage(Formatting.LIGHT_PURPLE + feature.getLabel() + Formatting.BLUE + " : state: " + ena);
                }

                Client.instance.featureManager.getModuleList().clear();
                Client.instance.featureManager.getModuleList().addAll(originalOrder);
            } else {
                int len = arguments.length;
                if (len < 2) {
                    ChatHelper.addChatMessage(Formatting.RED + "Not Enough Arguments");
                    return;
                }

                int currlen = 2;
                String moduleName = "";
                moduleName = moduleName + arguments[1];
                Module module = Client.instance.featureManager.getModuleByPartialName(moduleName);
                boolean findsetting = false;
                String settingName = "";
                if (currlen < len) {
                    for (int i = currlen; i < len; i++) {
                        settingName = settingName + " ";
                        settingName = settingName + arguments[i];
                        if (module.getSettingByLabelNoSpace(settingName) != null) {
                            findsetting = true;
                            break;
                        }
                    }
                }

                if (findsetting) {
                    Setting setting = module.getSettingByLabelNoSpace(settingName);
                    this.processchecksetting(setting);
                } else {
                    this.processcheckmodule(module);
                }
            }
        } catch (Exception var10) {
        }
    }

    private void processcheckmodule(Module feature) {
        String ena = feature.getState() ? Formatting.GREEN + "enabled" : Formatting.RED + "disabled";
        String vis = feature.isVisible() ? Formatting.GREEN + "visible" : Formatting.RED + "hidden";
        String svis = feature.isSuffixVisible() ? Formatting.GREEN + "visible" : Formatting.RED + "hidden";
        String fbind = feature.getBind() == 0 ? "NONE" : KeyUtil.KeyToString(feature.getBind()).toUpperCase();
        ChatHelper.addChatMessage(
            Formatting.LIGHT_PURPLE
                + feature.getLabel()
                + Formatting.WHITE
                + " | "
                + Formatting.BLUE
                + "State: "
                + ena
                + Formatting.BLUE
                + " ModuleList: "
                + vis
                + Formatting.BLUE
                + " Suffix: "
                + svis
                + Formatting.BLUE
                + " Bind: "
                + Formatting.GREEN
                + fbind
        );

        for (Setting setting : feature.getSettings()) {
            if (setting != null && (setting.isVisible() || CommandSettings.FullCheck.isEnabled())) {
                if (setting instanceof NumberSetting set) {
                    ChatHelper.addChatMessage(set.getName() + ": " + Formatting.GREEN + set.getValue());
                } else if (setting instanceof ModeSetting set) {
                    ChatHelper.addChatMessage(set.getName() + ": " + Formatting.GREEN + set.getCurrentMode());
                } else if (setting instanceof KeyBindSetting set) {
                    ChatHelper.addChatMessage(
                        set.getName() + ": " + Formatting.GREEN + (set.getKeyCode() == 0 ? "NONE" : KeyUtil.KeyToString(set.getKeyCode()).toUpperCase())
                    );
                } else if (setting instanceof StringSetting set) {
                    ChatHelper.addChatMessage(set.getName() + ": " + set.getCurrentText());
                } else if (setting instanceof BooleanSetting set) {
                    String enas = set.isEnabled() ? Formatting.GREEN + "enabled" : Formatting.RED + "disabled";
                    ChatHelper.addChatMessage(set.getName() + ": " + enas);
                } else if (setting instanceof ColorSetting set) {
                    Color awtColor = new Color(set.getColorValue(), true);
                    ChatHelper.addChatMessage(
                        set.getName()
                            + ": RGB "
                            + Formatting.DARK_RED
                            + awtColor.getRed()
                            + Formatting.RESET
                            + " | "
                            + Formatting.DARK_GREEN
                            + awtColor.getGreen()
                            + Formatting.RESET
                            + " | "
                            + Formatting.DARK_BLUE
                            + awtColor.getBlue()
                    );
                }
            }
        }
    }

    private void processchecksetting(Setting setting) {
        String vis = setting.isVisible() ? Formatting.GREEN + "Visible" : Formatting.RED + "Hidden";
        ChatHelper.addChatMessage(
            Formatting.LIGHT_PURPLE
                + setting.getName()
                + Formatting.RESET
                + " | "
                + vis
                + (setting.getDesc() != null ? Formatting.RESET + " | " + Formatting.LIGHT_PURPLE + " " + setting.getDesc() : Formatting.RESET)
        );
        if (setting instanceof NumberSetting set) {
            ChatHelper.addChatMessage(Formatting.GREEN + "Current Value: " + Formatting.GRAY + set.getValue());
            ChatHelper.addChatMessage(Formatting.GREEN + " Min - Max Value " + Formatting.GRAY + set.getMinValue() + " - " + set.getMaxValue());
            ChatHelper.addChatMessage(
                Formatting.GREEN
                    + " Default Value "
                    + Formatting.GRAY
                    + set.getDefvalue()
                    + Formatting.RESET
                    + " | "
                    + Formatting.GRAY
                    + " Increment "
                    + set.getIncrement()
            );
        } else if (setting instanceof ModeSetting set) {
            ChatHelper.addChatMessage(Formatting.GREEN + "Current Mode: " + Formatting.GRAY + set.getCurrentMode());
            ChatHelper.addChatMessage(Formatting.GREEN + "Default Mode: " + Formatting.GRAY + set.getDefMode());
            String modes = "";

            for (String mode : set.modes) {
                modes = modes + mode + ", ";
            }

            modes = modes.substring(0, modes.length() - 2);
            ChatHelper.addChatMessage(Formatting.GREEN + "All Modes: " + Formatting.GRAY + modes);
        } else if (setting instanceof KeyBindSetting set) {
            ChatHelper.addChatMessage(
                Formatting.GREEN
                    + "Binded to: "
                    + Formatting.GRAY
                    + (set.getKeyCode() == 0 ? "NONE" : KeyUtil.KeyToString(set.getKeyCode()).toUpperCase())
            );
        } else if (setting instanceof StringSetting set) {
            ChatHelper.addChatMessage(Formatting.GREEN + "Current Text: " + Formatting.GRAY + set.getCurrentText());
            ChatHelper.addChatMessage(Formatting.GREEN + "Default Text: " + Formatting.GRAY + set.getDefaultText());
        } else if (setting instanceof BooleanSetting set) {
            String enas = set.isEnabled() ? Formatting.GREEN + "Enabled" : Formatting.RED + "Disabled";
            String denas = set.isDefstate() ? Formatting.GREEN + "Enabled" : Formatting.RED + "Disabled";
            ChatHelper.addChatMessage(Formatting.GREEN + "Current State: " + enas);
            ChatHelper.addChatMessage(Formatting.GREEN + "Default State: " + denas);
        } else if (setting instanceof ColorSetting set) {
            Color awtColor = new Color(set.getColorValue(), true);
            Color dawtColor = new Color(set.getDefcolor(), true);
            ChatHelper.addChatMessage(
                Formatting.GREEN
                    + "Current Color Value(RGB): "
                    + Formatting.DARK_RED
                    + awtColor.getRed()
                    + Formatting.RESET
                    + " | "
                    + Formatting.DARK_GREEN
                    + awtColor.getGreen()
                    + Formatting.RESET
                    + " | "
                    + Formatting.DARK_BLUE
                    + awtColor.getBlue()
            );
            ChatHelper.addChatMessage(
                Formatting.GREEN
                    + "Default Color Value(RGB): "
                    + Formatting.RESET
                    + " | "
                    + Formatting.DARK_RED
                    + dawtColor.getRed()
                    + Formatting.DARK_GREEN
                    + Formatting.RESET
                    + " | "
                    + dawtColor.getGreen()
                    + Formatting.DARK_BLUE
                    + dawtColor.getBlue()
            );
        }
    }
}
