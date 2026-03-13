package base.client.feature.impl.visual.hud;

import base.client.feature.impl.visual.hud.impl.ArrayListElement;
import base.client.feature.impl.visual.hud.impl.BPSCounter;
import base.client.feature.impl.visual.theme.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector2f;

public abstract class HudElement {
    private static final List<HudElement> hudElements = new ArrayList<>();
    protected final Vector2f position = new Vector2f(200.0F, 200.0F);
    protected final Vector2f size;
    protected final String name;
    protected final String desc;
    protected Theme theme;
    protected Theme colorTheme;

    public static List<HudElement> getElements() {
        return hudElements;
    }

    public static void initElements() {
        hudElements.add(new BPSCounter());
        hudElements.add(new ArrayListElement());
    }

    public HudElement(String name, String desc) {
        this.name = name;
        this.desc = desc;
        this.theme = Theme.WHITE;
        this.size = new Vector2f(0.0F, 0.0F);
    }

    public HudElement(String name, String desc, Theme theme) {
        this.name = name;
        this.desc = desc;
        this.theme = theme;
        this.size = new Vector2f(0.0F, 0.0F);
    }

    public void draw(DrawContext dc, double mouseX, double mouseY) {
        int margin = 3;
        dc.fill(
            (int)this.position.x - margin,
            (int)this.position.y - margin,
            (int)(this.position.x + this.size.x) + margin,
            (int)(this.position.y + this.size.y) + margin,
            this.theme.getColor().getRGB()
        );
    }

    public void move(float dx, float dy) {
        this.position.set(this.position.x + dx, this.position.y + dy);
    }

    public Vector2f getPosition() {
        return this.position;
    }

    public Vector2f getSize() {
        return this.size;
    }

    public String getName() {
        return this.name;
    }

    public String getDesc() {
        return this.desc;
    }

    public Theme getTheme() {
        return this.theme;
    }

    public Theme getColorTheme() {
        return this.colorTheme;
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
    }

    public void setColorTheme(Theme colorTheme) {
        this.colorTheme = colorTheme;
    }
}
