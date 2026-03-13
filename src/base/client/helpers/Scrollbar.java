package base.client.helpers;

public class Scrollbar {
    public float startX;
    public float startY;
    public float endY;
    public float currentScroll;
    public float maxScroll;
    public float minScroll;

    public Scrollbar() {
    }

    public void drawScrollBar() {
        this.maxScroll = this.maxScroll + this.currentScroll / 14.0F;
    }

    public void setInformation(float startX, float startY, float endY, float currentScroll, float maxScroll, float minScroll) {
        this.startX = startX;
        this.startY = startY;
        this.endY = endY;
        this.currentScroll = currentScroll;
        this.maxScroll = maxScroll;
        this.minScroll = minScroll;
    }

    public float getStartX() {
        return this.startX;
    }

    public float getStartY() {
        return this.startY;
    }

    public float getEndY() {
        return this.endY;
    }

    public float getCurrentScroll() {
        return this.currentScroll;
    }

    public float getMaxScroll() {
        return this.maxScroll;
    }

    public float getMinScroll() {
        return this.minScroll;
    }
}
