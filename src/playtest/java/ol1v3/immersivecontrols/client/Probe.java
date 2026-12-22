package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import ol1v3.immersivecontrols.model.KeyUses;

/** Lets the playtest checks see where things are on the screen; dev runs only. */
public final class Probe {
    private Probe() {
    }

    public static ControlsMenuScreen screen() {
        return Minecraft.getInstance().gui.screen() instanceof ControlsMenuScreen screen ? screen : null;
    }

    public static double[] key(String name) {
        return screen().keybinds().centerOf(name);
    }

    public static String state(String name) {
        KeyUses.State state = screen().actions().uses.state(name);
        return state.name().toLowerCase(java.util.Locale.ROOT);
    }

    private static Actions.Action action(KeyMapping mapping) {
        for (Actions.Action action : screen().actions().all) if (action.mapping == mapping) return action;
        return null;
    }

    public static double[] line(KeyMapping mapping) {
        return screen().dialog() instanceof KeyDialog dialog ? dialog.lineOf(action(mapping)) : null;
    }

    public static void pick(KeyMapping mapping) {
        screen().keybinds().pick(action(mapping));
    }

    public static double[] remove(int index) {
        return screen().dialog() instanceof KeyDialog dialog ? dialog.removeButton(index) : null;
    }

    public static double[] option(OptionInstance<?> option) {
        return screen().settings().controlOf(option);
    }

    /** A button by its text, those of an open dialog first. */
    public static double[] button(String text) {
        Dialog dialog = screen().dialog();
        for (FlatButton b : dialog != null ? dialog.buttons : screen().allButtons()) {
            if (b.label.text.getString().startsWith(text)) return new double[] {b.x + b.width / 2.0, b.y + b.height / 2.0};
        }
        return null;
    }

    public static String dialog() {
        Dialog dialog = screen() == null ? null : screen().dialog();
        return dialog == null ? "none" : dialog instanceof KeyDialog key ? key.shownKey().getName() : "confirm";
    }

    public static void type(String text) {
        ControlsMenuScreen screen = screen();
        (screen.dialog() != null ? screen.dialog().field() : screen.field()).setValue(text);
    }

    public static int settings() {
        return screen().settings().count();
    }

    public static int actions() {
        return screen().actions().all.size();
    }

    /** Draws as if the mouse were there; null: where it is. */
    public static void hover(double[] at) {
        BaseScreen.pointer = at;
    }

    public static InputConstants.Key bound(KeyMapping mapping) {
        return mapping.key;
    }
}
