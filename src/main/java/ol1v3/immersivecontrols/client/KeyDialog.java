package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import ol1v3.immersivecontrols.model.Search;
import ol1v3.immersivecontrols.platform.KeyPlatform;
import ol1v3.immersivecontrols.platform.KeyPlatform.Modifier;

/** One key: what is on it now, and below that every action in the game, to be put on it or taken off with a click. */
final class KeyDialog extends Dialog {
    private static final int HERE_ROW = 15;
    private static final int ROW = 14;
    private static final int PAD = 8;

    /** A line of the list: a category's name, or an action. */
    private record Line(Label category, Actions.Action action) {
    }

    private final Actions actions;
    private final InputConstants.Key key;
    private final Label title;
    private final Label nothingHere;
    private final Label nothingFound;
    private final Label with;
    private final Label searchHint;
    private final Component resetText = Text.of("dialog.reset");
    private final Component removeText = Text.of("dialog.remove");
    private final boolean modifiers;
    /** What is chosen for the next action; null keeps the modifier the action has. */
    private Modifier modifier;

    private List<Actions.Action> here = List.of();
    private final List<FlatButton> hereButtons = new ArrayList<>();
    private final ScrollArea hereScroll = new ScrollArea();
    private int hereY, hereHeight;

    private EditBox field;
    private int fieldY, fieldWidth;
    private Search search = Search.NONE;
    private boolean onlyUnbound;
    private final List<Line> lines = new ArrayList<>();
    private final ScrollArea listScroll = new ScrollArea();
    /** The line picked with the arrow keys, or -1. */
    private int selected = -1;
    private int lastMouseX, lastMouseY;

    private int seen = -1;
    private int statusY;
    private Label status;
    private int statusColor;
    private Actions.Action statusFor;
    private Modifier statusModifier;
    private int statusRevision = -1;

    KeyDialog(ControlsMenuScreen screen, Font font, Actions actions, InputConstants.Key key) {
        super(screen, font);
        this.actions = actions;
        this.key = key;
        this.title = new Label(font, Keys.name(key));
        this.nothingHere = new Label(font, Text.of("nothing_here"));
        this.nothingFound = new Label(font, Text.of("results.none"));
        this.with = new Label(font, Text.of("dialog.modifier"));
        this.searchHint = new Label(font, Text.of("dialog.search"));
        this.modifiers = KeyPlatform.get().hasModifiers() && !KeyPlatform.get().isModifierKey(key);
    }

    // --- layout

    @Override
    void layout(int screenWidth, int screenHeight) {
        center(screenWidth, screenHeight, Math.min(screenWidth - 12, 340), Math.min(screenHeight - 12, 300));
        fieldWidth = width - 2 * PAD;
        String typed = field == null ? "" : field.getValue();
        field = new EditBox(font, x + PAD + 6, 0, 60, 10, searchHint.text);
        field.setBordered(false);
        field.setMaxLength(64);
        field.setValue(typed);
        field.setResponder(this::typed);
        arrange();
    }

    /** Places everything again: the part with the key's own actions grows and shrinks with them. */
    private void arrange() {
        seen = actions.revision;
        here = actions.on(key);
        buttons.clear();
        int at = y + 22;
        if (modifiers) {
            int left = x + PAD + with.width() + 6;
            int each = Math.min(48, (x + width - PAD - left) / 5 - 2);
            for (int i = 0; i < 5; i++) {
                Modifier choice = i == 0 ? null : Modifier.values()[i - 1];
                String name = choice == null ? "keep" : choice.name().toLowerCase(java.util.Locale.ROOT);
                buttons.add(new FlatButton(font, Text.of("modifier." + name), () -> choose(choice)).at(left, at, each, 14).selected(modifier == choice));
                left += each + 2;
            }
            at += 18;
        }
        hereY = at;
        int most = height < 250 ? 2 : 4;
        hereHeight = Math.max(1, Math.min(most, here.size())) * HERE_ROW;
        hereScroll.bounds(x + PAD, hereY, width - 2 * PAD, hereHeight, here.size() * HERE_ROW);
        hereButtons.clear();
        int right = hereScroll.x + hereScroll.contentWidth();
        for (int i = 0; i < here.size(); i++) {
            Actions.Action action = here.get(i);
            FlatButton remove = new FlatButton(font, removeText, () -> actions.unbind(action)).color(Ui.RED);
            int w = remove.naturalWidth() - 4;
            hereButtons.add(remove.at(right - w, i * HERE_ROW, w, HERE_ROW - 1));
            FlatButton reset = new FlatButton(font, resetText, () -> actions.reset(action));
            int rw = reset.naturalWidth() - 4;
            reset.active = action.changed;
            hereButtons.add(reset.at(right - w - 2 - rw, i * HERE_ROW, rw, HERE_ROW - 1));
        }
        at = hereY + hereHeight + 6;

        fieldY = at;
        FlatButton all = new FlatButton(font, Text.of("dialog.all"), () -> filter(false)).selected(!onlyUnbound);
        FlatButton unbound = new FlatButton(font, Text.count("dialog.unbound", actions.uses.unboundCount()), () -> filter(true)).selected(onlyUnbound);
        int unboundWidth = Math.min(unbound.naturalWidth(), width / 3);
        buttons.add(unbound.at(x + width - PAD - unboundWidth, at, unboundWidth, 16));
        int allWidth = Math.min(all.naturalWidth(), width / 5);
        buttons.add(all.at(x + width - PAD - unboundWidth - 2 - allWidth, at, allWidth, 16));
        fieldWidth = width - 2 * PAD - unboundWidth - allWidth - 6;
        field.setY(at + 4);
        field.setWidth(fieldWidth - 10);
        at += 19;

        int bottom = y + height - PAD - 16;
        FlatButton done = new FlatButton(font, CommonComponents.GUI_DONE, screen::closeDialog).color(Ui.TEAL_LIGHT);
        int doneWidth = Math.max(54, done.naturalWidth());
        buttons.add(done.at(x + width - PAD - doneWidth, bottom, doneWidth, 16));
        FlatButton undo = new FlatButton(font, Text.of("dialog.undo"), actions::undo);
        undo.active = actions.canUndo();
        buttons.add(undo.at(x + PAD, bottom, undo.naturalWidth(), 16));
        statusY = bottom - 13;
        listScroll.bounds(x + PAD, at, width - 2 * PAD, statusY - 3 - at, 0);
        fill();
    }

