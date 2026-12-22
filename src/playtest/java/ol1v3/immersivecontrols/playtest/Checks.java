package ol1v3.immersivecontrols.playtest;

import static ol1v3.comparator.api.Checks.equal;
import static ol1v3.comparator.api.Checks.fail;
import static ol1v3.comparator.api.Checks.pass;
import static ol1v3.comparator.api.Checks.registerWithArgument;
import static ol1v3.comparator.api.Checks.result;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsScreen;
//?} else {
/*import net.minecraft.client.gui.screens.OptionsScreen;
*///?}
//? if >=26.1 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?}
import net.minecraft.network.chat.Component;
import ol1v3.comparator.api.CheckSet;
import ol1v3.comparator.api.Checks.Result;
import ol1v3.immersivecontrols.client.Probe;
import ol1v3.immersivecontrols.platform.KeyPlatform;

/**
 * This mod's playtest checks, run from a script with `java <name> [argument]` (dev/playtest/README.md). Only part of
 * dev runs. Clicks and key presses go through the game's own mouse and keyboard handlers.
 */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // java options -> the game's Options screen, as from the pause menu
        ol1v3.comparator.api.Checks.register("options", () -> {
            Minecraft mc = Minecraft.getInstance();
            //? if >=26.1 <26.4 {
            /*mc.gui.setScreen(new OptionsScreen(null, mc.options, true));
            *///?} else {
            mc.gui.setScreen(new OptionsScreen(null, mc.options));
            //?}
            return pass("options screen");
        });
        // java vanilla <text key> -> clicks one of the game's own buttons on the open screen
        registerWithArgument("vanilla", arg -> {
            String text = Component.translatable(arg.trim()).getString();
            AbstractWidget widget = widget(Minecraft.getInstance().gui.screen(), text);
            if (widget == null) return fail("no button '" + text + "'");
            return click(new double[] {widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0}, text);
        });
        registerWithArgument("button", arg -> click(Probe.button(arg.trim()), arg.trim()));
        registerWithArgument("key", arg -> click(Probe.key(arg.trim()), arg.trim()));
        registerWithArgument("action", arg -> click(Probe.line(mapping(arg)), arg.trim()));
        registerWithArgument("pick", arg -> {
            Probe.pick(mapping(arg));
            return pass("waiting for a key");
        });
        registerWithArgument("remove", arg -> click(Probe.remove(Integer.parseInt(arg.trim())), "remove " + arg.trim()));
        registerWithArgument("setting", arg -> click(Probe.option(option(arg)), arg.trim()));
        registerWithArgument("hover", arg -> {
            String[] what = arg.trim().split(" ", 2);
            Probe.hover(switch (what[0]) {
                case "key" -> Probe.key(what[1]);
                case "button" -> Probe.button(what[1]);
                case "action" -> Probe.line(mapping(what[1]));
                case "setting" -> Probe.option(option(what[1]));
                case "nowhere" -> new double[] {-1000, -1000};
                default -> null;
            });
            return pass("pointer at " + arg.trim());
        });
        // java press <key name> -> a key on the real keyboard
        registerWithArgument("type_key", arg -> pressKey(InputConstants.getKey(arg.trim())));
        registerWithArgument("search", arg -> {
            Probe.type(arg.trim().equals("nothing") ? "" : arg.trim());
            return pass("searched " + arg.trim());
        });
        // java state <key name> unused|one|shared|conflict
        registerWithArgument("state", arg -> {
            String[] what = arg.trim().split(" ");
            return equal(what[0], what[1], Probe.state(what[0]));
        });
        registerWithArgument("not_state", arg -> {
            String[] what = arg.trim().split(" ");
            return result(!Probe.state(what[0]).equals(what[1]), what[0] + " is " + Probe.state(what[0]));
        });
        registerWithArgument("dialog", arg -> equal("dialog", arg.trim(), Probe.dialog()));
        // java bound <action> <key name>: in the game and in options.txt
        registerWithArgument("bound", arg -> {
            String[] what = arg.trim().split(" ");
            String key = Probe.bound(mapping(what[0])).getName();
            String saved = saved("key_" + mapping(what[0]).getName());
            return result(key.equals(what[1]) && saved != null && saved.startsWith(what[1]), what[0] + " on " + key + ", saved " + saved);
        });
        // java saved <options.txt name> <value>
        registerWithArgument("saved", arg -> {
            String[] what = arg.trim().split(" ");
            return equal(what[0], what[1], saved(what[0]));
        });
        registerWithArgument("sensitivity_over", arg -> result(Double.parseDouble(saved("mouseSensitivity")) > Double.parseDouble(arg.trim()),
            "sensitivity " + saved("mouseSensitivity")));
        registerWithArgument("settings_shown", arg -> result(Probe.settings() >= Integer.parseInt(arg.trim()), Probe.settings() + " settings"));
        registerWithArgument("actions_shown", arg -> result(Probe.actions() >= Integer.parseInt(arg.trim()), Probe.actions() + " actions"));
        // java clean -> every key and the options the test changes at their defaults
        ol1v3.comparator.api.Checks.register("clean", () -> {
            Options options = Minecraft.getInstance().options;
            for (KeyMapping mapping : options.keyMappings) {
                //? if fabric {
                mapping.setKey(mapping.getDefaultKey());
                //?} else {
                /*mapping.setToDefault();
                *///?}
            }
            KeyMapping.resetMapping();
            options.toggleCrouch().set(false);
            options.autoJump().set(false);
            options.sensitivity().set(0.5);
            options.save();
            return pass("defaults");
        });
        // java scale <n> (0: auto)
        registerWithArgument("scale", arg -> {
            Minecraft mc = Minecraft.getInstance();
            mc.options.guiScale().set(Integer.parseInt(arg.trim()));
            //? if >=26.1 {
            mc.resizeGui();
            //?} else {
            /*mc.resizeDisplay();
            *///?}
            var window = mc.getWindow();
            return pass("scale " + window.getGuiScale() + ", " + window.getGuiScaledWidth() + "x" + window.getGuiScaledHeight());
        });
        // java size 1920x1080
        registerWithArgument("size", arg -> {
            String[] size = arg.trim().split("x");
            Minecraft.getInstance().getWindow().setWindowed(Integer.parseInt(size[0]), Integer.parseInt(size[1]));
            return pass("size " + arg.trim());
        });
        // java with Ctrl -> the modifier button in the key dialog; nothing to do on Fabric
        registerWithArgument("with", arg -> KeyPlatform.get().hasModifiers() ? click(Probe.button(arg.trim()), arg.trim()) : pass("no modifiers"));
        registerWithArgument("modifier", arg -> {
            String[] what = arg.trim().split(" ");
            if (!KeyPlatform.get().hasModifiers()) return pass("no modifiers");
            String saved = saved("key_" + mapping(what[0]).getName());
            return result(KeyPlatform.get().modifier(mapping(what[0])).name().equals(what[1])
                && saved.endsWith(":" + what[1]) , what[0] + " saved as " + saved);
        });
        // java many <n> -> adds that many made up bindings, a third of them without a key
        registerWithArgument("many", arg -> many(Integer.parseInt(arg.trim())));
    }

    private static AbstractWidget widget(ContainerEventHandler parent, String text) {
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractWidget widget && widget.getMessage().getString().equals(text)) return widget;
            if (child instanceof ContainerEventHandler inner) {
                AbstractWidget found = widget(inner, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static KeyMapping mapping(String name) {
        for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings) if (mapping.getName().equals("key." + name.trim())) return mapping;
        throw new IllegalArgumentException("no action key." + name.trim());
    }

    private static OptionInstance<?> option(String name) {
        Options options = Minecraft.getInstance().options;
        return switch (name.trim()) {
            case "sneak" -> options.toggleCrouch();
            case "sprint" -> options.toggleSprint();
            case "auto_jump" -> options.autoJump();
            case "sensitivity" -> options.sensitivity();
            default -> throw new IllegalArgumentException("no option " + name);
        };
    }

    private static String saved(String name) {
        try {
            for (String line : Files.readAllLines(Minecraft.getInstance().gameDirectory.toPath().resolve("options.txt"))) {
                if (line.startsWith(name + ":")) return line.substring(name.length() + 1);
            }
        } catch (java.io.IOException e) {
            return e.toString();
        }
        return null;
    }

    private static Method method(Object handler, String... names) {
        for (String name : names) {
            for (Method m : handler.getClass().getDeclaredMethods()) {
                if (!m.getName().equals(name)) continue;
                m.setAccessible(true);
                return m;
            }
        }
        throw new IllegalStateException("no " + Arrays.toString(names));
    }

    private static long window() {
        //? if >=26.1 {
        return Minecraft.getInstance().getWindow().handle();
        //?} else {
        /*return Minecraft.getInstance().getWindow().getWindow();
        *///?}
    }

    private static void move(double x, double y) throws ReflectiveOperationException {
        var w = Minecraft.getInstance().getWindow();
        Object handler = Minecraft.getInstance().mouseHandler;
        Method move = method(handler, "onMove");
        double px = x * w.getScreenWidth() / w.getGuiScaledWidth(), py = y * w.getScreenHeight() / w.getGuiScaledHeight();
        if (move.getParameterCount() == 5) move.invoke(handler, window(), px, py, 0.0, 0.0);
        else move.invoke(handler, window(), px, py);
    }

    private static Result click(double[] at, String what) {
        if (at == null) return fail(what + " is not on the screen");
        try {
            Object handler = Minecraft.getInstance().mouseHandler;
            Method button = method(handler, "onButton", "onPress");
            move(at[0], at[1]);
            //? if >=26.1 {
            button.invoke(handler, window(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0), 1);
            button.invoke(handler, window(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0), 0);
            //?} else {
            /*button.invoke(handler, window(), InputConstants.MOUSE_BUTTON_LEFT, 1, 0);
            button.invoke(handler, window(), InputConstants.MOUSE_BUTTON_LEFT, 0, 0);
            *///?}
            move(1, 1);
            Screen screen = Minecraft.getInstance().gui.screen();
            return pass("clicked " + what + ", now " + (screen == null ? "no screen" : screen.getClass().getSimpleName()));
        } catch (ReflectiveOperationException e) {
            return fail(what + ": " + (e.getCause() != null ? e.getCause() : e));
        }
    }

    private static Result pressKey(InputConstants.Key key) {
        try {
            Object handler = Minecraft.getInstance().keyboardHandler;
            Method press = method(handler, "keyPress");
            for (int action = 1; action >= 0; action--) {
                //? if >=26.4 {
                press.invoke(handler, window(), action, new KeyEvent(key.getValue(), 0, 0, false));
                //?} else if >=26.1 {
                /*press.invoke(handler, window(), action, new KeyEvent(key.getValue(), 0, 0));
                *///?} else {
                /*press.invoke(handler, window(), key.getValue(), 0, action, 0);
                *///?}
            }
            return pass("pressed " + key.getName());
        } catch (ReflectiveOperationException e) {
            return fail(key.getName() + ": " + (e.getCause() != null ? e.getCause() : e));
        }
    }

    private static Result many(int count) {
        Options options = Minecraft.getInstance().options;
        List<KeyMapping> all = new ArrayList<>(Arrays.asList(options.keyMappings));
        int[] keys = {InputConstants.KEY_F, InputConstants.KEY_G, InputConstants.KEY_H, InputConstants.KEY_J, InputConstants.KEY_K,
            InputConstants.KEY_V, InputConstants.KEY_B, InputConstants.KEY_N, InputConstants.KEY_M, InputConstants.KEY_R};
        for (int i = 0; i < count; i++) {
            int key = i % 3 == 0 ? InputConstants.UNKNOWN.getValue() : keys[i % keys.length];
            //? if >=26.1 {
            all.add(new KeyMapping("Made up action " + i, InputConstants.Type.KEYBOARD, key, all.get(i % 30).getCategory()));
            //?} else {
            /*all.add(new KeyMapping("Made up action " + i, InputConstants.Type.KEYBOARD, key, "Made up mod " + i / 12));
            *///?}
        }
        try {
            for (Field field : Options.class.getDeclaredFields()) {
                if (field.getType() != KeyMapping[].class || ((KeyMapping[]) read(field, options)).length < 25) continue;
                field.set(options, all.toArray(new KeyMapping[0]));
                return pass(options.keyMappings.length + " actions");
            }
        } catch (ReflectiveOperationException e) {
            return fail(e.toString());
        }
        return fail("no key mapping list");
    }

    private static Object read(Field field, Object owner) throws ReflectiveOperationException {
        field.setAccessible(true);
        return field.get(owner);
    }
}
