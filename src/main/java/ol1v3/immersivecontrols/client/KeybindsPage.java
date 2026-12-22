package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import ol1v3.immersivecontrols.config.AllConfigs;
import ol1v3.immersivecontrols.layout.KeyShape;
import ol1v3.immersivecontrols.layout.KeyboardLayout;
import ol1v3.immersivecontrols.layout.MouseLayout;
import ol1v3.immersivecontrols.model.KeyUses;
import ol1v3.immersivecontrols.model.Search;

/**
 * The keyboard, the mouse, the keys neither of them shows, and a panel that tells about the key under the mouse, the
 * search results or what the colors mean.
 */
final class KeybindsPage implements Page {
    private static final int BAR = 16;
    private static final int GAP = 3;
    private static final int ROW = 13;

    private record InfoRow(Label left, Label right, int leftColor, int rightColor, boolean warning) {
    }

    private final ControlsMenuScreen screen;
    private final Font font;
    private final Actions actions;

    private int x, y, width, height;
    private int boardY, boardHeight, lowerY, lowerHeight, mouseWidth, othersX, othersWidth, infoX, infoWidth;
    private int bodyX, bodyY, bodyWidth, bodyHeight;
    private double scale = 1;

    private final List<FlatButton> buttons = new ArrayList<>();
    private FlatButton conflictButton;
    private int legendX, legendRoom, legendNeed;
    private final List<KeyCap> board = new ArrayList<>();
    private final List<KeyCap> others = new ArrayList<>();
    private final ScrollArea othersScroll = new ScrollArea();
    private final ScrollArea resultScroll = new ScrollArea();
    private int seen = -1;

    private KeyCap hovered;
    private KeyCap pressed;
    private FlatButton pressedButton;
    /** Which conflict is being looked at, or -1. */
    private int conflict = -1;
    /** The key the panel tells about while the mouse is nowhere, and until when (0: until something else is). */
    private String pinned;
    private long pinnedUntil;
    /** The action that is waiting for a key. */
    private Actions.Action picking;
    private Label pickText;

    private List<Actions.Action> results = List.of();
    private final Label othersTitle;
    private final Label resultsHint;
    private Label resultsTitle;
    private final Label nothingFound;
    private final Label[] legend;
    private List<FormattedCharSequence> hint = List.of();

    // what the panel shows now, remade when one of these changes
    private String infoKey;
    private int infoRevision = -1;
    private Actions.Action infoPicking;
    private Label infoTitle;
    private Label infoCount;
    private final List<InfoRow> infoRows = new ArrayList<>();

    KeybindsPage(ControlsMenuScreen screen, Font font, Actions actions) {
        this.screen = screen;
        this.font = font;
        this.actions = actions;
        othersTitle = new Label(font, Text.of("other_keys"));
        resultsHint = new Label(font, Text.of("results.hint"));
        nothingFound = new Label(font, Text.of("results.none"));
        legend = new Label[] {
            new Label(font, Text.of("state.unused")), new Label(font, Text.of("state.one")),
            new Label(font, Text.of("state.shared")), new Label(font, Text.of("state.conflict"))};
    }

    // --- layout

    @Override
    public void layout(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        arrange();
    }

