package ol1v3.immersivecontrols.layout;

/**
 * One key of a drawn keyboard or mouse, in key units (a letter key is 1 by 1). {@code id} is the name Minecraft saves
 * the key under without its "key.keyboard." (or, on the mouse, "key.mouse.").
 */
public record KeyShape(String id, float x, float y, float width, float height) {
    public float right() {
        return x + width;
    }

    public float bottom() {
        return y + height;
    }
}
