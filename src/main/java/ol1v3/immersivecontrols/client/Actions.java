package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import ol1v3.immersivecontrols.ImmersiveControls;
import ol1v3.immersivecontrols.model.KeyUses;
import ol1v3.immersivecontrols.model.Search;
import ol1v3.immersivecontrols.platform.KeyPlatform;

/**
 * Every action in the game that can have a key, in the order of the game's own list, and which key each has. Sorted
 * and measured once; {@link #revision} goes up when a binding changed, which is when anything made from it is remade.
 */
final class Actions {
    static final class Action {
        final KeyMapping mapping;
        final int index;
        final Label name;
        final Label category;
        private final String searchText;
        /** The save name of its key, or null when it has none. */
        String key;
        Label keyLabel;
        private String keySearch;
        boolean changed;

        private Action(Font font, KeyMapping mapping, int index) {
            this.mapping = mapping;
            this.index = index;
            this.name = new Label(font, KeyPlatform.get().name(mapping));
            this.category = new Label(font, categoryName(mapping));
            this.searchText = Search.normal(name.text.getString() + " " + category.text.getString());
        }

        boolean matches(Search search) {
            return key != null && search.is(keySearch) || search.matches(searchText);
        }
    }

    final List<Action> all = new ArrayList<>();
    KeyUses uses;
    int revision;
    private final Font font;
    private Action undoAction;
    private Object undoState;

    Actions(Font font) {
        this.font = font;
        KeyMapping[] mappings = Minecraft.getInstance().options.keyMappings.clone();
        try {
            Arrays.sort(mappings);
        } catch (RuntimeException e) {
            ImmersiveControls.LOG.warn("A mod's key binding can't be sorted, showing them as they come", e);
        }
        for (KeyMapping mapping : mappings) all.add(new Action(font, mapping, all.size()));
        refresh();
    }

    private static Component categoryName(KeyMapping mapping) {
        //? if >=26.1 {
        return mapping.getCategory().label();
        //?} else {
        /*return Component.translatable(mapping.getCategory());
        *///?}
    }

    /** Reads every binding again. */
    void refresh() {
        KeyPlatform platform = KeyPlatform.get();
        List<KeyUses.Bind> binds = new ArrayList<>(all.size());
        for (Action action : all) {
            KeyMapping mapping = action.mapping;
            action.changed = !mapping.isDefault();
            action.key = mapping.isUnbound() ? null : mapping.key.getName();
            Component keyText = action.key == null ? Component.translatable(ImmersiveControls.MOD_ID + ".not_bound") : mapping.getTranslatedKeyMessage();
            action.keyLabel = new Label(font, keyText);
            action.keySearch = Search.normal(keyText.getString());
            List<String> modifiers = action.key == null ? List.of() : platform.modifierKeys(mapping).stream().map(InputConstants.Key::getName).toList();
            binds.add(new KeyUses.Bind(action.key, modifiers));
        }
        uses = new KeyUses(binds, (a, b) -> platform.conflict(all.get(a).mapping, all.get(b).mapping));
        revision++;
    }

    List<Action> on(InputConstants.Key key) {
        KeyUses.Use use = uses.on(key.getName());
        return use == null ? List.of() : use.actions().stream().map(all::get).toList();
    }

    /** Puts an action on a key; a null modifier keeps the one it has. */
    void bind(Action action, KeyPlatform.Modifier modifier, InputConstants.Key key) {
        remember(action);
        KeyPlatform.get().bind(action.mapping, modifier, key);
        changed();
    }

    void unbind(Action action) {
        bind(action, KeyPlatform.Modifier.NONE, InputConstants.UNKNOWN);
    }

    void reset(Action action) {
        remember(action);
        KeyPlatform.get().reset(action.mapping);
        changed();
    }

    void resetAll() {
        for (Action action : all) if (action.changed) KeyPlatform.get().reset(action.mapping);
        undoAction = null;
        changed();
    }

    int changedCount() {
        int count = 0;
        for (Action action : all) if (action.changed) count++;
        return count;
    }

    private void remember(Action action) {
        undoAction = action;
        undoState = KeyPlatform.get().state(action.mapping);
    }

    boolean canUndo() {
        return undoAction != null;
    }

    void forgetUndo() {
        undoAction = null;
    }

    void undo() {
        if (undoAction == null) return;
        KeyPlatform.get().restore(undoAction.mapping, undoState);
        undoAction = null;
        changed();
    }

    private void changed() {
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
        refresh();
    }

    /** The first action already there that this one would clash with on that key, or null. */
    Action wouldConflict(Action action, KeyPlatform.Modifier modifier, InputConstants.Key key) {
        for (Action other : all) {
            if (other != action && KeyPlatform.get().wouldConflict(action.mapping, modifier, key, other.mapping)) return other;
        }
        return null;
    }
}
