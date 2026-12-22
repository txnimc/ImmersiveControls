package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.options.MouseSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Every option of the game's Controls and Mouse Settings screens in one list, with what the game says about each. */
final class SettingsPage implements Page {
    private static final int LINE = 18;

    private record Group(Label title, List<Setting<?>> settings) {
    }

    private record Heading(Label title, int y) {
    }

    private final ControlsMenuScreen screen;
    private final Font font;
    private final List<Group> groups = new ArrayList<>();
    private final Label nothingFound;

    private final List<Setting<?>> rows = new ArrayList<>();
    private final List<Heading> headings = new ArrayList<>();
    private final ScrollArea scroll = new ScrollArea();
    private int asideX, asideWidth, listWidth, pageBottom;
    private Setting<?> held;
    /** The row picked with the arrow keys, until the mouse moves. */
    private Setting<?> keyRow;
    private int lastMouseX, lastMouseY;

    private Setting<?> described;
    private Object describedValue;
    private List<FormattedCharSequence> description = List.of();

    SettingsPage(ControlsMenuScreen screen, Font font) {
        this.screen = screen;
        this.font = font;
        this.nothingFound = new Label(font, Text.of("settings.none"));
        Options options = Minecraft.getInstance().options;
        group(Component.translatable("controls.title"), controls(options));
        group(Component.translatable("options.mouse_settings.title"), mouse(options));
    }

    /** What the game's own screen lists in this version, with what other mods add to that list. */
    private static List<OptionInstance<?>> controls(Options options) {
        //? if >=1.21 {
        return Arrays.asList(ControlsScreen.options(options));
        //?} else {
        /*// this version has no list, only buttons
        return List.of(options.toggleCrouch(), options.toggleSprint(), options.autoJump(), options.operatorItemsTab());
        *///?}
    }

    private static List<OptionInstance<?>> mouse(Options options) {
        List<OptionInstance<?>> list = new ArrayList<>(Arrays.asList(MouseSettingsScreen.options(options)));
        //? if <26.4 {
        /*if (InputConstants.isRawMouseInputSupported()) list.add(options.rawMouseInput());
        *///?}
        return list;
    }

    private void group(Component title, List<OptionInstance<?>> options) {
        List<Setting<?>> settings = new ArrayList<>();
        for (OptionInstance<?> option : options) {
            Setting<?> setting = option == null ? null : Setting.of(font, option);
            if (setting != null) settings.add(setting);
        }
        groups.add(new Group(new Label(font, title), settings));
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        // with room beside the list the description stands there, else under the row
        boolean aside = width >= 380;
        listWidth = aside ? Math.min(380, width * 58 / 100) : width;
        asideWidth = aside ? Math.min(230, width - listWidth - 8) : 0;
        int left = x + (width - listWidth - (aside ? asideWidth + 8 : 0)) / 2;
        asideX = left + listWidth + 8;
        pageBottom = y + height;
        scroll.bounds(left, y, listWidth, height, 0);
        described = null;
        fill();
    }

    /** Puts every row that the search finds in its place. */
    private void fill() {
        rows.clear();
        headings.clear();
        keyRow = null;
        int at = 0;
        for (Group group : groups) {
            List<Setting<?>> found = new ArrayList<>();
            for (Setting<?> setting : group.settings()) if (setting.matches(screen.search())) found.add(setting);
            if (found.isEmpty()) continue;
            if (at > 0) at += 8;
            headings.add(new Heading(group.title(), at));
            at += LINE;
            for (Setting<?> setting : found) {
                rows.add(setting);
                setting.place(scroll.x, at, 0);
                at += Setting.HEIGHT;
            }
        }
        scroll.bounds(scroll.x, scroll.y, scroll.width, scroll.height, at);
        for (Setting<?> row : rows) row.place(scroll.x, row.y, scroll.contentWidth());
    }

    @Override
    public void searched() {
        scroll.jumpTo(0);
        fill();
    }

    @Override
    public void draw(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        if (mouseX != lastMouseX || mouseY != lastMouseY) keyRow = null;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        scroll.frame(clock);
        int shift = scroll.y - scroll.offset();
        Setting<?> active = held != null ? held : keyRow;
        if (active == null && scroll.overContent(mouseX, mouseY)) {
            for (Setting<?> row : rows) if (row.contains(mouseX, mouseY - shift)) active = row;
        }

        g.enableScissor(scroll.x, scroll.y, scroll.x + scroll.width, scroll.y + scroll.height);
        Draw.shifted(g, shift, active, this::drawList);
        g.disableScissor();
        scroll.drawBar(g, clock, mouseX, mouseY);
        if (rows.isEmpty()) nothingFound.draw(g, scroll.x + 6, scroll.y + 5, scroll.width - 12, Ui.GRAY);
        if (active != null) drawDescription(g, active, shift);
    }

