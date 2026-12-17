/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.mapping.Mappings;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

final class SmoothFont {
    private static final int MAX_ATTEMPTS = 10;
    private static final float BASE = 32.0f;
    private static final float TARGET_H = 9.5f;
    static final float HUD_SIZE = 8.0f;
    private static final Atlas UI = new Atlas("ui");
    private static final Atlas HUD = new Atlas("hud");
    private static final Atlas HUD_BOLD = new Atlas("hud-bold");
    private static final Atlas SOFT = new Atlas("soft");
    static final float SOFT_SIZE = 8.0f;
    private static Font softFontObj;
    private static Method glBegin;
    private static Method glEnd;
    private static Method glTexCoord2f;
    private static Method glVertex2f;
    private static Method glBindTexture;
    private static Method glTexParameteri;
    private static final int GL_QUADS = 7;
    private static final int GL_TEXTURE_2D = 3553;
    private static final int GL_TEXTURE_MAG_FILTER = 10240;
    private static final int GL_TEXTURE_MIN_FILTER = 10241;
    private static final int GL_LINEAR = 9729;
    private static final int GL_LINEAR_MIPMAP_LINEAR = 9987;
    private static final int GL_BLEND = 3042;
    private static final int GL_ALPHA_TEST = 3008;
    private static final int GL_SRC_ALPHA = 770;
    private static final int GL_ONE_MINUS_SRC_ALPHA = 771;
    private static Method glBlendFuncM;
    private static Method glColor4fM;
    private static Method gsmDeleteTexture;
    private static boolean glTried;
    private static boolean glReady;
    private static final int GL_SCISSOR_TEST = 3089;
    private static Method glEnable;
    private static Method glDisable;
    private static Method glScissorM;
    private static Field fDispW;
    private static Field fDispH;
    private static Method gsmColor;
    private static Method gsmEnableTex;
    private static Method gsmDisableTex;
    private static Method gsmEnableBlend;
    private static Method gsmBlendFunc;
    private static Method gsmBindTexture;
    private static Method gsmDisableAlpha;
    private static Method gsmEnableAlpha;

    private SmoothFont() {
    }

    static boolean ready() {
        return SmoothFont.UI.ready;
    }

    static boolean hudReady() {
        SmoothFont.ensureHud();
        return SmoothFont.HUD.ready;
    }

    private static void ensureInit() {
        block4: {
            if (SmoothFont.UI.ready || SmoothFont.UI.attempts >= 10) {
                return;
            }
            ++SmoothFont.UI.attempts;
            try {
                SmoothFont.build(UI, SmoothFont.loadUiFont());
                SmoothFont.UI.scale = 9.5f / (float)SmoothFont.UI.h;
            }
            catch (Throwable t) {
                SmoothFont.UI.ready = false;
                if (SmoothFont.UI.attempts == 1) {
                    Logger.error("[SmoothFont] init de la fuente de GUI fallo (reintentara): " + t, t);
                }
                if (SmoothFont.UI.attempts < 10) break block4;
                Logger.error("[SmoothFont] init de la fuente de GUI fallo definitivamente: " + t);
            }
        }
    }

    private static void ensureHud() {
        block4: {
            if (SmoothFont.HUD.ready || SmoothFont.HUD.attempts >= 10) {
                return;
            }
            ++SmoothFont.HUD.attempts;
            ++SmoothFont.HUD_BOLD.attempts;
            try {
                Font mono = SmoothFont.loadHudFont();
                SmoothFont.build(HUD, mono);
                SmoothFont.build(HUD_BOLD, mono.deriveFont(1));
                SmoothFont.HUD.scale = 0.25f;
                SmoothFont.HUD_BOLD.scale = 0.25f;
            }
            catch (Throwable t) {
                SmoothFont.HUD.ready = false;
                SmoothFont.HUD_BOLD.ready = false;
                if (SmoothFont.HUD.attempts == 1) {
                    Logger.error("[SmoothFont] fuente del HUD fallo (reintentara): " + t, t);
                }
                if (SmoothFont.HUD.attempts < 10) break block4;
                Logger.error("[SmoothFont] fuente del HUD fallo definitivamente: " + t);
            }
        }
    }