    private void arrange() {
        seen = actions.revision;
        scale = Draw.guiScale();
        int guiScale = Math.max(1, (int) Math.round(scale));
        KeyboardLayout layout = AllConfigs.client().layout.get();
        int pad = width < 400 ? 3 : 6;

        // the keyboard is as large as the window lets it, with room kept for the panels below
        int lowerLeast = Math.max(60, Math.min(130, height * 30 / 100));
        double roomX = (width - 2 * pad) * scale;
        double roomY = (height - BAR - 2 * GAP - lowerLeast - 2 * pad) * scale;
        int unit = Math.max(6, (int) Math.min(roomX / layout.width, roomY / layout.height));
        boardY = y + BAR + GAP;
        boardHeight = (int) Math.ceil(layout.height * unit / scale) + 2 * pad;
        lowerHeight = Math.min(150, y + height - boardY - boardHeight - GAP);
        lowerY = y + height - lowerHeight;
        boardHeight = lowerY - GAP - boardY;

        board.clear();
        Set<String> shown = new HashSet<>();
        int left = (int) Math.round((x + width / 2.0) * scale - layout.width * unit / 2.0);
        int top = (int) Math.round((boardY + boardHeight / 2.0) * scale - layout.height * unit / 2.0);
        for (KeyShape shape : layout.keys) addCap(shape, Keys.keyboard(shape.id()), left, top, unit, guiScale, shown);

        int mouseUnit = Math.max(4, (int) ((lowerHeight - 2 * pad) * scale / MouseLayout.HEIGHT));
        mouseWidth = (int) Math.ceil(MouseLayout.WIDTH * mouseUnit / scale) + 2 * pad + 4;
        left = (int) Math.round((x + mouseWidth / 2.0) * scale - MouseLayout.WIDTH * mouseUnit / 2);
        top = (int) Math.round((lowerY + lowerHeight / 2.0) * scale - MouseLayout.HEIGHT * mouseUnit / 2);
        bodyX = left + Math.round(MouseLayout.BODY.x() * mouseUnit);
        bodyY = top;
        bodyWidth = Math.round(MouseLayout.BODY.width() * mouseUnit);
        bodyHeight = Math.round(MouseLayout.BODY.height() * mouseUnit);
        for (KeyShape shape : MouseLayout.BUTTONS) addCap(shape, Keys.mouse(shape.id()), left, top, mouseUnit, guiScale, shown);

        // everything bound to a key that isn't drawn
        List<InputConstants.Key> hidden = new ArrayList<>();
        for (KeyUses.Use use : actions.uses.all()) {
            if (!shown.contains(use.key)) hidden.add(actions.all.get(use.actions().get(0)).mapping.key);
        }
        // F1 to F12 and the like in their order
        hidden.sort(java.util.Comparator.comparing(InputConstants.Key::getType).thenComparingInt(InputConstants.Key::getValue));
        others.clear();
        int rest = x + mouseWidth + GAP;
        int restWidth = x + width - rest;
        othersWidth = hidden.isEmpty() ? 0 : Math.min(260, restWidth * 40 / 100);
        othersX = rest;
        infoX = hidden.isEmpty() ? rest : rest + othersWidth + GAP;
        infoWidth = x + width - infoX;
        if (!hidden.isEmpty()) arrangeOthers(hidden, guiScale);

        arrangeBar(layout);
        hint = font.split(Text.of("hint"), Math.max(20, infoWidth - 12));
        hovered = null;
        pressed = null;
        infoRevision = -1;
        marks();
    }

    private void addCap(KeyShape shape, InputConstants.Key key, int left, int top, int unit, int guiScale, Set<String> shown) {
        KeyCap cap = new KeyCap(font, key);
        int gap = Math.max(1, unit / 16);
        int x0 = left + Math.round(shape.x() * unit), y0 = top + Math.round(shape.y() * unit);
        cap.place(x0, y0, left + Math.round(shape.right() * unit) - gap - x0, top + Math.round(shape.bottom() * unit) - gap - y0);
        cap.update(actions, guiScale, true);
        board.add(cap);
        shown.add(cap.name);
    }

    private void arrangeOthers(List<InputConstants.Key> keys, int guiScale) {
        int areaY = lowerY + 15;
        int areaWidth = othersWidth - 8;
        int capHeight = (int) Math.round(15 * scale);
        int gap = Math.max(1, (int) Math.round(2 * scale));
        int room = (int) ((areaWidth - ScrollArea.BAR - 2) * scale);
        int px = 0, py = 0;
        for (InputConstants.Key key : keys) {
            KeyCap cap = new KeyCap(font, key);
            int capWidth = Math.min(room, cap.naturalWidth(capHeight, guiScale));
            if (px > 0 && px + capWidth > room) {
                px = 0;
                py += capHeight + gap;
            }
            cap.place((int) Math.round((othersX + 4) * scale) + px, py, capWidth, capHeight);
            cap.update(actions, guiScale, false);
            others.add(cap);
            px += capWidth + gap;
        }
        othersScroll.bounds(othersX + 4, areaY, areaWidth, lowerY + lowerHeight - 4 - areaY, (int) Math.ceil((py + capHeight) / scale));
    }

