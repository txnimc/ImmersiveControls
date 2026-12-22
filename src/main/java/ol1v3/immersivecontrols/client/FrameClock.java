package ol1v3.immersivecontrols.client;

/** The time between frames, for things that ease toward where they should be at any frame rate. */
final class FrameClock {
    private long last;
    private float seconds;

    void frame() {
        long now = System.nanoTime();
        seconds = last == 0 ? 0 : Math.min(0.1f, (now - last) / 1e9f);
        last = now;
    }

    /** How much of the way to go this frame; a higher speed gets there sooner. */
    float ease(float speed) {
        return 1 - (float) Math.exp(-seconds * speed);
    }

    static float approach(float value, float target, float ease) {
        float next = value + (target - value) * ease;
        return Math.abs(target - next) < 0.01f ? target : next;
    }
}
