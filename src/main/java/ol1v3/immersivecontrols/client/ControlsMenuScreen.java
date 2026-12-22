package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import ol1v3.immersivecontrols.model.Search;

/** The screen that stands in for the game's Controls screen: the two tabs, the search field and the buttons below. */
public final class ControlsMenuScreen extends BaseScreen {
    private static final int BAR = 18;

    final FrameClock clock = new FrameClock();
    private Actions actions;
    private KeybindsPage keybinds;
    private SettingsPage settings;
    private Page page;
    private Dialog dialog;

    private final List<FlatButton> buttons = new ArrayList<>();
    private FlatButton resetButton;
    private FlatButton clearButton;
    private FlatButton pressed;
    private int resetSeen = -1;
    private EditBox field;
    private int fieldX, fieldWidth, top;
    private String typed = "";
    private Search search = Search.NONE;

    public ControlsMenuScreen(Screen parent) {
        super(Component.translatable("controls.title"), parent);
    }

    // --- layout

    @Override
    protected void init() {
        if (actions == null) {
            actions = new Actions(font);
            keybinds = new KeybindsPage(this, font, actions);
            settings = new SettingsPage(this, font);
            page = keybinds;
        } else {
            // back from the game's own screen, where anything may have been changed
            actions.refresh();
        }
        arrange();
        if (dialog != null) showDialog(dialog);
    }

    private void arrange() {
        int margin = width < 400 ? 4 : 10;
        top = width < 400 ? 4 : 8;
        int inner = width - 2 * margin;
        buttons.clear();
        pressed = null;

        int at = margin;
        FlatButton keysTab = new FlatButton(font, Text.of("tab.keybinds"), () -> show(keybinds)).selected(page == keybinds);
        FlatButton settingsTab = new FlatButton(font, Text.of("tab.settings"), () -> show(settings)).selected(page == settings);
        for (FlatButton tab : List.of(keysTab, settingsTab)) {
            int w = Math.min(tab.naturalWidth() + 8, inner / 3);
            buttons.add(tab.at(at, top, w, BAR));
            at += w + 2;
        }

        fieldWidth = Math.min(200, margin + inner - at - 6);
        fieldX = margin + inner - fieldWidth;
        Component hint = Text.of(page == keybinds ? "search.keybinds" : "search.settings");
        if (field != null) removeWidget(field);
        field = new EditBox(font, fieldX + 6, top + 5, fieldWidth - 12 - BAR, 10, hint);
        field.setBordered(false);
        field.setMaxLength(64);
        field.setHint(hint.copy().withStyle(ChatFormatting.DARK_GRAY));
        field.setValue(typed);
        field.setResponder(this::typed);
        if (dialog == null) addWidget(field);
        clearButton = new FlatButton(font, Component.literal("x"), this::clearSearch).link().at(fieldX + fieldWidth - BAR, top, BAR, BAR);
        clearButton.active = !typed.isEmpty();

        int bottom = height - margin - BAR;
        FlatButton done = new FlatButton(font, CommonComponents.GUI_DONE, this::onClose).color(Ui.TEAL_LIGHT);
        int doneWidth = Math.max(60, done.naturalWidth());
        FlatButton vanilla = new FlatButton(font, Text.of("vanilla_keybinds"), () -> ScreenSwap.openVanillaKeybinds(this));
        resetButton = new FlatButton(font, Text.of("reset_all"), this::askResetAll);
        FlatButton controls = new FlatButton(font, Text.of("vanilla_controls"), () -> ScreenSwap.openVanillaControls(this)).link();
        // on a narrow window each tab leaves out what belongs to the other
        List<FlatButton> left = new ArrayList<>(List.of(vanilla));
        int need = vanilla.naturalWidth() + resetButton.naturalWidth() + controls.naturalWidth() + 16 + doneWidth;
        if (page == keybinds || need <= inner) left.add(resetButton);
        if (page == settings || need <= inner) left.add(controls);
        at = margin;
        int room = inner - doneWidth - 4;
        for (int i = 0; i < left.size(); i++) {
            FlatButton button = left.get(i);
            int w = Math.min(button.naturalWidth(), (margin + room - at) / (left.size() - i) - 4);
            buttons.add(button.at(at, bottom, w, BAR));
            at += w + 4;
        }
        buttons.add(done.at(margin + inner - doneWidth, bottom, doneWidth, BAR));
        resetSeen = -1;

        int pageY = top + BAR + 4;
        page.layout(margin, pageY, inner, bottom - 4 - pageY);
    }

    private void show(Page next) {
        if (page == next) return;
        keybinds.stopPicking();
        page = next;
        typed = "";
        search = Search.NONE;
        setFocused(null);
        arrange();
        page.searched();
    }

    // --- search

    Search search() {
        return search;
    }

    int searchLength() {
        return typed.trim().length();
    }

    private void typed(String text) {
        if (text.equals(typed)) return;
        typed = text;
        search = new Search(text);
        clearButton.active = !text.isEmpty();
        page.searched();
    }

    void clearSearch() {
        field.setValue("");
        setFocused(null);
    }

    // --- dialogs