    private static void ensureSoft() {
        block5: {
            if (SmoothFont.SOFT.ready || SmoothFont.SOFT.attempts >= 10) {
                return;
            }
            ++SmoothFont.SOFT.attempts;
            try {
                Font f = SmoothFont.tryLoadFont("leyawin/poppins.ttf");
                if (f == null) {
                    Logger.warn("[SmoothFont] poppins.ttf no esta en el jar -> el estilo Soft usa la fuente de UI");
                    f = SmoothFont.loadUiFont();
                }
                SmoothFont.build(SOFT, f);
                SmoothFont.SOFT.scale = 0.25f;
                softFontObj = f;
            }
            catch (Throwable t) {
                SmoothFont.SOFT.ready = false;
                if (SmoothFont.SOFT.attempts == 1) {
                    Logger.error("[SmoothFont] fuente del estilo Soft fallo (reintentara): " + t, t);
                }
                if (SmoothFont.SOFT.attempts < 10) break block5;
                Logger.error("[SmoothFont] fuente del estilo Soft fallo definitivamente: " + t);
            }
        }
    }

    private static void build(Atlas a, Font font) throws Exception {
        int pad;
        a.glyphs.clear();
        ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
        BufferedImage probe = new BufferedImage(1, 1, 2);
        Graphics2D pg = probe.createGraphics();
        pg.setFont(font);
        FontMetrics fm = pg.getFontMetrics();
        int ascent = fm.getAscent();
        int descent = fm.getDescent();
        a.h = ascent + descent + 2;
        a.spaceW = fm.charWidth(' ');
        pg.dispose();
        StringBuilder sb = new StringBuilder();
        for (int c = 32; c <= 255; ++c) {
            sb.append((char)c);
        }
        sb.append('\u25be').append('\u25b8').append('\u2022').append('\u2026').append('\u2630');
        String chars = sb.toString();
        int x = pad = 2;
        int total = pad;
        for (int i = 0; i < chars.length(); ++i) {
            total += fm.charWidth(chars.charAt(i)) + pad;
        }
        a.w = Math.max(1, total);
        BufferedImage atlas = new BufferedImage(a.w, a.h, 2);
        Graphics2D g = atlas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setFont(font);
        g.setColor(Color.WHITE);
        a.baseline = ascent;
        a.xHeight = (float)font.createGlyphVector(g.getFontRenderContext(), "x").getVisualBounds().getHeight();
        for (int i = 0; i < chars.length(); ++i) {
            char c = chars.charAt(i);
            int w = fm.charWidth(c);
            g.drawString(String.valueOf(c), x, ascent);
            a.glyphs.put(Character.valueOf(c), new int[]{x, w});
            x += w + pad;
        }
        g.dispose();
        int[] px = atlas.getRGB(0, 0, a.w, a.h, null, 0, a.w);
        int minY = a.h;
        int maxY = -1;
        block3: for (int yy = 0; yy < a.h; ++yy) {
            for (int xx = 0; xx < a.w; ++xx) {
                if (px[yy * a.w + xx] >>> 24 == 0) continue;
                if (yy < minY) {
                    minY = yy;
                }
                if (yy <= maxY) continue block3;
                maxY = yy;
                continue block3;
            }
        }
        if (maxY >= minY) {
            int ch = maxY - minY + 1;
            BufferedImage cropped = new BufferedImage(a.w, ch, 2);
            Graphics2D cg = cropped.createGraphics();
            cg.drawImage((Image)atlas, 0, -minY, null);
            cg.dispose();
            atlas = cropped;
            a.h = ch;
            a.baseline = ascent - minY;
        }
        Class<?> dynTexClass = Mappings.load("net.minecraft.client.renderer.texture.DynamicTexture", loader);
        Object dynTex = dynTexClass.getConstructor(BufferedImage.class).newInstance(atlas);
        Method getGlId = ReflectionHelper.findMethod(dynTexClass, new Class[0], "getGlTextureId", "func_110552_b");
        a.texId = (Integer)getGlId.invoke(dynTex, new Object[0]);
        SmoothFont.ensureGl();
        if (!glReady) {
            throw new IllegalStateException("GL no resuelto");
        }
        glBindTexture.invoke(null, 3553, a.texId);
        glTexParameteri.invoke(null, 3553, 10241, 9729);
        glTexParameteri.invoke(null, 3553, 10240, 9729);
        a.fontName = font.getFontName();
        a.ready = true;
        Logger.info("[SmoothFont] atlas '" + a.id + "' listo (" + a.w + "x" + a.h + ", fuente " + a.fontName + ")");
    }

