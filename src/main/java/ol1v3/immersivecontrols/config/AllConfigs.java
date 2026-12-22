package ol1v3.immersivecontrols.config;

import ol1v3.immersivecontrols.ImmersiveControls;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/immersivecontrols-client.toml, read and written by TxniLib's ConfigBase. */
public final class AllConfigs {
    private static CClient client;

    private AllConfigs() {
    }

    public static CClient client() {
        return client;
    }

    public static void register() {
        if (client == null) client = ConfigBase.register(ImmersiveControls.MOD_ID, ConfigType.CLIENT, CClient::new);
    }
}
