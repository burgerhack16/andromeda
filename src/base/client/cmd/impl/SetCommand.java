package base.client.cmd.impl;

import base.client.Client;
import base.client.cmd.CommandAbstract;
import base.client.feature.Module;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.KeyBindSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.feature.settings.impl.StringSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.utils.KeyUtil;
import net.minecraft.util.Formatting;

public class SetCommand extends CommandAbstract {
    public SetCommand() {
        super("set", "set", "\u00a76.set", "\u00a76.set", "set", "set");
    }

    @Override
    public void execute(String... arguments) {
        try {
            int len = arguments.length;
            if (!arguments[0].equals("set")) {
                return;
            }

            if (len < 4) {
                ChatHelper.addChatMessage(Formatting.RED + "Not Enough Arguments");
                return;
            }

            int currlen = 2;
            String moduleName = "";
            moduleName = moduleName + arguments[1];
            if (Client.instance.featureManager.getModuleByLabelNoSpace(moduleName) == null) {
                int i = 2;

                while (true) {
                    if (i < len) {
                        moduleName = moduleName + " ";
                        moduleName = moduleName + arguments[i];
                        currlen = i;
                        if (Client.instance.featureManager.getModuleByLabelNoSpace(moduleName) == null) {
                            i++;
                            continue;
                        }
                    }

                    currlen++;
                    break;
                }
            }

            if (Client.instance.featureManager.getModuleByLabelNoSpace(moduleName) == null) {
                ChatHelper.addChatMessage(Formatting.RED + "Module not found");
                return;
            }

            Module module = Client.instance.featureManager.getModuleByLabelNoSpace(moduleName);
            String settingName = "";
            int deltal = len - currlen;
            if (deltal < 2) {
                ChatHelper.addChatMessage(Formatting.RED + "Not Enough Arguments");
                return;
            }

            deltal--;
            settingName = settingName + arguments[currlen];
            currlen++;
            if (module.getSettingByLabelNoSpace(settingName) == null) {
                for (int i = currlen; i < len; i++) {
                    settingName = settingName + " ";
                    settingName = settingName + arguments[i];
                    currlen = i;
                    if (module.getSettingByLabelNoSpace(settingName) != null) {
                        break;
                    }
                }

                currlen++;
            }

            if (module.getSettingByLabelNoSpace(settingName) == null) {
                ChatHelper.addChatMessage(Formatting.RED + "Setting not found");
                return;
            }

            Setting setting = module.getSettingByLabelNoSpace(settingName);
            String value = "";
            if (deltal < 1) {
                ChatHelper.addChatMessage(Formatting.RED + "Not Enough Arguments");
                return;
            }

            deltal--;
            value = value + arguments[currlen];
            currlen++;
            deltal = len - currlen;
            if (value.length() < 1) {
                ChatHelper.addChatMessage(Formatting.RED + "Not Enough Arguments");
                return;
            }

            if (setting instanceof BooleanSetting) {
                String lc = value.toLowerCase();
                if (lc.equals("1")
                    || lc.equals("true")
                    || lc.equals("\u0434\u0430")
                    || lc.equals("\u0432\u043a\u043b")
                    || lc.equals("activate")
                    || lc.equals("yes")
                    || lc.equals("enable")
                    || lc.equals("enabled")
                    || lc.equals("on")) {
                    ChatHelper.addChatMessage(Formatting.GREEN + "Set " + setting.getName() + " to true");
                    ((BooleanSetting)setting).setBoolValue(true);
                } else if (lc.equals("0")
                    || lc.equals("false")
                    || lc.equals("\u043d\u0435\u0442")
                    || lc.equals("\u0432\u044b\u043a\u043b")
                    || lc.equals("diactivate")
                    || lc.equals("no")
                    || lc.equals("disable")
                    || lc.equals("disabled")
                    || lc.equals("on")) {
                    ChatHelper.addChatMessage(Formatting.GREEN + "Set " + setting.getName() + " to false");
                    ((BooleanSetting)setting).setBoolValue(false);
                }
            }

            if (setting instanceof NumberSetting) {
                value = value.replaceAll("[^-0123456789., ]", "");
                if (value.length() < 1) {
                    ChatHelper.addChatMessage(Formatting.RED + "Not Enough Arguments");
                    return;
                }

                Float newvalf = parsefl(value, ((NumberSetting)setting).getValue());
                ChatHelper.addChatMessage(Formatting.GREEN + "Set " + setting.getName() + " to " + newvalf);
                ((NumberSetting)setting).setValueNumber(newvalf);
            }

            if (setting instanceof ModeSetting) {
                String lc = value.toLowerCase();
                ModeSetting mset = (ModeSetting)setting;
                String smode = mset.exsistpredmode(lc);
                if (smode == null || smode.length() <= 0) {
                    ChatHelper.addChatMessage(Formatting.RED + "Mode not found");
                    return;
                }

                ChatHelper.addChatMessage(Formatting.GREEN + "Set " + setting.getName() + " to " + smode);
                ((ModeSetting)setting).currentMode = smode;
            }

            if (setting instanceof KeyBindSetting kset) {
                String lc = value.toLowerCase();
                if (lc.equalsIgnoreCase("remove")) {
                    kset.setKeyCode(0);
                    ChatHelper.addChatMessage(Formatting.GREEN + "Bind " + setting.getName() + " removed");
                    return;
                }

                kset.setKeyCode(KeyUtil.StringToKey(lc).getCode());
                ChatHelper.addChatMessage(Formatting.GREEN + "Bind " + setting.getName() + " to " + lc);
            }

            if (setting instanceof StringSetting sset) {
                for (int ix = currlen; ix < len; ix++) {
                    value = value + " ";
                    value = value + arguments[currlen];
                }

                sset.setCurrentText(value);
                ChatHelper.addChatMessage(Formatting.GREEN + "Set " + setting.getName() + " to " + value);
            }
        } catch (Exception var13) {
        }
    }

    public static float parsefl(String input, Float oldnum) {
        if (input != null && !input.trim().isEmpty()) {
            String trimmed = input.trim();
            if (!trimmed.matches("-?\\d+(\\.\\d+)?")) {
                return oldnum;
            } else {
                try {
                    return Float.parseFloat(trimmed);
                } catch (NumberFormatException var4) {
                    return oldnum;
                }
            }
        } else {
            return oldnum;
        }
    }
}
