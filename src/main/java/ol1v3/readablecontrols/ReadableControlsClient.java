package ol1v3.readablecontrols;


/** Client-only setup, called by each loader's client entry after {@link ReadableControls#init}. Never runs on a dedicated server. */
public final class ReadableControlsClient {
    private ReadableControlsClient() {
    }

    public static void init() {
        ReadableControls.LOG.info("{} client ready", ReadableControls.NAME);
    }
}
