package ol1v3.immersivecontrols.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

/** Turns each game version's screen methods into one set, so that the screen itself holds no version branches. */
abstract class BaseScreen extends Screen {
    /** Only for the tests: where to draw the mouse instead of where it is. */
    static double[] pointer;
    protected final Screen parent;
    /** Set while the key that opened something is still down: what it types belongs to nothing. */
    protected boolean ignoreTyping;
    /** While a key press is being handled. */
    protected boolean keyDown;

    private void drawAt(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (pointer == null) draw(g, mouseX, mouseY, partialTick);
        else draw(g, (int) pointer[0], (int) pointer[1], partialTick);
    }

    protected BaseScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    /** Everything but the backdrop. */
    protected abstract void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick);

    /** True when the press was used; otherwise the text fields get it. */
    protected abstract boolean click(double x, double y, int button);

    protected abstract void release(double x, double y, int button);

    protected abstract boolean drag(double x, double y);

    protected abstract boolean scroll(double x, double y, double amount);

    /** Before the text fields; true when it was used. */
    protected abstract boolean key(InputConstants.Key key, boolean control);

    /** After the text fields had no use for a key. */
    protected abstract void unusedKey(InputConstants.Key key);

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    /** The number differs between Minecraft versions (0 up to 26.3, 1 since 26.4): never compare it with a literal. */
    protected static boolean leftButton(int button) {
        return button == InputConstants.MOUSE_BUTTON_LEFT;
    }

    // --- the game's screen methods, per version ---

    //? if >=26.4 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        drawAt(g, g.mouseX(), g.mouseY(), g.partialTicks());
        super.extractRenderState(g);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        drawAt(g, mouseX, mouseY, partialTick);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }
    *///?} else if >=1.20.5 {
    /*@Override
    public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        drawAt(g, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        drawAt(g, mouseX, mouseY, partialTick);
    }
    *///?}

    //? if >=26.1 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return click(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        release(event.x(), event.y(), event.button());
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return drag(event.x(), event.y()) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (key(InputConstants.getKey(event), event.hasControlDownWithQuirk())) return true;
        if (getFocused() != null && getFocused().keyPressed(event)) return true;
        keyDown = true;
        unusedKey(InputConstants.getKey(event));
        keyDown = false;
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        ignoreTyping = false;
        return super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return ignoreTyping || super.charTyped(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double x, double y, int button) {
        return click(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        release(x, y, button);
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return drag(x, y) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (key(InputConstants.getKey(keyCode, scanCode), hasControlDown())) return true;
        if (getFocused() != null && getFocused().keyPressed(keyCode, scanCode, modifiers)) return true;
        keyDown = true;
        unusedKey(InputConstants.getKey(keyCode, scanCode));
        keyDown = false;
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        ignoreTyping = false;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        return ignoreTyping || super.charTyped(c, modifiers);
    }
    *///?}

    //? if >=1.20.5 {
    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return scroll(x, y, scrollY) || super.mouseScrolled(x, y, scrollX, scrollY);
    }
    //?} else {
    /*@Override
    public boolean mouseScrolled(double x, double y, double amount) {
        return scroll(x, y, amount) || super.mouseScrolled(x, y, amount);
    }
    *///?}

    protected static boolean is(InputConstants.Key key, int code) {
        return key.getType() == InputConstants.Type.KEYBOARD && key.getValue() == code;
    }
}