    private void arrangeBar(KeyboardLayout layout) {
        buttons.clear();
        int at = x;
        if (picking != null) {
            FlatButton cancel = new FlatButton(font, CommonComponents.GUI_CANCEL, this::stopPicking);
            int w = cancel.naturalWidth();
            buttons.add(cancel.at(x + width - w, y, w, BAR));
            return;
        }
        for (KeyboardLayout choice : KeyboardLayout.values()) {
            FlatButton button = new FlatButton(font, Component.literal(choice.label), () -> choose(choice)).at(at, y, 36, BAR).selected(choice == layout);
            buttons.add(button);
            at += 36 + 2;
        }
        int conflicts = actions.uses.conflictKeys().size();
        Component text = conflicts == 0 ? Text.of("conflicts.none")
            : conflict >= 0 ? Text.of("conflicts.step", conflict + 1, conflicts) : Text.count("conflicts", conflicts);
        conflictButton = new FlatButton(font, text, this::nextConflict).color(Ui.RED).selected(conflict >= 0);
        conflictButton.active = conflicts > 0;
        int w = Math.min(conflictButton.naturalWidth(), x + width - at - 4);
        buttons.add(conflictButton.at(x + width - w, y, w, BAR));
        legendX = at + 8;
        legendRoom = conflictButton.x - 8 - legendX;
        legendNeed = -12;
        for (Label label : legend) legendNeed += label.width() + 24;
    }

    private void choose(KeyboardLayout layout) {
        AllConfigs.client().layout.set(layout);
        AllConfigs.client().save();
        othersScroll.jumpTo(0);
        arrange();
    }

    // --- search, conflicts, picking

    private boolean searching() {
        return !screen.search().empty();
    }

    @Override
    public void searched() {
        conflict = -1;
        pinned = null;
        resultScroll.jumpTo(0);
        arrangeBar(AllConfigs.client().layout.get());
        marks();
    }

    /** Which keys stand out and which stand back. */
    private void marks() {
        Search search = screen.search();
        boolean searching = !search.empty();
        results = searching ? actions.all.stream().filter(action -> action.matches(search)).toList() : List.of();
        resultsTitle = new Label(font, Text.count("results", results.size()));
        Set<String> found = new HashSet<>();
        for (Actions.Action action : results) if (action.key != null) found.add(action.key);
        for (List<KeyCap> caps : List.of(board, others)) {
            for (KeyCap cap : caps) {
                if (searching) {
                    cap.marked = found.contains(cap.name) || search.is(Search.normal(cap.key.getDisplayName().getString()))
                        || search.matches(Search.normal(Keys.name(cap.key).getString())) && screen.searchLength() > 1;
                    cap.dimmed = !cap.marked;
                } else {
                    cap.marked = cap.name.equals(pinned);
                    cap.dimmed = conflict >= 0 && cap.state != KeyUses.State.CONFLICT;
                }
            }
        }
    }

    private void nextConflict() {
        List<String> keys = actions.uses.conflictKeys();
        if (searching()) screen.clearSearch();
        conflict = conflict + 1 < keys.size() ? conflict + 1 : -1;
        pinned = conflict < 0 ? null : keys.get(conflict);
        pinnedUntil = 0;
        for (KeyCap cap : others) {
            int top = (int) (cap.y / scale);
            if (cap.name.equals(pinned)) othersScroll.show(top, top + (int) Math.ceil(cap.height / scale));
        }
        arrangeBar(AllConfigs.client().layout.get());
        marks();
    }

    private void pin(String key, long millis) {
        pinned = key;
        pinnedUntil = System.currentTimeMillis() + millis;
        marks();
    }