    private void fill() {
        lines.clear();
        Component category = null;
        for (Actions.Action action : actions.all) {
            if (onlyUnbound && action.key != null || !action.matches(search)) continue;
            if (!action.category.text.equals(category)) {
                category = action.category.text;
                lines.add(new Line(action.category, null));
            }
            lines.add(new Line(null, action));
        }
        if (selected >= lines.size()) selected = -1;
        listScroll.bounds(listScroll.x, listScroll.y, listScroll.width, listScroll.height, lines.size() * ROW);
    }

    private void choose(Modifier choice) {
        modifier = choice;
        arrange();
    }

    private void filter(boolean unbound) {
        onlyUnbound = unbound;
        selected = -1;
        listScroll.jumpTo(0);
        arrange();
    }

    private void typed(String text) {
        search = new Search(text);
        selected = -1;
        listScroll.jumpTo(0);
        fill();
    }

    @Override
    EditBox field() {
        return field;
    }

    // --- drawing

    @Override
    protected void content(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY, float partialTick) {
        if (seen != actions.revision) arrange();
        if (mouseX != lastMouseX || mouseY != lastMouseY) selected = -1;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        title.draw(g, x + PAD, y + 8, width - 2 * PAD, Ui.TEAL);
        if (modifiers) with.draw(g, x + PAD, y + 25, width / 3, Ui.GRAY);

        drawHere(g, clock, mouseX, mouseY);
        g.fill(x + PAD, hereY + hereHeight + 2, x + width - PAD, hereY + hereHeight + 3, 0x30FFFFFF);

        g.fill(x + PAD, fieldY, x + PAD + fieldWidth, fieldY + 16, 0xFF050708);
        g.fill(x + PAD, fieldY + 15, x + PAD + fieldWidth, fieldY + 16, field.isFocused() ? Ui.TEAL_DIM : 0xFF343C3E);
        // the game's own hint goes away with the focus, which this field has from the start
        if (field.getValue().isEmpty()) searchHint.draw(g, field.getX() + 3, field.getY(), fieldWidth - 14, Ui.DARK_GRAY);
        Draw.editBox(g, field, mouseX, mouseY, partialTick);

        int over = lineAt(mouseX, mouseY);
        if (over < 0) over = selected;
        drawList(g, clock, mouseX, mouseY, over);
        Actions.Action pointed = over >= 0 && over < lines.size() ? lines.get(over).action() : null;
        if (status == null || pointed != statusFor || statusRevision != actions.revision || statusModifier != modifier) makeStatus(pointed);
        status.draw(g, x + PAD, statusY, width - 2 * PAD, statusColor);
    }

