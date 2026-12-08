package com.gizliguc.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gizli Güçler istemci yardımcısı.
 * Oyun kurallarını belirlemez: Z/X/G basışlarını sunucuya iletir, sunucunun gönderdiği durumu HUD'da gösterir.
 */
public class GizliGuclerClient implements ClientModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger("GizliGuclerClient");
    private static final String MOD_ID = "gizliguclerclient";

    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    /** Varsayılan: Z = 1. yetenek, X = 2. yetenek, G = 3. yetenek. Ayarlar > Tuşlar'dan değiştirilebilir. */
    public static final KeyMapping[] KEYS = new KeyMapping[]{
            KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + MOD_ID + ".ability1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY)),
            KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + MOD_ID + ".ability2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY)),
            KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + MOD_ID + ".ability3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY))
    };

    @Override
    public void onInitializeClient() {
        // Kanal kaydı: iki yön de "gizliguc:main"
        PayloadTypeRegistry.playC2S().register(GizliPayload.TYPE, GizliPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GizliPayload.TYPE, GizliPayload.CODEC);

        // Sunucudan gelen durum (HUD verisi)
        ClientPlayNetworking.registerGlobalReceiver(GizliPayload.TYPE, (payload, context) -> {
            try {
                ClientState.set(Wire.decodeState(payload.data()));
            } catch (IllegalArgumentException ex) {
                LOGGER.warn("Sunucudan bozuk Gizli Güçler paketi geldi, yok sayıldı: {}", ex.getMessage());
            }
        });

        // Sunucuya girince: mod yüklü olduğunu bildir (sunucuda plugin yoksa hiçbir şey gönderilmez)
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ClientState.clear();
            if (ClientPlayNetworking.canSend(GizliPayload.TYPE)) {
                ClientPlayNetworking.send(new GizliPayload(Wire.encodeHello()));
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.clear());

        // Z / X / G: basıldığı anda istek gider; çalışıp çalışmayacağına yalnızca sunucu karar verir
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getConnection() == null) {
                return;
            }
            for (int slot = 0; slot < KEYS.length; slot++) {
                while (KEYS[slot].consumeClick()) {
                    if (ClientPlayNetworking.canSend(GizliPayload.TYPE)) {
                        ClientPlayNetworking.send(new GizliPayload(Wire.encodeAbility(slot)));
                    }
                }
            }
        });

        // HUD
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "ability_hud"), GizliHud::render);

        LOGGER.info("GizliGucler Client hazır (Z/X/G yetenek tuşları + HUD).");
    }
}
