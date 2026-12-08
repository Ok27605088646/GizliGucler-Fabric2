package com.gizliguc.client;

import java.nio.charset.StandardCharsets;

/**
 * Paper plugin ile iletişim biçimi (Minecraft'a bağımlı değil).
 * Plugin tarafındaki karşılığı: GizliGucler/.../ModProtocol.java - ikisi birebir aynı biçimi kullanır.
 *
 * İstemci -> Sunucu: HELLO [1][0], ABILITY [1][1][slot 0..2]
 * Sunucu -> İstemci: STATE [1][2][active] + (active ise) güç, yetenek adları, beklemeler, ultimate enerjisi
 */
public final class Wire {

    public static final int VERSION = 1;
    public static final int C2S_HELLO = 0;
    public static final int C2S_ABILITY = 1;
    public static final int S2C_STATE = 2;

    private Wire() {
    }

    public record State(boolean active, int powerId, String powerName, int accentRgb,
                        String[] abilityNames, int[] cooldownTotalMs, int[] cooldownLeftMs,
                        String ultName, int energy, int energyCost) {
    }

    public static byte[] encodeHello() {
        return new byte[]{(byte) VERSION, (byte) C2S_HELLO};
    }

    public static byte[] encodeAbility(int slot) {
        return new byte[]{(byte) VERSION, (byte) C2S_ABILITY, (byte) slot};
    }

    /** Bozuk/eksik veri için IllegalArgumentException fırlatır; çağıran yok sayar. */
    public static State decodeState(byte[] data) {
        Reader r = new Reader(data);
        int version = r.readByte();
        if (version != VERSION) {
            throw new IllegalArgumentException("protokol sürümü uyumsuz: " + version);
        }
        int type = r.readByte();
        if (type != S2C_STATE) {
            throw new IllegalArgumentException("bilinmeyen mesaj türü: " + type);
        }
        boolean active = r.readByte() == 1;
        if (!active) {
            return new State(false, 0, "", 0xFFFFFF, new String[3], new int[3], new int[3], "", 0, 100);
        }
        int powerId = r.readByte();
        String powerName = r.readString();
        int accent = r.readInt();
        String[] names = new String[3];
        int[] total = new int[3];
        int[] left = new int[3];
        for (int i = 0; i < 3; i++) {
            names[i] = r.readString();
            total[i] = r.readInt();
            left[i] = r.readInt();
        }
        String ultName = r.readString();
        int energy = r.readInt();
        int cost = r.readInt();
        return new State(true, powerId, powerName, accent, names, total, left, ultName, energy, cost);
    }

    private static final class Reader {
        private final byte[] data;
        private int pos = 0;

        Reader(byte[] data) {
            this.data = data;
        }

        int readByte() {
            if (pos >= data.length) {
                throw new IllegalArgumentException("veri eksik");
            }
            return data[pos++] & 0xFF;
        }

        int readInt() {
            if (pos + 4 > data.length) {
                throw new IllegalArgumentException("veri eksik");
            }
            int v = ((data[pos] & 0xFF) << 24) | ((data[pos + 1] & 0xFF) << 16)
                    | ((data[pos + 2] & 0xFF) << 8) | (data[pos + 3] & 0xFF);
            pos += 4;
            return v;
        }

        int readVarInt() {
            int value = 0;
            int shift = 0;
            while (true) {
                int b = readByte();
                value |= (b & 0x7F) << shift;
                if ((b & 0x80) == 0) {
                    return value;
                }
                shift += 7;
                if (shift > 28) {
                    throw new IllegalArgumentException("varint çok uzun");
                }
            }
        }

        String readString() {
            int len = readVarInt();
            if (len < 0 || len > 256 || pos + len > data.length) {
                throw new IllegalArgumentException("string uzunluğu geçersiz: " + len);
            }
            String s = new String(data, pos, len, StandardCharsets.UTF_8);
            pos += len;
            return s;
        }
    }
}
