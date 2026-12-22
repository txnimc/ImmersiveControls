package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import ol1v3.immersivecontrols.ImmersiveControls;

/** From the ids of the drawn keys to the game's keys, and what to write on them. */
final class Keys {
    private static final String KEYBOARD = "key.keyboard.";
    private static final String MOUSE = "key.mouse.";
    private static final boolean MAC = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("mac");
    // 26.4 renamed two of them; its own "keypad.decimal" is another key
    //? if >=26.4 {
    private static final String DECIMAL = "keypad.period", MENU = "application";
    //?} else {
    /*private static final String DECIMAL = "keypad.decimal", MENU = "menu";
    *///?}

    private Keys() {
    }

    static InputConstants.Key keyboard(String id) {
        return InputConstants.getKey(KEYBOARD + switch (id) {
            case "keypad.decimal" -> DECIMAL;
            case "menu" -> MENU;
            default -> id;
        });
    }

    static InputConstants.Key mouse(String id) {
        return InputConstants.getKey(MOUSE + id);
    }

    static boolean isMouse(InputConstants.Key key) {
        return key.getType() == InputConstants.Type.MOUSE;
    }

    /** The key's name in the player's language and keyboard layout. A keypad key says that it is one. */
    static Component name(InputConstants.Key key) {
        String name = key.getName();
        if (name.startsWith(KEYBOARD + "keypad.") && Language.getInstance().has(name)) return Component.translatable(name);
        return key.getDisplayName();
    }

    /** What stands on the key: a short word for the long names, else the letter the player's own keyboard has there. */
    static Component legend(InputConstants.Key key) {
        String name = key.getName();
        String id = name;
        if (name.startsWith(KEYBOARD)) id = name.substring(KEYBOARD.length());
        else if (name.startsWith(MOUSE)) id = "mouse." + name.substring(MOUSE.length());
        if (id.equals(DECIMAL)) id = "keypad.decimal";
        else if (id.equals(MENU)) id = "menu";
        String shortName = ImmersiveControls.MOD_ID + ".legend." + id;
        if (MAC && Language.getInstance().has(shortName + ".mac")) return Component.translatable(shortName + ".mac");
        if (Language.getInstance().has(shortName)) return Component.translatable(shortName);
        return key.getDisplayName();
    }
}
