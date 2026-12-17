/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.util;

import com.destroy.mapping.Mappings;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class ScreenScale {
    private static boolean init;
    private static boolean failed;
    private static Object mc;
    private static Constructor<?> scaledResCtor;
    private static Method mGetScaledWidth;
    private static Method mGetScaledHeight;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fGameSettings;
    private static Field fGuiScale;
    private static int lastDisplayW;
    private static int lastDisplayH;
    private static int lastGuiScale;
    private static int cachedWidth;
    private static int cachedHeight;

    private ScreenScale() {
    }

    public static int width() {
        ScreenScale.refresh();
        return cachedWidth;
    }

    public static int height() {
        ScreenScale.refresh();
        return cachedHeight;
    }

    private static void refresh() {
        if (failed) {
            return;
        }
        try {
            ScreenScale.ensureInit();
            if (!init) {
                return;
            }
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            int gs = fGuiScale.getInt(fGameSettings.get(mc));
            if (dw == lastDisplayW && dh == lastDisplayH && gs == lastGuiScale) {
                return;
            }
            lastDisplayW = dw;
            lastDisplayH = dh;
            lastGuiScale = gs;
            Object sr = scaledResCtor.newInstance(mc);
            cachedWidth = (Integer)mGetScaledWidth.invoke(sr, new Object[0]);
            cachedHeight = (Integer)mGetScaledHeight.invoke(sr, new Object[0]);
        }
        catch (Throwable t) {
            failed = true;
            Logger.warn("[ScreenScale] no resuelto, se usa " + cachedWidth + "x" + cachedHeight);
        }
    }

    private static void ensureInit() throws Exception {
        if (init) {
            return;
        }
        mc = MinecraftWrapper.getMC();
        if (mc == null) {
            return;
        }
        ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
        Class<?> srClass = Mappings.load("net.minecraft.client.gui.ScaledResolution", loader);
        scaledResCtor = srClass.getConstructor(mc.getClass());
        mGetScaledWidth = ReflectionHelper.findMethod(srClass, new Class[0], "getScaledWidth", "func_78326_a");
        mGetScaledHeight = ReflectionHelper.findMethod(srClass, new Class[0], "getScaledHeight", "func_78328_b");
        fDisplayW = ReflectionHelper.findField(mc.getClass(), "displayWidth", "field_71443_c");
        fDisplayH = ReflectionHelper.findField(mc.getClass(), "displayHeight", "field_71440_d");
        fGameSettings = ReflectionHelper.findField(mc.getClass(), "gameSettings", "field_71474_y");
        fGuiScale = ReflectionHelper.findField(fGameSettings.get(mc).getClass(), "guiScale", "field_74335_Z");
        init = true;
    }

    static {
        lastDisplayW = -1;
        lastDisplayH = -1;
        lastGuiScale = -1;
        cachedWidth = 427;
        cachedHeight = 240;
    }
}

