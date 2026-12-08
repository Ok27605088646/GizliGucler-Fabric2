package com.gizliguc.client;

/** Sunucudan gelen son durum. Bekleme sayaçları yerel saatle geriye doğru akar. */
public final class ClientState {

    private static volatile Wire.State state = null;
    private static volatile long receivedNanos = 0L;

    private ClientState() {
    }

    public static void set(Wire.State s) {
        receivedNanos = System.nanoTime();
        state = s;
    }

    public static void clear() {
        state = null;
    }

    /** Aktif bir maç/güç yoksa null. */
    public static Wire.State active() {
        Wire.State s = state;
        return (s != null && s.active()) ? s : null;
    }

    /** Verilen yeteneğin şu an kalan bekleme süresi (ms). */
    public static long cooldownLeftMs(Wire.State s, int slot) {
        long elapsedMs = (System.nanoTime() - receivedNanos) / 1_000_000L;
        return Math.max(0L, s.cooldownLeftMs()[slot] - elapsedMs);
    }
}
