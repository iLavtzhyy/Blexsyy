/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.ArrayListRender;
import com.destroy.gui.GuiRender;
import com.destroy.gui.HudTheme;
import com.destroy.util.ScreenScale;
import com.destroy.util.SoundPlayer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Toasts {
    private static final long HOLD_MS = 2400L;
    private static final long IN_MS = 220L;
    private static final long OUT_MS = 280L;
    private static final int MAX_VISIBLE = 5;
    private static final int MARGIN_X = 6;
    private static final int MARGIN_Y = 6;
    private static final int GAP = 4;
    private static final int PAD_X = 7;
    private static final int PAD_Y = 6;
    private static final int BAR_W = 2;
    private static final int BAR_GAP = 7;
    private static final int LABEL_GAP = 8;
    private static final int RADIUS = 5;
    private static final float SLIDE = 26.0f;
    private static final float LABEL_SCALE = 0.85f;
    private static final int SURFACE = -267711472;
    private static final int BORDER = 0x24FFFFFF;
    private static final int SHADOW = -1879048192;
    private static final int ON_COLOR = -12723068;
    private static final int OFF_COLOR = -1750963;
    private static final String BRAND = "DESTROYER";
    private static final String CLICK_SOUND = "random.click";
    private static final float CLICK_VOLUME = 0.32f;
    private static final float PITCH_ON = 1.4f;
    private static final float PITCH_OFF = 0.9f;
    private static final List<Toast> toasts = new ArrayList<Toast>();
    private static volatile boolean armed = false;

    private Toasts() {
    }

    public static void arm() {
        armed = true;
    }

    public static void disarm() {
        armed = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void clear() {
        List<Toast> list = toasts;
        synchronized (list) {
            toasts.clear();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void push(String moduleName, boolean enabled) {
        if (!armed || moduleName == null) {
            return;
        }
        long now = System.currentTimeMillis();
        List<Toast> list = toasts;
        synchronized (list) {
            for (Toast t : toasts) {
                if (!t.module.equals(moduleName)) continue;
                t.enabled = enabled;
                t.bornMs = now;
                t.soundPending = true;
                return;
            }
            toasts.add(new Toast(moduleName, enabled, now));
            while (toasts.size() > 5) {
                toasts.remove(0);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void render() {
        ArrayList<Toast> snapshot;
        long now = System.currentTimeMillis();
        List<Toast> list = toasts;
        synchronized (list) {
            if (toasts.isEmpty()) {
                return;
            }
            Iterator<Toast> it = toasts.iterator();
            while (it.hasNext()) {
                if (now - it.next().bornMs <= 2680L) continue;
                it.remove();
            }
            if (toasts.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<Toast>(toasts);
        }
        try {
            int screenW = ScreenScale.width();
            int screenH = ScreenScale.height();
            int lineH = ArrayListRender.getLineHeight(1.0f);
            int cardH = lineH + 12;
            int accent = HudTheme.accent();
            float targetY = screenH - 6 - cardH;
            for (int i = snapshot.size() - 1; i >= 0; --i) {
                int trackW;
                int fill;
                int stateColor;
                float slide;
                float alpha;
                Toast t = (Toast)snapshot.get(i);
                long age = now - t.bornMs;
                if (age < 220L) {
                    float k;
                    alpha = k = Toasts.easeOut((float)age / 220.0f);
                    slide = (1.0f - k) * 26.0f;
                } else if (age < 2400L) {
                    alpha = 1.0f;
                    slide = 0.0f;
                } else {
                    float k = Toasts.easeOut((float)(age - 2400L) / 280.0f);
                    if (k > 1.0f) {
                        k = 1.0f;
                    }
                    alpha = 1.0f - k;
                    slide = k * 26.0f;
                }
                if (alpha <= 0.02f) {
                    targetY -= (float)(cardH + 4);
                    continue;
                }
                if (!t.placed) {
                    t.animY = targetY;
                    t.placed = true;
                } else {
                    t.animY += (targetY - t.animY) * 0.22f;
                }
                String action = t.enabled ? "Enabled" : "Disabled";
                int n = stateColor = t.enabled ? -12723068 : -1750963;
                if (t.soundPending) {
                    t.soundPending = false;
                    SoundPlayer.play(CLICK_SOUND, 0.32f, t.enabled ? 1.4f : 0.9f);
                }
                int labelW = ArrayListRender.getTextWidth(BRAND, 0.85f);
                int actionW = ArrayListRender.getTextWidth(action + " ", 1.0f);
                int nameW = ArrayListRender.getTextWidth(t.module, 1.0f);
                int cardW = 16 + labelW + 8 + actionW + nameW + 7;
                int x = Math.round((float)(screenW - 6 - cardW) + slide);
                int y = Math.round(t.animY);
                GuiRender.glowRounded(x, y, cardW, cardH, HudTheme.withAlpha(-1879048192, alpha * 0.9f), 6);
                ArrayListRender.drawRoundedRect(x - 1, y - 1, cardW + 2, cardH + 2, 6, HudTheme.withAlpha(0x24FFFFFF, alpha));
                ArrayListRender.drawRoundedRect(x, y, cardW, cardH, 5, HudTheme.withAlpha(-267711472, alpha));
                int barH = cardH - 12 + 2;
                ArrayListRender.drawRoundedRect(x + 7, y + (cardH - barH) / 2, 2, barH, 1, HudTheme.withAlpha(stateColor, alpha));
                int textX = x + 7 + 2 + 7;
                float labelY = (float)y + (float)(cardH - ArrayListRender.getLineHeight(0.85f)) / 2.0f;
                ArrayListRender.drawText(BRAND, textX, labelY, HudTheme.withAlpha(accent, alpha), 0.85f);
                float msgY = (float)y + (float)(cardH - lineH) / 2.0f;
                float mx = textX + labelW + 8;
                ArrayListRender.drawText(action + " ", mx, msgY, HudTheme.withAlpha(-7696222, alpha), 1.0f);
                ArrayListRender.drawText(t.module, mx + (float)actionW, msgY, HudTheme.withAlpha(-855049, alpha), 1.0f);
                float left = Math.max(0.0f, 1.0f - (float)age / 2400.0f);
                if (left > 0.0f && (fill = Math.round((float)(trackW = cardW - 10) * left)) > 0) {
                    ArrayListRender.drawRect(x + 5, y + cardH - 1, fill, 1, HudTheme.withAlpha(stateColor, alpha * 0.55f));
                }
                targetY -= (float)(cardH + 4);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static float easeOut(float t) {
        if (t < 0.0f) {
            t = 0.0f;
        }
        if (t > 1.0f) {
            t = 1.0f;
        }
        float inv = 1.0f - t;
        return 1.0f - inv * inv * inv;
    }

    private static final class Toast {
        final String module;
        boolean enabled;
        long bornMs;
        float animY;
        boolean placed;
        volatile boolean soundPending = true;

        Toast(String module, boolean enabled, long bornMs) {
            this.module = module;
            this.enabled = enabled;
            this.bornMs = bornMs;
        }
    }
}

