package ol1v3.immersivecontrols;

import ol1v3.immersivecontrols.platform.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class ImmersiveControls {
    public static final String MOD_ID = "immersivecontrols";
    public static final String NAME = "Immersive Controls";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private ImmersiveControls() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
