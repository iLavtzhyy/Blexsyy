/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.util;

import com.destroy.mapping.Mappings;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class GlStateSync {
    private static boolean init;
    private static boolean failed;
    private static Method mSetActiveTexture;
    private static Method mBindTexture;
    private static Method mEnableTex;
    private static Method mDisableTex;
    private static Method mEnableAlpha;
    private static Method mDisableAlpha;
    private static Method mAlphaFunc;
    private static Method mEnableBlend;
    private static Method mDisableBlend;
    private static Method mTryBlendFuncSeparate;
    private static Method mEnableDepth;
    private static Method mDisableDepth;
    private static Method mDepthFunc;
    private static Method mDepthMask;
    private static Method mEnableLighting;
    private static Method mDisableLighting;
    private static Method mColor;
    private static int texUnit0;
    private static int texUnit1;
    private static final int SRC_ALPHA = 770;
    private static final int ONE_MINUS_SRC_ALPHA = 771;
    private static final int ONE = 1;
    private static final int ZERO = 0;
    private static final int GL_LESS = 513;
    private static final int GL_LEQUAL = 515;
    private static final int GL_GREATER = 516;
    private static final int GL_ALWAYS = 519;
    private static final int GL_LIGHTING = 2896;
    private static final int GL_COLOR_MATERIAL = 2903;
    private static final int GL_BLEND = 3042;
    private static final int GL_DEPTH_TEST = 2929;
    private static final int GL_TEXTURE_2D = 3553;
    private static final int GL_DEPTH_WRITEMASK = 2930;
    private static Method glIsEnabled;
    private static Method glGetBoolean;
    private static Method mEnableColorMat;
    private static Method mDisableColorMat;
    private static int noLoaderFrames;

    private GlStateSync() {
    }

    public static void resync() {
        if (failed) {
            return;
        }
        try {
            GlStateSync.ensureInit();
            if (!init) {
                return;
            }
            mSetActiveTexture.invoke(null, texUnit1);
            mSetActiveTexture.invoke(null, texUnit0);
            if (mBindTexture != null) {
                mBindTexture.invoke(null, 0);
            }
            mDisableTex.invoke(null, new Object[0]);
            mEnableTex.invoke(null, new Object[0]);
            mDisableAlpha.invoke(null, new Object[0]);
            mEnableAlpha.invoke(null, new Object[0]);
            if (mAlphaFunc != null) {
                mAlphaFunc.invoke(null, 519, Float.valueOf(0.0f));
                mAlphaFunc.invoke(null, 516, Float.valueOf(0.1f));
            }
            mDisableBlend.invoke(null, new Object[0]);
            mEnableBlend.invoke(null, new Object[0]);
            mTryBlendFuncSeparate.invoke(null, 1, 0, 1, 0);
            mTryBlendFuncSeparate.invoke(null, 770, 771, 1, 0);
            if (mDepthFunc != null) {
                mDepthFunc.invoke(null, 513);
                mDepthFunc.invoke(null, 515);
            }
            if (mDepthMask != null) {
                mDepthMask.invoke(null, Boolean.FALSE);
                mDepthMask.invoke(null, Boolean.TRUE);
            }
            if (mDisableDepth != null && mEnableDepth != null) {
                mDisableDepth.invoke(null, new Object[0]);
                mEnableDepth.invoke(null, new Object[0]);
            }
            if (mEnableLighting != null && mDisableLighting != null) {
                mEnableLighting.invoke(null, new Object[0]);
                mDisableLighting.invoke(null, new Object[0]);
            }
            mColor.invoke(null, Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(0.0f));
            mColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
        }
        catch (Throwable t) {
            failed = true;
            Logger.error("[GlStateSync] no se pudo resincronizar el estado GL -> con Fast Render el HUD de vanilla puede salir gris", t);
        }
    }

    public static Snapshot capture() {
        Snapshot s = new Snapshot();
        if (failed) {
            return s;
        }
        try {
            GlStateSync.ensureInit();
        }
        catch (Throwable t) {
            failed = true;
            Logger.error("[GlStateSync] no resuelve -> los renders propios vuelven al resync fijo", t);
            return s;
        }
        try {
            if (!init || glIsEnabled == null) {
                return s;
            }
            s.lighting = GlStateSync.on(2896);
            s.colorMaterial = GlStateSync.on(2903);
            s.blend = GlStateSync.on(3042);
            s.depth = GlStateSync.on(2929);
            s.texture = GlStateSync.on(3553);
            s.depthMask = glGetBoolean == null || (Boolean)glGetBoolean.invoke(null, 2930) != false;
            s.valid = true;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return s;
    }

    public static boolean restoreCache(Snapshot s) {
        if (s == null || !s.valid || failed || !init) {
            return false;
        }
        try {
            if (mBindTexture != null) {
                mBindTexture.invoke(null, 0);
            }
            GlStateSync.match(s.lighting, mEnableLighting, mDisableLighting);
            GlStateSync.match(s.colorMaterial, mEnableColorMat, mDisableColorMat);
            GlStateSync.match(s.blend, mEnableBlend, mDisableBlend);
            GlStateSync.match(s.depth, mEnableDepth, mDisableDepth);
            GlStateSync.match(s.texture, mEnableTex, mDisableTex);
            if (mDepthMask != null) {
                mDepthMask.invoke(null, !s.depthMask);
                mDepthMask.invoke(null, s.depthMask);
            }
            mColor.invoke(null, Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(0.0f));
            mColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    private static void match(boolean wantOn, Method enable, Method disable) throws Exception {
        if (enable == null || disable == null) {
            return;
        }
        if (wantOn) {
            disable.invoke(null, new Object[0]);
            enable.invoke(null, new Object[0]);
        } else {
            enable.invoke(null, new Object[0]);
            disable.invoke(null, new Object[0]);
        }
    }

    private static boolean on(int cap) throws Exception {
        return (Boolean)glIsEnabled.invoke(null, cap);
    }

    private static void ensureInit() throws Exception {
        if (init) {
            return;
        }
        ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
        if (loader == null) {
            if (++noLoaderFrames == 600) {
                Logger.warn("[GlStateSync] 600 frames sin classloader de Minecraft -> el resync NUNCA corrio. Con Fast Render el HUD de vanilla va a salir roto.");
            }
            return;
        }
        Class<?> gsm = Mappings.load("net.minecraft.client.renderer.GlStateManager", loader);
        mSetActiveTexture = ReflectionHelper.findMethod(gsm, new Class[]{Integer.TYPE}, "setActiveTexture", "func_179138_g");
        mEnableTex = ReflectionHelper.findMethod(gsm, new Class[0], "enableTexture2D", "func_179098_w");
        mDisableTex = ReflectionHelper.findMethod(gsm, new Class[0], "disableTexture2D", "func_179090_x");
        mEnableAlpha = ReflectionHelper.findMethod(gsm, new Class[0], "enableAlpha", "func_179141_d");
        mDisableAlpha = ReflectionHelper.findMethod(gsm, new Class[0], "disableAlpha", "func_179118_c");
        mEnableBlend = ReflectionHelper.findMethod(gsm, new Class[0], "enableBlend", "func_179147_l");
        mDisableBlend = ReflectionHelper.findMethod(gsm, new Class[0], "disableBlend", "func_179084_k");
        mTryBlendFuncSeparate = ReflectionHelper.findMethod(gsm, new Class[]{Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE}, "tryBlendFuncSeparate", "func_179120_a");
        mColor = ReflectionHelper.findMethod(gsm, new Class[]{Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE}, "color", "func_179131_c");
        mBindTexture = GlStateSync.optional(gsm, "bindTexture", "func_179144_i", Integer.TYPE);
        mAlphaFunc = GlStateSync.optional(gsm, "alphaFunc", "func_179092_a", Integer.TYPE, Float.TYPE);
        mDepthFunc = GlStateSync.optional(gsm, "depthFunc", "func_179143_c", Integer.TYPE);
        mDepthMask = GlStateSync.optional(gsm, "depthMask", "func_179132_a", Boolean.TYPE);
        mEnableDepth = GlStateSync.optional(gsm, "enableDepth", "func_179126_j", new Class[0]);
        mDisableDepth = GlStateSync.optional(gsm, "disableDepth", "func_179097_i", new Class[0]);
        mEnableLighting = GlStateSync.optional(gsm, "enableLighting", "func_179145_e", new Class[0]);
        mDisableLighting = GlStateSync.optional(gsm, "disableLighting", "func_179140_f", new Class[0]);
        mEnableColorMat = GlStateSync.optional(gsm, "enableColorMaterial", "func_179142_g", new Class[0]);
        mDisableColorMat = GlStateSync.optional(gsm, "disableColorMaterial", "func_179119_h", new Class[0]);
        try {
            Class<?> gl = Class.forName("org.lwjgl.opengl.GL11", true, loader);
            glIsEnabled = gl.getMethod("glIsEnabled", Integer.TYPE);
            glGetBoolean = gl.getMethod("glGetBoolean", Integer.TYPE);
        }
        catch (Throwable t) {
            Logger.warn("[GlStateSync] sin glIsEnabled/glGetBoolean (" + t + ")");
        }
        try {
            Class<?> ogh = Mappings.load("net.minecraft.client.renderer.OpenGlHelper", loader);
            Field f0 = ReflectionHelper.findField(ogh, "defaultTexUnit", "field_77478_a");
            Field f1 = ReflectionHelper.findField(ogh, "lightmapTexUnit", "field_77476_b");
            texUnit0 = f0.getInt(null);
            texUnit1 = f1.getInt(null);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        init = true;
        Logger.info("[GlStateSync] resync de estado GL listo (unidades " + texUnit0 + "/" + texUnit1 + ", bind=" + (mBindTexture != null) + " depth=" + (mDepthFunc != null) + " alpha=" + (mAlphaFunc != null) + ")");
    }

    private static Method optional(Class<?> owner, String mcp, String srg, Class<?> ... params) {
        try {
            return ReflectionHelper.findMethod(owner, params, mcp, srg);
        }
        catch (Throwable t) {
            Logger.warn("[GlStateSync] sin " + mcp + " (" + t + ")");
            return null;
        }
    }

    static {
        texUnit0 = 33984;
        texUnit1 = 33985;
    }

    public static final class Snapshot {
        boolean valid;
        boolean lighting;
        boolean colorMaterial;
        boolean blend;
        boolean depth;
        boolean texture;
        boolean depthMask;
    }
}

