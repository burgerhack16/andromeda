package base.client.feature.settings.impl;

import base.client.feature.settings.Setting;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class ModeSetting extends Setting {
    public final List<String> modes;
    public String defMode;
    public String currentMode;
    public int index;

    public ModeSetting(String name, String currentMode, Supplier<Boolean> visible, String... options) {
        this.name = name;
        this.modes = Arrays.asList(options);
        this.index = this.modes.indexOf(currentMode);
        this.defMode = currentMode;
        this.currentMode = this.modes.get(this.index);
        this.setVisible(visible);
        this.addSettings(new Setting[]{this});
    }

    public ModeSetting(String name, String desc, String currentMode, Supplier<Boolean> visible, String... options) {
        this.name = name;
        this.desc = desc;
        this.modes = Arrays.asList(options);
        this.index = this.modes.indexOf(currentMode);
        this.defMode = currentMode;
        this.currentMode = this.modes.get(this.index);
        this.setVisible(visible);
        this.addSettings(new Setting[]{this});
    }

    public String getCurrentMode() {
        return this.currentMode;
    }

    public void setListMode(String selected) {
        if (this.exsist(selected)) {
            this.currentMode = selected;
            this.index = this.modes.indexOf(selected);
        } else {
            this.index = this.modes.indexOf(this.currentMode);
        }
    }

    public List<String> getModes() {
        return this.modes;
    }

    public String getOptions() {
        return this.modes.get(this.index);
    }

    public boolean exsist(String mode) {
        String md = mode.toLowerCase();

        for (String mods : this.modes) {
            if (mods.toLowerCase().contains(md)) {
                return true;
            }
        }

        return false;
    }

    public String exsistmode(String mode) {
        String md = mode.toLowerCase();

        for (String mods : this.modes) {
            if (mods.toLowerCase().equals(md)) {
                return mods;
            }
        }

        return null;
    }

    public String exsistpredmode(String mode) {
        String md = mode.toLowerCase();

        for (String mods : this.modes) {
            if (mods.toLowerCase().equals(md)) {
                return mods;
            }
        }

        for (String modc : this.modes) {
            if (modc.toLowerCase().contains(md)) {
                return modc;
            }
        }

        return null;
    }

    public String getDefMode() {
        return this.defMode;
    }
}
