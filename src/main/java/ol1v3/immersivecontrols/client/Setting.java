package ol1v3.immersivecontrols.client;

import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import ol1v3.immersivecontrols.model.Search;

/**
 * One of the game's own options as a row: name on the left, a checkbox, slider or value on the right. Everything goes
 * through the option itself, so what the game does when it changes (raw input, the window) happens as in its own screen.
 */
abstract class Setting<T> {
    static final int HEIGHT = 18;
    private static final int PADDING = 6;
    final OptionInstance<T> option;
    protected final Font font;
    final Label name;
    private final String searchText;
    int x, y, width;
    private float hover;

    private Setting(Font font, OptionInstance<T> option, Component name) {
        this.font = font;
        this.option = option;
        this.name = new Label(font, name);
        this.searchText = Search.normal(name.getString() + " " + option.caption.getString());
    }

    /** Null for a kind of option this screen has no control for. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Setting<?> of(Font font, OptionInstance<?> option) {
        if (option.get() instanceof Boolean) {
            OptionInstance<Boolean> bool = (OptionInstance<Boolean>) option;
            String on = bool.toString.apply(true).getString();
            if (on.equals(Component.translatable("options.key.toggle").getString())) {
                return new CheckBox(font, bool, Text.of("toggle", option.caption), Text.of("toggle.tooltip"));
            }
            if (on.equals(CommonComponents.OPTION_ON.getString())) return new CheckBox(font, bool, option.caption, null);
        }
        if (option.values() instanceof OptionInstance.SliderableValueSet) return new Slider(font, option);
        if (option.values() instanceof OptionInstance.CycleableValueSet) return new Choice(font, option);
        return null;
    }

    boolean matches(Search search) {
        return search.matches(searchText);
    }

    void place(int x, int y, int width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    boolean contains(double mx, double my) {
        return Ui.inside(mx, my, x, y, width, HEIGHT - 1);
    }

    protected int right() {
        return x + width - PADDING;
    }

    void draw(GuiGraphicsExtractor g, FrameClock clock, boolean active) {
        hover = FrameClock.approach(hover, active ? 1 : 0, clock.ease(active ? 30 : 14));
        g.fill(x, y, x + width, y + HEIGHT - 1, Ui.mix(Ui.PANEL_LIGHT, Ui.PANEL_HOVERED, hover));
        int used = drawControl(g, clock, hover);
        name.draw(g, x + PADDING, y + 5, width - 2 * PADDING - used - 8, Ui.mix(Ui.WHITE, Ui.TEAL_LIGHT, hover));
    }

    /** Draws the control at the right end and returns the width it took. */
    protected abstract int drawControl(GuiGraphicsExtractor g, FrameClock clock, float hover);

    /** True when the row now wants the mouse until it is released. */
    abstract boolean press(double mx, boolean backwards);

    void drag(double mx) {
    }

    void release() {
    }

    /** One step for the arrow keys (-1, 1), or enter and space (0). */
    abstract void step(int direction);

    /** What the game says about the option at its value, or null. */
    Component description() {
        Tooltip tooltip = option.tooltip.apply(option.get());
        if (tooltip == null) return null;
        //? if >=26.4 {
        return CommonComponents.joinLines(tooltip.messages);
        //?} else {
        /*return tooltip.message;
        *///?}
    }

    protected void change(T value) {
        if (!Objects.equals(value, option.get())) option.set(value);
    }

    protected static void save() {
        Minecraft.getInstance().options.save();
    }

    static final class CheckBox extends Setting<Boolean> {
        private static final int SIZE = 10;
        private final Component ownDescription;
        private float on = -1;

        private CheckBox(Font font, OptionInstance<Boolean> option, Component name, Component ownDescription) {
            super(font, option, name);
            this.ownDescription = ownDescription;
        }

        @Override
        protected int drawControl(GuiGraphicsExtractor g, FrameClock clock, float hover) {
            float target = option.get() ? 1 : 0;
            on = on < 0 ? target : FrameClock.approach(on, target, clock.ease(24));
            int left = right() - SIZE, top = y + (HEIGHT - 1 - SIZE) / 2;
            g.outline(left, top, SIZE, SIZE, Ui.mix(Ui.WHITE, Ui.TEAL, on));
            int inset = 2 + Math.round((1 - on) * 3);
            if (on > 0.05f) g.fill(left + inset, top + inset, left + SIZE - inset, top + SIZE - inset, Ui.TEAL);
            return SIZE;
        }

        @Override
        boolean press(double mx, boolean backwards) {
            step(0);
            return false;
        }

