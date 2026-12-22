package ol1v3.immersivecontrols.layout;

import java.util.ArrayList;
import java.util.List;

/** The keyboards the screen can draw: which keys they have and where, by size. */
public enum KeyboardLayout {
    FULL("100%", full()),
    COMPACT("75%", compact()),
    SMALL("60%", small());

    public final String label;
    public final List<KeyShape> keys;
    /** Size in key units. */
    public final float width, height;

    KeyboardLayout(String label, List<KeyShape> keys) {
        this.label = label;
        this.keys = List.copyOf(keys);
        float right = 0, bottom = 0;
        for (KeyShape key : keys) {
            right = Math.max(right, key.right());
            bottom = Math.max(bottom, key.bottom());
        }
        this.width = right;
        this.height = bottom;
    }

    private static final String NUMBERS = "grave.accent 1 2 3 4 5 6 7 8 9 0 minus equal backspace:2";
    private static final String TOP = "tab:1.5 q w e r t y u i o p left.bracket right.bracket backslash:1.5";
    private static final String HOME = "caps.lock:1.75 a s d f g h j k l semicolon apostrophe enter:2.25";
    private static final String BOTTOM = "z x c v b n m comma period slash";

    private static List<KeyShape> full() {
        List<KeyShape> keys = new ArrayList<>();
        row(keys, 0, 0, "escape");
        row(keys, 2, 0, "f1 f2 f3 f4");
        row(keys, 6.5f, 0, "f5 f6 f7 f8");
        row(keys, 11, 0, "f9 f10 f11 f12");
        row(keys, 0, 1.25f, NUMBERS);
        row(keys, 0, 2.25f, TOP);
        row(keys, 0, 3.25f, HOME);
        row(keys, 0, 4.25f, "left.shift:2.25 " + BOTTOM + " right.shift:2.75");
        row(keys, 0, 5.25f, "left.control:1.25 left.win:1.25 left.alt:1.25 space:6.25 right.alt:1.25 right.win:1.25 menu:1.25 right.control:1.25");
        row(keys, 15.25f, 0, "print.screen scroll.lock pause");
        row(keys, 15.25f, 1.25f, "insert home page.up");
        row(keys, 15.25f, 2.25f, "delete end page.down");
        row(keys, 16.25f, 4.25f, "up");
        row(keys, 15.25f, 5.25f, "left down right");
        row(keys, 18.5f, 1.25f, "num.lock keypad.divide keypad.multiply keypad.subtract");
        row(keys, 18.5f, 2.25f, "keypad.7 keypad.8 keypad.9");
        row(keys, 18.5f, 3.25f, "keypad.4 keypad.5 keypad.6");
        row(keys, 18.5f, 4.25f, "keypad.1 keypad.2 keypad.3");
        row(keys, 18.5f, 5.25f, "keypad.0:2 keypad.decimal");
        keys.add(new KeyShape("keypad.add", 21.5f, 2.25f, 1, 2));
        keys.add(new KeyShape("keypad.enter", 21.5f, 4.25f, 1, 2));
        return keys;
    }

    private static List<KeyShape> compact() {
        List<KeyShape> keys = new ArrayList<>();
        row(keys, 0, 0, "escape f1 f2 f3 f4 f5 f6 f7 f8 f9 f10 f11 f12 print.screen pause delete");
        row(keys, 0, 1, NUMBERS + " home");
        row(keys, 0, 2, TOP + " page.up");
        row(keys, 0, 3, HOME + " page.down");
        row(keys, 0, 4, "left.shift:2.25 " + BOTTOM + " right.shift:1.75 up end");
        row(keys, 0, 5, "left.control:1.25 left.win:1.25 left.alt:1.25 space:6.25 right.alt menu right.control left down right");
        return keys;
    }

    private static List<KeyShape> small() {
        List<KeyShape> keys = new ArrayList<>();
        row(keys, 0, 0, NUMBERS.replace("grave.accent", "escape"));
        row(keys, 0, 1, TOP);
        row(keys, 0, 2, HOME);
        row(keys, 0, 3, "left.shift:2.25 " + BOTTOM + " right.shift:2.75");
        row(keys, 0, 4, "left.control:1.25 left.win:1.25 left.alt:1.25 space:6.25 right.alt:1.25 right.win:1.25 menu:1.25 right.control:1.25");
        return keys;
    }

    /** Adds keys side by side: "id" is 1 wide, "id:2.25" has its width. */
    private static void row(List<KeyShape> keys, float x, float y, String row) {
        for (String part : row.split(" ")) {
            int colon = part.indexOf(':');
            float width = colon < 0 ? 1 : Float.parseFloat(part.substring(colon + 1));
            keys.add(new KeyShape(colon < 0 ? part : part.substring(0, colon), x, y, width, 1));
            x += width;
        }
    }
}
