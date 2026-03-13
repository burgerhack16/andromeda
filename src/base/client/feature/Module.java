package base.client.feature;

import base.client.Client;
import base.client.event.EventManager;
import base.client.feature.impl.Type;
import base.client.feature.impl.client.ClientSounds;
import base.client.feature.impl.hud.Notifications;
import base.client.feature.settings.Configurable;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ColorSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.Helper;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import com.google.gson.JsonObject;

public class Module extends Configurable implements Helper {
    public boolean enablable = true;
    public Type type;
    public boolean state;
    private String label;
    private String suffix;
    private int bind;
    private int defbind;
    private String desc;
    private BooleanSetting hidemodule = new BooleanSetting("Hide Module", false, () -> true);
    private BooleanSetting hidesuffix = new BooleanSetting("Hide Suffix", false, () -> true);
    private BooleanSetting triggerclientsound = new BooleanSetting("Trigger ClientSound", true, () -> true);
    private BooleanSetting triggernotifications = new BooleanSetting("Trigger Notifications", true, () -> true);

    public Module() {
    }

    public Module(String label, String desc, Type type) {
        this.label = label;
        this.desc = desc;
        this.type = type;
        this.bind = 0;
        this.defbind = 0;
        this.addSettings(new Setting[]{this.hidemodule});
        this.addSettings(new Setting[]{this.hidesuffix});
        this.addSettings(new Setting[]{this.triggerclientsound});
        this.addSettings(new Setting[]{this.triggernotifications});
        this.state = false;
    }

    public Module(String label, String desc, Type type, int startbind) {
        this.label = label;
        this.desc = desc;
        this.type = type;
        this.bind = startbind;
        this.defbind = startbind;
        this.addSettings(new Setting[]{this.hidemodule});
        this.addSettings(new Setting[]{this.hidesuffix});
        this.addSettings(new Setting[]{this.triggerclientsound});
        this.addSettings(new Setting[]{this.triggernotifications});
        this.enablable = true;
        this.state = false;
    }

    public void clear() {
        for (Setting set : this.getSettings()) {
            if (this.getSettings() != null) {
                if (set instanceof BooleanSetting bs) {
                    bs.setBoolValue(bs.isDefstate());
                } else if (set instanceof ModeSetting ms) {
                    ms.setListMode(ms.getDefMode());
                } else if (set instanceof NumberSetting ns) {
                    ns.setValueNumber(ns.getDefvalue());
                } else if (set instanceof ColorSetting cs) {
                    cs.setColorValue(cs.getDefcolor());
                }
            }
        }

        this.setState(false);
        this.setBind(this.defbind);
        this.setVisible(true);
        this.setSuffixVisible(true);
    }

    public JsonObject save() {
        JsonObject object = new JsonObject();
        object.addProperty("state", this.getState());
        object.addProperty("keyIndex", this.getBind());
        JsonObject propertiesObject = new JsonObject();

        for (Setting set : this.getSettings()) {
            if (this.getSettings() != null) {
                if (set instanceof BooleanSetting) {
                    propertiesObject.addProperty(set.getName(), ((BooleanSetting)set).isEnabled());
                } else if (set instanceof ModeSetting) {
                    propertiesObject.addProperty(set.getName(), ((ModeSetting)set).getCurrentMode());
                } else if (set instanceof NumberSetting) {
                    propertiesObject.addProperty(set.getName(), ((NumberSetting)set).getValue());
                } else if (set instanceof ColorSetting) {
                    propertiesObject.addProperty(set.getName(), ((ColorSetting)set).getColorValue());
                }
            }

            object.add("Settings", propertiesObject);
        }

        return object;
    }

