package ol1v3.immersivecontrols.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import ol1v3.immersivecontrols.ImmersiveControls;

/** This mod's own lines, from its language file. */
final class Text {
    private Text() {
    }

    static MutableComponent of(String key, Object... args) {
        return Component.translatable(ImmersiveControls.MOD_ID + "." + key, args);
    }

    /** "1 action" or "3 actions": the language file has a line for one and a line for more. */
    static MutableComponent count(String key, int count) {
        return count == 1 ? of(key + ".one") : of(key, count);
    }
}
