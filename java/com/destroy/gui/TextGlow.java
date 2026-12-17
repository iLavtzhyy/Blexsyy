/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.SmoothFont;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.function.IntUnaryOperator;

final class TextGlow {
    static final float S = 3.0f;
    static final float PAD_EM = 0.55f;
    static final float ASC_EM = 0.85f;
    static final float DESC_EM = 0.3f;
    static final float BORDER_SIGMA_EM = 0.035f;
    static final float GLOW_SIGMA_EM = 0.13f;
    static final float BORDER_GAIN = 2.6f;
    static final float GLOW_GAIN = 1.5f;
    private static final int MAX_ATTEMPTS = 6;
    private int borderTex = -1;
    private int glowTex = -1;
    private int attempts;
    private String[] kRuns = new String[0];
    private float[] kEm = new float[0];
    private float[] kDx = new float[0];
    private float imgW;
    private float imgH;
    private float pad;
    private float baselineTop;

    TextGlow() {
    }

    static Baked bake(String[] runs, float[] em, float[] dx, Font base, float atlasBase, IntUnaryOperator advPx) {
        float maxEm = 0.0f;
        float total = 0.0f;
        for (int i = 0; i < runs.length; ++i) {
            maxEm = Math.max(maxEm, em[i]);
            float w = 0.0f;
            for (int c = 0; c < runs[i].length(); ++c) {
                w += (float)advPx.applyAsInt(runs[i].charAt(c)) * em[i] / atlasBase;
            }
            total = Math.max(total, dx[i] + w);
        }
        float pad = 0.55f * maxEm;
        float asc = 0.85f * maxEm;
        float desc = 0.3f * maxEm;
        int wTex = (int)Math.ceil((total + 2.0f * pad) * 3.0f);
        int hTex = (int)Math.ceil((asc + desc + 2.0f * pad) * 3.0f);
        float baselineTop = pad + asc;
        BufferedImage mask = new BufferedImage(wTex, hTex, 2);
        Graphics2D g = mask.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(Color.WHITE);
        for (int i = 0; i < runs.length; ++i) {
            g.setFont(base.deriveFont(em[i] * 3.0f));
            float cum = 0.0f;
            for (int c = 0; c < runs[i].length(); ++c) {
                char ch = runs[i].charAt(c);
                float x = (pad + dx[i] + cum * em[i] / atlasBase) * 3.0f;
                g.drawString(String.valueOf(ch), x, baselineTop * 3.0f);
                cum += (float)advPx.applyAsInt(ch);
            }
        }
        g.dispose();
        int[] px = mask.getRGB(0, 0, wTex, hTex, null, 0, wTex);
        float[] a = new float[px.length];
        for (int i = 0; i < px.length; ++i) {
            a[i] = (float)(px[i] >>> 24) / 255.0f;
        }
        float[] tight = TextGlow.blur(a, wTex, hTex, 0.035f * maxEm * 3.0f);
        float[] wide = TextGlow.blur(a, wTex, hTex, 0.13f * maxEm * 3.0f);
        Baked out = new Baked();
        out.border = new BufferedImage(wTex, hTex, 2);
        out.glow = new BufferedImage(wTex, hTex, 2);
        int[] bp = new int[px.length];
        int[] gp = new int[px.length];
        for (int i = 0; i < px.length; ++i) {
            bp[i] = Math.round(Math.min(1.0f, tight[i] * 2.6f) * 255.0f) << 24 | 0xFFFFFF;
            gp[i] = Math.round(Math.min(1.0f, wide[i] * 1.5f) * 255.0f) << 24 | 0xFFFFFF;
        }
        out.border.setRGB(0, 0, wTex, hTex, bp, 0, wTex);
        out.glow.setRGB(0, 0, wTex, hTex, gp, 0, wTex);
        out.w = (float)wTex / 3.0f;
        out.h = (float)hTex / 3.0f;
        out.pad = pad;
        out.baselineTop = baselineTop;
        return out;
    }

