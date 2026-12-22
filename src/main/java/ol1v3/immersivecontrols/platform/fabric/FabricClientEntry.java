package ol1v3.immersivecontrols.platform.fabric;

//? fabric {
import ol1v3.immersivecontrols.ImmersiveControlsClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ImmersiveControlsClient.init(new FabricKeys());
    }
}
//?}
