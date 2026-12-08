package com.gizliguc.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Ekranın sağ alt köşesinde küçük, sade yetenek paneli. Yalnızca oyuncunun kendi gücünü gösterir. */
public final class GizliHud {

    private static final int PAD = 4;
    private static final int ROW = 11;
    private static final int WIDTH = 150;

    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_READY = 0xFF55FF55;
    private static final int COLOR_COOLDOWN = 0xFFFF5555;
    private static final int COLOR_ULT = 0xFFFFAA00;
    private static final int COLOR_BG = 0x90000000;

    private GizliHud() {
    }

    public static void render(GuiGraphics g, DeltaTracker tracker) {
        Wire.State s = ClientState.active();
        if (s == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Font font = mc.font;

        int height = PAD * 2 + ROW * 5;
        int x = g.guiWidth() - WIDTH - 4;
        int y = g.guiHeight() - height - 4;

        g.fill(x, y, x + WIDTH, y + height, COLOR_BG);

        int tx = x + PAD;
        int ty = y + PAD;
        g.drawString(font, s.powerName(), tx, ty, 0xFF000000 | (s.accentRgb() & 0xFFFFFF));

        KeyMapping[] keys = GizliGuclerClient.KEYS;
        for (int i = 0; i < 3; i++) {
            ty += ROW;
            String label = "[" + keyName(keys[i], i) + "] " + s.abilityNames()[i];
            g.drawString(font, label, tx, ty, COLOR_TEXT);

            long left = ClientState.cooldownLeftMs(s, i);
            String status;
            int color;
            if (left > 0) {
                status = String.format("%.1fs", left / 1000.0);
                color = COLOR_COOLDOWN;
            } else {
                status = "HAZIR";
                color = COLOR_READY;
            }
            g.drawString(font, status, x + WIDTH - PAD - font.width(status), ty, color);
        }

        ty += ROW;
        boolean ready = s.energy() >= s.energyCost();
        String ultLabel = "Ult: " + s.ultName();
        g.drawString(font, ultLabel, tx, ty, COLOR_ULT);
        String ultStatus = ready ? "HAZIR (otomatik)" : "%" + Math.min(100, s.energy() * 100 / Math.max(1, s.energyCost()));
        g.drawString(font, ultStatus, x + WIDTH - PAD - font.width(ultStatus), ty, ready ? COLOR_READY : COLOR_TEXT);
    }

    private static String keyName(KeyMapping key, int index) {
        try {
            String name = key.getTranslatedKeyMessage().getString();
            if (!name.isEmpty()) {
                return name;
            }
        } catch (RuntimeException ignored) {
            // yedek: varsayılan harf
        }
        return new String[]{"Z", "X", "G"}[index];
    }
}
