package ol1v3.immersivecontrols;

import ol1v3.immersivecontrols.config.AllConfigs;
import ol1v3.immersivecontrols.platform.KeyPlatform;

/** Client-only setup, called by each loader's client entry after {@link ImmersiveControls#init}. Never runs on a dedicated server. */
public final class ImmersiveControlsClient {
    private ImmersiveControlsClient() {
    }

    public static void init(KeyPlatform keys) {
        KeyPlatform.set(keys);
        AllConfigs.register();
        ImmersiveControls.LOG.info("{} client ready", ImmersiveControls.NAME);
    }
}
