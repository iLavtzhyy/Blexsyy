/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.ClickGui;
import com.destroy.gui.SmoothFont;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

final class GuiRender {
    private static int spriteAttempts = 0;
    private static final int SPRITE_MAX_ATTEMPTS = 10;
    private static int circleTex = -1;
    private static int glowTex = -1;
    private static int softTex = -1;
    private static final float SOFT_S0 = 0.25f;
    private static final float SOFT_S1 = 0.75f;
    private static int blurBoxTex = -1;
    private static int blurBoxPct = -1;
    private static int blurBoxAttempts = 0;
    private static final int BLUR_BOX_SIZE = 64;

    private GuiRender() {
    }

    static void begin() {
    }

    static void end() {
    }

    private static boolean sprite() {
        if (circleTex < 0 && spriteAttempts < 10) {
            ++spriteAttempts;
            try {
                SmoothFont.ensureGl();
                int s = 64;
                BufferedImage img = new BufferedImage(s, s, 2);
                Graphics2D g = img.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Color.WHITE);
                g.fillOval(0, 0, s, s);
                g.dispose();
                circleTex = SmoothFont.uploadTexture(img);
                BufferedImage gi = new BufferedImage(s, s, 2);
                Graphics2D gg = gi.createGraphics();
                gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RadialGradientPaint rp = new RadialGradientPaint(new Point2D.Float((float)s / 2.0f, (float)s / 2.0f), (float)s / 2.0f, new float[]{0.0f, 0.45f, 1.0f}, new Color[]{new Color(255, 255, 255, 255), new Color(255, 255, 255, 105), new Color(255, 255, 255, 0)});
                gg.setPaint(rp);
                gg.fillRect(0, 0, s, s);
                gg.dispose();
                glowTex = SmoothFont.uploadTexture(gi);
                int ss = 64;
                int m = Math.round((float)ss * 0.25f);
                BufferedImage sfi = new BufferedImage(ss, ss, 2);
                for (int py = 0; py < ss; ++py) {
                    for (int px = 0; px < ss; ++px) {
                        float dy;
                        float dx = Math.max(0, Math.max(m - px, px - (ss - m)));
                        float d = (float)Math.sqrt(dx * dx + (dy = (float)Math.max(0, Math.max(m - py, py - (ss - m)))) * dy) / (float)m;
                        float a = d >= 1.0f ? 0.0f : 1.0f - (3.0f * d * d - 2.0f * d * d * d);
                        sfi.setRGB(px, py, (int)(a * 255.0f) << 24 | 0xFFFFFF);
                    }
                }
                softTex = SmoothFont.uploadTexture(sfi);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return circleTex >= 0;
    }

    static String spriteState() {
        return "intentos=" + spriteAttempts + " circle=" + circleTex + " glow=" + glowTex + " soft=" + softTex;
    }

    static BufferedImage gaussianBlur(BufferedImage src, int radius) {
        int size = radius * 2 + 1;
        float[] data = new float[size * size];
        float sigma = (float)radius / 2.0f;
        float sum = 0.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float v;
                int dx = x - radius;
                int dy = y - radius;
                data[y * size + x] = v = (float)Math.exp((float)(-(dx * dx + dy * dy)) / (2.0f * sigma * sigma));
                sum += v;
            }
        }
        int i = 0;
        while (i < data.length) {
            int n = i++;
            data[n] = data[n] / sum;
        }
        ConvolveOp op = new ConvolveOp(new Kernel(size, size, data), 1, null);
        return op.filter(src, null);
    }

    static void glowRounded(int x, int y, int w, int h, int argb, int spread) {
        if (!GuiRender.sprite() || softTex < 0 || spread <= 0) {
            return;
        }
        int m = spread;
        float a = 0.25f;
        float b = 0.75f;
        SmoothFont.blit(softTex, x - m, y - m, m, m, 0.0f, 0.0f, a, a, argb);
        SmoothFont.blit(softTex, x + w, y - m, m, m, b, 0.0f, 1.0f, a, argb);
        SmoothFont.blit(softTex, x - m, y + h, m, m, 0.0f, b, a, 1.0f, argb);
        SmoothFont.blit(softTex, x + w, y + h, m, m, b, b, 1.0f, 1.0f, argb);
        SmoothFont.blit(softTex, x, y - m, w, m, a, 0.0f, b, a, argb);
        SmoothFont.blit(softTex, x, y + h, w, m, a, b, b, 1.0f, argb);
        SmoothFont.blit(softTex, x - m, y, m, h, 0.0f, a, a, b, argb);
        SmoothFont.blit(softTex, x + w, y, m, h, b, a, 1.0f, b, argb);
    }

    static void blurBox(float x, float y, float w, float h, float m, int pct, float alpha) {
        int a;
        if (w <= 0.0f || h <= 0.0f || alpha <= 0.0f || pct <= 0) {
            return;
        }
        if (!GuiRender.ensureBlurBox(pct)) {
            ClickGui.drawRect(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), GuiRender.alpha(-16777216, (float)pct / 100.0f * alpha));
            return;
        }
        if (m > w / 2.0f) {
            m = w / 2.0f;
        }
        if (m > h / 2.0f) {
            m = h / 2.0f;
        }
        if ((a = Math.round((float)pct / 100.0f * alpha * 255.0f)) <= 0) {
            return;
        }
        int c = Math.min(255, a) << 24;
        float x0 = x - m;
        float x1 = x + m;
        float x2 = x + w - m;
        float x3 = x + w + m;
        float y0 = y - m;
        float y1 = y + m;
        float y2 = y + h - m;
        float y3 = y + h + m;
        if (!SmoothFont.beginTexBatch(blurBoxTex)) {
            return;
        }
        SmoothFont.texQuad(x0, y0, x1, y1, 0.0f, 0.0f, 0.5f, 0.5f, c);
        SmoothFont.texQuad(x1, y0, x2, y1, 0.5f, 0.0f, 0.5f, 0.5f, c);
        SmoothFont.texQuad(x2, y0, x3, y1, 0.5f, 0.0f, 1.0f, 0.5f, c);
        SmoothFont.texQuad(x0, y1, x1, y2, 0.0f, 0.5f, 0.5f, 0.5f, c);
        SmoothFont.texQuad(x1, y1, x2, y2, 0.5f, 0.5f, 0.5f, 0.5f, c);
        SmoothFont.texQuad(x2, y1, x3, y2, 0.5f, 0.5f, 1.0f, 0.5f, c);
        SmoothFont.texQuad(x0, y2, x1, y3, 0.0f, 0.5f, 0.5f, 1.0f, c);
        SmoothFont.texQuad(x1, y2, x2, y3, 0.5f, 0.5f, 0.5f, 1.0f, c);
        SmoothFont.texQuad(x2, y2, x3, y3, 0.5f, 0.5f, 1.0f, 1.0f, c);
        SmoothFont.endTexBatch();
    }

    private static boolean ensureBlurBox(int pct) {
        if (blurBoxTex >= 0 && blurBoxPct == pct) {
            return true;
        }
        if (blurBoxTex < 0 && blurBoxAttempts >= 10) {
            return false;
        }
        try {
            SmoothFont.ensureGl();
            int n = 64;
            float[] prof = new float[n];
            for (int i = 0; i < n; ++i) {
                float t = ((float)i + 0.5f) / (float)n;
                float s = Math.min(t, 1.0f - t) * 2.0f;
                prof[i] = s * s * s * (s * (s * 6.0f - 15.0f) + 10.0f);
            }
            double a = Math.max(0.01, Math.min(0.99, (double)pct / 100.0));
            double ln = Math.log(1.0 - a);
            BufferedImage img = new BufferedImage(n, n, 2);
            for (int py = 0; py < n; ++py) {
                for (int px = 0; px < n; ++px) {
                    double cov = prof[px] * prof[py];
                    double al = (1.0 - Math.exp(ln * cov)) / a;
                    int ai = (int)Math.round(Math.max(0.0, Math.min(1.0, al)) * 255.0);
                    img.setRGB(px, py, ai << 24 | 0xFFFFFF);
                }
            }
            int id = SmoothFont.uploadTexture(img);
            if (id < 0) {
                ++blurBoxAttempts;
                return false;
            }
            if (blurBoxTex >= 0) {
                SmoothFont.deleteTexture(blurBoxTex);
            }
            blurBoxTex = id;
            blurBoxPct = pct;
            return true;
        }
        catch (Throwable t) {
            ++blurBoxAttempts;
            return false;
        }
    }

    static void glowSoftCircle(float cx, float cy, float rad, int argb, int spread) {
        if (!GuiRender.sprite() || glowTex < 0) {
            return;
        }
        float r = rad + (float)spread;
        SmoothFont.blit(glowTex, cx - r, cy - r, r * 2.0f, r * 2.0f, 0.0f, 0.0f, 1.0f, 1.0f, argb);
    }

    static void roundedRect(int x, int y, int w, int h, int r, int argb) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (r < 2 || !GuiRender.sprite()) {
            ClickGui.drawRect(x, y, x + w, y + h, argb);
            return;
        }
        if (r > h / 2) {
            r = h / 2;
        }
        if (r > w / 2) {
            r = w / 2;
        }
        if (SmoothFont.beginFill()) {
            SmoothFont.fillQuad(x + r, y, x + w - r, y + h, argb);
            SmoothFont.fillQuad(x, y + r, x + r, y + h - r, argb);
            SmoothFont.fillQuad(x + w - r, y + r, x + w, y + h - r, argb);
            SmoothFont.endFill();
        } else {
            ClickGui.drawRect(x + r, y, x + w - r, y + h, argb);
            ClickGui.drawRect(x, y + r, x + r, y + h - r, argb);
            ClickGui.drawRect(x + w - r, y + r, x + w, y + h - r, argb);
        }
        SmoothFont.blit(circleTex, x, y, r, r, 0.0f, 0.0f, 0.5f, 0.5f, argb);
        SmoothFont.blit(circleTex, x + w - r, y, r, r, 0.5f, 0.0f, 1.0f, 0.5f, argb);
        SmoothFont.blit(circleTex, x, y + h - r, r, r, 0.0f, 0.5f, 0.5f, 1.0f, argb);
        SmoothFont.blit(circleTex, x + w - r, y + h - r, r, r, 0.5f, 0.5f, 1.0f, 1.0f, argb);
    }

    static void circle(float cx, float cy, float rad, int argb) {
        int d = Math.max(2, Math.round(rad * 2.0f));
        if (!GuiRender.sprite()) {
            ClickGui.drawRect(Math.round(cx - (float)d / 2.0f), Math.round(cy - (float)d / 2.0f), Math.round(cx + (float)d / 2.0f), Math.round(cy + (float)d / 2.0f), argb);
            return;
        }
        SmoothFont.blit(circleTex, cx - (float)d / 2.0f, cy - (float)d / 2.0f, d, d, 0.0f, 0.0f, 1.0f, 1.0f, argb);
    }

    static void gradientRoundedH(int x, int y, int w, int h, int r, int c1, int c2) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (r > h / 2) {
            r = h / 2;
        }
        if (r > w / 2) {
            r = w / 2;
        }
        boolean batch = SmoothFont.beginFill();
        for (int i = 0; i < w; i += 2) {
            int dd;
            int inset = 0;
            if (i < r) {
                dd = r - i;
                inset = r - (int)Math.round(Math.sqrt((double)r * (double)r - (double)dd * (double)dd));
            } else if (i >= w - r) {
                dd = i - (w - r) + 1;
                inset = r - (int)Math.round(Math.sqrt((double)r * (double)r - (double)dd * (double)dd));
            }
            int c = GuiRender.lerp(c1, c2, w <= 1 ? 0.0f : (float)i / (float)(w - 1));
            int x0 = x + i;
            int x1 = Math.min(x + i + 2, x + w);
            int y0 = y + inset;
            int y1 = y + h - inset;
            if (batch) {
                SmoothFont.fillQuad(x0, y0, x1, y1, c);
                continue;
            }
            ClickGui.drawRect(x0, y0, x1, y1, c);
        }
        if (batch) {
            SmoothFont.endFill();
        }
        if (r >= 2 && GuiRender.sprite()) {
            float t = w <= 1 ? 0.0f : 1.0f / (float)(w - 1);
            int cL = GuiRender.lerp(c1, c2, (float)r * 0.5f * t);
            int cR = GuiRender.lerp(c1, c2, ((float)(w - 1) - (float)r * 0.5f) * t);
            SmoothFont.blit(circleTex, x, y, r, r, 0.0f, 0.0f, 0.5f, 0.5f, cL);
            SmoothFont.blit(circleTex, x, y + h - r, r, r, 0.0f, 0.5f, 0.5f, 1.0f, cL);
            SmoothFont.blit(circleTex, x + w - r, y, r, r, 0.5f, 0.0f, 1.0f, 0.5f, cR);
            SmoothFont.blit(circleTex, x + w - r, y + h - r, r, r, 0.5f, 0.5f, 1.0f, 1.0f, cR);
        }
    }

    static void gradientRoundedV(int x, int y, int w, int h, int r, int cTop, int cBot) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (r > h / 2) {
            r = h / 2;
        }
        if (r > w / 2) {
            r = w / 2;
        }
        boolean batch = SmoothFont.beginFill();
        for (int i = 0; i < h; ++i) {
            int dd;
            int inset = 0;
            if (i < r) {
                dd = r - i;
                inset = r - (int)Math.round(Math.sqrt((double)r * (double)r - (double)dd * (double)dd));
            } else if (i >= h - r) {
                dd = i - (h - r) + 1;
                inset = r - (int)Math.round(Math.sqrt((double)r * (double)r - (double)dd * (double)dd));
            }
            int c = GuiRender.lerp(cTop, cBot, h <= 1 ? 0.0f : (float)i / (float)(h - 1));
            int x0 = x + inset;
            int x1 = x + w - inset;
            int y0 = y + i;
            int y1 = y + i + 1;
            if (batch) {
                SmoothFont.fillQuad(x0, y0, x1, y1, c);
                continue;
            }
            ClickGui.drawRect(x0, y0, x1, y1, c);
        }
        if (batch) {
            SmoothFont.endFill();
        }
        if (r >= 2 && GuiRender.sprite()) {
            float t = h <= 1 ? 0.0f : 1.0f / (float)(h - 1);
            int cT = GuiRender.lerp(cTop, cBot, (float)r * 0.5f * t);
            int cB = GuiRender.lerp(cTop, cBot, ((float)(h - 1) - (float)r * 0.5f) * t);
            SmoothFont.blit(circleTex, x, y, r, r, 0.0f, 0.0f, 0.5f, 0.5f, cT);
            SmoothFont.blit(circleTex, x + w - r, y, r, r, 0.5f, 0.0f, 1.0f, 0.5f, cT);
            SmoothFont.blit(circleTex, x, y + h - r, r, r, 0.0f, 0.5f, 0.5f, 1.0f, cB);
            SmoothFont.blit(circleTex, x + w - r, y + h - r, r, r, 0.5f, 0.5f, 1.0f, 1.0f, cB);
        }
    }

    static void glow(int x, int y, int w, int h, int r, int argb, float strength) {
        if (!GuiRender.sprite() || glowTex < 0) {
            return;
        }
        int a = Math.round((float)(argb >>> 24 & 0xFF) * strength);
        if (a <= 0) {
            return;
        }
        if (a > 255) {
            a = 255;
        }
        int c = a << 24 | argb & 0xFFFFFF;
        float s = 7.0f;
        SmoothFont.blit(glowTex, (float)x - s, (float)y - s, (float)w + 2.0f * s, (float)h + 2.0f * s, 0.0f, 0.0f, 1.0f, 1.0f, c);
    }

    static int lerp(int a, int b, float t) {
        int aa = (int)((float)(a >>> 24 & 0xFF) + (float)((b >>> 24 & 0xFF) - (a >>> 24 & 0xFF)) * t);
        int rr = (int)((float)(a >> 16 & 0xFF) + (float)((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * t);
        int gg = (int)((float)(a >> 8 & 0xFF) + (float)((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * t);
        int bb = (int)((float)(a & 0xFF) + (float)((b & 0xFF) - (a & 0xFF)) * t);
        return aa << 24 | rr << 16 | gg << 8 | bb;
    }

    static int alpha(int argb, float mul) {
        int a = (int)((float)(argb >>> 24 & 0xFF) * mul);
        if (a < 0) {
            a = 0;
        }
        if (a > 255) {
            a = 255;
        }
        return a << 24 | argb & 0xFFFFFF;
    }
}

