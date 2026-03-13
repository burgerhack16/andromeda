package base.client.feature.settings;

import java.util.function.Supplier;

public class Setting extends Configurable {
    protected String name;
    protected Supplier<Boolean> visible;
    protected String desc;

    public Setting() {
    }

    public boolean isVisible() {
        return this.visible.get();
    }

    public void setVisible(Supplier<Boolean> visible) {
        this.visible = visible;
    }

    public String getName() {
        return this.name;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