    static String hudStatus() {
        SmoothFont.ensureHud();
        if (!SmoothFont.HUD.ready) {
            return "NO disponible -> el HUD dibuja con la fuente de la GUI (" + SmoothFont.UI.fontName + ")";
        }
        int[] gi = SmoothFont.HUD.glyphs.get(Character.valueOf('i'));
        int[] gw = SmoothFont.HUD.glyphs.get(Character.valueOf('W'));
        boolean mono = gi != null && gw != null && gi[1] == gw[1];
        return SmoothFont.HUD.fontName + " (bold: " + SmoothFont.HUD_BOLD.fontName + ") | mono=" + mono + (mono ? "" : "  <-- NO ES MONO, el dise\u00f1o usa JetBrains Mono") + " | cuerpo=" + 8.0f + "px GUI | atlas " + SmoothFont.HUD.w + "x" + SmoothFont.HUD.h + " / bold " + SmoothFont.HUD_BOLD.w + "x" + SmoothFont.HUD_BOLD.h + " | alto de linea=" + Math.round((float)SmoothFont.HUD.h * SmoothFont.HUD.scale) + "px";
    }

    static float hudFontSize(float mul) {
        return 8.0f * mul;
    }

    private static Font loadUiFont() {
        Font f = SmoothFont.tryLoadFont("leyawin/inter.ttf");
        if (f != null) {
            Logger.info("[SmoothFont] Inter cargada (fuente de UI)");
            return f;
        }
        f = SmoothFont.tryLoadFont("leyawin/poppins.ttf");
        if (f != null) {
            Logger.info("[SmoothFont] Poppins cargada (fallback)");
            return f;
        }
        Logger.info("[SmoothFont] ninguna fuente empaquetada encontrada, uso SansSerif");
        return new Font("SansSerif", 0, 32);
    }