    private void drawHere(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        if (here.isEmpty()) {
            nothingHere.draw(g, x + PAD + 4, hereY + 3, width - 2 * PAD - 8, Ui.GRAY);
            return;
        }
        hereScroll.frame(clock);
        int shift = hereScroll.y - hereScroll.offset();
        boolean inside = hereScroll.overContent(mouseX, mouseY);
        int my = inside ? mouseY - shift : -1000;
        g.enableScissor(hereScroll.x, hereScroll.y, hereScroll.x + hereScroll.width, hereScroll.y + hereScroll.height);
        Draw.shifted(g, shift, clock, (same, frames) -> {
            for (int i = 0; i < here.size(); i++) {
                Actions.Action action = here.get(i);
                int top = i * HERE_ROW;
                boolean clash = actions.uses.conflicting(action.index);
                int left = hereScroll.x;
                g.fill(left, top, left + hereScroll.contentWidth(), top + HERE_ROW - 1, clash ? 0x60702822 : 0x30FFFFFF);
                if (clash) {
                    g.fill(left, top, left + 2, top + HERE_ROW - 1, Ui.RED);
                    g.text(font, "!", left + 5, top + 3, Ui.RED, true);
                }
                int start = left + (clash ? 11 : 5);
                int room = hereButtons.get(2 * i + 1).x - 6 - start;
                int name = action.name.width(room);
                action.name.draw(g, start, top + 3, room, Ui.WHITE);
                // "Ctrl + G" says more than the category here
                Label second = action.mapping.key.getDisplayName().getString().equals(action.keyLabel.text.getString()) ? action.category : action.keyLabel;
                if (room - name - 8 > 24) second.drawRight(g, start + room, top + 3, room - name - 8, Ui.GRAY);
            }
            for (FlatButton button : hereButtons) button.draw(g, frames, mouseX, my);
        });
        g.disableScissor();
        hereScroll.drawBar(g, clock, mouseX, mouseY);
    }

    private void drawList(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY, int over) {
        g.fill(listScroll.x, listScroll.y, listScroll.x + listScroll.width, listScroll.y + listScroll.height, 0x50000000);
        if (lines.isEmpty()) {
            nothingFound.draw(g, listScroll.x + 5, listScroll.y + 4, listScroll.width - 10, Ui.GRAY);
            return;
        }
        listScroll.frame(clock);
        int left = listScroll.x, right = left + listScroll.contentWidth();
        String keyName = key.getName();
        g.enableScissor(left, listScroll.y, left + listScroll.width, listScroll.y + listScroll.height);
        // only the lines in view: a modpack has hundreds; first all boxes, then all text
        int first = listScroll.offset() / ROW;
        int last = Math.min(lines.size(), (listScroll.offset() + listScroll.height + ROW - 1) / ROW);
        Draw.batched(g, () -> {
            for (int i = first; i < last; i++) if (lines.get(i).action() != null) drawLineBox(g, i, left, right, i == over, keyName);
            for (int i = first; i < last; i++) drawLineText(g, i, left, right, i == over, keyName);
        });
        g.disableScissor();
        listScroll.drawBar(g, clock, mouseX, mouseY);
    }

    private void drawLineBox(GuiGraphicsExtractor g, int index, int left, int right, boolean over, String keyName) {
        int top = listScroll.y + index * ROW - listScroll.offset();
        boolean on = keyName.equals(lines.get(index).action().key);
        g.fill(left, top, right, top + ROW - 1, over ? 0xFF26302F : 0x28FFFFFF);
        int back = over ? 0xFF26302F : 0xFF1C2122;
        g.fill(left + 5, top + 2, left + 14, top + 11, on ? Ui.TEAL : over ? Ui.WHITE : Ui.GRAY);
        g.fill(left + 6, top + 3, left + 13, top + 10, back);
        if (on) g.fill(left + 7, top + 4, left + 12, top + 9, Ui.TEAL);
    }

    private void drawLineText(GuiGraphicsExtractor g, int index, int left, int right, boolean over, String keyName) {
        int top = listScroll.y + index * ROW - listScroll.offset();
        Line line = lines.get(index);
        Actions.Action action = line.action();
        if (action == null) {
            line.category().draw(g, left + 4, top + 4, right - left - 8, Ui.TEAL);
            return;
        }
        int keyRoom = Math.min(action.keyLabel.width(), (right - left) * 2 / 5);
        int color = action.key == null ? Ui.DARK_GRAY : actions.uses.conflicting(action.index) ? Ui.RED : keyName.equals(action.key) ? Ui.TEAL : Ui.GRAY;
        action.keyLabel.drawRight(g, right - 5, top + 3, keyRoom, color);
        action.name.draw(g, left + 19, top + 3, right - left - 32 - keyRoom, over ? Ui.TEAL_LIGHT : Ui.WHITE);
    }