    void pick(Actions.Action action) {
        picking = action;
        pickText = new Label(font, action.key == null ? Text.of("pick", action.name.text) : Text.of("pick.bound", action.name.text, action.keyLabel.text));
        conflict = -1;
        pinned = null;
        screen.setFocused(null);
        arrangeBar(AllConfigs.client().layout.get());
    }

    boolean stopPicking() {
        if (picking == null) return false;
        picking = null;
        arrangeBar(AllConfigs.client().layout.get());
        return true;
    }

    /** A key was clicked or pressed: gives it to the waiting action, or opens it. */
    private void use(InputConstants.Key key) {
        Draw.clickSound();
        if (picking == null) {
            screen.openKey(key);
            return;
        }
        actions.bind(picking, null, key);
        picking = null;
        screen.clearSearch();
        arrange();
        pin(key.getName(), 2500);
    }

    // --- drawing

    private KeyCap capAt(double mx, double my) {
        double px = mx * scale, py = my * scale;
        for (KeyCap cap : board) if (cap.contains(px, py)) return cap;
        if (!others.isEmpty() && othersScroll.overContent(mx, my)) {
            py = (my - othersScroll.y + othersScroll.offset()) * scale;
            for (KeyCap cap : others) if (cap.contains(px, py)) return cap;
        }
        return null;
    }

    @Override
    public void draw(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        if (conflict >= actions.uses.conflictKeys().size()) {
            conflict = -1;
            pinned = null;
        }
        if (seen != actions.revision) arrange();
        if (pinned != null && pinnedUntil > 0 && System.currentTimeMillis() > pinnedUntil) {
            pinned = null;
            pinnedUntil = 0;
            marks();
        }
        hovered = capAt(mouseX, mouseY);

        drawBar(g, clock, mouseX, mouseY);
        g.fill(x, boardY, x + width, boardY + boardHeight, Ui.PANEL);
        g.fill(x, lowerY, x + mouseWidth, lowerY + lowerHeight, Ui.PANEL);
        g.fill(infoX, lowerY, infoX + infoWidth, lowerY + lowerHeight, Ui.PANEL);

        for (KeyCap cap : board) cap.animate(clock, cap == hovered);
        float pulse = 0.5f + 0.5f * (float) Math.sin(System.nanoTime() / 1e9 * 5);
        Draw.inPixels(g, () -> {
            drawMouseBody(g);
            for (KeyCap cap : board) cap.drawBody(g, cap == pressed && cap == hovered, pulse);
            for (KeyCap cap : board) cap.drawText(g, cap == pressed && cap == hovered);
        });
        if (!others.isEmpty()) drawOthers(g, clock, mouseX, mouseY, pulse);
        drawInfo(g, clock, mouseX, mouseY);
    }

    private void drawBar(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        if (picking != null) {
            int room = buttons.get(0).x - x - 2;
            g.fill(x, y, x + room, y + BAR, 0xE0123530);
            g.fill(x, y, x + 2, y + BAR, Ui.TEAL);
            pickText.draw(g, x + 8, y + 4, room - 14, Ui.TEAL_LIGHT);
        } else {
            // with too little room here, the panel below explains the colors
            if (legendNeed <= legendRoom) {
                int at = legendX + (legendRoom - legendNeed) / 2;
                for (int i = 0; i < legend.length; i++) {
                    drawSwatch(g, at, y + 4, KeyUses.State.values()[i]);
                    legend[i].draw(g, at + 12, y + 4, legend[i].width(), Ui.GRAY);
                    at += legend[i].width() + 24;
                }
            }
        }
        for (FlatButton button : buttons) button.draw(g, clock, mouseX, mouseY);
    }

