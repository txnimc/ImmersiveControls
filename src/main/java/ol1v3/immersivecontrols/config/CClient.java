package ol1v3.immersivecontrols.config;

import ol1v3.immersivecontrols.layout.KeyboardLayout;
import toni.lib.config.ConfigBase;

public class CClient extends ConfigBase {

    public final ConfigBool replace = b(true, "Replace Controls Screen",
        "Open this mod's screen when the game opens its Controls screen.");
    public final ConfigEnum<KeyboardLayout> layout = e(KeyboardLayout.FULL, "Keyboard Layout",
        "The keyboard the screen draws: FULL is 100%, COMPACT 75%, SMALL 60%. The buttons on the screen change it.");

    @Override
    public String getName() {
        return "client";
    }
}