    public void load(JsonObject object) {
        if (object != null) {
            if (object.has("state")) {
                this.setState(object.get("state").getAsBoolean());
            }

            if (object.has("keyIndex")) {
                this.setBind(object.get("keyIndex").getAsInt());
            }

            for (Setting set : this.getSettings()) {
                JsonObject propertiesObject = object.getAsJsonObject("Settings");
                if (set != null && propertiesObject != null && propertiesObject.has(set.getName())) {
                    if (set instanceof BooleanSetting) {
                        ((BooleanSetting)set).setBoolValue(propertiesObject.get(set.getName()).getAsBoolean());
                    } else if (set instanceof ModeSetting) {
                        ((ModeSetting)set).setListMode(propertiesObject.get(set.getName()).getAsString());
                    } else if (set instanceof NumberSetting) {
                        ((NumberSetting)set).setValueNumber(propertiesObject.get(set.getName()).getAsFloat());
                    } else if (set instanceof ColorSetting) {
                        ((ColorSetting)set).setColorValue(propertiesObject.get(set.getName()).getAsInt());
                    }
                }
            }
        }
    }

    public Setting getSettingByLabelNoSpace(String name) {
        String nname = name.replaceAll(" ", "").toLowerCase();
        if (nname.length() < 1) {
            return null;
        } else {
            for (Setting setting : this.getSettings()) {
                if (setting != null && setting.getName().length() >= 1 && setting.getName().replaceAll(" ", "").toLowerCase().equals(nname)) {
                    return setting;
                }
            }

            return null;
        }
    }

    public Setting getSettingByLabel(String name) {
        for (Setting setting : this.getSettings()) {
            if (setting.getName().toLowerCase().equals(name.toLowerCase())) {
                return setting;
            }
        }

        return null;
    }

    public String getSuffix() {
        return this.suffix == null ? this.label : this.suffix;
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix;
        this.suffix = this.getLabel() + " - " + suffix;
    }

    public boolean isVisible() {
        return !this.hidemodule.isEnabled();
    }

    public void setVisible(boolean visible) {
        this.hidemodule.setBoolValue(false);
    }

    public boolean isHidden() {
        return this.hidemodule.isEnabled();
    }

    public void setHidden(boolean visible) {
        this.hidemodule.setBoolValue(true);
    }

    public boolean isSuffixVisible() {
        return !this.hidesuffix.isEnabled();
    }

    public void setSuffixVisible(boolean visible) {
        this.hidesuffix.setBoolValue(false);
    }

    public boolean isSuffixHidden() {
        return this.hidesuffix.isEnabled();
    }

    public void setSuffixHidden(boolean visible) {
        this.hidesuffix.setBoolValue(true);
    }

    public String getLabel() {
        return this.label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getBind() {
        return this.bind;
    }

    public void setBind(int bind) {
        this.bind = bind;
    }

    public Type getType() {
        return this.type;
    }

    public void onEnable() {
        EventManager.register(this);
        if (Client.instance.featureManager.getModuleByClass(ClientSounds.class).getState() && this.triggerclientsound.isEnabled()) {
            Client.instance.soundManager.playEnable();
        }

        if (!this.getLabel().contains("ClickGui")
            && !this.getLabel().contains("Client Font")
            && !this.getLabel().contains("Notifications")
            && Notifications.state.isEnabled()
            && this.triggernotifications.isEnabled()) {
            NotificationManager.publicity(this.getLabel(), "was enabled!", 1, NotificationType.INFO);
        }
    }

    public void onDisable() {
        EventManager.unregister(this);
        if (Client.instance.featureManager.getModuleByClass(ClientSounds.class).getState() && this.triggerclientsound.isEnabled()) {
            Client.instance.soundManager.playDisable();
        }

        if (!this.getLabel().contains("ClickGui")
            && !this.getLabel().contains("Client Font")
            && !this.getLabel().contains("Notifications")
            && Notifications.state.isEnabled()
            && this.triggernotifications.isEnabled()) {
            NotificationManager.publicity(this.getLabel(), "was disabled!", 1, NotificationType.INFO);
        }
    }

    public void toggle() {
        this.state = !this.state;
        if (this.state) {
            this.onEnable();
        } else {
            this.onDisable();
        }
    }

    public boolean getState() {
        return this.state;
    }

    public void setState(boolean state) {
        if (state) {
            EventManager.register(this);
        } else {
            EventManager.unregister(this);
        }

        this.state = state;
    }
}
