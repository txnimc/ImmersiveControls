package ol1v3.readablecontrols;

import ol1v3.readablecontrols.config.AllConfigs;
import ol1v3.readablecontrols.platform.KeyPlatform;

/** Client-only setup, called by each loader's client entry after {@link ReadableControls#init}. Never runs on a dedicated server. */
public final class ReadableControlsClient {
    private ReadableControlsClient() {
    }

    public static void init(KeyPlatform keys) {
        KeyPlatform.set(keys);
        AllConfigs.register();
        ReadableControls.LOG.info("{} client ready", ReadableControls.NAME);
    }
}
