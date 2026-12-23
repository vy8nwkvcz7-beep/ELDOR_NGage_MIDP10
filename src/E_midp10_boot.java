import java.util.Hashtable;

/**
 * First-boot MIDP 1.0 replacement for original E.class.
 *
 * Original E uses javax.microedition.io.SocketConnection, which is not part
 * of the stock MIDP 1.0 networking available on the original N-Gage.
 *
 * This class preserves E's public method signatures so the rest of the client
 * can be compiled and boot-tested without linking SocketConnection.
 */
public final class E extends Thread {
    private aU a;
    private boolean o;

    public E(aU listener) {
        this.a = listener;
        this.o = false;
    }

    /**
     * Original return values:
     * 0 = connected
     * 1 = connection/open failure
     * 2 = stream-open failure
     *
     * Boot build deliberately reports connection failure.
     */
    public final int a(String host, int port) {
        this.o = false;
        return 1;
    }

    /**
     * Close connection.
     */
    public final void a() {
        this.o = false;
    }

    /**
     * No reader thread is started in the boot build.
     */
    public final void run() {
        this.o = false;
    }

    /**
     * Send packet. No-op while networking is disabled.
     */
    public final void a(int packetId, Hashtable data) {
        // Intentionally disabled in first MIDP 1.0 boot build.
    }

    /**
     * Stop network loop.
     */
    public final void b() {
        this.o = false;
    }
}