    private void drawList(GuiGraphicsExtractor g, Setting<?> active) {
        for (Heading heading : headings) {
            g.fill(scroll.x, heading.y(), scroll.x + scroll.contentWidth(), heading.y() + LINE - 1, Ui.PANEL);
            int cx = scroll.x + 8, cy = heading.y() + 8;
            g.fill(cx - 2, cy, cx + 3, cy + 1, Ui.TEAL);
            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, Ui.TEAL);
            g.fill(cx, cy - 2, cx + 1, cy + 3, Ui.TEAL);
            heading.title().draw(g, scroll.x + 16, heading.y() + 5, scroll.contentWidth() - 22, Ui.TEAL);
        }
        for (Setting<?> row : rows) {
            row.draw(g, screen.clock, row == active);
            if (row == keyRow) g.outline(row.x, row.y, row.width, Setting.HEIGHT - 1, Ui.TEAL_LIGHT);
        }
    }

    private void drawDescription(GuiGraphicsExtractor g, Setting<?> row, int shift) {
        int boxWidth = asideWidth > 0 ? asideWidth : listWidth - 12;
        if (row != described || !row.option.get().equals(describedValue)) {
            described = row;
            describedValue = row.option.get();
            Component text = row.description();
            description = text == null || text.getString().isEmpty() ? List.of() : font.split(text, boxWidth - 10);
        }
        if (description.isEmpty()) return;
        int boxHeight = description.size() * 11 + 7;
        int rowTop = row.y + shift;
        if (asideWidth > 0) {
            int top = Math.max(scroll.y, Math.min(rowTop, pageBottom - boxHeight));
            int middle = Math.max(top + 5, Math.min(rowTop + Setting.HEIGHT / 2, top + boxHeight - 5));
            Draw.arrow(g, asideX - 4, middle - 4, -1, Ui.PANEL);
            describe(g, asideX, top, boxWidth, boxHeight, Ui.PANEL);
            return;
        }
        int below = rowTop + Setting.HEIGHT + 2;
        int top = below + boxHeight <= pageBottom ? below : rowTop - 3 - boxHeight;
        Draw.above(g, () -> describe(g, scroll.x + 6, top, boxWidth, boxHeight, 0xF0000000));
    }

    private void describe(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
        for (int i = 0; i < description.size(); i++) g.text(font, description.get(i), x + 5, y + 5 + i * 11, Ui.WHITE, true);
    }

    @Override
    public boolean click(double mx, double my, int button) {
        keyRow = null;
        boolean right = button == InputConstants.MOUSE_BUTTON_RIGHT;
        if (!BaseScreen.leftButton(button) && !right) return false;
        if (!right && scroll.click(mx, my)) return true;
        if (!scroll.overContent(mx, my)) return false;
        double inList = my - scroll.y + scroll.offset();
        for (Setting<?> row : rows) {
            if (!row.contains(mx, inList)) continue;
            if (row.press(mx, right)) held = row;
            return true;
        }
        return false;
    }

    @Override
    public void release(double mx, double my) {
        scroll.release();
        if (held != null) held.release();
        held = null;
    }

    @Override
    public boolean drag(double mx, double my) {
        if (held == null) return scroll.drag(my);
        held.drag(mx);
        return true;
    }

    @Override
    public boolean scroll(double mx, double my, double amount) {
        return scroll.scroll(mx, my, amount);
    }

    @Override
    public boolean key(InputConstants.Key key) {
        if (rows.isEmpty()) return false;
        int at = rows.indexOf(keyRow);
        if (BaseScreen.is(key, InputConstants.KEY_DOWN) || BaseScreen.is(key, InputConstants.KEY_UP)) {
            int step = BaseScreen.is(key, InputConstants.KEY_DOWN) ? 1 : -1;
            keyRow = rows.get(at < 0 ? 0 : Math.floorMod(at + step, rows.size()));
            scroll.show(keyRow.y - LINE, keyRow.y + 2 * Setting.HEIGHT);
            return true;
        }
        if (keyRow == null) return false;
        if (BaseScreen.is(key, InputConstants.KEY_LEFT)) keyRow.step(-1);
        else if (BaseScreen.is(key, InputConstants.KEY_RIGHT)) keyRow.step(1);
        else if (BaseScreen.is(key, InputConstants.KEY_RETURN) || BaseScreen.is(key, InputConstants.KEY_SPACE)) keyRow.step(0);
        else return false;
        return true;
    }

    // --- for the tests

    /** Where an option's checkbox or the end of its slider is, scrolled into view. */
    double[] controlOf(OptionInstance<?> option) {
        for (Setting<?> row : rows) {
            if (row.option != option) continue;
            scroll.jumpTo(row.y - scroll.height / 2.0);
            return new double[] {row.right() - 5, row.y + Setting.HEIGHT / 2.0 + scroll.y - scroll.offset()};
        }
        return null;
    }

    int count() {
        return rows.size();
    }
}