    private void drawSwatch(GuiGraphicsExtractor g, int left, int top, KeyUses.State state) {
        int border = switch (state) {
            case UNUSED -> 0xFF4B5557;
            case ONE -> 0xFF5C9E92;
            case SHARED -> Ui.BLUE;
            case CONFLICT -> Ui.RED;
        };
        g.fill(left, top, left + 8, top + 8, border);
        g.fill(left + 1, top + 1, left + 7, top + 7, Ui.mix(border, 0xFF101213, 0.7f));
        if (state == KeyUses.State.SHARED) {
            g.fill(left + 2, top + 3, left + 3, top + 5, Ui.WHITE);
            g.fill(left + 5, top + 3, left + 6, top + 5, Ui.WHITE);
        } else if (state == KeyUses.State.CONFLICT) {
            g.fill(left + 3, top + 1, left + 5, top + 5, Ui.WHITE);
            g.fill(left + 3, top + 6, left + 5, top + 7, Ui.WHITE);
        }
    }

    private void drawMouseBody(GuiGraphicsExtractor g) {
        int edge = Math.max(1, bodyWidth / 60);
        int round = Math.max(2, bodyWidth / 12);
        body(g, bodyX, bodyY, bodyWidth, bodyHeight, round, 0xFF3B4345);
        body(g, bodyX + edge, bodyY + edge, bodyWidth - 2 * edge, bodyHeight - 2 * edge, round, 0xFF14181A);
    }

    /** A box with stepped round corners. */
    private static void body(GuiGraphicsExtractor g, int x, int y, int w, int h, int round, int color) {
        int half = round / 2;
        g.fill(x + round, y, x + w - round, y + h, color);
        g.fill(x + half, y + half, x + round, y + h - half, color);
        g.fill(x + w - round, y + half, x + w - half, y + h - half, color);
        g.fill(x, y + round, x + half, y + h - round, color);
        g.fill(x + w - half, y + round, x + w, y + h - round, color);
    }

    private void drawOthers(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY, float pulse) {
        g.fill(othersX, lowerY, othersX + othersWidth, lowerY + lowerHeight, Ui.PANEL);
        othersTitle.draw(g, othersX + 6, lowerY + 4, othersWidth - 12, Ui.TEAL);
        othersScroll.frame(clock);
        for (KeyCap cap : others) cap.animate(clock, cap == hovered);
        g.enableScissor(othersScroll.x, othersScroll.y, othersScroll.x + othersScroll.width, othersScroll.y + othersScroll.height);
        Draw.shifted(g, othersScroll.y - othersScroll.offset(), pulse, (graphics, bright) -> Draw.inPixels(graphics, () -> {
            for (KeyCap cap : others) cap.drawBody(graphics, cap == pressed && cap == hovered, bright);
            for (KeyCap cap : others) cap.drawText(graphics, cap == pressed && cap == hovered);
        }));
        g.disableScissor();
        othersScroll.drawBar(g, clock, mouseX, mouseY);
    }

    private void drawInfo(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        String key = hovered != null ? hovered.name : searching() ? null : pinned;
        if (key != null) {
            KeyCap cap = hovered != null ? hovered : cap(key);
            if (cap != null) {
                drawKeyInfo(g, cap);
                return;
            }
        }
        if (searching()) drawResults(g, clock, mouseX, mouseY);
        else drawHint(g);
    }

    private KeyCap cap(String key) {
        for (KeyCap cap : board) if (cap.name.equals(key)) return cap;
        for (KeyCap cap : others) if (cap.name.equals(key)) return cap;
        return null;
    }

    private void drawHint(GuiGraphicsExtractor g) {
        int at = lowerY + 6;
        for (FormattedCharSequence line : hint) {
            g.text(font, line, infoX + 6, at, Ui.WHITE, true);
            at += 10;
        }
        at += 4;
        if (picking == null && legendNeed <= legendRoom) return;
        int left = infoX + 6;
        for (int i = 0; i < legend.length; i++) {
            int need = 13 + legend[i].width();
            if (left > infoX + 6 && left + need > infoX + infoWidth - 6) {
                left = infoX + 6;
                at += 11;
            }
            if (at + 9 > lowerY + lowerHeight) return;
            drawSwatch(g, left, at, KeyUses.State.values()[i]);
            legend[i].draw(g, left + 13, at, infoWidth - 25, Ui.GRAY);
            left += need + 10;
        }
    }

