package ol1v3.immersivecontrols.layout;

import java.util.List;

/** The drawn mouse: its body, and the buttons on it (the two side buttons stick out on the left). */
public final class MouseLayout {
    public static final KeyShape BODY = new KeyShape("", 0.8f, 0, 4.2f, 6);
    public static final List<KeyShape> BUTTONS = List.of(
        new KeyShape("left", 0.95f, 0.15f, 1.4f, 2.6f),
        new KeyShape("middle", 2.35f, 0.15f, 1.1f, 2.6f),
        new KeyShape("right", 3.45f, 0.15f, 1.4f, 2.6f),
        new KeyShape("5", 0, 2.95f, 1.2f, 1.2f),
        new KeyShape("4", 0, 4.2f, 1.2f, 1.2f));
    public static final float WIDTH = 5, HEIGHT = 6;

    private MouseLayout() {
    }
}
