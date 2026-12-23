/**
 * Configure these two values before the first real-device online build.
 *
 * RELAY_BASE must be plain HTTP for maximum MIDP 1.0 compatibility,
 * e.g. http://example.com:8080
 */
final class RelayConfig {
    static final String RELAY_BASE = "http://CHANGE_ME:8080";
    static final String RELAY_KEY = "CHANGE_ME";

    private RelayConfig() {}
}
