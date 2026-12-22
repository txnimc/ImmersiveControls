package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

/** A box over the screen that has all the input while it is open. */
abstract class Dialog {
    protected final ControlsMenuScreen screen;
    protected final Font font;
    protected int x, y, width, height;
    protected final List<FlatButton> buttons = new ArrayList<>();
    private FlatButton pressed;
    private float open;

    protected Dialog(ControlsMenuScreen screen, Font font) {
        this.screen = screen;
        this.font = font;
    }

    /** Sets the size and place for this window size and puts everything in it. */
    abstract void layout(int screenWidth, int screenHeight);

    protected void center(int screenWidth, int screenHeight, int width, int height) {
        this.width = width;
        this.height = height;
        this.x = (screenWidth - width) / 2;
        this.y = (screenHeight - height) / 2;
    }

    /** The text field, or null. */
    EditBox field() {
        return null;
    }

    final void draw(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY, float partialTick) {
        open = FrameClock.approach(open, 1, clock.ease(20));
        g.fill(0, 0, screen.width, screen.height, Ui.mix(0x00000000, 0xB0000000, open));
        g.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF343C3E);
        g.fill(x, y, x + width, y + height, 0xFF101415);
        int line = Math.round(width / 2f * open);
        g.fill(x + width / 2 - line, y - 1, x + width / 2 + line, y + 1, Ui.TEAL);
        content(g, clock, mouseX, mouseY, partialTick);
        for (FlatButton button : buttons) button.draw(g, clock, mouseX, mouseY);
    }

    protected abstract void content(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY, float partialTick);

    /** False only when the text field should get the click. */
    final boolean click(double mx, double my, int button) {
        if (!BaseScreen.leftButton(button)) return true;
        for (FlatButton b : buttons) {
            if (b.active && b.over(mx, my)) {
                b.pressed = true;
                pressed = b;
                return true;
            }
        }
        if (!Ui.inside(mx, my, x - 1, y - 1, width + 2, height + 2)) {
            screen.closeDialog();
            return true;
        }
        return clickContent(mx, my);
    }

    protected boolean clickContent(double mx, double my) {
        return true;
    }

    void release(double mx, double my) {
        FlatButton was = pressed;
        pressed = null;
        if (was == null) return;
        was.pressed = false;
        if (was.over(mx, my)) {
            Draw.clickSound();
            was.action.run();
        }
    }

    void drag(double my) {
    }

    void scroll(double mx, double my, double amount) {
    }

    /** Enter; Esc always closes. */
    void confirm() {
    }

    void key(InputConstants.Key key) {
        if (BaseScreen.is(key, InputConstants.KEY_RETURN)) confirm();
    }
}
