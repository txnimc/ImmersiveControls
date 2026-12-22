package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** What is under one of the screen's tabs. */
interface Page {
    void layout(int x, int y, int width, int height);

    void draw(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY);

    boolean click(double x, double y, int button);

    void release(double x, double y);

    boolean drag(double x, double y);

    boolean scroll(double x, double y, double amount);

    /** A key press the text field had no use for. */
    boolean key(InputConstants.Key key);

    /** The search text changed. */
    void searched();
}
