package ol1v3.immersivecontrols.model;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Which actions are on which key and which of them are in each other's way. Actions are known by their index, keys by
 * their save name. Only actions that can meet (the same key, or a key that is the other's modifier) are compared.
 */
public final class KeyUses {
    public enum State {
        UNUSED, ONE, SHARED, CONFLICT
    }

    /** Where an action is: its key (null when unbound), and the keys that count as its modifier (Ctrl, Shift, Alt). */
    public record Bind(String key, List<String> modifierKeys) {
        public Bind(String key) {
            this(key, List.of());
        }
    }

    /** Whether two actions clash, by the loader's rules. */
    public interface Rule {
        boolean conflict(int a, int b);
    }

    /** What is on one key. */
    public static final class Use {
        public final String key;
        private final List<Integer> actions = new ArrayList<>();
        private boolean conflict;

        private Use(String key) {
            this.key = key;
        }

        /** In the order the actions were given. */
        public List<Integer> actions() {
            return actions;
        }

        public State state() {
            return conflict ? State.CONFLICT : actions.size() > 1 ? State.SHARED : State.ONE;
        }
    }

    private final Map<String, Use> uses = new LinkedHashMap<>();
    private final BitSet conflicting = new BitSet();
    private final List<String> conflictKeys = new ArrayList<>();
    private final List<Bind> binds;
    private final Rule rule;
    private int unbound;

    public KeyUses(List<Bind> binds, Rule rule) {
        this.binds = binds;
        this.rule = rule;
        for (int i = 0; i < binds.size(); i++) {
            String key = binds.get(i).key();
            if (key == null) unbound++;
            else uses.computeIfAbsent(key, Use::new).actions.add(i);
        }
        for (Use use : uses.values()) {
            List<Integer> actions = use.actions;
            for (int i = 0; i < actions.size(); i++) {
                int a = actions.get(i);
                for (int j = i + 1; j < actions.size(); j++) if (rule.conflict(a, actions.get(j))) mark(a, actions.get(j));
                for (String modifier : binds.get(a).modifierKeys()) {
                    Use other = uses.get(modifier);
                    if (other == null) continue;
                    for (int b : other.actions) if (b != a && rule.conflict(a, b)) mark(a, b);
                }
            }
        }
        for (Use use : uses.values()) if (use.conflict) conflictKeys.add(use.key);
    }

    private void mark(int a, int b) {
        conflicting.set(a);
        conflicting.set(b);
        uses.get(binds.get(a).key()).conflict = true;
        uses.get(binds.get(b).key()).conflict = true;
    }

    /** What is on a key, or null when nothing is. */
    public Use on(String key) {
        return uses.get(key);
    }

    public Iterable<Use> all() {
        return uses.values();
    }

    public State state(String key) {
        Use use = uses.get(key);
        return use == null ? State.UNUSED : use.state();
    }

    public boolean conflicting(int action) {
        return conflicting.get(action);
    }

    /** The first action that is in the way of this one, or -1: one on the same key if there is any. */
    public int conflictOf(int action) {
        if (!conflicting.get(action)) return -1;
        String key = binds.get(action).key();
        for (int b : uses.get(key).actions) if (b != action && rule.conflict(action, b)) return b;
        for (int b = conflicting.nextSetBit(0); b >= 0; b = conflicting.nextSetBit(b + 1)) {
            if (b != action && !binds.get(b).key().equals(key) && rule.conflict(action, b)) return b;
        }
        return -1;
    }

    /** The keys with a conflict, in the order of their first action. */
    public List<String> conflictKeys() {
        return conflictKeys;
    }

    public int unboundCount() {
        return unbound;
    }
}
