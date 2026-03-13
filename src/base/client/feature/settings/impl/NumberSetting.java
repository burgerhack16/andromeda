package base.client.feature.settings.impl;

import base.client.feature.settings.Setting;
import java.util.function.Supplier;

public class NumberSetting extends Setting {
    private final NumberSetting.NumberType type;
    private float defvalue;
    private float current;
    private float minimum;
    private float maximum;
    private float increment;

    public NumberSetting(String name, float current, float minimum, float maximum, float increment, Supplier<Boolean> visible) {
        this.name = name;
        this.minimum = minimum;
        this.defvalue = current;
        this.current = current;
        this.maximum = maximum;
        this.increment = increment;
        this.type = NumberSetting.NumberType.DEFAULT;
        this.setVisible(visible);
    }

    public NumberSetting(String name, float current, float minimum, float maximum, float increment, Supplier<Boolean> visible, NumberSetting.NumberType type) {
        this.name = name;
        this.minimum = minimum;
        this.defvalue = current;
        this.current = current;
        this.maximum = maximum;
        this.increment = increment;
        this.type = type;
        this.setVisible(visible);
    }

    public NumberSetting(String name, String desc, float current, float minimum, float maximum, float increment, Supplier<Boolean> visible) {
        this.name = name;
        this.desc = desc;
        this.minimum = minimum;
        this.defvalue = current;
        this.current = current;
        this.maximum = maximum;
        this.increment = increment;
        this.type = NumberSetting.NumberType.DEFAULT;
        this.setVisible(visible);
    }

    public NumberSetting(
        String name, String desc, float current, float minimum, float maximum, float increment, Supplier<Boolean> visible, NumberSetting.NumberType type
    ) {
        this.name = name;
        this.desc = desc;
        this.minimum = minimum;
        this.defvalue = current;
        this.current = current;
        this.maximum = maximum;
        this.increment = increment;
        this.type = type;
        this.setVisible(visible);
    }

    public float getDefvalue() {
        return this.defvalue;
    }

    public void setDefvalue(float defvalue) {
        this.defvalue = defvalue;
    }

    public float getMinValue() {
        return this.minimum;
    }

    public void setMinValue(float minimum) {
        this.minimum = minimum;
    }

    public float getMaxValue() {
        return this.maximum;
    }

    public void setMaxValue(float maximum) {
        this.maximum = maximum;
    }

    public float getValue() {
        return this.current;
    }

    public void setValueNumber(float current) {
        this.current = current;
    }

    public float getIncrement() {
        return this.increment;
    }

    public void setIncrement(float increment) {
        this.increment = increment;
    }

    public NumberSetting.NumberType getType() {
        return this.type;
    }

    public static enum NumberType {
        MS("Ms"),
        APS("Aps"),
        SIZE("Size"),
        PERCENTAGE("Percentage"),
        DISTANCE("Distance"),
        DEFAULT("");

        String name;

        private NumberType(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }
    }
}