    private void drawResults(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY) {
        int head = resultsTitle.width() + 10;
        resultsTitle.draw(g, infoX + 6, lowerY + 4, infoWidth - 12, Ui.TEAL);
        if (results.isEmpty()) {
            nothingFound.draw(g, infoX + 6, lowerY + 18, infoWidth - 12, Ui.GRAY);
            return;
        }
        resultsHint.drawRight(g, infoX + infoWidth - 6, lowerY + 4, infoWidth - 12 - head, Ui.DARK_GRAY);
        resultScroll.bounds(infoX + 3, lowerY + 15, infoWidth - 6, lowerHeight - 18, results.size() * ROW);
        resultScroll.frame(clock);
        int right = resultScroll.x + resultScroll.contentWidth();
        g.enableScissor(resultScroll.x, resultScroll.y, resultScroll.x + resultScroll.width, resultScroll.y + resultScroll.height);
        int first = resultScroll.offset() / ROW;
        for (int i = first; i < results.size(); i++) {
            int top = resultScroll.y + i * ROW - resultScroll.offset();
            if (top >= resultScroll.y + resultScroll.height) break;
            Actions.Action action = results.get(i);
            boolean over = resultScroll.overContent(mouseX, mouseY) && mouseY >= top && mouseY < top + ROW;
            g.fill(resultScroll.x, top, right, top + ROW - 1, over ? Ui.PANEL_HOVERED : Ui.PANEL_LIGHT);
            int keyRoom = Math.min(action.keyLabel.width(), (right - resultScroll.x) * 2 / 5);
            action.keyLabel.drawRight(g, right - 4, top + 2, keyRoom, keyColor(action));
            action.name.draw(g, resultScroll.x + 4, top + 2, right - resultScroll.x - 14 - keyRoom, over ? Ui.TEAL_LIGHT : Ui.WHITE);
        }
        g.disableScissor();
        resultScroll.drawBar(g, clock, mouseX, mouseY);
    }

    private int keyColor(Actions.Action action) {
        return action.key == null ? Ui.DARK_GRAY : actions.uses.conflicting(action.index) ? Ui.RED : Ui.TEAL;
    }

    private void drawKeyInfo(GuiGraphicsExtractor g, KeyCap cap) {
        if (!cap.name.equals(infoKey) || infoRevision != actions.revision || infoPicking != picking) makeInfo(cap);
        int left = infoX + 6, right = infoX + infoWidth - 6;
        infoCount.drawRight(g, right, lowerY + 5, (right - left) / 2, cap.state == KeyUses.State.CONFLICT ? Ui.RED : Ui.GRAY);
        infoTitle.draw(g, left, lowerY + 5, right - left - infoCount.width((right - left) / 2) - 8, Ui.TEAL);
        g.fill(left, lowerY + 16, right, lowerY + 17, 0x30FFFFFF);
        int at = lowerY + 21;
        int fits = (lowerY + lowerHeight - 2 - at) / 11;
        int count = infoRows.size() > fits ? fits - 1 : infoRows.size();
        for (int i = 0; i < count; i++) {
            InfoRow row = infoRows.get(i);
            int start = left;
            if (row.warning()) {
                g.text(font, "!", left, at, Ui.RED, true);
                start += 6;
            }
            int rightRoom = row.right() == null ? 0 : Math.min(row.right().width(), (right - left) * 9 / 20);
            row.left().draw(g, start, at, right - start - rightRoom - (rightRoom > 0 ? 8 : 0), row.leftColor());
            if (row.right() != null) row.right().drawRight(g, right, at, rightRoom, row.rightColor());
            at += 11;
        }
        if (count >= 0 && count < infoRows.size()) g.text(font, "+" + (infoRows.size() - count), left, at, Ui.GRAY, true);
    }