    /** What a click on that action would do, or what is wrong on this key. */
    private void makeStatus(Actions.Action action) {
        statusFor = action;
        statusRevision = actions.revision;
        statusModifier = modifier;
        statusColor = Ui.GRAY;
        if (action == null) {
            Actions.Action clashing = null;
            for (Actions.Action one : here) if (clashing == null && actions.uses.conflicting(one.index)) clashing = one;
            if (clashing == null) {
                status = new Label(font, Text.of("dialog.hint"));
                return;
            }
            Actions.Action other = actions.all.get(Math.max(0, actions.uses.conflictOf(clashing.index)));
            status = new Label(font, Text.of("dialog.conflict", clashing.name.text, other.name.text));
            statusColor = Ui.RED;
            return;
        }
        if (takesOff(action)) {
            status = new Label(font, Text.of("dialog.takes_off"));
            return;
        }
        Actions.Action other = actions.wouldConflict(action, modifier, key);
        boolean moves = action.key != null && !action.key.equals(key.getName());
        if (other != null) {
            status = new Label(font, moves ? Text.of("dialog.moves_conflicts", action.keyLabel.text, other.name.text) : Text.of("conflicts_with", other.name.text));
            statusColor = Ui.RED;
        } else {
            status = new Label(font, moves ? Text.of("dialog.moves", action.keyLabel.text) : Text.of("dialog.puts_on"));
            statusColor = moves ? Ui.GOLD : Ui.TEAL;
        }
    }

    // --- input

    private int lineAt(double mx, double my) {
        if (!listScroll.overContent(mx, my)) return -1;
        int line = (int) (my - listScroll.y + listScroll.offset()) / ROW;
        return line >= 0 && line < lines.size() && lines.get(line).action() != null ? line : -1;
    }

    /** An action that is here already goes off, unless another modifier was chosen for it. */
    private boolean takesOff(Actions.Action action) {
        return key.getName().equals(action.key) && (modifier == null || modifier == KeyPlatform.get().modifier(action.mapping));
    }

    private void toggle(Actions.Action action) {
        Draw.clickSound();
        if (takesOff(action)) actions.unbind(action);
        else actions.bind(action, modifier, key);
    }

    @Override
    protected boolean clickContent(double mx, double my) {
        if (hereScroll.click(mx, my) || listScroll.click(mx, my)) return true;
        if (hereScroll.overContent(mx, my)) {
            double inList = my - hereScroll.y + hereScroll.offset();
            for (FlatButton button : hereButtons) {
                if (!button.active || !button.over(mx, inList)) continue;
                Draw.clickSound();
                button.action.run();
                return true;
            }
            return true;
        }
        int line = lineAt(mx, my);
        if (line >= 0) {
            toggle(lines.get(line).action());
            return true;
        }
        if (Ui.inside(mx, my, x + PAD, fieldY, fieldWidth, 16)) {
            screen.setFocused(field);
            return !field.isMouseOver(mx, my);
        }
        return true;
    }

    @Override
    void release(double mx, double my) {
        hereScroll.release();
        listScroll.release();
        super.release(mx, my);
    }

    @Override
    void drag(double my) {
        if (!hereScroll.drag(my)) listScroll.drag(my);
    }

    @Override
    void scroll(double mx, double my, double amount) {
        if (!hereScroll.scrollable() || !hereScroll.scroll(mx, my, amount)) listScroll.scroll(mx, my, amount);
    }

    @Override
    void key(InputConstants.Key pressed) {
        if (BaseScreen.is(pressed, InputConstants.KEY_DOWN)) step(1);
        else if (BaseScreen.is(pressed, InputConstants.KEY_UP)) step(-1);
        else super.key(pressed);
    }

    private void step(int direction) {
        for (int i = 0, at = selected; i < lines.size(); i++) {
            at = at < 0 ? direction > 0 ? 0 : lines.size() - 1 : Math.floorMod(at + direction, lines.size());
            if (lines.get(at).action() == null) continue;
            selected = at;
            listScroll.show((at - 1) * ROW, (at + 2) * ROW);
            return;
        }
    }

    /** Enter: the line picked with the arrow keys. */
    @Override
    void confirm() {
        if (selected >= 0 && selected < lines.size() && lines.get(selected).action() != null) toggle(lines.get(selected).action());
    }

    // --- for the tests

    InputConstants.Key shownKey() {
        return key;
    }

    /** The middle of an action's line, scrolled into view. */
    double[] lineOf(Actions.Action action) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).action() != action) continue;
            listScroll.jumpTo(i * ROW - listScroll.height / 2.0);
            return new double[] {listScroll.x + 60, listScroll.y + i * ROW - listScroll.offset() + ROW / 2.0};
        }
        return null;
    }

    /** The middle of the remove button of the key's nth action. */
    double[] removeButton(int index) {
        if (2 * index >= hereButtons.size()) return null;
        FlatButton button = hereButtons.get(2 * index);
        return new double[] {button.x + button.width / 2.0, button.y + button.height / 2.0 + hereScroll.y - hereScroll.offset()};
    }
}
