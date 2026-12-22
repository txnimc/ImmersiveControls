package ol1v3.immersivecontrols.client;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Asks before something that can't be undone. */
final class ConfirmDialog extends Dialog {
    private final Label title;
    private final Component question;
    private final Component yes;
    private final Runnable action;
    private List<FormattedCharSequence> lines = List.of();

    ConfirmDialog(ControlsMenuScreen screen, Font font, Component title, Component question, Component yes, Runnable action) {
        super(screen, font);
        this.title = new Label(font, title);
        this.question = question;
        this.yes = yes;
        this.action = action;
    }

    @Override
    void layout(int screenWidth, int screenHeight) {
        int w = Math.min(260, screenWidth - 20);
        lines = font.split(question, w - 20);
        center(screenWidth, screenHeight, w, 26 + lines.size() * 11 + 32);
        buttons.clear();
        int half = (w - 25) / 2;
        buttons.add(new FlatButton(font, yes, this::confirm).color(Ui.RED).at(x + 10, y + height - 26, half, 18));
        buttons.add(new FlatButton(font, CommonComponents.GUI_CANCEL, screen::closeDialog).at(x + w - 10 - half, y + height - 26, half, 18));
    }

    @Override
    protected void content(GuiGraphicsExtractor g, FrameClock clock, int mouseX, int mouseY, float partialTick) {
        title.draw(g, x + 10, y + 9, width - 20, Ui.TEAL);
        for (int i = 0; i < lines.size(); i++) g.text(font, lines.get(i), x + 10, y + 26 + i * 11, Ui.WHITE, true);
    }

    @Override
    void confirm() {
        screen.closeDialog();
        action.run();
    }
}
