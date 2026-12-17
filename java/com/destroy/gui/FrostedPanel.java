/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.ClickGui;
import com.destroy.gui.GuiRender;
import com.destroy.gui.SmoothFont;
import com.destroy.mapping.Mappings;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class FrostedPanel {
    private static final int GL_TEXTURE_2D = 3553;
    private static final int GL_RGB = 6407;
    private static final int GL_TEXTURE_MIN_FILTER = 10241;
    private static final int GL_TEXTURE_MAG_FILTER = 10240;
    private static final int GL_TEXTURE_WRAP_S = 10242;
    private static final int GL_TEXTURE_WRAP_T = 10243;
    private static final int GL_CLAMP_TO_EDGE = 33071;
    private static final int GL_LINEAR = 9729;
    private static final int GL_LINEAR_MIPMAP_LINEAR = 9987;
    private static final int GL_TEXTURE_BASE_LEVEL = 33084;
    private static boolean tried = false;
    private static boolean ok = false;
    private static Method glGenTextures;
    private static Method glBindTexture;
    private static Method glCopyTexImage2D;
    private static Method glTexParameteri;
    private static Method glGenerateMipmap;
    private static Field fDispW;
    private static Field fDispH;
    private static Object mcInst;
    private static Constructor<?> scaledResCtor;
    private static Method mScaledW;
    private static Method mScaledH;
    private static Field fGameSettings;
    private static Field fGuiScale;
    private static boolean resInit;
    private static boolean resFailed;
    private static int lastDispW;
    private static int lastDispH;
    private static int lastGuiScale;
    private static int cachedScreenW;
    private static int cachedScreenH;
    private static int tex;
    private static int texW;
    private static int texH;
    private static boolean mipmaps;
    private static boolean captured;
    private static boolean loggedOnce;
    private static boolean drawLogged;
    private static boolean killed;
    private static final double[][] TAPS;

    private FrostedPanel() {
    }

    private static boolean init() {
        if (tried) {
            return ok;
        }
        tried = true;
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            Class<?> gl = Class.forName("org.lwjgl.opengl.GL11", true, loader);
            glGenTextures = gl.getMethod("glGenTextures", new Class[0]);
            glBindTexture = gl.getMethod("glBindTexture", Integer.TYPE, Integer.TYPE);
            glCopyTexImage2D = gl.getMethod("glCopyTexImage2D", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            glTexParameteri = gl.getMethod("glTexParameteri", Integer.TYPE, Integer.TYPE, Integer.TYPE);
            try {
                Class<?> gl30 = Class.forName("org.lwjgl.opengl.GL30", true, loader);
                glGenerateMipmap = gl30.getMethod("glGenerateMipmap", Integer.TYPE);
            }
            catch (Throwable t1) {
                try {
                    Class<?> ext = Class.forName("org.lwjgl.opengl.EXTFramebufferObject", true, loader);
                    glGenerateMipmap = ext.getMethod("glGenerateMipmapEXT", Integer.TYPE);
                }
                catch (Throwable t2) {
                    glGenerateMipmap = null;
                }
            }
            Object mc = MinecraftWrapper.getMC();
            fDispW = ReflectionHelper.findField(mc.getClass(), "displayWidth", "field_71443_c");
            fDispH = ReflectionHelper.findField(mc.getClass(), "displayHeight", "field_71440_d");
            ok = true;
            Logger.info("[FrostedPanel] GL resuelto (mipmaps=" + (glGenerateMipmap != null) + ")");
        }
        catch (Throwable t) {
            ok = false;
            Logger.warn("[FrostedPanel] no disponible, el HUD usara fondo solido: " + t);
        }
        return ok;
    }

    private static void kill(String where, Throwable t) {
        if (killed) {
            return;
        }
        killed = true;
        captured = false;
        Logger.warn("[FrostedPanel] desactivado por error en " + where + ": " + t);
    }

    public static boolean isAvailable() {
        return !killed && FrostedPanel.init();
    }

    public static String status() {
        return "killed=" + killed + " ok=" + ok + " captured=" + captured + " mipmaps=" + mipmaps + " tex=" + tex + " " + texW + "x" + texH + " drawCalled=" + drawLogged + " | " + GuiRender.spriteState();
    }

    public static void capture() {
        captured = false;
        if (killed || !FrostedPanel.init()) {
            return;
        }
        try {
            Object mc = MinecraftWrapper.getMC();
            int dw = fDispW.getInt(mc);
            int dh = fDispH.getInt(mc);
            if (dw <= 0 || dh <= 0) {
                return;
            }
            if (tex < 0 && (tex = ((Integer)glGenTextures.invoke(null, new Object[0])).intValue()) <= 0) {
                tex = -1;
                return;
            }
            SmoothFont.bindTextureBoth(tex);
            glTexParameteri.invoke(null, 3553, 10242, 33071);
            glTexParameteri.invoke(null, 3553, 10243, 33071);
            glTexParameteri.invoke(null, 3553, 10240, 9729);
            glTexParameteri.invoke(null, 3553, 33084, 0);
            glCopyTexImage2D.invoke(null, 3553, 0, 6407, 0, 0, dw, dh, 0);
            texW = dw;
            texH = dh;
            mipmaps = false;
            if (glGenerateMipmap != null) {
                try {
                    glGenerateMipmap.invoke(null, 3553);
                    glTexParameteri.invoke(null, 3553, 10241, 9987);
                    mipmaps = true;
                }
                catch (Throwable ignored) {
                    glTexParameteri.invoke(null, 3553, 10241, 9729);
                }
            } else {
                glTexParameteri.invoke(null, 3553, 10241, 9729);
            }
            SmoothFont.bindTextureBoth(0);
            captured = true;
            if (!loggedOnce) {
                loggedOnce = true;
                Logger.info("[FrostedPanel] captura OK " + dw + "x" + dh + " mipmaps=" + mipmaps);
            }
        }
        catch (Throwable t) {
            FrostedPanel.kill("capture", t);
        }
    }

    public static boolean hasCapture() {
        return captured && tex > 0 && texW > 0 && texH > 0;
    }

    public static boolean draw(int x, int y, int w, int h, int radius, int tintArgb, float blur, int glowArgb, int glowSpread, int edgeArgb) {
        int a;
        if (w <= 0 || h <= 0) {
            return false;
        }
        if (!drawLogged) {
            drawLogged = true;
            Logger.info("[FrostedPanel] draw rect=" + w + "x" + h + "@" + x + "," + y + " radius=" + radius + " tintA=" + (tintArgb >>> 24 & 0xFF) + " blur=" + blur + " glowA=" + (glowArgb >>> 24 & 0xFF) + " spread=" + glowSpread + " | hasCapture=" + FrostedPanel.hasCapture() + " mipmaps=" + mipmaps + " | sprites: " + GuiRender.spriteState());
        }
        if (glowSpread > 0 && (glowArgb >>> 24 & 0xFF) > 0) {
            GuiRender.glowRounded(x, y, w, h, glowArgb, glowSpread);
        }
        boolean edged = (edgeArgb >>> 24 & 0xFF) > 0 && w > 2 && h > 2;
        int ix = x;
        int iy = y;
        int iw = w;
        int ih = h;
        int ir = radius;
        if (edged) {
            GuiRender.roundedRect(x, y, w, h, radius, edgeArgb);
            ix = x + 1;
            iy = y + 1;
            iw = w - 2;
            ih = h - 2;
            ir = Math.max(0, radius - 1);
        }
        boolean blurred = false;
        if (blur > 0.0f && FrostedPanel.hasCapture()) {
            blurred = FrostedPanel.drawBlurred(ix, iy, iw, ih, ir, blur);
        }
        if ((tintArgb >>> 24 & 0xFF) > 0) {
            GuiRender.roundedRect(ix, iy, iw, ih, ir, tintArgb);
        }
        if (edged && iw > ir * 2 && (a = (int)((float)(edgeArgb >>> 24 & 0xFF) * 0.6f)) > 0) {
            ClickGui.drawRect(ix + ir, iy, ix + iw - ir, iy + 1, a << 24 | edgeArgb & 0xFFFFFF);
        }
        return blurred;
    }

    public static int[] guiSize() {
        return new int[]{FrostedPanel.screenWidth(), FrostedPanel.screenHeight()};
    }

    public static boolean drawSmoothBlur(float amount, float zoom, int taps) {
        if (amount <= 0.02f || killed || !FrostedPanel.init() || !FrostedPanel.hasCapture() || !mipmaps) {
            return false;
        }
        try {
            int screenW = FrostedPanel.screenWidth();
            int screenH = FrostedPanel.screenHeight();
            if (screenW <= 0 || screenH <= 0) {
                return false;
            }
            int maxLevel = 0;
            for (int m = Math.min(texW, texH); m > 1; m >>= 1) {
                ++maxLevel;
            }
            maxLevel = Math.min(maxLevel, 7);
            float amt = Math.min(amount, (float)maxLevel);
            int lo = (int)Math.floor(amt);
            float frac = amt - (float)lo;
            float z = 1.0f + Math.max(0.0f, Math.min(0.1f, zoom));
            float uMin = 0.5f - 0.5f / z;
            float uMax = 0.5f + 0.5f / z;
            float vTop = 0.5f + 0.5f / z;
            float vBottom = 0.5f - 0.5f / z;
            SmoothFont.bindTextureBoth(tex);
            if (lo >= 1) {
                FrostedPanel.blurLayer(lo, 1.0f, screenW, screenH, uMin, uMax, vTop, vBottom, taps);
            }
            if (frac > 0.01f && lo + 1 <= maxLevel) {
                FrostedPanel.blurLayer(lo + 1, frac, screenW, screenH, uMin, uMax, vTop, vBottom, taps);
            }
            glTexParameteri.invoke(null, 3553, 33084, 0);
            SmoothFont.bindTextureBoth(0);
            return true;
        }
        catch (Throwable t) {
            FrostedPanel.kill("smoothBlur", t);
            return false;
        }
    }

    private static void blurLayer(int level, float coverage, int screenW, int screenH, float uMin, float uMax, float vTop, float vBottom, int taps) throws Exception {
        glTexParameteri.invoke(null, 3553, 33084, level);
        int n = Math.max(1, Math.min(TAPS.length, taps));
        double du = 1.0 / (double)Math.max(1, texW >> level);
        double dv = 1.0 / (double)Math.max(1, texH >> level);
        float c = Math.max(0.001f, Math.min(1.0f, coverage));
        for (int k = 0; k < n; ++k) {
            double a = (double)(c / (float)n) / (1.0 - (double)c + (double)(k + 1) * (double)c / (double)n);
            int a255 = Math.max(1, Math.min(255, (int)Math.round(a * 255.0)));
            float ox = (float)(TAPS[k][0] * du);
            float oy = (float)(TAPS[k][1] * dv);
            SmoothFont.blit(tex, 0.0f, 0.0f, screenW, screenH, uMin + ox, vTop + oy, uMax + ox, vBottom + oy, a255 << 24 | 0xFFFFFF);
        }
    }

    private static boolean drawBlurred(int x, int y, int w, int h, int radius, float blur) {
        try {
            Object mc = MinecraftWrapper.getMC();
            int dw = fDispW.getInt(mc);
            int dh = fDispH.getInt(mc);
            int screenW = FrostedPanel.screenWidth();
            int screenH = FrostedPanel.screenHeight();
            if (screenW <= 0 || screenH <= 0 || dw <= 0 || dh <= 0) {
                return false;
            }
            double sx = (double)dw / (double)screenW;
            double sy = (double)dh / (double)screenH;
            if (!mipmaps) {
                return false;
            }
            SmoothFont.bindTextureBoth(tex);
            int level = Math.max(1, Math.min(8, Math.round(blur)));
            glTexParameteri.invoke(null, 3553, 33084, level);
            int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
            FrostedPanel.blit(x, y + r, w, h - r * 2, sx, sy);
            for (int i = 0; i < r; ++i) {
                double dy = (double)(r - i) - 0.5;
                int inset = (int)Math.round((double)r - Math.sqrt((double)(r * r) - dy * dy));
                int bw = w - inset * 2;
                if (bw <= 0) continue;
                FrostedPanel.blit(x + inset, y + i, bw, 1, sx, sy);
                FrostedPanel.blit(x + inset, y + h - 1 - i, bw, 1, sx, sy);
            }
            glTexParameteri.invoke(null, 3553, 33084, 0);
            SmoothFont.bindTextureBoth(0);
            return true;
        }
        catch (Throwable t) {
            FrostedPanel.kill("draw", t);
            return false;
        }
    }

    private static void blit(int gx, int gy, int gw, int gh, double sx, double sy) {
        if (gw <= 0 || gh <= 0) {
            return;
        }
        float u0 = (float)((double)gx * sx / (double)texW);
        float u1 = (float)((double)(gx + gw) * sx / (double)texW);
        float v0 = (float)(1.0 - (double)gy * sy / (double)texH);
        float v1 = (float)(1.0 - (double)(gy + gh) * sy / (double)texH);
        SmoothFont.blit(tex, gx, gy, gw, gh, u0, v0, u1, v1, -1);
    }

    private static void ensureRes() {
        if (resFailed) {
            return;
        }
        try {
            if (!resInit) {
                mcInst = MinecraftWrapper.getMC();
                if (mcInst == null) {
                    return;
                }
                ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
                Class<?> sr = Mappings.load("net.minecraft.client.gui.ScaledResolution", loader);
                scaledResCtor = sr.getConstructor(mcInst.getClass());
                mScaledW = ReflectionHelper.findMethod(sr, new Class[0], "getScaledWidth", "func_78326_a");
                mScaledH = ReflectionHelper.findMethod(sr, new Class[0], "getScaledHeight", "func_78328_b");
                fGameSettings = ReflectionHelper.findField(mcInst.getClass(), "gameSettings", "field_71474_y");
                fGuiScale = ReflectionHelper.findField(fGameSettings.get(mcInst).getClass(), "guiScale", "field_74335_Z");
                resInit = true;
            }
            int dw = fDispW.getInt(mcInst);
            int dh = fDispH.getInt(mcInst);
            int gs = fGuiScale.getInt(fGameSettings.get(mcInst));
            if (dw != lastDispW || dh != lastDispH || gs != lastGuiScale) {
                lastDispW = dw;
                lastDispH = dh;
                lastGuiScale = gs;
                Object sr = scaledResCtor.newInstance(mcInst);
                cachedScreenW = (Integer)mScaledW.invoke(sr, new Object[0]);
                cachedScreenH = (Integer)mScaledH.invoke(sr, new Object[0]);
            }
        }
        catch (Throwable t) {
            resFailed = true;
            Logger.warn("[FrostedPanel] ScaledResolution no resuelta, blur off: " + t);
        }
    }

    private static int screenWidth() {
        FrostedPanel.ensureRes();
        return cachedScreenW;
    }

    private static int screenHeight() {
        FrostedPanel.ensureRes();
        return cachedScreenH;
    }

    static {
        resInit = false;
        resFailed = false;
        lastDispW = -1;
        lastDispH = -1;
        lastGuiScale = -1;
        cachedScreenW = 0;
        cachedScreenH = 0;
        tex = -1;
        texW = 0;
        texH = 0;
        mipmaps = false;
        captured = false;
        loggedOnce = false;
        drawLogged = false;
        killed = false;
        TAPS = new double[][]{{0.0, 0.0}, {1.0, 0.0}, {-1.0, 0.0}, {0.0, 1.0}, {0.0, -1.0}, {0.75, 0.75}, {-0.75, 0.75}, {0.75, -0.75}, {-0.75, -0.75}};
    }
}