    private void makeInfo(KeyCap cap) {
        infoKey = cap.name;
        infoRevision = actions.revision;
        infoPicking = picking;
        infoTitle = new Label(font, Keys.name(cap.key));
        infoRows.clear();
        List<Actions.Action> here = actions.on(cap.key);
        infoCount = new Label(font, here.isEmpty() ? Text.of("state.unused") : Text.count("actions", here.size()));
        if (picking != null) {
            Actions.Action other = actions.wouldConflict(picking, null, cap.key);
            infoRows.add(new InfoRow(new Label(font, Text.of("pick.here", picking.name.text)), null, Ui.TEAL_LIGHT, 0, false));
            if (other != null) infoRows.add(new InfoRow(new Label(font, Text.of("conflicts_with", other.name.text)), null, Ui.RED, 0, true));
        }
        for (Actions.Action action : here) {
            boolean clash = actions.uses.conflicting(action.index);
            Label right = action.category;
            int color = Ui.GRAY;
            if (clash) {
                // an action on another key can be in the way too: Shift+E and what is on Shift
                Actions.Action other = actions.all.get(Math.max(0, actions.uses.conflictOf(action.index)));
                if (!action.key.equals(other.key)) {
                    right = new Label(font, Text.of("conflicts_with", other.name.text));
                    color = Ui.RED;
                }
            }
            // with a modifier the key alone doesn't say it: "Ctrl + G"
            if (color == Ui.GRAY && !action.keyLabel.text.getString().equals(action.mapping.key.getDisplayName().getString())) right = action.keyLabel;
            infoRows.add(new InfoRow(action.name, right, clash ? 0xFFFFC2BC : Ui.WHITE, color, clash));
        }
        if (here.isEmpty() && picking == null) infoRows.add(new InfoRow(new Label(font, Text.of("nothing_here")), null, Ui.GRAY, 0, false));
    }

    // --- input

    @Override
    public boolean click(double mx, double my, int button) {
        if (!BaseScreen.leftButton(button)) {
            if (picking == null) return false;
            use(InputConstants.Type.MOUSE.getOrCreate(button));
            return true;
        }
        for (FlatButton b : buttons) {
            if (b.active && b.over(mx, my)) {
                b.pressed = true;
                pressedButton = b;
                return true;
            }
        }
        if (!others.isEmpty() && othersScroll.click(mx, my)) return true;
        pressed = capAt(mx, my);
        if (pressed != null) return true;
        if (searching() && !results.isEmpty()) {
            if (resultScroll.click(mx, my)) return true;
            if (resultScroll.overContent(mx, my)) {
                int row = (int) (my - resultScroll.y + resultScroll.offset()) / ROW;
                if (row >= 0 && row < results.size()) {
                    Draw.clickSound();
                    pick(results.get(row));
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void release(double mx, double my) {
        othersScroll.release();
        resultScroll.release();
        FlatButton button = pressedButton;
        pressedButton = null;
        if (button != null) {
            button.pressed = false;
            if (button.over(mx, my)) {
                Draw.clickSound();
                button.action.run();
            }
        }
        KeyCap cap = pressed;
        pressed = null;
        if (cap != null && cap == capAt(mx, my)) use(cap.key);
    }

    @Override
    public boolean drag(double mx, double my) {
        return othersScroll.drag(my) || resultScroll.drag(my);
    }

    @Override
    public boolean scroll(double mx, double my, double amount) {
        return !others.isEmpty() && othersScroll.scroll(mx, my, amount) || searching() && resultScroll.scroll(mx, my, amount);
    }

    /** Pressing a key on the real keyboard is the same as clicking it on the drawn one. */
    @Override
    public boolean key(InputConstants.Key key) {
        if (key.equals(InputConstants.UNKNOWN)) return false;
        use(key);
        return true;
    }

    // --- for the tests

    List<FlatButton> buttons() {
        return buttons;
    }

    double[] centerOf(String key) {
        KeyCap cap = cap(key);
        if (cap == null) return null;
        double cy = cap.y + cap.height / 2.0;
        boolean other = others.contains(cap);
        return new double[] {(cap.x + cap.width / 2.0) / scale, cy / scale + (other ? othersScroll.y - othersScroll.offset() : 0)};
    }
}
