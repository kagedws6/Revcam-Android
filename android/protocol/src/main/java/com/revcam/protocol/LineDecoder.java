package com.revcam.protocol;

/** Bounded ASCII NDJSON framing. An invalid/oversize line is discarded through LF. */
public final class LineDecoder {
    public interface Sink {
        void onMessage(StateMessage message);
        void onRejectedLine();
    }
    private final StringBuilder line = new StringBuilder();
    private final Sink sink;
    private boolean dropping;
    public LineDecoder(Sink sink) { this.sink = sink; }
    public void accept(byte[] bytes, int count) {
        if (count < 0 || count > bytes.length) throw new IllegalArgumentException("Byte count");
        for (int i=0; i<count; i++) {
            int c = bytes[i] & 255;
            if (c == '\n') {
                if (dropping) sink.onRejectedLine();
                else if (line.length() != 0) {
                    try { sink.onMessage(StateMessage.parse(line.toString())); }
                    catch (Exception e) { sink.onRejectedLine(); }
                }
                line.setLength(0); dropping = false;
            } else if (!dropping) {
                if (line.length() >= 1024 || (c != '\r' && (c < 32 || c > 126))) {
                    line.setLength(0); dropping = true;
                } else line.append((char)c);
            }
        }
    }
}
