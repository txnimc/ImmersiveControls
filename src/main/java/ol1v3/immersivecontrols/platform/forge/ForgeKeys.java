package ol1v3.immersivecontrols.platform.forge;

//? forge {
/*import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import ol1v3.immersivecontrols.platform.KeyPlatform;

public final class ForgeKeys implements KeyPlatform {
    private static final List<InputConstants.Key> CANDIDATES = java.util.stream.Stream.of(
        "left.control", "right.control", "left.shift", "right.shift", "left.alt", "right.alt", "left.win", "right.win")
        .map(id -> InputConstants.getKey("key.keyboard." + id)).toList();

    private record State(KeyModifier modifier, InputConstants.Key key) {
    }

    @Override
    public boolean hasModifiers() {
        return true;
    }

    @Override
    public List<InputConstants.Key> modifierKeys(KeyMapping mapping) {
        KeyModifier modifier = mapping.getKeyModifier();
        return modifier == KeyModifier.NONE ? List.of() : CANDIDATES.stream().filter(modifier::matches).toList();
    }

    @Override
    public boolean isModifierKey(InputConstants.Key key) {
        return key.getType() != InputConstants.Type.MOUSE && KeyModifier.isKeyCodeModifier(key);
    }

    @Override
    public Modifier modifier(KeyMapping mapping) {
        KeyModifier modifier = mapping.getKeyModifier();
        if (modifier == KeyModifier.NONE) return Modifier.NONE;
        if (modifier == KeyModifier.SHIFT) return Modifier.SHIFT;
        return modifier == KeyModifier.ALT ? Modifier.ALT : Modifier.CONTROL;
    }

    private static KeyModifier modifier(KeyMapping mapping, Modifier modifier) {
        if (modifier == null) return mapping.getKeyModifier();
        return switch (modifier) {
            case NONE -> KeyModifier.NONE;
            case CONTROL -> KeyModifier.CONTROL;
            case SHIFT -> KeyModifier.SHIFT;
            case ALT -> KeyModifier.ALT;
        };
    }

    @Override
    public void bind(KeyMapping mapping, Modifier modifier, InputConstants.Key key) {
        boolean plain = key.equals(InputConstants.UNKNOWN) || isModifierKey(key);
        mapping.setKeyModifierAndCode(plain ? KeyModifier.NONE : modifier(mapping, modifier), key);
    }

    @Override
    public void reset(KeyMapping mapping) {
        mapping.setToDefault();
    }

    @Override
    public Object state(KeyMapping mapping) {
        return new State(mapping.getKeyModifier(), mapping.getKey());
    }

    @Override
    public void restore(KeyMapping mapping, Object state) {
        State was = (State) state;
        mapping.setKeyModifierAndCode(was.modifier(), was.key());
    }

    // The loader's same() also says yes to the same key in two contexts that never meet, so those are asked first.
    private static boolean meet(KeyMapping a, KeyMapping b) {
        IKeyConflictContext one = a.getKeyConflictContext();
        IKeyConflictContext two = b.getKeyConflictContext();
        return one.conflicts(two) || two.conflicts(one);
    }

    @Override
    public boolean conflict(KeyMapping a, KeyMapping b) {
        return meet(a, b) && a.same(b) && !KeyPlatform.bothDefault(a, b);
    }

    @Override
    public boolean wouldConflict(KeyMapping a, Modifier modifier, InputConstants.Key key, KeyMapping b) {
        if (b.isUnbound() || !meet(a, b)) return false;
        KeyModifier mine = isModifierKey(key) ? KeyModifier.NONE : modifier(a, modifier);
        KeyModifier other = b.getKeyModifier();
        if (DEFAULTS_NEVER_CONFLICT && b.isDefault() && key.equals(a.getDefaultKey()) && mine == a.getDefaultKeyModifier()) return false;
        if (mine.matches(b.getKey()) || other.matches(key)) return true;
        if (!key.equals(b.getKey())) return false;
        return mine == other || a.getKeyConflictContext().conflicts(KeyConflictContext.IN_GAME) && (mine == KeyModifier.NONE || other == KeyModifier.NONE);
    }

    @Override
    public Component name(KeyMapping mapping) {
        return Component.translatable(mapping.getName());
    }
}
*///?}
