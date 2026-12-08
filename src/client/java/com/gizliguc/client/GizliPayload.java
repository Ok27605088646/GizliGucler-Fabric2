package com.gizliguc.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Kanal "gizliguc:main" üzerinden giden/gelen ham bayt yükü.
 * Paper plugin aynı kanal adıyla (ModProtocol.CHANNEL) ham bayt gönderip alır; içerik {@link Wire} ile çözülür.
 */
public final class GizliPayload implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GizliPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("gizliguc", "main"));

    public static final StreamCodec<FriendlyByteBuf, GizliPayload> CODEC =
            CustomPacketPayload.codec(GizliPayload::write, GizliPayload::new);

    /** Çok büyük paketlere karşı üst sınır (gerçek mesajlar < 300 bayt). */
    private static final int MAX_BYTES = 4096;

    private final byte[] data;

    public GizliPayload(byte[] data) {
        this.data = data;
    }

    public GizliPayload(FriendlyByteBuf buf) {
        int n = buf.readableBytes();
        if (n > MAX_BYTES) {
            throw new IllegalArgumentException("gizliguc paketi çok büyük: " + n);
        }
        byte[] bytes = new byte[n];
        buf.readBytes(bytes);
        this.data = bytes;
    }

    public byte[] data() {
        return data;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBytes(data);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
