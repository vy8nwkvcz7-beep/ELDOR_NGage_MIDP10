import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.util.Hashtable;
import java.util.Random;

import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;

/**
 * MIDP 1.0 network transport for Eldor.
 *
 * Preserves the original E.class public API and Eldor binary packet format,
 * but transports the already-framed bytes through an HTTP relay.
 *
 * Relay <-> Eldor remains a persistent TCP connection.
 */
public final class E extends Thread {
    private aU a;

    private long b;
    private long c;

    private byte[] d = new byte[4];
    private byte[] e = new byte[5];
    private byte[] f = new byte[2048];

    private int g;
    private int h;

    private byte[] i = new byte[4];
    private byte[] j = new byte[5];
    private byte[] k = new byte[3072];

    private boolean o;
    private String p; // relay session id

    // Incremental receive parser state.
    private int q;
    private int r;

    public E(aU listener) {
        this.a = listener;
        this.b = System.currentTimeMillis();
        this.c = this.b;
    }

    /**
     * Open Eldor TCP session through the HTTP relay.
     *
     * Original return convention is retained:
     * 0 = connected
     * 1 = connection failed
     * 2 = reserved/transport setup failed
     */
    public final int a(String host, int port) {
        HttpConnection hc = null;
        InputStream in = null;

        try {
            hc = (HttpConnection) Connector.open(
                RelayConfig.RELAY_BASE + "/open"
            );
            hc.setRequestMethod(HttpConnection.POST);
            hc.setRequestProperty("X-Eldor-Key", RelayConfig.RELAY_KEY);
            hc.setRequestProperty("X-Eldor-Host", host);
            hc.setRequestProperty("X-Eldor-Port", String.valueOf(port));
            hc.setRequestProperty("Content-Length", "0");

            if (hc.getResponseCode() != HttpConnection.HTTP_OK) {
                return 1;
            }

            in = hc.openInputStream();
            byte[] idBytes = readAll(in, 128);
            this.p = new String(idBytes).trim();

            if (this.p.length() == 0) {
                return 1;
            }

            this.o = true;
            this.q = 0;
            this.r = 0;
            start();
            return 0;
        } catch (Exception ex) {
            this.p = null;
            this.o = false;
            return 1;
        } finally {
            closeQuietly(in);
            closeQuietly(hc);
        }
    }

    /**
     * Close relay/TCP session.
     */
    public final void a() {
        this.o = false;

        if (this.p != null) {
            HttpConnection hc = null;
            try {
                hc = (HttpConnection) Connector.open(
                    RelayConfig.RELAY_BASE + "/close?id=" + this.p
                );
                hc.setRequestMethod(HttpConnection.POST);
                hc.setRequestProperty("X-Eldor-Key", RelayConfig.RELAY_KEY);
                hc.setRequestProperty("Content-Length", "0");
                hc.getResponseCode();
            } catch (Exception ignored) {
            } finally {
                closeQuietly(hc);
            }
        }

        this.p = null;
    }