    private static float[] blur(float[] src, int w, int h, float sigma) {
        int i;
        int i2;
        int r = Math.max(1, (int)Math.ceil(sigma * 3.0f));
        float[] k = new float[r * 2 + 1];
        float sum = 0.0f;
        for (i2 = -r; i2 <= r; ++i2) {
            k[i2 + r] = (float)Math.exp((double)(-(i2 * i2)) / (2.0 * (double)sigma * (double)sigma));
            sum += k[i2 + r];
        }
        i2 = 0;
        while (i2 < k.length) {
            int n = i2++;
            k[n] = k[n] / sum;
        }
        float[] tmp = new float[src.length];
        for (int y = 0; y < h; ++y) {
            int row = y * w;
            for (int x = 0; x < w; ++x) {
                float acc = 0.0f;
                int lo = Math.max(-r, -x);
                int hi = Math.min(r, w - 1 - x);
                for (i = lo; i <= hi; ++i) {
                    acc += k[i + r] * src[row + x + i];
                }
                tmp[row + x] = acc;
            }
        }
        float[] out = new float[src.length];
        for (int y = 0; y < h; ++y) {
            int lo = Math.max(-r, -y);
            int hi = Math.min(r, h - 1 - y);
            for (int x = 0; x < w; ++x) {
                float acc = 0.0f;
                for (i = lo; i <= hi; ++i) {
                    acc += k[i + r] * tmp[(y + i) * w + x];
                }
                out[y * w + x] = acc;
            }
        }
        return out;
    }

    void draw(String[] runs, float[] em, float[] dx, float left, float baseline, int glowArgb, int borderArgb) {
        if (!this.ensure(runs, em, dx)) {
            return;
        }
        float x0 = left - this.pad;
        float y0 = baseline - this.baselineTop;
        float x1 = x0 + this.imgW;
        float y1 = y0 + this.imgH;
        if (glowArgb >>> 24 != 0 && SmoothFont.beginTexBatch(this.glowTex)) {
            SmoothFont.texQuad(x0, y0, x1, y1, 0.0f, 0.0f, 1.0f, 1.0f, glowArgb);
            SmoothFont.endTexBatch();
        }
        if (borderArgb >>> 24 != 0 && SmoothFont.beginTexBatch(this.borderTex)) {
            SmoothFont.texQuad(x0, y0, x1, y1, 0.0f, 0.0f, 1.0f, 1.0f, borderArgb);
            SmoothFont.endTexBatch();
        }
    }

    private boolean ensure(String[] runs, float[] em, float[] dx) {
        if (this.borderTex >= 0 && this.glowTex >= 0 && this.same(runs, em, dx)) {
            return true;
        }
        if (this.attempts >= 6) {
            return false;
        }
        ++this.attempts;
        try {
            Font base = SmoothFont.softFont();
            if (base == null) {
                return false;
            }
            Baked b = TextGlow.bake(runs, em, dx, base, SmoothFont.atlasBase(), c -> SmoothFont.softAdvancePx((char)c));
            int bt = SmoothFont.uploadTexture(b.border);
            int gt = SmoothFont.uploadTexture(b.glow);
            if (bt < 0 || gt < 0) {
                SmoothFont.deleteTexture(bt);
                SmoothFont.deleteTexture(gt);
                return false;
            }
            SmoothFont.deleteTexture(this.borderTex);
            SmoothFont.deleteTexture(this.glowTex);
            this.borderTex = bt;
            this.glowTex = gt;
            this.imgW = b.w;
            this.imgH = b.h;
            this.pad = b.pad;
            this.baselineTop = b.baselineTop;
            this.kRuns = (String[])runs.clone();
            this.kEm = (float[])em.clone();
            this.kDx = (float[])dx.clone();
            this.attempts = 0;
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    private boolean same(String[] runs, float[] em, float[] dx) {
        if (runs.length != this.kRuns.length) {
            return false;
        }
        for (int i = 0; i < runs.length; ++i) {
            if (!runs[i].equals(this.kRuns[i])) {
                return false;
            }
            if (!(Math.abs(em[i] - this.kEm[i]) > 0.01f) && !(Math.abs(dx[i] - this.kDx[i]) > 0.01f)) continue;
            return false;
        }
        return true;
    }

    static final class Baked {
        BufferedImage border;
        BufferedImage glow;
        float w;
        float h;
        float pad;
        float baselineTop;

        Baked() {
        }
    }
}

