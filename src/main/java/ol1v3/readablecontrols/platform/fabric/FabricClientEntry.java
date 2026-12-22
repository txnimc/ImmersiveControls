package ol1v3.readablecontrols.platform.fabric;

//? fabric {
import ol1v3.readablecontrols.ReadableControlsClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ReadableControlsClient.init(new FabricKeys());
    }
}
//?}
