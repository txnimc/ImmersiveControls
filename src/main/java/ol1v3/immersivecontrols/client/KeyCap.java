package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import ol1v3.immersivecontrols.model.KeyUses;

/**
 * One drawn key. Its place is in real pixels of the window (see {@link Draw#inPixels}). The color says what is on it,
 * and so does a mark in the corner: a number for several actions, an exclamation mark for a conflict.
 */
final class KeyCap {
    private record Line(FormattedCharSequence text, int y) {
    }

    final InputConstants.Key key;
    final String name;
    private final Font font;
    private final Label legend;
    int x, y, width, height;
    KeyUses.State state = KeyUses.State.UNUSED;
    /** Stands back, because a search or the conflict filter is about other keys. */
    boolean dimmed;
    /** Found by the search, or the conflict being looked at. */
    boolean marked;
    private int count;
    private float hover;
    private float dim;
    private final List<Line> lines = new ArrayList<>();
    private int legendScale = 1, legendX, legendY, legendRoom;
    private int lineScale = 1;
    private FormattedCharSequence badge;
    private int badgeScale, badgeWidth;

    KeyCap(Font font, InputConstants.Key key) {
        this.font = font;
        this.key = key;
        this.name = key.getName();
        this.legend = new Label(font, Keys.legend(key));
    }

    /** The width a key of that height needs for its whole legend. */
    int naturalWidth(int height, int scale) {
        return Math.max(height, legend.width() * scale + Math.max(10, height / 2));
    }

