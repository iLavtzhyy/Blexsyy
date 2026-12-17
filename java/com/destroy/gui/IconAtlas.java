/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.GuiRender;
import com.destroy.gui.LeyaAssets;
import com.destroy.gui.SmoothFont;
import com.destroy.util.Logger;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

final class IconAtlas {
    private static boolean tried = false;
    private static boolean ready = false;
    private static int texId = -1;
    private static int atlasW;
    private static int atlasH;
    private static int cellW;
    private static int logoTex;
    private static int logoW;
    private static int logoH;
    private static int logoGlowTex;
    private static final float LOGO_GLOW_PAD = 0.28f;
    private static final Map<String, Integer> index;

    private IconAtlas() {
    }

    static boolean ready() {
        IconAtlas.ensure();
        return ready;
    }

    private static void ensure() {
        if (tried) {
            return;
        }
        tried = true;
        try {
            SmoothFont.ensure();
            BufferedImage icons = IconAtlas.decode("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");
            icons = IconAtlas.scaleHQ(icons, icons.getWidth() / 2, icons.getHeight() / 2);
            atlasW = icons.getWidth();
            atlasH = icons.getHeight();
            cellW = atlasW / LeyaAssets.ICON_NAMES.length;
            texId = SmoothFont.uploadTextureMipmap(icons);
            for (int i = 0; i < LeyaAssets.ICON_NAMES.length; ++i) {
                index.put(LeyaAssets.ICON_NAMES[i], i);
            }
            BufferedImage logo = IconAtlas.decode("iVBORw0KGgoAAAANSUhEUgAAAEsAAABLCAYAAAA4TnrqAAAACXBIWXMAAAsTAAALEwEAmpwYAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAS5SURBVHgB7ZtJiFxVFIZPdaJJHGKi0TikjcQRJRojISpKbyIq4spVstBsRBAXiiC4EUR3Igoq4kYkiBHdCIoDKjYImqg4K45pNTHz0GRoMvaf/+S+oiqVeu+cV9Wdrqo+H/xU033vefeceveec+97LRIEQRAEQRAEQRAEQRAE3QGAKX0SeOncYPGbrEhgw0DdSa2mzpQgHwboCmoTEu9S0yU4EQZmAfUPjudjapYENRiQc6gf0Zz3qdMkOBaoGdSHKEYDNkcmMwzA6dQq+PhE70CZrND5p6lR+Pl0Uk5JOv1oyUBV+ZI6VyYLdPY+ah9a5wtqpvQ6dPLmNgNV5XPqAulVkIrObUYQNJAvOdopX/VkwOjUPOpfRwCeoCrUALXH0V7XsLOkV6Azs7K7wOJ51G2i+fONqG1/iviBmifdDp2YTn3kcPg1akaT/rrG7Xb0/wbjWIdVGga1gB86/0cb2oxmQqa/KpXKsDigzSn8WEWtMJquoZbR7r4cO7fy4y3qfMPOWupu2tkmxePSWu3Uul9V/auifh+mnZE8A3dQuxzf4CCcWw+2u99h7zc46iakKbnRsLWWOsOwM5/6kzqU6WAT7dexWwPSgHnS+qA1qMzeImp7gZ0NOnhxwrZLqeEcW5uRZkdRf92w/wybY0nGM6BbDAeruNI221xF/d2kv97FS6Qk7LOQWt9gS8d7rdFvJvU1bF5FmZNapLTtWVQ1bc922NOA1We1EWqZtAj7Xo/aF6q2Boz2mmRet93BO2iSZDwDGoAvbevWo99hT6ekrhVHKGvB94xPp+Q6aqXRro96weGHfvHm0mINaLPjQt9SFzns6R32uNFGC9J7qLli27MWc7X1mGP8QzDWOxdIdc6w44Ja57R9BEwby5Eyku792qrMs6CPGOPeSV0jYwXSFPofNno0fLG0CPvehOO3OC1X5khPiQ4Y49VrLZWxhkZvgK8O04CVPm9in0up/5rY0zt2tpQAKWNay4fWUvdivJ5RIn3z62GjKfqSEnbnUH8U2NPFt18c6HWp343xaZJ5UMYbpCm5ATY/wVeHaaE46LD3HYwkon/P2hWhp7PPyMmCF1sMu3DdQV1u2JlKvQk/OiXPLrD1gcOGXm+anEyQyoB1OQPSDLPE6K9p/VmUR7cr8xtsaS212tFXi86pMhHgxMpc0fVguaPvI7CzVR46xefW2XoR9sOP7zHRDzqQ1rD6vd/DMDIM/76COoz20EJYM+gDjkANaVvpBDiQK5Gm5JNUn9FWj1r2Gs5thX0co+i6echoo/XhYukkOKDzqFOMNhpUa7+pFbceFV0H30OLIjSQd0m3gZTWhwzndL1bWdcn73jHg2vt7Dg46GlI7yoUoevOU0hH0fV9NWCeKdnIQ9JtIKX1tx3OPYecxIDa8Y6XV9Btr1pmgXoZdrZ6D771bsiwo9d5AxNVS7UD0lGu5eAaOA/d2O5qFG+QP0M3v2WD9CQ6760+rcZLnVkh1VbNNt2/oBfe38oC1ujgFmqhtEAWsPpXAbSWav+ks1OgM5ehdiKgJ6+ln+w02NMp+Wtma5H0GnTqQqRHaLfLGEA7/dRt0qsg1VzxHxRBEARBEARBEARBEARBWY4CIMCJK6t2G0gAAAAASUVORK5CYII=");
            BufferedImage logoSmall = IconAtlas.scaleHQ(logo, 48, 48);
            logoW = logoSmall.getWidth();
            logoH = logoSmall.getHeight();
            logoTex = SmoothFont.uploadTextureMipmap(logoSmall);
            int pad = Math.round((float)logoW * 0.28f);
            BufferedImage padded = new BufferedImage(logoW + 2 * pad, logoH + 2 * pad, 2);
            Graphics2D pg = padded.createGraphics();
            pg.drawImage((Image)logoSmall, pad, pad, null);
            pg.dispose();
            logoGlowTex = SmoothFont.uploadTexture(GuiRender.gaussianBlur(padded, Math.max(6, pad - 4)));
            ready = texId >= 0;
            Logger.info("[IconAtlas] " + (ready ? "listo (assets reales de leyawin)" : "fallo"));
        }
        catch (Throwable t) {
            ready = false;
            Logger.error("[IconAtlas] init fallo: " + t, t);
        }
    }

