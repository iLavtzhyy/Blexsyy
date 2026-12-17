/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.GuiRender;
import com.destroy.module.impl.InterfaceModule;
import java.awt.Color;

public final class HudTheme {
    public static final int BACKGROUND = -435549424;
    public static final int TEXT_PRIMARY = -855049;
    public static final int TEXT_SECONDARY = -7696222;
    public static final int DIVIDER = -14210509;
    public static final int RADIUS = 4;
    public static final int FRIEND = -12859807;
    public static final int HUD_SUFFIX = -4603700;
    public static final int HUD_META = -5327164;
    public static final int HUD_SEPARATOR = -10853260;
    public static final float HUD_FONT = 8.0f;
    private static final float LINE_BOX_GAP = 0.92750037f;
    public static final int FROSTED_TINT_RGB = 789778;
    public static final int FROSTED_GLOW_RGB = 0;
    public static final int FROSTED_EDGE_RGB = 0xFFFFFF;
    public static final int FROSTED_TINT_PCT = 42;
    public static final int FROSTED_GLOW_PCT = 70;
    public static final int FROSTED_EDGE_PCT = 8;
    public static final float FROSTED_BLUR = 3.0f;
    public static final int FROSTED_GLOW_SPREAD = HudTheme.em(10.0f);
    public static final int FROSTED_RADIUS = HudTheme.em(4.0f);
    public static final int WM_GLOW_PCT = 75;
    public static final int WM_EDGE_PCT = 10;
    public static final int WM_GLOW_SPREAD = HudTheme.em(13.0f);
    public static final int WM_RADIUS = HudTheme.em(10.0f);
    public static final int AL_PAD_X = HudTheme.em(7.0f);
    public static final int AL_PAD_Y = HudTheme.emY(4.0f);
    public static final int AL_SPACING = HudTheme.em(2.0f);
    public static final int AL_BAR_W = HudTheme.em(2.0f);
    public static final int AL_TEXT_GAP = HudTheme.em(6.0f);
    public static final int WM_PAD_X = HudTheme.em(14.0f);
    public static final int WM_PAD_Y = HudTheme.emY(9.0f);
    public static final int WM_GAP = HudTheme.em(9.0f);
    public static final int AL_MARGIN_X = HudTheme.em(14.0f);
    public static final int AL_MARGIN_Y = HudTheme.em(14.0f);
    public static final int WM_MARGIN_X = HudTheme.em(22.0f);
    public static final int WM_MARGIN_Y = HudTheme.em(20.0f);
    public static final int REF_ACCENT = -53346;
    public static final int FROSTED_TINT = HudTheme.argb(789778, 42);
    public static final int FROSTED_GLOW = HudTheme.argb(0, 70);
    public static final int FROSTED_EDGE = HudTheme.argb(0xFFFFFF, 8);
    private static final int GRADIENT_END = -10497056;
    private static final float RAINBOW_CYCLE_MS = 3200.0f;
    private static final float ROW_OFFSET = 0.06f;

    private static int em(float labPx) {
        return Math.max(1, Math.round(labPx * 8.0f / 14.0f));
    }

    private static int emY(float labPx) {
        return Math.max(1, Math.round((labPx + 0.92750037f) * 8.0f / 14.0f));
    }

    public static int argb(int rgb, int pct) {
        if (pct < 0) {
            pct = 0;
        } else if (pct > 100) {
            pct = 100;
        }
        int a = pct * 255 / 100;
        return a << 24 | rgb & 0xFFFFFF;
    }

    private HudTheme() {
    }

    public static int accent() {
        return InterfaceModule.accentColor();
    }

    public static int colorAt(String mode, int index, int total, float alpha) {
        int base;
        if ("Gradient".equalsIgnoreCase(mode)) {
            float t = total <= 1 ? 0.0f : (float)index / (float)(total - 1);
            base = GuiRender.lerp(HudTheme.accent(), -10497056, t * 0.65f);
        } else {
            base = "Rainbow".equalsIgnoreCase(mode) ? HudTheme.rainbow(index) : ("Astolfo".equalsIgnoreCase(mode) ? HudTheme.astolfo(index) : ("Fade".equalsIgnoreCase(mode) ? HudTheme.fade(index) : HudTheme.accent()));
        }
        return HudTheme.withAlpha(base, alpha);
    }

    private static float phase(int index, float cycleMs) {
        float t = (float)(System.currentTimeMillis() % (long)cycleMs) / cycleMs;
        t -= (float)index * 0.06f;
        return (t %= 1.0f) < 0.0f ? t + 1.0f : t;
    }

    private static int rainbow(int index) {
        return 0xFF000000 | Color.HSBtoRGB(HudTheme.phase(index, 3200.0f), 0.55f, 1.0f) & 0xFFFFFF;
    }

    private static int astolfo(int index) {
        float t = HudTheme.phase(index, 2400.0f);
        float tri = t < 0.5f ? t * 2.0f : 2.0f - t * 2.0f;
        float s = tri * tri * (3.0f - 2.0f * tri);
        return GuiRender.lerp(HudTheme.accent(), -10497056, s);
    }

    private static int fade(int index) {
        float t = HudTheme.phase(index, 2000.0f);
        float tri = t < 0.5f ? t * 2.0f : 2.0f - t * 2.0f;
        float k = 0.45f + 0.55f * (tri * tri * (3.0f - 2.0f * tri));
        int c = HudTheme.accent();
        int r = (int)((float)(c >> 16 & 0xFF) * k);
        int g = (int)((float)(c >> 8 & 0xFF) * k);
        int b = (int)((float)(c & 0xFF) * k);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int withAlpha(int argb, float alpha) {
        int a = (int)((float)(argb >>> 24 & 0xFF) * alpha);
        if (a < 0) {
            a = 0;
        } else if (a > 255) {
            a = 255;
        }
        return a << 24 | argb & 0xFFFFFF;
    }
}