    /**
     * Long-poll incoming raw TCP bytes from relay and feed the original
     * Eldor frame parser.
     */
    public final void run() {
        while (this.o) {
            HttpConnection hc = null;
            InputStream in = null;

            try {
                hc = (HttpConnection) Connector.open(
                    RelayConfig.RELAY_BASE + "/poll?id=" + this.p
                );
                hc.setRequestMethod(HttpConnection.GET);
                hc.setRequestProperty("X-Eldor-Key", RelayConfig.RELAY_KEY);

                int code = hc.getResponseCode();
                if (code != HttpConnection.HTTP_OK) {
                    throw new IOException("relay poll HTTP " + code);
                }

                in = hc.openInputStream();
                byte[] data = readAll(in, 8192);

                if (data.length > 0) {
                    this.c = System.currentTimeMillis();
                    processIncoming(data, 0, data.length);
                }
            } catch (IOException ex) {
                if (this.o) {
                    notifyDisconnect();
                }
            } catch (Exception ex) {
                if (this.o) {
                    notifyDisconnect();
                }
            } finally {
                closeQuietly(in);
                closeQuietly(hc);
            }

            if (this.o) {
                try {
                    Thread.sleep(50L);
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * Serialize and send exactly the same Eldor frame as original E.class.
     */
    public final synchronized void a(int packetId, Hashtable data) {
        if (!this.o || this.p == null) {
            return;
        }

        int payloadLength = J.a(data, this.k, 0);
        this.b = System.currentTimeMillis();

        s.b(this.i, 0, packetId);
        s.b(this.i, 2, payloadLength + this.i.length + this.j.length);

        Random rnd = new Random();
        int x;
        int n;
        for (n = 0; n < this.j.length; n++) {
            x = rnd.nextInt();
            if (x < 0) {
                x = -x;
            }
            this.j[n] = (byte) (x % 127);
        }

        // Original XOR framing.
        s.a(this.i, 0, this.i.length, this.j);
        s.a(this.k, 0, payloadLength, this.j);

        byte[] frame = new byte[this.i.length + this.j.length + payloadLength];
        System.arraycopy(this.i, 0, frame, 0, this.i.length);
        System.arraycopy(this.j, 0, frame, this.i.length, this.j.length);
        System.arraycopy(
            this.k, 0, frame,
            this.i.length + this.j.length,
            payloadLength
        );

        HttpConnection hc = null;
        OutputStream out = null;

        try {
            hc = (HttpConnection) Connector.open(
                RelayConfig.RELAY_BASE + "/send?id=" + this.p
            );
            hc.setRequestMethod(HttpConnection.POST);
            hc.setRequestProperty("X-Eldor-Key", RelayConfig.RELAY_KEY);
            hc.setRequestProperty("Content-Type", "application/octet-stream");
            hc.setRequestProperty("Content-Length", String.valueOf(frame.length));

            out = hc.openOutputStream();
            out.write(frame);
            out.flush();

            if (hc.getResponseCode() != HttpConnection.HTTP_OK) {
                throw new IOException("relay send failed");
            }
        } catch (IOException ex) {
            if (this.o) {
                notifyDisconnect();
            }
        } catch (Exception ex) {
            if (this.o) {
                notifyDisconnect();
            }
        } finally {
            closeQuietly(out);
            closeQuietly(hc);
        }
    }

    public final void b() {
        this.o = false;
    }

    /**
     * Original receive state machine, made incremental so HTTP poll chunks
     * may split a frame at any byte.
     */
    private void processIncoming(byte[] data, int off, int len) {
        int end = off + len;
        int value;

        while (off < end && this.o) {
            value = data[off++] & 255;

            if (this.q == 0) {
                this.d[this.r++] = (byte) value;

                if (this.r == this.d.length) {
                    this.r = 0;
                    this.q = 1;
                }
            } else if (this.q == 1) {
                this.e[this.r++] = (byte) value;

                if (this.r == this.e.length) {
                    this.r = 0;
                    this.q = 2;

                    s.a(this.d, 0, this.d.length, this.e);
                    this.h = s.b(this.d, 0) & 65535;
                    this.g = s.b(this.d, 2) & 65535;

                    if (this.f.length < this.g) {
                        this.f = new byte[this.g];
                    } else if (this.f.length > 2048 && this.g < 2048) {
                        this.f = new byte[2048];
                    }

                    if (this.g == 0) {
                        deliverPacket();
                    }
                }
            } else {
                if (this.g > 0) {
                    this.f[this.r++] = (byte) value;
                }

                if (this.r >= this.g) {
                    deliverPacket();
                }
            }
        }
    }

    private void deliverPacket() {
        s.a(this.f, 0, this.g, this.e);

        try {
            this.a.a(this.h, J.a(this.f, 0));
        } catch (Exception ignored) {
        }

        this.q = 0;
        this.r = 0;
    }

    private void notifyDisconnect() {
        try {
            this.a.b();
        } catch (Exception ignored) {
        }
        this.o = false;
    }

    private static byte[] readAll(InputStream in, int max) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[256];
        int total = 0;
        int n;

        while ((n = in.read(buf)) != -1) {
            if (total + n > max) {
                n = max - total;
            }
            if (n <= 0) {
                break;
            }
            out.write(buf, 0, n);
            total += n;
            if (total >= max) {
                break;
            }
        }

        return out.toByteArray();
    }

    private static void closeQuietly(InputStream in) {
        if (in != null) {
            try { in.close(); } catch (Exception ignored) {}
        }
    }

    private static void closeQuietly(OutputStream out) {
        if (out != null) {
            try { out.close(); } catch (Exception ignored) {}
        }
    }

    private static void closeQuietly(HttpConnection hc) {
        if (hc != null) {
            try { hc.close(); } catch (Exception ignored) {}
        }
    }
}
