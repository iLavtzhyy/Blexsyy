/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.GuiRender;
import com.destroy.gui.HudTheme;
import com.destroy.gui.SmoothFont;
import com.destroy.gui.TextGlow;
import java.util.Locale;

public final class SoftHud {
    private static final float ROW_H = 1.74f;
    private static final float PAD_X = 0.6f;
    private static final float EDGE = 0.43f;
    private static final float SHADOW_OFF = 0.06f;
    private static final float SHADOW_ALPHA = 0.55f;
    public static final int DEFAULT_OPACITY = 43;
    private static final int GRAPHITE = -10724256;
    private static final int LILAC = -3568441;
    private static final int SILVER = -3421233;
    private static final int VALUE = -2499877;
    private static final float WAVE_MS = 5000.0f;
    private static final float ROWS_PER_CYCLE = 12.0f;
    private static final String BRAND_MAIN = "Destroy";
    private static final String BRAND_SUB = "Client";
    private static final float BRAND_SIZE = 1.6f;
    private static final float BRAND_SUB_RATIO = 1.0f;
    private static final float CAP_H = 0.7f;
    private static final float DESCENDER = 0.22f;
    private static final float BRAND_GAP = 0.6f;
    private static final int BRAND_MAIN_ARGB = -724486;
    private static final float GLOW_ALPHA = 0.8f;
    private static final float BORDER_ALPHA = 0.95f;
    private static final float BORDER_DARKEN = 0.28f;
    private static final TextGlow GLOW = new TextGlow();
    private static final String[] GLOW_RUNS = new String[]{"Destroy", "Client"};
    private static final float[] GLOW_EM = new float[2];
    private static final float[] GLOW_DX = new float[2];
    public static final int META = -3881525;
    private static final int SEP = -7566188;
    private static final float SEP_SIDE = 0.55f;
    private static final float SEP_W = 0.1f;
    private static final float SEP_H = 0.7f;

    private SoftHud() {
    }

    public static float em(float mul) {
        return 8.0f * mul;
    }

    public static float rowHeight(float mul) {
        return 1.74f * SoftHud.em(mul);
    }

    public static float padX(float mul) {
        return 0.6f * SoftHud.em(mul);
    }

    public static float edge(float mul) {
        return 0.43f * SoftHud.em(mul);
    }

    public static float textWidth(String s, float mul) {
        return SmoothFont.widthSoft(s, mul);
    }

    public static float gap(float mul) {
        return SmoothFont.widthSoft(" ", mul);
    }

    public static String fontStatus() {
        return SmoothFont.softStatus();
    }

    public static boolean fontReady() {
        return SmoothFont.softReady();
    }

    public static String prettyName(String name, boolean lowercase) {
        if (name == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(name.length() + 4);
        for (int i = 0; i < name.length(); ++i) {
            char c = name.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                boolean split;
                char prev = name.charAt(i - 1);
                boolean nextLower = i + 1 < name.length() && Character.isLowerCase(name.charAt(i + 1));
                boolean bl = split = Character.isLowerCase(prev) || Character.isDigit(prev) || Character.isUpperCase(prev) && nextLower;
                if (split && sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                    sb.append(' ');
                }
            }
            sb.append(lowercase ? Character.toLowerCase(c) : c);
        }
        return sb.toString();
    }

    public static String bracket(String suffix, boolean lowercase) {
        if (suffix == null || suffix.isEmpty()) {
            return "";
        }
        return "[" + (lowercase ? suffix.toLowerCase(Locale.ROOT) : suffix) + "]";
    }

