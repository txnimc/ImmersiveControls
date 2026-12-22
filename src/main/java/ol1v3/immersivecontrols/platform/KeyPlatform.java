package ol1v3.immersivecontrols.platform;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

/**
 * What the loaders do differently with key bindings: Forge and NeoForge add a modifier (Ctrl, Shift, Alt) and a
 * context (in game, in screens) to each. Client only; each loader's client entry passes its own.
 */
public interface KeyPlatform {
    enum Modifier {
        NONE, CONTROL, SHIFT, ALT
    }

    /**
     * The game itself doesn't warn about two actions that are both on their default key (the F3 combinations since
     * 1.21.9 share letters with the movement keys).
     */
    //? if >=26.1 {
    boolean DEFAULTS_NEVER_CONFLICT = true;
    //?} else {
    /*boolean DEFAULTS_NEVER_CONFLICT = false;
    *///?}

    /** Whether bindings can have a modifier on this loader. */
    boolean hasModifiers();

    /** The keys that count as the binding's modifier. */
    List<InputConstants.Key> modifierKeys(KeyMapping mapping);

    /** Whether a key is itself Ctrl, Shift or Alt, and so can't be combined with one. */
    boolean isModifierKey(InputConstants.Key key);

    /** The binding's modifier as this mod knows it. */
    Modifier modifier(KeyMapping mapping);

    /** Puts a binding on a key. A null modifier keeps the one it has. */
    void bind(KeyMapping mapping, Modifier modifier, InputConstants.Key key);

    void reset(KeyMapping mapping);

    /** The binding's key and modifier, to be put back with {@link #restore}. */
    Object state(KeyMapping mapping);

    void restore(KeyMapping mapping, Object state);

    boolean conflict(KeyMapping a, KeyMapping b);

    /** Whether {@code a} would conflict with {@code b} on that key; a null modifier is the one it has. */
    boolean wouldConflict(KeyMapping a, Modifier modifier, InputConstants.Key key, KeyMapping b);

    Component name(KeyMapping mapping);

    /** Whether both are where they are by default and the game says nothing about that. */
    static boolean bothDefault(KeyMapping a, KeyMapping b) {
        return DEFAULTS_NEVER_CONFLICT && a.isDefault() && b.isDefault();
    }

    static KeyPlatform get() {
        return Holder.current;
    }

    static void set(KeyPlatform platform) {
        Holder.current = platform;
    }

    final class Holder {
        private static KeyPlatform current;

        private Holder() {
        }
    }
}
