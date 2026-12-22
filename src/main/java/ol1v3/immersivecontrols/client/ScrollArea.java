package ol1v3.immersivecontrols.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A scrolled list: the wheel moves it smoothly, the bar on its right can be dragged, and it stays within its content. */
final class ScrollArea {
    static final int BAR = 5;
    private static final int STEP = 36;
    int x, y, width, height;
    private int contentHeight;
    private double target, current;
    private boolean dragging;
    private double grabbedAt;
    private float barHover;

    void bounds(int x, int y, int width, int height, int contentHeight) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = Math.max(0, height);
        this.contentHeight = contentHeight;
        clamp();
    }

    int maxScroll() {
        return Math.max(0, contentHeight - height);
    }

    boolean scrollable() {
        return maxScroll() > 0;
    }

    /** The width left for the content beside the bar. */
    int contentWidth() {
        return scrollable() ? width - BAR - 2 : width;
    }

    /** Whole pixels, so text stays sharp. */
    int offset() {
        return (int) Math.round(current);
    }

    void jumpTo(double value) {
        target = current = value;
        clamp();
    }

    /** Scrolls just far enough to show this part of the content. */
    void show(int top, int bottom) {
        if (top < target) target = top;
        else if (bottom > target + height) target = bottom - height;
        clamp();
    }

    void frame(FrameClock clock) {
        current += (target - current) * clock.ease(22);
        if (Math.abs(target - current) < 0.5) current = target;
    }

    boolean over(double mx, double my) {
        return Ui.inside(mx, my, x, y, width, height);
    }

    private boolean overBar(double mx, double my) {
        return scrollable() && over(mx, my) && mx >= x + width - BAR - 1;
    }

    /** Over the content, not the bar. */
    boolean overContent(double mx, double my) {
        return over(mx, my) && !overBar(mx, my) && !dragging;
    }

    boolean scroll(double mx, double my, double amount) {
        if (!over(mx, my)) return false;
        target -= amount * STEP;
        clamp();
        return true;
    }

    boolean click(double mx, double my) {
        if (!overBar(mx, my)) return false;
        int top = thumbTop();
        grabbedAt = my >= top && my < top + thumb() ? my - top : thumb() / 2.0;
        dragging = true;
        drag(my);
        return true;
    }

    boolean drag(double my) {
        if (!dragging) return false;
        jumpTo((my - grabbedAt - y) / Math.max(1, height - thumb()) * maxScroll());
        return true;
    }

    void release() {
        dragging = false;
    }

    private int thumb() {
        return Math.min(height, Math.max(14, (int) ((long) height * height / Math.max(1, contentHeight))));
    }

    private int thumbTop() {
        return y + (int) Math.round((height - thumb()) * (current / Math.max(1, maxScroll())));
    }

    void drawBar(GuiGraphicsExtractor g, FrameClock clock, double mx, double my) {
        if (!scrollable()) return;
        barHover = FrameClock.approach(barHover, dragging || overBar(mx, my) ? 1 : 0, clock.ease(14));
        int left = x + width - BAR;
        g.fill(left, y, x + width, y + height, 0x40000000);
        int top = thumbTop();
        g.fill(left, top, x + width, top + thumb(), Ui.mix(0x40FFFFFF, 0xA0FFFFFF, barHover));
    }

    private void clamp() {
        target = Math.max(0, Math.min(maxScroll(), target));
        current = Math.max(0, Math.min(maxScroll(), current));
    }
}
