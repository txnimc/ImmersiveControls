package ol1v3.immersivecontrols.platform.fabric;

//? fabric {
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import ol1v3.immersivecontrols.platform.KeyPlatform;

/** Vanilla's rules: one key per binding, two bindings on the same key conflict. */
public final class FabricKeys implements KeyPlatform {
    @Override
    public boolean hasModifiers() {
        return false;
    }

    @Override
    public List<InputConstants.Key> modifierKeys(KeyMapping mapping) {
        return List.of();
    }

    @Override
    public boolean isModifierKey(InputConstants.Key key) {
        return false;
    }

    @Override
    public Modifier modifier(KeyMapping mapping) {
        return Modifier.NONE;
    }

    @Override
    public void bind(KeyMapping mapping, Modifier modifier, InputConstants.Key key) {
        mapping.setKey(key);
    }

    @Override
    public void reset(KeyMapping mapping) {
        mapping.setKey(mapping.getDefaultKey());
    }

    @Override
    public Object state(KeyMapping mapping) {
        return mapping.key;
    }

    @Override
    public void restore(KeyMapping mapping, Object state) {
        mapping.setKey((InputConstants.Key) state);
    }

    @Override
    public boolean conflict(KeyMapping a, KeyMapping b) {
        return a.same(b) && !KeyPlatform.bothDefault(a, b);
    }

    @Override
    public boolean wouldConflict(KeyMapping a, Modifier modifier, InputConstants.Key key, KeyMapping b) {
        return key.equals(b.key) && !(DEFAULTS_NEVER_CONFLICT && key.equals(a.getDefaultKey()) && b.isDefault());
    }

    @Override
    public Component name(KeyMapping mapping) {
        return Component.translatable(mapping.getName());
    }
}
//?}