    public static int nameColor(String palette, int index, float alpha) {
        int base;
        if ("Silver".equalsIgnoreCase(palette)) {
            base = -3421233;
        } else if ("Rainbow".equalsIgnoreCase(palette)) {
            base = HudTheme.colorAt("Rainbow", index, 1, 1.0f);
        } else {
            int from;
            int mid = "Accent".equalsIgnoreCase(palette) ? 0xFF000000 | HudTheme.accent() : -3568441;
            float t = (float)(System.currentTimeMillis() % 5000L) / 5000.0f;
            float phase = (float)index / 12.0f - t;
            phase -= (float)Math.floor(phase);
            float seg = phase * 3.0f;
            int k = Math.min(2, (int)seg);
            float f = seg - (float)k;
            f = f * f * f * (f * (f * 6.0f - 15.0f) + 10.0f);
            int n = k == 0 ? -10724256 : (from = k == 1 ? mid : -3421233);
            int to = k == 0 ? mid : (k == 1 ? -3421233 : -10724256);
            base = GuiRender.lerp(from, to, f);
        }
        return HudTheme.withAlpha(base | 0xFF000000, alpha);
    }

    public static void background(float x, float y, float w, float h, float mul, int opacityPct, float alpha) {
        GuiRender.blurBox(x, y, w, h, SoftHud.edge(mul), opacityPct, alpha);
    }

    public static void text(float textX, float rowTop, String name, float nameWidth, String value, int nameArgb, float mul, float alpha, boolean shadow) {
        boolean hasValue;
        if ((int)(alpha * 255.0f) <= 0) {
            return;
        }
        float baseline = rowTop + SoftHud.rowHeight(mul) / 2.0f + SmoothFont.softXHeight(mul) / 2.0f;
        float y = baseline - SmoothFont.softBaseline(mul);
        float valueX = textX + nameWidth + SoftHud.gap(mul);
        boolean bl = hasValue = value != null && !value.isEmpty();
        if (shadow) {
            float o = Math.max(0.5f, 0.06f * SoftHud.em(mul));
            int sa = Math.round(0.55f * alpha * 255.0f);
            if (sa > 0) {
                int sh = sa << 24;
                SmoothFont.drawSoft(name, textX + o, y + o, sh, mul);
                if (hasValue) {
                    SmoothFont.drawSoft(value, valueX + o, y + o, sh, mul);
                }
            }
        }
        SmoothFont.drawSoft(name, textX, y, nameArgb, mul);
        if (hasValue) {
            SmoothFont.drawSoft(value, valueX, y, HudTheme.withAlpha(-2499877, alpha), mul);
        }
    }

    private static float brandMainMul(float mul) {
        return mul * 1.6f;
    }

    private static float brandSubMul(float mul) {
        return mul * 1.6f * 1.0f;
    }

    private static float brandGap(float mul) {
        return SmoothFont.widthSoft(" ", SoftHud.brandMainMul(mul));
    }

    public static float brandWidth(float mul) {
        return SmoothFont.widthSoft(BRAND_MAIN, SoftHud.brandMainMul(mul)) + SoftHud.brandGap(mul) + SmoothFont.widthSoft(BRAND_SUB, SoftHud.brandSubMul(mul));
    }

    public static float brandHeight(float mul) {
        return SoftHud.em(SoftHud.brandMainMul(mul)) * 0.91999996f + 0.6f * SoftHud.em(mul);
    }

