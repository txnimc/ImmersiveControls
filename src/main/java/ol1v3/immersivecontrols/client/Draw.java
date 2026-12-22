package ol1v3.immersivecontrols.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** The drawing calls the mod needs that differ between game versions; everything else is shared. */
final class Draw {
    private Draw() {
    }

    /**
     * Runs drawing with one unit per pixel of the window instead of per GUI pixel: sizes can then be any number of real
     * pixels, and text stays sharp at every whole scale. Old versions send all of it to the GPU together.
     */
    static void inPixels(GuiGraphicsExtractor g, Runnable drawing) {
        float scale = (float) (1 / guiScale());
        //? if >=26.1 {
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        drawing.run();
        g.pose().popMatrix();
        //?} else {
        /*g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        g.drawManaged(drawing);
        g.pose().popPose();
        *///?}
    }

    /** Old versions send every rectangle and line of text on its own, unless they are drawn in here. */
    static void batched(GuiGraphicsExtractor g, Runnable drawing) {
        //? if >=26.1 {
        drawing.run();
        //?} else {
        /*g.drawManaged(drawing);
        *///?}
    }

    static double guiScale() {
        return Minecraft.getInstance().getWindow().getGuiScale();
    }

    /** Text at a whole scale, with one unit per pixel. */
    static void scaledText(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, net.minecraft.util.FormattedCharSequence text, int x, int y, int scale, int color) {
        if (scale == 1) {
            g.text(font, text, x, y, color, false);
            return;
        }
        //? if >=26.1 {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, text, 0, 0, color, false);
        g.pose().popMatrix();
        //?} else {
        /*g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.text(font, text, 0, 0, color, false);
        g.pose().popPose();
        *///?}
    }

    /** Draws above everything drawn so far, its text included. */
    static void above(GuiGraphicsExtractor g, Runnable drawing) {
        //? if >=26.1 {
        g.nextStratum();
        drawing.run();
        //?} else {
        /*g.flush();
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        drawing.run();
        g.flush();
        g.pose().popPose();
        *///?}
    }

    /** Draws moved down by {@code dy}: the content of a scrolled list. */
    static <T> void shifted(GuiGraphicsExtractor g, int dy, T argument, java.util.function.BiConsumer<GuiGraphicsExtractor, T> drawing) {
        //? if >=26.1 {
        g.pose().pushMatrix();
        g.pose().translate(0, dy);
        drawing.accept(g, argument);
        g.pose().popMatrix();
        //?} else {
        /*g.pose().pushPose();
        g.pose().translate(0, dy, 0);
        drawing.accept(g, argument);
        g.pose().popPose();
        *///?}
    }

    static void editBox(GuiGraphicsExtractor g, EditBox box, int mouseX, int mouseY, float partialTick) {
        //? if >=26.4 {
        box.extractRenderState(g);
        //?} else if >=26.1 {
        /*box.extractRenderState(g, mouseX, mouseY, partialTick);
        *///?} else {
        /*box.render(g, mouseX, mouseY, partialTick);
        *///?}
    }

    /** A small triangle, 4 wide and 8 high, pointing right (1) or left (-1). */
    static void arrow(GuiGraphicsExtractor g, int x, int y, int direction, int color) {
        for (int i = 0; i < 4; i++) {
            int column = direction > 0 ? x + i : x + 3 - i;
            g.fill(column, y + i, column + 1, y + 8 - i, color);
        }
    }

    static void clickSound() {
        //? if >=26.4 {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        //?} else {
        /*Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
        *///?}
    }
}
