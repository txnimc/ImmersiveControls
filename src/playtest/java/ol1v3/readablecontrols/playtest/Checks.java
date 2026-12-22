package ol1v3.readablecontrols.playtest;

import ol1v3.readablecontrols.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/**
 * This mod's playtest checks, run from a script with `java <name> [argument]` (dev/playtest/README.md). This source
 * set (src/playtest) is only part of dev runs: nothing here is in the release jar. It sees all of the mod's code.
 * Comparator calls {@link #register()} once the test world has loaded.
 */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // `java mod_loaded` is built into Comparator. Add one check for each feature you want checked in game:
        ol1v3.comparator.api.Checks.register("platform", () -> ol1v3.comparator.api.Checks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
    }
}
