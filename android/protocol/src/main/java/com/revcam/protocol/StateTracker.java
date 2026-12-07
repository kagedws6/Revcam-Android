package com.revcam.protocol;

/** Call from one thread with a monotonic receive clock. Stale never means false. */
public final class StateTracker {
    public static final long STALE_MS = 1000;
    private StateMessage last;
    private long receivedAt;
    private int buttonEdges;
    public boolean accept(StateMessage next, long now) {
        boolean freshBefore = isFresh(now);
        boolean sameBoot = last != null && last.bootId.equals(next.bootId);
        if (sameBoot) {
            long step = (next.seq-last.seq) & 0xffff_ffffL;
            if (step == 0 || step > 0x7fff_ffffL || next.uptimeMs < last.uptimeMs) return false;
        }
        if (sameBoot && freshBefore) {
            if (next.button1 && !last.button1) buttonEdges++;
            if (next.button2 && !last.button2) buttonEdges++;
        }
        last = next; receivedAt = now;
        return true;
    }
    public boolean isFresh(long now) { return last != null && now >= receivedAt && now-receivedAt < STALE_MS; }
    public StateMessage current(long now) { return isFresh(now) ? last : null; }
    public long ageMs(long now) { return last == null ? -1 : Math.max(0, now-receivedAt); }
    public int buttonEdges() { return buttonEdges; }
    public void clear() { last = null; receivedAt = 0; buttonEdges = 0; }
}
