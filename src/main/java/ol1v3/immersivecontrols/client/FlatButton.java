package ol1v3.immersivecontrols.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** A flat dark button in Sodium's style; a selected one (a tab, a layout) has a teal line under it. */
final class FlatButton {
    int x, y, width, height;
    final Label label;
    final Runnable action;
    boolean active = true, selected, pressed;
    /** Only the text, for what should stand back. */
    boolean link;
    int color = Ui.WHITE;
    private float hover;

    FlatButton(Font font, Component text, Runnable action) {
        this.label = new Label(font, text);
        this.action = action;
    }

    FlatButton at(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        return this;
    }

    FlatButton selected(boolean selected) {
        this.selected = selected;
        return this;
    }

    FlatButton color(int color) {
        this.color = color;
        return this;
    }

    FlatButton link() {
        link = true;
        return this;
    }

    int naturalWidth() {
        return label.width() + 14;
    }

    boolean over(double mx, double my) {
        return Ui.inside(mx, my, x, y, width, height);
    }

    void draw(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        boolean over = active && over(mouseX, mouseY);
        hover = FrameClock.approach(hover, over ? 1 : 0, clock.ease(16));
        int shift = pressed && over ? 1 : 0;
        if (!link) {
            int back = !active ? 0x50000000 : selected ? 0xC0101A19 : Ui.PANEL;
            g.fill(x, y, x + width, y + height, Ui.mix(back, Ui.PANEL_HOVERED, hover));
            if (selected) g.fill(x, y + height - 2, x + width, y + height, Ui.TEAL);
            else if (hover > 0) g.fill(x, y + height - 1, x + width, y + height, Ui.mix(0x0094E4D3, 0xB094E4D3, hover));
        }
        int text = !active ? Ui.DARK_GRAY : selected ? Ui.TEAL_LIGHT : link ? Ui.mix(Ui.GRAY, Ui.TEAL_LIGHT, hover) : color;
        label.drawCentered(g, x + width / 2, y + (height - 8) / 2 + shift, width - 6, text);
        if (link && hover > 0) {
            int w = label.width(width - 6);
            int left = x + width / 2 - w / 2;
            g.fill(left, y + (height - 8) / 2 + 9, left + w, y + (height - 8) / 2 + 10, Ui.mix(0x00CCFDEE, 0xFFCCFDEE, hover));
        }
    }
}
