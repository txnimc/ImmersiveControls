package ol1v3.immersivecontrols.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/** A line of text that is measured and cut to the room it has once, not every frame. */
final class Label {
    final Component text;
    private final Font font;
    private int fullWidth = -1;
    private int room = -1;
    private int shownWidth;
    private FormattedCharSequence shown;

    Label(Font font, Component text) {
        this.font = font;
        this.text = text;
    }

    int width() {
        if (fullWidth < 0) fullWidth = font.width(text);
        return fullWidth;
    }

    /** The width it takes when it has {@code max} room. */
    int width(int max) {
        fit(max);
        return shownWidth;
    }

    /** The text cut to that room. */
    FormattedCharSequence cut(int max) {
        fit(max);
        return shown;
    }

    private void fit(int max) {
        if (shown != null && room == max) return;
        room = max;
        if (width() <= max) {
            shown = text.getVisualOrderText();
            shownWidth = fullWidth;
            return;
        }
        FormattedText cut = font.substrByWidth(text, Math.max(0, max - font.width("...")));
        shown = Language.getInstance().getVisualOrder(FormattedText.composite(cut, FormattedText.of("...")));
        shownWidth = Math.min(max, font.width(shown));
    }

    void draw(GuiGraphicsExtractor g, int x, int y, int max, int color) {
        if (max <= 0) return;
        fit(max);
        g.text(font, shown, x, y, color, true);
    }

    void drawRight(GuiGraphicsExtractor g, int right, int y, int max, int color) {
        if (max <= 0) return;
        fit(max);
        g.text(font, shown, right - shownWidth, y, color, true);
    }

    void drawCentered(GuiGraphicsExtractor g, int middle, int y, int max, int color) {
        if (max <= 0) return;
        fit(max);
        g.text(font, shown, middle - shownWidth / 2, y, color, true);
    }
}