        @Override
        void step(int direction) {
            change(!option.get());
            save();
            Draw.clickSound();
        }

        @Override
        Component description() {
            Component game = super.description();
            return game != null ? game : ownDescription;
        }
    }

    static final class Choice<T> extends Setting<T> {
        private T shown;
        private Label value;

        private Choice(Font font, OptionInstance<T> option) {
            super(font, option, option.caption);
        }

        @Override
        protected int drawControl(GuiGraphicsExtractor g, FrameClock clock, float hover) {
            if (value == null || !Objects.equals(shown, option.get())) {
                shown = option.get();
                value = new Label(font, option.toString.apply(shown));
            }
            int room = width / 2;
            value.drawRight(g, right(), y + 5, room, Ui.WHITE);
            return value.width(room);
        }

        @Override
        boolean press(double mx, boolean backwards) {
            step(backwards ? -1 : 1);
            return false;
        }

        @Override
        void step(int direction) {
            List<T> values = ((OptionInstance.CycleableValueSet<T>) option.values()).valueListSupplier().getSelectedList();
            if (values.isEmpty()) return;
            change(values.get(Math.floorMod(values.indexOf(option.get()) + (direction < 0 ? -1 : 1), values.size())));
            save();
            Draw.clickSound();
        }
    }

    static final class Slider<T> extends Setting<T> {
        private static final int TRACK = 90;
        private final OptionInstance.SliderableValueSet<T> values;
        private final String caption;
        private boolean dragging;
        /** Where the handle is held, 0 to 1. */
        private double at;
        private T shown;
        private Label value;

        private Slider(Font font, OptionInstance<T> option) {
            super(font, option, option.caption);
            this.values = (OptionInstance.SliderableValueSet<T>) option.values();
            this.caption = option.caption.getString();
        }

        private int track() {
            return Math.min(TRACK, width / 3);
        }

        @Override
        protected int drawControl(GuiGraphicsExtractor g, FrameClock clock, float hover) {
            T now = dragging ? values.fromSliderValue(at) : option.get();
            if (value == null || !Objects.equals(shown, now)) {
                shown = now;
                value = new Label(font, Component.literal(withoutName(option.toString.apply(now).getString())));
            }
            int left = right() - track();
            int middle = y + HEIGHT / 2;
            int thumb = left + (int) Math.round(Math.max(0, Math.min(1, values.toSliderValue(now))) * (track() - 4));
            g.fill(left, middle - 1, right(), middle, 0x60FFFFFF);
            g.fill(left, middle - 1, thumb, middle, Ui.mix(Ui.TEAL_DIM, Ui.TEAL, dragging ? 1 : hover));
            g.fill(thumb, middle - 5, thumb + 4, middle + 4, Ui.mix(0xFFD8DDDC, dragging ? Ui.TEAL_LIGHT : Ui.WHITE, hover));
            int room = Math.max(20, width / 4);
            value.drawRight(g, left - 7, y + 5, room, Ui.WHITE);
            return track() + 7 + value.width(room);
        }

        /** The game writes "Sensitivity: 50%"; the row has the name already. */
        private String withoutName(String text) {
            if (!text.startsWith(caption)) return text;
            int start = caption.length();
            while (start < text.length() && (Character.isWhitespace(text.charAt(start)) || ":\uFF1A".indexOf(text.charAt(start)) >= 0)) start++;
            return start == caption.length() || start == text.length() ? text : text.substring(start);
        }

        @Override
        boolean press(double mx, boolean backwards) {
            if (backwards || mx < right() - track() - 3) return false;
            dragging = true;
            drag(mx);
            return true;
        }

        @Override
        void drag(double mx) {
            at = Math.max(0, Math.min(1, (mx - (right() - track()) - 2) / (track() - 4)));
            if (atOnce()) change(values.fromSliderValue(at));
        }

        /** A few options are only applied when the handle is let go. */
        private boolean atOnce() {
            //? if >=1.21 {
            return values.applyValueImmediately();
            //?} else {
            /*return true;
            *///?}
        }

        @Override
        void release() {
            if (!dragging) return;
            dragging = false;
            change(values.fromSliderValue(at));
            save();
            Draw.clickSound();
        }

        @Override
        void step(int direction) {
            if (direction == 0) return;
            T before = option.get();
            double place = values.toSliderValue(before);
            // the smallest step that gives another value
            for (int i = 1; i <= 100; i++) {
                T value = values.fromSliderValue(Math.max(0, Math.min(1, place + direction * i / 100.0)));
                if (Objects.equals(value, before)) continue;
                change(value);
                save();
                return;
            }
        }
    }
}