    private static BufferedImage decode(String b64) throws Exception {
        byte[] data = Base64.getDecoder().decode(b64);
        return ImageIO.read(new ByteArrayInputStream(data));
    }

    private static BufferedImage scaleHQ(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, 2);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    static void draw(String name, int x, int y, int size, int argb) {
        IconAtlas.ensure();
        if (!ready) {
            return;
        }
        Integer idx = index.get(name);
        if (idx == null) {
            return;
        }
        float u0 = (float)(idx * cellW) / (float)atlasW;
        float u1 = (float)(idx * cellW + cellW) / (float)atlasW;
        SmoothFont.blit(texId, x, y, size, size, u0, 0.0f, u1, 1.0f, argb);
    }

    static void drawLogo(int x, int y, int w, int h, int argb) {
        IconAtlas.ensure();
        if (logoTex < 0) {
            return;
        }
        SmoothFont.blit(logoTex, x, y, w, h, 0.0f, 0.0f, 1.0f, 1.0f, argb);
    }

    static void drawLogoGlow(int x, int y, int w, int h, int argb) {
        IconAtlas.ensure();
        if (logoGlowTex < 0) {
            return;
        }
        float gw = (float)w * 1.56f;
        float gh = (float)h * 1.56f;
        float gx = (float)x - (float)w * 0.28f;
        float gy = (float)y - (float)h * 0.28f;
        SmoothFont.blit(logoGlowTex, gx, gy, gw, gh, 0.0f, 0.0f, 1.0f, 1.0f, argb);
    }

    static {
        logoTex = -1;
        logoGlowTex = -1;
        index = new HashMap<String, Integer>();
    }
}