    void place(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    boolean contains(double px, double py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    private int lip() {
        return Math.max(1, height / 16);
    }

    private int edge() {
        return Math.max(1, Math.min(width, height) / 32);
    }

    /** Takes over what is on the key now and arranges its text. {@code guiScale} is the largest the text gets. */
    void update(Actions actions, int guiScale, boolean withNames) {
        KeyUses.Use use = actions.uses.on(name);
        state = use == null ? KeyUses.State.UNUSED : use.state();
        count = use == null ? 0 : use.actions().size();
        lines.clear();

        int pad = edge() + Math.max(1, height / 14);
        int room = width - 2 * pad;
        int inner = height - lip() - 2 * pad;
        badge = null;
        if (count > 1 || state == KeyUses.State.CONFLICT) {
            badgeScale = Math.max(1, Math.min(guiScale - 1, height / 28));
            badge = Component.literal(state == KeyUses.State.CONFLICT ? "!" : Integer.toString(count)).getVisualOrderText();
            badgeWidth = (font.width(badge) + 3) * badgeScale;
        }

        lineScale = Math.max(1, guiScale / 2);
        int lineHeight = 9 * lineScale;
        // names of actions go on the key when a useful part of them fits under the legend
        boolean names = withNames && use != null && room / lineScale >= 54 && inner >= 9 * Math.max(lineScale, guiScale - 1) + lineHeight;
        legendScale = names ? Math.max(lineScale, guiScale - 1) : guiScale;
        int most = names ? inner - lineHeight : inner;
        while (legendScale > 1 && (legend.width() * legendScale > room || 8 * legendScale > most || !names && underBadge(legend.width() * legendScale))) legendScale--;
        legendRoom = Math.max(1, room / legendScale);
        int legendWidth = legend.width(legendRoom) * legendScale;
        if (names) {
            legendX = x + pad + legendScale;
            legendY = y + pad + legendScale;
            int top = legendY + 9 * legendScale;
            int fits = Math.max(1, (y + height - lip() - pad - top) / lineHeight);
            arrange(actions, use, room / lineScale - 1, fits, top, lineHeight);
        } else {
            legendX = x + (width - legendWidth + legendScale) / 2;
            legendY = y + (height - lip() - 7 * legendScale) / 2;
            if (badge != null) legendY = Math.max(legendY, Math.min(y + edge() + 9 * badgeScale, y + height - lip() - pad - 7 * legendScale));
        }
    }

    /** On a small key a centered legend that wide would run into the mark in the corner. */
    private boolean underBadge(int legendWidth) {
        if (badge == null || (width + legendWidth) / 2 <= width - edge() - badgeWidth) return false;
        return 7 * legendScale + 9 * badgeScale + 2 * edge() + lip() > height;
    }

    private void arrange(Actions actions, KeyUses.Use use, int room, int fits, int top, int lineHeight) {
        List<FormattedCharSequence> texts = new ArrayList<>();
        if (use.actions().size() == 1) {
            Label only = actions.all.get(use.actions().get(0)).name;
            List<FormattedCharSequence> split = font.split(only.text, room);
            // a word that is too long on its own would be broken in the middle
            boolean words = true;
            for (String word : only.text.getString().split(" ")) words &= font.width(word) <= room;
            if (words && split.size() <= fits) texts.addAll(split);
            else texts.add(new Label(font, only.text).cut(room));
        } else {
            for (int action : use.actions()) if (texts.size() < fits) texts.add(new Label(font, actions.all.get(action).name.text).cut(room));
        }
        // the names stand at the bottom of the key
        int bottom = y + height - lip() - edge() - Math.max(1, height / 14);
        int first = Math.max(top, bottom - texts.size() * lineHeight);
        for (int i = 0; i < texts.size(); i++) lines.add(new Line(texts.get(i), first + i * lineHeight));
    }

    void animate(FrameClock clock, boolean hovered) {
        hover = FrameClock.approach(hover, hovered ? 1 : 0, clock.ease(hovered ? 30 : 12));
        dim = FrameClock.approach(dim, dimmed ? 1 : 0, clock.ease(14));
    }

    /** {@code pulse} 0 to 1: how bright the outline of a marked key is now. */
    void drawBody(GuiGraphicsExtractor g, boolean pressed, float pulse) {
        int border = switch (state) {
            case UNUSED -> 0xFF3B4345;
            case ONE -> 0xFF5C9E92;
            case SHARED -> 0xFF6A8FD0;
            case CONFLICT -> 0xFFE8594D;
        };
        int body = switch (state) {
            case UNUSED -> 0xFF1A1E1F;
            case ONE -> 0xFF1D3835;
            case SHARED -> 0xFF22314F;
            case CONFLICT -> 0xFF4C1D1C;
        };
        int below = Ui.mix(body, 0xFF000000, 0.45f);
        if (hover > 0) {
            body = Ui.mix(body, 0xFFFFFFFF, 0.14f * hover);
            border = Ui.mix(border, 0xFFFFFFFF, 0.55f * hover);
        }
        if (dim > 0) {
            border = Ui.mix(border, 0xFF1A1C1D, 0.75f * dim);
            body = Ui.mix(body, 0xFF101213, 0.75f * dim);
            below = Ui.mix(below, 0xFF0C0D0E, 0.75f * dim);
        }
        if (marked) border = Ui.mix(border, 0xFFFFFFFF, 0.45f + 0.55f * pulse);

        int edge = edge();
        int line = marked ? edge + Math.max(1, edge / 2) : edge;
        int lip = lip();
        int top = pressed ? y + lip : y;
        int right = x + width, bottom = y + height;
        // the outline, without its corner pixels
        g.fill(x + edge, top, right - edge, bottom, border);
        g.fill(x, top + edge, x + edge, bottom - edge, border);
        g.fill(right - edge, top + edge, right, bottom - edge, border);
        g.fill(x + line, top + line, right - line, bottom - line, below);
        g.fill(x + line, top + line, right - line, bottom - line - (pressed ? 0 : lip), body);
        if (badge != null) {
            int color = state == KeyUses.State.CONFLICT ? Ui.RED : Ui.BLUE;
            color = Ui.mix(color, 0xFF101213, 0.7f * dim);
            g.fill(right - line - badgeWidth, top + line, right - line, top + line + 9 * badgeScale, color);
        }
    }

    void drawText(GuiGraphicsExtractor g, boolean pressed) {
        int shift = pressed ? lip() : 0;
        int color = Ui.mix(state == KeyUses.State.UNUSED ? 0xFF8A9496 : 0xFFF4FBFA, 0xFF3A3F41, 0.8f * dim);
        if (hover > 0 && dim < 1) color = Ui.mix(color, 0xFFFFFFFF, hover);
        Draw.scaledText(g, font, legend.cut(legendRoom), legendX, legendY + shift, legendScale, color);
        if (!lines.isEmpty()) {
            int small = switch (state) {
                case CONFLICT -> 0xFFFFB9B2;
                case SHARED -> 0xFFBCD3FF;
                default -> 0xFFA6D9CE;
            };
            small = Ui.mix(small, 0xFF33383A, 0.8f * dim);
            for (Line line : lines) Draw.scaledText(g, font, line.text(), x + edge() + Math.max(1, height / 14) + lineScale, line.y() + shift, lineScale, small);
        }
        if (badge != null) {
            int left = x + width - (marked ? edge() + Math.max(1, edge() / 2) : edge()) - badgeWidth;
            int top = y + (marked ? edge() + Math.max(1, edge() / 2) : edge()) + shift;
            Draw.scaledText(g, font, badge, left + 2 * badgeScale, top + badgeScale, badgeScale, 0xFF101213);
        }
    }
}
