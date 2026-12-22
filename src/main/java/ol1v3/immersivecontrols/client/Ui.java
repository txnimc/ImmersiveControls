package ol1v3.immersivecontrols.client;

/** The colors (0xAARRGGBB) of the screen: Sodium's flat dark panels and teal, and one color for each state of a key. */
final class Ui {
    static final int PANEL = 0x90000000;
    static final int PANEL_HOVERED = 0xE0000000;
    static final int PANEL_LIGHT = 0x40000000;
    static final int WHITE = 0xFFFFFFFF;
    static final int GRAY = 0xFFA0A0A0;
    static final int DARK_GRAY = 0xFF6E7678;
    static final int TEAL = 0xFF94E4D3;
    static final int TEAL_LIGHT = 0xFFCCFDEE;
    static final int TEAL_DIM = 0xFF7A9C9B;
    static final int BLUE = 0xFF8DB8FF;
    static final int RED = 0xFFFF7468;
    static final int GOLD = 0xFFFFD36B;

    private Ui() {
    }

    /** From one color to another, alpha included; {@code amount} 0 to 1. */
    static int mix(int from, int to, float amount) {
        if (amount <= 0) return from;
        if (amount >= 1) return to;
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = from >>> shift & 0xFF;
            int b = to >>> shift & 0xFF;
            out |= Math.round(a + (b - a) * amount) << shift;
        }
        return out;
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }
}