    void openKey(InputConstants.Key key) {
        ignoreTyping = !Keys.isMouse(key) && keyDown;
        showDialog(new KeyDialog(this, font, actions, key));
    }

    private void askResetAll() {
        showDialog(new ConfirmDialog(this, font, Text.of("reset_all"), Text.count("reset_all.question", actions.changedCount()),
            Text.of("reset_all.yes"), actions::resetAll));
    }

    private void showDialog(Dialog next) {
        if (dialog != null && dialog.field() != null) removeWidget(dialog.field());
        dialog = next;
        removeWidget(field);
        setFocused(null);
        dialog.layout(width, height);
        if (dialog.field() != null) {
            addWidget(dialog.field());
            setFocused(dialog.field());
        }
    }

    void closeDialog() {
        if (dialog == null) return;
        if (dialog.field() != null) removeWidget(dialog.field());
        dialog = null;
        actions.forgetUndo();
        setFocused(null);
        addWidget(field);
    }

    // --- drawing

    @Override
    protected void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        clock.frame();
        if (resetSeen != actions.revision) {
            resetSeen = actions.revision;
            resetButton.active = actions.changedCount() > 0;
        }
        // under a dialog the mouse is nowhere
        int mx = dialog == null ? mouseX : -1000, my = dialog == null ? mouseY : -1000;
        g.fill(fieldX, top, fieldX + fieldWidth, top + BAR, field.isFocused() ? Ui.PANEL_HOVERED : Ui.PANEL);
        if (field.isFocused()) g.fill(fieldX, top + BAR - 1, fieldX + fieldWidth, top + BAR, Ui.TEAL_DIM);
        Draw.editBox(g, field, mx, my, partialTick);
        if (clearButton.active) clearButton.draw(g, clock, mx, my);
        page.draw(g, clock, mx, my);
        for (FlatButton button : buttons) button.draw(g, clock, mx, my);
        if (dialog != null) Draw.above(g, () -> dialog.draw(g, clock, mouseX, mouseY, partialTick));
    }

    //? if <1.20.5 {
    /*@Override
    public void tick() {
        field.tick();
        if (dialog != null && dialog.field() != null) dialog.field().tick();
    }
    *///?}

    // --- input

    @Override
    protected boolean click(double x, double y, int button) {
        if (dialog != null) return dialog.click(x, y, button);
        if (leftButton(button)) {
            FlatButton hit = clearButton.active && clearButton.over(x, y) ? clearButton : null;
            for (FlatButton b : buttons) if (b.active && b.over(x, y)) hit = b;
            if (hit != null) {
                hit.pressed = true;
                pressed = hit;
                return true;
            }
        }
        if (Ui.inside(x, y, fieldX, top, fieldWidth, BAR)) {
            keybinds.stopPicking();
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) field.setValue("");
            setFocused(field);
            // over the text the field itself puts the cursor where the click was
            return !field.isMouseOver(x, y);
        }
        setFocused(null);
        page.click(x, y, button);
        return true;
    }

    @Override
    protected void release(double x, double y, int button) {
        if (!leftButton(button)) return;
        if (dialog != null) {
            dialog.release(x, y);
            return;
        }
        FlatButton was = pressed;
        pressed = null;
        if (was == null) {
            page.release(x, y);
            return;
        }
        was.pressed = false;
        if (was.over(x, y)) {
            Draw.clickSound();
            was.action.run();
        }
    }

    @Override
    protected boolean drag(double x, double y) {
        if (dialog == null) return page.drag(x, y);
        dialog.drag(y);
        return false;
    }

    @Override
    protected boolean scroll(double x, double y, double amount) {
        if (dialog != null) dialog.scroll(x, y, amount);
        else page.scroll(x, y, amount);
        return true;
    }

    @Override
    protected boolean key(InputConstants.Key key, boolean control) {
        if (is(key, InputConstants.KEY_ESCAPE)) {
            if (dialog != null) closeDialog();
            else if (keybinds.stopPicking()) return true;
            else if (!typed.isEmpty()) clearSearch();
            else if (getFocused() != null) setFocused(null);
            else onClose();
            return true;
        }
        if (dialog == null && control && is(key, InputConstants.KEY_F)) {
            keybinds.stopPicking();
            setFocused(field);
            return true;
        }
        return false;
    }

    @Override
    protected void unusedKey(InputConstants.Key key) {
        if (dialog != null) dialog.key(key);
        // what a text field has no use for (Shift, F keys) isn't meant for the keyboard either while it is typed in
        else if (getFocused() == null) page.key(key);
    }

    @Override
    public void removed() {
        Minecraft.getInstance().options.save();
    }

    // --- for the tests

    KeybindsPage keybinds() {
        return keybinds;
    }

    SettingsPage settings() {
        return settings;
    }

    Dialog dialog() {
        return dialog;
    }

    Actions actions() {
        return actions;
    }

    List<FlatButton> allButtons() {
        List<FlatButton> all = new ArrayList<>(buttons);
        if (page == keybinds) all.addAll(keybinds.buttons());
        return all;
    }

    EditBox field() {
        return field;
    }
}
