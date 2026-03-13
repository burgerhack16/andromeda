package base.client.feature.impl.visual.theme;

import java.awt.Color;

public enum Theme {
    WHITE(Color.WHITE),
    BLACK(Color.BLACK);

    private final Color color;

    private Theme(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return this.color;
    }
}
