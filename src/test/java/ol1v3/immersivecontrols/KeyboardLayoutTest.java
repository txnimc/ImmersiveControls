package ol1v3.immersivecontrols;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ol1v3.immersivecontrols.layout.KeyShape;
import ol1v3.immersivecontrols.layout.KeyboardLayout;
import ol1v3.immersivecontrols.layout.MouseLayout;
import org.junit.jupiter.api.Test;

class KeyboardLayoutTest {
    @Test
    void sizes() {
        assertEquals(22.5f, KeyboardLayout.FULL.width);
        assertEquals(6.25f, KeyboardLayout.FULL.height);
        assertEquals(104, KeyboardLayout.FULL.keys.size());
        assertEquals(16, KeyboardLayout.COMPACT.width);
        assertEquals(6, KeyboardLayout.COMPACT.height);
        assertEquals(15, KeyboardLayout.SMALL.width);
        assertEquals(5, KeyboardLayout.SMALL.height);
        assertEquals(61, KeyboardLayout.SMALL.keys.size());
    }

    @Test
    void keysDoNotOverlapOrRepeat() {
        for (KeyboardLayout layout : KeyboardLayout.values()) check(layout.name(), layout.keys);
        check("mouse", MouseLayout.BUTTONS);
    }

    private static void check(String name, List<KeyShape> keys) {
        Set<String> ids = new HashSet<>();
        for (KeyShape a : keys) {
            assertTrue(ids.add(a.id()), name + " has " + a.id() + " twice");
            for (KeyShape b : keys) {
                if (a == b) continue;
                boolean apart = a.right() <= b.x() + 1e-4 || b.right() <= a.x() + 1e-4 || a.bottom() <= b.y() + 1e-4 || b.bottom() <= a.y() + 1e-4;
                assertTrue(apart, name + ": " + a.id() + " overlaps " + b.id());
            }
        }
    }

    @Test
    void rowsEndTogether() {
        for (KeyboardLayout layout : List.of(KeyboardLayout.COMPACT, KeyboardLayout.SMALL)) {
            for (int row = 0; row < layout.height; row++) {
                float end = 0;
                for (KeyShape key : layout.keys) if (key.y() == row) end = Math.max(end, key.right());
                assertEquals(layout.width, end, 1e-4, layout + " row " + row);
            }
        }
    }

    @Test
    void smallerLayoutsLeaveKeysOut() {
        Set<String> small = new HashSet<>();
        for (KeyShape key : KeyboardLayout.SMALL.keys) small.add(key.id());
        assertFalse(small.contains("f5"));
        assertFalse(small.contains("up"));
        assertTrue(small.contains("escape"));
    }
}
