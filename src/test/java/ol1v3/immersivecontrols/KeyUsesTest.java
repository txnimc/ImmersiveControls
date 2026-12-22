package ol1v3.immersivecontrols;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import ol1v3.immersivecontrols.model.KeyUses;
import ol1v3.immersivecontrols.model.KeyUses.Bind;
import ol1v3.immersivecontrols.model.KeyUses.State;
import org.junit.jupiter.api.Test;

class KeyUsesTest {
    @Test
    void states() {
        List<Bind> binds = List.of(new Bind("a"), new Bind("b"), new Bind("b"), new Bind("c"), new Bind("c"), new Bind(null));
        KeyUses uses = new KeyUses(binds, (a, b) -> a >= 3 && b >= 3);
        assertEquals(State.ONE, uses.state("a"));
        assertEquals(State.SHARED, uses.state("b"));
        assertEquals(State.CONFLICT, uses.state("c"));
        assertEquals(State.UNUSED, uses.state("d"));
        assertNull(uses.on("d"));
        assertEquals(List.of("c"), uses.conflictKeys());
        assertEquals(1, uses.unboundCount());
        assertEquals(4, uses.conflictOf(3));
        assertEquals(-1, uses.conflictOf(1));
    }

    @Test
    void onlyTheClashingActionsAreMarked() {
        KeyUses uses = new KeyUses(List.of(new Bind("a"), new Bind("a"), new Bind("a")), (a, b) -> a + b == 1);
        assertTrue(uses.conflicting(0));
        assertTrue(uses.conflicting(1));
        assertFalse(uses.conflicting(2));
    }

    @Test
    void aModifierMeetsTheActionsOnItsKey() {
        // 0 is Shift+E, 1 is Shift alone
        KeyUses uses = new KeyUses(List.of(new Bind("e", List.of("lshift", "rshift")), new Bind("lshift")), (a, b) -> true);
        assertEquals(State.CONFLICT, uses.state("e"));
        assertEquals(State.CONFLICT, uses.state("lshift"));
        assertEquals(1, uses.conflictOf(0));
        assertEquals(0, uses.conflictOf(1));
    }

    @Test
    void differentKeysAreNeverCompared() {
        List<Bind> binds = new ArrayList<>();
        for (int i = 0; i < 2000; i++) binds.add(new Bind("key" + i));
        int[] asked = {0};
        new KeyUses(binds, (a, b) -> {
            asked[0]++;
            return true;
        });
        assertEquals(0, asked[0]);
    }
}
