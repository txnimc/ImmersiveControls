package ol1v3.immersivecontrols.client;

import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import ol1v3.immersivecontrols.config.AllConfigs;

/** Puts this mod's screen where the game would show its Controls screen, and opens the game's own ones on request. */
public final class ScreenSwap {
    /** The Controls screen asked for from this mod's screen: shown as it is, also when coming back to it. */
    private static WeakReference<Screen> wanted = new WeakReference<>(null);

    private ScreenSwap() {
    }

    /** Called with every screen the game is about to show. */
    public static Screen swap(Screen screen) {
        // exactly that class: another mod's own version of the screen is its business
        if (screen == null || screen.getClass() != ControlsScreen.class || screen == wanted.get()) return screen;
        if (!AllConfigs.client().replace.get()) return screen;
        return new ControlsMenuScreen(((ControlsScreen) screen).lastScreen);
    }

    public static void openVanillaControls(Screen from) {
        Minecraft minecraft = Minecraft.getInstance();
        Screen screen = new ControlsScreen(from, minecraft.options);
        wanted = new WeakReference<>(screen);
        minecraft.gui.setScreen(screen);
    }

    public static void openVanillaKeybinds(Screen from) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new KeyBindsScreen(from, minecraft.options));
    }
}
