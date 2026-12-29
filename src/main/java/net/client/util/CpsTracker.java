package net.client.util;

/**
 * Zero-allocation ring buffer tracking left and right mouse clicks per second.
 * Uses primitive long arrays and System.nanoTime() so CPS remains monotonic and
 * generates zero GC pressure during fast clicking.
 */
public final class CpsTracker {

    private static final int CAPACITY = 256;
    private static final int MASK = CAPACITY - 1;
    private static final long WINDOW_NANOS = 1_000_000_000L;

    private final long[] leftClicks = new long[CAPACITY];
    private int leftHead;
    private int leftTail;

    private final long[] rightClicks = new long[CAPACITY];
    private int rightHead;
    private int rightTail;

    public void recordClick(int button) {
        long now = System.nanoTime();
        if (button == 0) {
            this.leftClicks[this.leftHead] = now;
            this.leftHead = (this.leftHead + 1) & MASK;
            if (this.leftHead == this.leftTail) {
                this.leftTail = (this.leftTail + 1) & MASK;
            }
        } else if (button == 1) {
            this.rightClicks[this.rightHead] = now;
            this.rightHead = (this.rightHead + 1) & MASK;
            if (this.rightHead == this.rightTail) {
                this.rightTail = (this.rightTail + 1) & MASK;
            }
        }
    }

    public int getLeftCps() {
        long cutoff = System.nanoTime() - WINDOW_NANOS;
        while (this.leftTail != this.leftHead && this.leftClicks[this.leftTail] < cutoff) {
            this.leftTail = (this.leftTail + 1) & MASK;
        }
        return (this.leftHead - this.leftTail) & MASK;
    }

    public int getRightCps() {
        long cutoff = System.nanoTime() - WINDOW_NANOS;
        while (this.rightTail != this.rightHead && this.rightClicks[this.rightTail] < cutoff) {
            this.rightTail = (this.rightTail + 1) & MASK;
        }
        return (this.rightHead - this.rightTail) & MASK;
    }

    public void clear() {
        this.leftHead = 0;
        this.leftTail = 0;
        this.rightHead = 0;
        this.rightTail = 0;
    }
}
