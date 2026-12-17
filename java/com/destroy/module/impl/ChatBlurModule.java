/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.Client;
import com.destroy.gui.ClickGui;
import com.destroy.gui.FrostedPanel;
import com.destroy.mapping.Mappings;
import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.IntSliderSetting;
import com.destroy.util.GlStateSync;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Field;

public class ChatBlurModule
extends Module {
    private final IntSliderSetting strength = new IntSliderSetting("Strength", 3, 1, 6);
    private final IntSliderSetting darkness = new IntSliderSetting("Darkness", 30, 0, 80);
    private final IntSliderSetting fadeMs = new IntSliderSetting("Fade", 180, 0, 500);
    private final IntSliderSetting zoom = new IntSliderSetting("Zoom", 2, 0, 6);
    private final BooleanSetting highQuality = new BooleanSetting("High Quality", true);
    private static volatile ChatBlurModule cached;
    private float alpha;
    private long lastNs;
    private boolean init;
    private boolean initFailed;
    private boolean logged;
    private Field fCurrentScreen;
    private Class<?> guiChatCls;

    public ChatBlurModule() {
        super("Chat Blur", ModuleCategory.RENDER);
        this.registerSetting(this.strength);
        this.registerSetting(this.darkness);
        this.registerSetting(this.fadeMs);
        this.registerSetting(this.zoom);
        this.registerSetting(this.highQuality);
    }

    @Override
    public String getDisplaySuffix() {
        return String.valueOf(this.strength.getValue());
    }

    @Override
    public boolean showInArrayList() {
        return false;
    }

    @Override
    protected void onDisable() {
        this.alpha = 0.0f;
        this.lastNs = 0L;
    }

    public static void onPreHud() {
        try {
            ChatBlurModule m = cached;
            if (m == null) {
                Client c = Client.getInstance();
                if (c == null || c.getModuleManager() == null) {
                    return;
                }
                cached = m = c.getModuleManager().getModule(ChatBlurModule.class);
            }
            if (m != null) {
                m.frame();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void frame() {
        if (!this.isEnabled()) {
            this.alpha = 0.0f;
            return;
        }
        if (!this.ensureInit()) {
            return;
        }
        long now = System.nanoTime();
        float dtMs = this.lastNs == 0L ? 16.0f : Math.min(100.0f, (float)(now - this.lastNs) / 1000000.0f);
        this.lastNs = now;
        boolean chat = this.chatOpen();
        float target = chat ? 1.0f : 0.0f;
        int fade = this.fadeMs.getValue();
        if (fade <= 0) {
            this.alpha = target;
        } else {
            float step = dtMs / (float)fade;
            float f = this.alpha = target > this.alpha ? Math.min(target, this.alpha + step) : Math.max(target, this.alpha - step);
        }
        if (this.alpha <= 0.004f) {
            return;
        }
        if (!FrostedPanel.isAvailable() || !FrostedPanel.hasCapture()) {
            return;
        }
        float e = this.alpha * this.alpha * (3.0f - 2.0f * this.alpha);
        float amount = (float)this.strength.getValue() * e;
        if (FrostedPanel.drawSmoothBlur(amount, (float)this.zoom.getValue() / 100.0f * e, this.highQuality.isEnabled() ? 9 : 5)) {
            int dark = Math.round((float)this.darkness.getValue() / 100.0f * 255.0f * e);
            if (dark > 0) {
                this.drawVeil(dark);
            }
            try {
                GlStateSync.resync();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            if (!this.logged) {
                this.logged = true;
                Logger.info("[ChatBlur] primer frame con el chat abierto: blur=" + this.strength.getValue() + " oscuridad=" + this.darkness.getValue() + "% zoom=" + this.zoom.getValue() + "%");
            }
        }
    }

    private void drawVeil(int alpha255) {
        try {
            int[] wh = FrostedPanel.guiSize();
            if (wh[0] <= 0 || wh[1] <= 0) {
                return;
            }
            ClickGui.drawRect(0, 0, wh[0], wh[1], alpha255 << 24);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private boolean chatOpen() {
        try {
            Object mc = MinecraftWrapper.getMC();
            Object screen = this.fCurrentScreen.get(mc);
            return screen != null && this.guiChatCls.isInstance(screen);
        }
        catch (Throwable t) {
            return false;
        }
    }

    private boolean ensureInit() {
        if (this.init) {
            return true;
        }
        if (this.initFailed) {
            return false;
        }
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            Object mc = MinecraftWrapper.getMC();
            if (loader == null || mc == null) {
                return false;
            }
            this.guiChatCls = Mappings.load("net.minecraft.client.gui.GuiChat", loader);
            this.fCurrentScreen = ReflectionHelper.findField(mc.getClass(), "currentScreen", "field_71462_r");
            this.init = true;
            return true;
        }
        catch (Throwable t) {
            this.initFailed = true;
            Logger.warn("[ChatBlur] sin deteccion del chat -> modulo inerte: " + t);
            return false;
        }
    }
}

