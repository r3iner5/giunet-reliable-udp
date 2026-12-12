/**
 * Stand-in for the course-supplied GIULogger.
 *
 * The original GIULogger is distributed as a compiled, obfuscated .class file and
 * writes a verifiable session log; its source was never released. This stub matches
 * the method signature the client and server call, and prints a readable trace to
 * the console instead, so the project compiles and runs outside the lab.
 *
 * Drop the real GIULogger.class on the classpath to replace this.
 */
public final class GIULogger {

    private GIULogger() { }

    /**
     * @param direction "SEND" or "RECV"
     * @param data      the raw datagram bytes
     * @param timestamp milliseconds since the epoch
     */
    public static void log(String direction, byte[] data, long timestamp) {
        if (data == null || data.length < 2) {
            System.out.printf("[%d] %-4s (empty)%n", timestamp, direction);
            return;
        }

        int seq = ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);

        String payload;
        try {
            payload = new String(data, 2, data.length - 2, "UTF-8");
        } catch (Exception e) {
            payload = "<unreadable>";
        }

        System.out.printf("[%d] %-4s seq=%-5d %s%n", timestamp, direction, seq, payload);
    }
}