    private static Font loadHudFont() {
        String[] candidates;
        Font f = SmoothFont.tryLoadFont("leyawin/jetbrainsmono.ttf");
        if (f != null) {
            Logger.info("[SmoothFont] JetBrains Mono empaquetada (fuente del HUD)");
            return f;
        }
        for (String name : candidates = new String[]{"JetBrains Mono", "JetBrainsMono NF", "Cascadia Mono", "Consolas", "DejaVu Sans Mono", "Liberation Mono"}) {
            try {
                Font sys = new Font(name, 0, 32);
                if (!sys.getFamily().equalsIgnoreCase(name)) continue;
                Logger.info("[SmoothFont] " + name + " del sistema (fuente del HUD)");
                return sys.deriveFont(32.0f);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        Logger.info("[SmoothFont] ninguna mono conocida instalada, uso Font.MONOSPACED");
        return new Font("Monospaced", 0, 32).deriveFont(32.0f);
    }

    private static Font tryLoadFont(String path) {
        try {
            ClassLoader ctx;
            ClassLoader l;
            InputStream is = SmoothFont.class.getResourceAsStream("/" + path);
            if (is == null && (l = MinecraftWrapper.getMinecraftClassLoader()) != null) {
                is = l.getResourceAsStream(path);
            }
            if (is == null && (ctx = Thread.currentThread().getContextClassLoader()) != null) {
                is = ctx.getResourceAsStream(path);
            }
            if (is == null) {
                return null;
            }
            Font f = Font.createFont(0, is).deriveFont(32.0f);
            is.close();
            return f;
        }
        catch (Throwable t) {
            Logger.error("[SmoothFont] fallo cargar " + path + ": " + t, t);
            return null;
        }
    }

    static void ensureGl() {
        if (glTried) {
            return;
        }
        glTried = true;
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            Class<?> gl = Class.forName("org.lwjgl.opengl.GL11", true, loader);
            glBegin = gl.getMethod("glBegin", Integer.TYPE);
            glEnd = gl.getMethod("glEnd", new Class[0]);
            glTexCoord2f = gl.getMethod("glTexCoord2f", Float.TYPE, Float.TYPE);
            glVertex2f = gl.getMethod("glVertex2f", Float.TYPE, Float.TYPE);
            glBindTexture = gl.getMethod("glBindTexture", Integer.TYPE, Integer.TYPE);
            glTexParameteri = gl.getMethod("glTexParameteri", Integer.TYPE, Integer.TYPE, Integer.TYPE);
            glEnable = gl.getMethod("glEnable", Integer.TYPE);
            glDisable = gl.getMethod("glDisable", Integer.TYPE);
            glBlendFuncM = gl.getMethod("glBlendFunc", Integer.TYPE, Integer.TYPE);
            glColor4fM = gl.getMethod("glColor4f", Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
            Class<?> gsm = Mappings.load("net.minecraft.client.renderer.GlStateManager", loader);
            gsmColor = ReflectionHelper.findMethod(gsm, new Class[]{Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE}, "color", "func_179131_c");
            gsmEnableTex = ReflectionHelper.findMethod(gsm, new Class[0], "enableTexture2D", "func_179098_w");
            gsmDisableTex = ReflectionHelper.findMethod(gsm, new Class[0], "disableTexture2D", "func_179090_x");
            gsmEnableBlend = ReflectionHelper.findMethod(gsm, new Class[0], "enableBlend", "func_179147_l");
            gsmBlendFunc = ReflectionHelper.findMethod(gsm, new Class[]{Integer.TYPE, Integer.TYPE}, "blendFunc", "func_179112_b");
            gsmBindTexture = ReflectionHelper.findMethod(gsm, new Class[]{Integer.TYPE}, "bindTexture", "func_179144_i");
            gsmDisableAlpha = ReflectionHelper.findMethod(gsm, new Class[0], "disableAlpha", "func_179118_c");
            gsmEnableAlpha = ReflectionHelper.findMethod(gsm, new Class[0], "enableAlpha", "func_179141_d");
            glReady = true;
        }
        catch (Throwable t) {
            glReady = false;
            Logger.error("[SmoothFont] GL no resuelto, el HUD cae al drawRect de vanilla: " + t, t);
        }
    }

    private static void beginQuads(int tex, float r, float g, float b, float a) throws Exception {
        gsmEnableTex.invoke(null, new Object[0]);
        gsmEnableBlend.invoke(null, new Object[0]);
        gsmBlendFunc.invoke(null, 770, 771);
        gsmDisableAlpha.invoke(null, new Object[0]);
        glEnable.invoke(null, 3553);
        glEnable.invoke(null, 3042);
        glBlendFuncM.invoke(null, 770, 771);
        glDisable.invoke(null, 3008);
        gsmBindTexture.invoke(null, tex);
        gsmColor.invoke(null, Float.valueOf(r), Float.valueOf(g), Float.valueOf(b), Float.valueOf(a));
        glColor4fM.invoke(null, Float.valueOf(r), Float.valueOf(g), Float.valueOf(b), Float.valueOf(a));
    }

    private static void endQuads() throws Exception {
        gsmColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
        glColor4fM.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
        gsmEnableAlpha.invoke(null, new Object[0]);
        glEnable.invoke(null, 3008);
    }

    static void bindTextureBoth(int tex) {
        SmoothFont.ensureGl();
        if (!glReady) {
            return;
        }
        try {
            gsmBindTexture.invoke(null, tex);
            glBindTexture.invoke(null, 3553, tex);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static boolean fillRect(float left, float top, float right, float bottom, int argb) {
        if (!SmoothFont.beginFill()) {
            return false;
        }
        SmoothFont.fillQuad(left, top, right, bottom, argb);
        SmoothFont.endFill();
        return true;
    }

    static boolean beginFill() {
        SmoothFont.ensureGl();
        if (!glReady) {
            return false;
        }
        try {
            gsmEnableBlend.invoke(null, new Object[0]);
            gsmBlendFunc.invoke(null, 770, 771);
            gsmDisableAlpha.invoke(null, new Object[0]);
            gsmDisableTex.invoke(null, new Object[0]);
            glEnable.invoke(null, 3042);
            glBlendFuncM.invoke(null, 770, 771);
            glDisable.invoke(null, 3008);
            glDisable.invoke(null, 3553);
            glBegin.invoke(null, 7);
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    static void fillQuad(float left, float top, float right, float bottom, int argb) {
        try {
            float t;
            if (left > right) {
                t = left;
                left = right;
                right = t;
            }
            if (top > bottom) {
                t = top;
                top = bottom;
                bottom = t;
            }
            glColor4fM.invoke(null, Float.valueOf((float)(argb >> 16 & 0xFF) / 255.0f), Float.valueOf((float)(argb >> 8 & 0xFF) / 255.0f), Float.valueOf((float)(argb & 0xFF) / 255.0f), Float.valueOf((float)(argb >>> 24 & 0xFF) / 255.0f));
            glVertex2f.invoke(null, Float.valueOf(left), Float.valueOf(top));
            glVertex2f.invoke(null, Float.valueOf(left), Float.valueOf(bottom));
            glVertex2f.invoke(null, Float.valueOf(right), Float.valueOf(bottom));
            glVertex2f.invoke(null, Float.valueOf(right), Float.valueOf(top));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static void endFill() {
        try {
            glEnd.invoke(null, new Object[0]);
            gsmEnableTex.invoke(null, new Object[0]);
            glEnable.invoke(null, 3553);
            SmoothFont.endQuads();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static int width(String s) {
        return SmoothFont.width(s, 1.0f);
    }

    static int lineHeight(float mul) {
        SmoothFont.ensureInit();
        if (!SmoothFont.UI.ready) {
            return Math.round(9.5f * mul);
        }
        return Math.round((float)SmoothFont.UI.h * SmoothFont.UI.scale * mul);
    }

    static int width(String s, float mul) {
        SmoothFont.ensureInit();
        return SmoothFont.width(UI, s, mul);
    }

    static boolean draw(String s, float x, float y, int argb) {
        return SmoothFont.draw(s, x, y, argb, 1.0f);
    }

    static boolean draw(String s, float x, float y, int argb, float mul) {
        SmoothFont.ensureInit();
        return SmoothFont.draw(UI, s, x, y, argb, mul);
    }

    static int lineHeightHud(float mul) {
        SmoothFont.ensureHud();
        if (!SmoothFont.HUD.ready) {
            return SmoothFont.lineHeight(mul);
        }
        return Math.round((float)SmoothFont.HUD.h * SmoothFont.HUD.scale * mul);
    }

    static int widthHud(String s, float mul, boolean bold) {
        Atlas fnt;
        SmoothFont.ensureHud();
        Atlas atlas = fnt = bold ? HUD_BOLD : HUD;
        if (!fnt.ready) {
            return SmoothFont.width(s, mul);
        }
        return SmoothFont.width(fnt, s, mul);
    }

    static boolean drawHud(String s, float x, float y, int argb, float mul, boolean bold) {
        Atlas fnt;
        SmoothFont.ensureHud();
        Atlas atlas = fnt = bold ? HUD_BOLD : HUD;
        if (!fnt.ready) {
            return false;
        }
        return SmoothFont.draw(fnt, s, x, y, argb, mul);
    }

    private static Atlas softAtlas() {
        SmoothFont.ensureSoft();
        if (SmoothFont.SOFT.ready) {
            return SOFT;
        }
        SmoothFont.ensureInit();
        return UI;
    }

    static boolean softReady() {
        SmoothFont.ensureSoft();
        return SmoothFont.SOFT.ready;
    }

    static float widthSoft(String s, float mul) {
        Atlas fnt = SmoothFont.softAtlas();
        if (s == null) {
            return 0.0f;
        }
        if (!fnt.ready) {
            return (float)s.length() * 6.0f * mul;
        }
        float w = 0.0f;
        float sc = fnt.scale * mul;
        for (int i = 0; i < s.length(); ++i) {
            int[] gm = fnt.glyphs.get(Character.valueOf(s.charAt(i)));
            w += (float)(gm != null ? gm[1] : fnt.spaceW) * sc;
        }
        return w;
    }

    static boolean drawSoft(String s, float x, float y, int argb, float mul) {
        return SmoothFont.draw(SmoothFont.softAtlas(), s, x, y, argb, mul);
    }

    static float softBaseline(float mul) {
        Atlas fnt = SmoothFont.softAtlas();
        return fnt.ready ? fnt.baseline * fnt.scale * mul : 7.0f * mul;
    }

    static float softXHeight(float mul) {
        Atlas fnt = SmoothFont.softAtlas();
        return fnt.ready ? fnt.xHeight * fnt.scale * mul : 4.5f * mul;
    }

    static Font softFont() {
        SmoothFont.ensureSoft();
        return SmoothFont.SOFT.ready ? softFontObj : null;
    }

    static int softAdvancePx(char c) {
        SmoothFont.ensureSoft();
        int[] gm = SmoothFont.SOFT.glyphs.get(Character.valueOf(c));
        return gm != null ? gm[1] : SmoothFont.SOFT.spaceW;
    }

    static float atlasBase() {
        return 32.0f;
    }

    static String softStatus() {
        SmoothFont.ensureSoft();
        return SmoothFont.SOFT.ready ? SmoothFont.SOFT.fontName + " (atlas " + SmoothFont.SOFT.w + "x" + SmoothFont.SOFT.h + ")" : "NO disponible -> fuente de UI (" + SmoothFont.UI.fontName + ")";
    }

    private static int width(Atlas fnt, String s, float mul) {
        if (!fnt.ready || s == null) {
            return s == null ? 0 : Math.round((float)(s.length() * 6) * mul);
        }
        float w = 0.0f;
        float sc = fnt.scale * mul;
        for (int i = 0; i < s.length(); ++i) {
            int[] gm = fnt.glyphs.get(Character.valueOf(s.charAt(i)));
            w += (float)(gm != null ? gm[1] : fnt.spaceW) * sc;
        }
        return Math.round(w);
    }

    private static boolean draw(Atlas fnt, String s, float x, float y, int argb, float mul) {
        if (!fnt.ready || s == null) {
            return false;
        }
        try {
            float a = (float)(argb >>> 24 & 0xFF) / 255.0f;
            if (a <= 0.0f) {
                a = 1.0f;
            }
            float r = (float)(argb >> 16 & 0xFF) / 255.0f;
            float g = (float)(argb >> 8 & 0xFF) / 255.0f;
            float b = (float)(argb & 0xFF) / 255.0f;
            SmoothFont.beginQuads(fnt.texId, r, g, b, a);
            float sc = fnt.scale * mul;
            float gh = (float)fnt.h * sc;
            float px = x;
            glBegin.invoke(null, 7);
            for (int i = 0; i < s.length(); ++i) {
                char c = s.charAt(i);
                int[] gm = fnt.glyphs.get(Character.valueOf(c));
                if (gm == null) {
                    px += (float)fnt.spaceW * sc;
                    continue;
                }
                float gw = (float)gm[1] * sc;
                float u0 = (float)gm[0] / (float)fnt.w;
                float u1 = (float)(gm[0] + gm[1]) / (float)fnt.w;
                glTexCoord2f.invoke(null, Float.valueOf(u0), Float.valueOf(0.0f));
                glVertex2f.invoke(null, Float.valueOf(px), Float.valueOf(y));
                glTexCoord2f.invoke(null, Float.valueOf(u0), Float.valueOf(1.0f));
                glVertex2f.invoke(null, Float.valueOf(px), Float.valueOf(y + gh));
                glTexCoord2f.invoke(null, Float.valueOf(u1), Float.valueOf(1.0f));
                glVertex2f.invoke(null, Float.valueOf(px + gw), Float.valueOf(y + gh));
                glTexCoord2f.invoke(null, Float.valueOf(u1), Float.valueOf(0.0f));
                glVertex2f.invoke(null, Float.valueOf(px + gw), Float.valueOf(y));
                px += gw;
            }
            glEnd.invoke(null, new Object[0]);
            SmoothFont.endQuads();
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    static void ensure() {
        SmoothFont.ensureInit();
    }

    static int uploadTexture(BufferedImage img) {
        SmoothFont.ensureGl();
        if (!glReady) {
            return -1;
        }
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            Class<?> dt = Mappings.load("net.minecraft.client.renderer.texture.DynamicTexture", loader);
            Object o = dt.getConstructor(BufferedImage.class).newInstance(img);
            Method m = ReflectionHelper.findMethod(dt, new Class[0], "getGlTextureId", "func_110552_b");
            int id = (Integer)m.invoke(o, new Object[0]);
            glBindTexture.invoke(null, 3553, id);
            glTexParameteri.invoke(null, 3553, 10241, 9729);
            glTexParameteri.invoke(null, 3553, 10240, 9729);
            return id;
        }
        catch (Throwable t) {
            return -1;
        }
    }

    static int uploadTextureMipmap(BufferedImage img) {
        int id = SmoothFont.uploadTexture(img);
        if (id < 0) {
            return -1;
        }
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            glBindTexture.invoke(null, 3553, id);
            boolean mip = false;
            try {
                Class<?> gl30 = Class.forName("org.lwjgl.opengl.GL30", true, loader);
                gl30.getMethod("glGenerateMipmap", Integer.TYPE).invoke(null, 3553);
                mip = true;
            }
            catch (Throwable t1) {
                try {
                    Class<?> ext = Class.forName("org.lwjgl.opengl.EXTFramebufferObject", true, loader);
                    ext.getMethod("glGenerateMipmapEXT", Integer.TYPE).invoke(null, 3553);
                    mip = true;
                }
                catch (Throwable t2) {
                    mip = false;
                }
            }
            if (mip) {
                glTexParameteri.invoke(null, 3553, 10241, 9987);
                Logger.info("[SmoothFont] mipmaps ON (id " + id + ")");
            } else {
                Logger.info("[SmoothFont] mipmaps no disponibles, uso LINEAR");
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return id;
    }

    static void pushScissor(int x, int y, int w, int h, int screenW, int screenH) {
        SmoothFont.ensureGl();
        if (!glReady) {
            return;
        }
        try {
            if (glScissorM == null) {
                ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
                Class<?> gl = Class.forName("org.lwjgl.opengl.GL11", true, loader);
                glEnable = gl.getMethod("glEnable", Integer.TYPE);
                glDisable = gl.getMethod("glDisable", Integer.TYPE);
                glScissorM = gl.getMethod("glScissor", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
                Object mc = MinecraftWrapper.getMC();
                fDispW = ReflectionHelper.findField(mc.getClass(), "displayWidth", "field_71443_c");
                fDispH = ReflectionHelper.findField(mc.getClass(), "displayHeight", "field_71440_d");
            }
            Object mc = MinecraftWrapper.getMC();
            int dw = fDispW.getInt(mc);
            int dh = fDispH.getInt(mc);
            double sx = screenW > 0 ? (double)dw / (double)screenW : 1.0;
            double sy = screenH > 0 ? (double)dh / (double)screenH : 1.0;
            int rx = (int)Math.round((double)x * sx);
            int ry = (int)Math.round((double)dh - (double)(y + h) * sy);
            int rw = (int)Math.round((double)w * sx);
            int rh = (int)Math.round((double)h * sy);
            if (rw < 0) {
                rw = 0;
            }
            if (rh < 0) {
                rh = 0;
            }
            glScissorM.invoke(null, rx, ry, rw, rh);
            glEnable.invoke(null, 3089);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static void popScissor() {
        try {
            if (glDisable != null) {
                glDisable.invoke(null, 3089);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static boolean beginTexBatch(int tex) {
        SmoothFont.ensureGl();
        if (!glReady || tex < 0) {
            return false;
        }
        try {
            SmoothFont.beginQuads(tex, 1.0f, 1.0f, 1.0f, 1.0f);
            glBegin.invoke(null, 7);
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    static void texQuad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb) {
        try {
            glColor4fM.invoke(null, Float.valueOf((float)(argb >> 16 & 0xFF) / 255.0f), Float.valueOf((float)(argb >> 8 & 0xFF) / 255.0f), Float.valueOf((float)(argb & 0xFF) / 255.0f), Float.valueOf((float)(argb >>> 24 & 0xFF) / 255.0f));
            glTexCoord2f.invoke(null, Float.valueOf(u0), Float.valueOf(v0));
            glVertex2f.invoke(null, Float.valueOf(x0), Float.valueOf(y0));
            glTexCoord2f.invoke(null, Float.valueOf(u0), Float.valueOf(v1));
            glVertex2f.invoke(null, Float.valueOf(x0), Float.valueOf(y1));
            glTexCoord2f.invoke(null, Float.valueOf(u1), Float.valueOf(v1));
            glVertex2f.invoke(null, Float.valueOf(x1), Float.valueOf(y1));
            glTexCoord2f.invoke(null, Float.valueOf(u1), Float.valueOf(v0));
            glVertex2f.invoke(null, Float.valueOf(x1), Float.valueOf(y0));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static void endTexBatch() {
        try {
            glEnd.invoke(null, new Object[0]);
            SmoothFont.endQuads();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static void deleteTexture(int id) {
        if (id < 0) {
            return;
        }
        try {
            if (gsmDeleteTexture == null) {
                Class<?> gsm = Mappings.load("net.minecraft.client.renderer.GlStateManager", MinecraftWrapper.getMinecraftClassLoader());
                gsmDeleteTexture = ReflectionHelper.findMethod(gsm, new Class[]{Integer.TYPE}, "deleteTexture", "func_179150_h");
            }
            gsmDeleteTexture.invoke(null, id);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static void blit(int tex, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
        SmoothFont.ensureGl();
        if (!glReady || tex < 0) {
            return;
        }
        try {
            float a = (float)(argb >>> 24 & 0xFF) / 255.0f;
            if (a <= 0.0f) {
                a = 1.0f;
            }
            float r = (float)(argb >> 16 & 0xFF) / 255.0f;
            float g = (float)(argb >> 8 & 0xFF) / 255.0f;
            float b = (float)(argb & 0xFF) / 255.0f;
            SmoothFont.beginQuads(tex, r, g, b, a);
            glBegin.invoke(null, 7);
            glTexCoord2f.invoke(null, Float.valueOf(u0), Float.valueOf(v0));
            glVertex2f.invoke(null, Float.valueOf(x), Float.valueOf(y));
            glTexCoord2f.invoke(null, Float.valueOf(u0), Float.valueOf(v1));
            glVertex2f.invoke(null, Float.valueOf(x), Float.valueOf(y + h));
            glTexCoord2f.invoke(null, Float.valueOf(u1), Float.valueOf(v1));
            glVertex2f.invoke(null, Float.valueOf(x + w), Float.valueOf(y + h));
            glTexCoord2f.invoke(null, Float.valueOf(u1), Float.valueOf(v0));
            glVertex2f.invoke(null, Float.valueOf(x + w), Float.valueOf(y));
            glEnd.invoke(null, new Object[0]);
            SmoothFont.endQuads();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        glTried = false;
        glReady = false;
    }

    private static final class Atlas {
        final String id;
        int attempts;
        boolean ready;
        int texId = -1;
        int w;
        int h;
        float scale = 1.0f;
        int spaceW = 6;
        float baseline;
        float xHeight;
        String fontName = "?";
        final Map<Character, int[]> glyphs = new HashMap<Character, int[]>();

        Atlas(String id) {
            this.id = id;
        }
    }
}