    public static void brand(float rightX, float top, float mul, String palette, float alpha, boolean shadow, boolean glow) {
        if ((int)(alpha * 255.0f) <= 0) {
            return;
        }
        float mainMul = SoftHud.brandMainMul(mul);
        float subMul = SoftHud.brandSubMul(mul);
        float mainW = SmoothFont.widthSoft(BRAND_MAIN, mainMul);
        float total = mainW + SoftHud.brandGap(mul) + SmoothFont.widthSoft(BRAND_SUB, subMul);
        float baseline = top + 0.7f * SoftHud.em(mainMul);
        float mainX = rightX - total;
        float subX = mainX + mainW + SoftHud.brandGap(mul);
        float mainY = baseline - SmoothFont.softBaseline(mainMul);
        float subY = baseline - SmoothFont.softBaseline(subMul);
        boolean glowDrawn = false;
        if (glow && SmoothFont.softReady()) {
            SoftHud.GLOW_EM[0] = SoftHud.em(mainMul);
            SoftHud.GLOW_EM[1] = SoftHud.em(subMul);
            SoftHud.GLOW_DX[0] = 0.0f;
            SoftHud.GLOW_DX[1] = mainW + SoftHud.brandGap(mul);
            int rgb = SoftHud.brandSubColor(palette) & 0xFFFFFF;
            int glowArgb = Math.round(0.8f * alpha * 255.0f) << 24 | rgb;
            int borderArgb = Math.round(0.95f * alpha * 255.0f) << 24 | SoftHud.darken(rgb, 0.28f);
            GLOW.draw(GLOW_RUNS, GLOW_EM, GLOW_DX, mainX, baseline, glowArgb, borderArgb);
            glowDrawn = true;
        }
        if (shadow && !glowDrawn) {
            float o = Math.max(0.5f, 0.06f * SoftHud.em(mainMul));
            int sh = Math.round(0.55f * alpha * 255.0f) << 24;
            if (sh != 0) {
                SmoothFont.drawSoft(BRAND_MAIN, mainX + o, mainY + o, sh, mainMul);
                SmoothFont.drawSoft(BRAND_SUB, subX + o, subY + o, sh, subMul);
            }
        }
        SmoothFont.drawSoft(BRAND_MAIN, mainX, mainY, HudTheme.withAlpha(-724486, alpha), mainMul);
        SmoothFont.drawSoft(BRAND_SUB, subX, subY, HudTheme.withAlpha(SoftHud.brandSubColor(palette), alpha), subMul);
    }

    private static int darken(int rgb, float f) {
        int r = Math.round((float)(rgb >> 16 & 0xFF) * f);
        int g = Math.round((float)(rgb >> 8 & 0xFF) * f);
        int b = Math.round((float)(rgb & 0xFF) * f);
        return r << 16 | g << 8 | b;
    }

    public static float separatorWidth(float mul) {
        return SoftHud.em(mul) * 1.2f;
    }

    public static int tone(String palette) {
        return SoftHud.brandSubColor(palette);
    }

    public static float rowTopAlignedWithBrand(float top, float mul) {
        float baseline = top + 0.7f * SoftHud.em(SoftHud.brandMainMul(mul));
        return baseline - SoftHud.rowHeight(mul) / 2.0f - SmoothFont.softXHeight(mul) / 2.0f;
    }

    public static void segment(float x, float rowTop, String s, int argb, float mul, float alpha, boolean shadow) {
        if ((int)(alpha * 255.0f) <= 0 || s == null || s.isEmpty()) {
            return;
        }
        float baseline = rowTop + SoftHud.rowHeight(mul) / 2.0f + SmoothFont.softXHeight(mul) / 2.0f;
        float y = baseline - SmoothFont.softBaseline(mul);
        if (shadow) {
            float o = Math.max(0.5f, 0.06f * SoftHud.em(mul));
            int sa = Math.round(0.55f * alpha * 255.0f);
            if (sa > 0) {
                SmoothFont.drawSoft(s, x + o, y + o, sa << 24, mul);
            }
        }
        SmoothFont.drawSoft(s, x, y, HudTheme.withAlpha(argb, alpha), mul);
    }

    public static void separator(float x, float rowTop, float mul, float alpha) {
        float e = SoftHud.em(mul);
        float cx = x + e * 0.55f;
        float cy = rowTop + SoftHud.rowHeight(mul) / 2.0f;
        float h = e * 0.7f;
        SmoothFont.fillRect(cx, cy - h / 2.0f, cx + Math.max(1.0f, e * 0.1f), cy + h / 2.0f, HudTheme.withAlpha(-7566188, alpha * 0.75f));
    }

    private static int brandSubColor(String palette) {
        if ("Accent".equalsIgnoreCase(palette)) {
            return 0xFF000000 | HudTheme.accent();
        }
        if ("Silver".equalsIgnoreCase(palette)) {
            return -3421233;
        }
        return -3568441;
    }
}

