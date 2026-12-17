/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.Client;
import com.destroy.gui.HudElement;
import com.destroy.gui.HudTheme;
import com.destroy.gui.SoftHud;
import com.destroy.mapping.Mappings;
import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.IntSliderSetting;
import com.destroy.module.setting.ModeSetting;
import com.destroy.module.setting.Setting;
import com.destroy.module.setting.SliderSetting;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.util.ScreenScale;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

public class ArrayListModule
extends Module
implements HudElement {
    private final BooleanSetting watermark = new BooleanSetting("Watermark", true);
    private final BooleanSetting watermarkGlow = new BooleanSetting("Watermark Glow", true);
    private final ModeSetting palette = new ModeSetting("Palette", "Lilac", "Lilac", "Accent", "Rainbow", "Silver");
    private final IntSliderSetting softOpacity = new IntSliderSetting("Opacity", 43, 0, 100);
    private final BooleanSetting textShadow = new BooleanSetting("Text Shadow", true);
    private final BooleanSetting lowercase = new BooleanSetting("Lowercase", true);
    private final SliderSetting x = new SliderSetting("X", HudTheme.AL_MARGIN_X, -500.0, 500.0, 1.0);
    private final SliderSetting y = new SliderSetting("Y", HudTheme.AL_MARGIN_Y, -500.0, 500.0, 1.0);
    private final SliderSetting scale = new SliderSetting("Scale", 1.0, 0.5, 2.0, 0.1);
    private final BooleanSetting animations = new BooleanSetting("Animations", true);
    private final BooleanSetting showSuffix = new BooleanSetting("Show Suffix", true);
    private static final float DURATION = 0.22f;
    private static final float Y_SPEED = 18.0f;
    private static final float W_SPEED = 16.0f;
    private static final float MAX_DT = 0.1f;
    private static final long SUFFIX_INTERVAL_MS = 200L;
    private Entry[] entries;
    private Entry[] visible;
    private int visibleCount;
    private long lastNanos;
    private float lastScale = -1.0f;
    private String lastTextKey = "";
    private float[] rowX;
    private float[] rowY;
    private float[] rowA;
    private float brandAnim;
    private boolean fontLogged;
    private boolean resInit = false;
    private boolean resFailed = false;
    private Object mc;
    private Constructor<?> scaledResCtor;
    private Method mGetScaledWidth;
    private Field fDisplayW;
    private Field fDisplayH;
    private Field fGameSettings;
    private Field fGuiScale;
    private int lastDisplayW = -1;
    private int lastDisplayH = -1;
    private int lastGuiScale = -1;
    private int cachedScreenWidth = 427;
    private boolean dbgErr = false;
    private int hudRX;
    private int hudRY;
    private int hudRW;
    private int hudRH;

    public ArrayListModule() {
        super("ArrayList", ModuleCategory.RENDER);
        this.watermarkGlow.visibleWhen(this.watermark);
        this.registerSetting(this.watermark);
        this.registerSetting(this.watermarkGlow);
        this.registerSetting(this.palette);
        this.registerSetting(this.softOpacity);
        this.registerSetting(this.textShadow);
        this.registerSetting(this.lowercase);
        this.registerSetting(this.x);
        this.registerSetting(this.y);
        this.registerSetting(this.scale);
        this.registerSetting(this.animations);
        this.registerSetting(this.showSuffix);
    }

    @Override
    protected void onEnable() {
        this.lastNanos = 0L;
        Logger.info("[ArrayList] ON");
    }

    public void renderHud() {
        block4: {
            try {
                if (!this.ensureEntries()) {
                    return;
                }
                float dt = this.deltaSeconds();
                float mul = this.scale.getValueFloat();
                String textKey = (this.lowercase.isEnabled() ? "lower" : "keep") + (SoftHud.fontReady() ? "|poppins" : "");
                boolean rescaled = mul != this.lastScale || !textKey.equals(this.lastTextKey);
                this.lastScale = mul;
                this.lastTextKey = textKey;
                this.updateEntries(dt, mul, rescaled);
                this.updateBrand(dt);
                if (this.visibleCount == 0 && this.brandAnim <= 0.0f) {
                    return;
                }
                this.sortByWidthDesc();
                this.draw(mul, dt);
            }
            catch (Throwable t) {
                if (this.dbgErr) break block4;
                this.dbgErr = true;
                Logger.error("[ArrayList] render error", t);
            }
        }
    }

    private float deltaSeconds() {
        long now = System.nanoTime();
        if (this.lastNanos == 0L) {
            this.lastNanos = now;
            return 0.0f;
        }
        float dt = (float)(now - this.lastNanos) / 1.0E9f;
        this.lastNanos = now;
        if (dt < 0.0f) {
            return 0.0f;
        }
        return dt > 0.1f ? 0.1f : dt;
    }

    private boolean ensureEntries() {
        if (this.entries != null) {
            return true;
        }
        List<Module> all = Client.getInstance().getModuleManager().getModules();
        if (all.isEmpty()) {
            return false;
        }
        this.entries = new Entry[all.size()];
        this.visible = new Entry[all.size()];
        this.rowX = new float[all.size()];
        this.rowY = new float[all.size()];
        this.rowA = new float[all.size()];
        for (int i = 0; i < all.size(); ++i) {
            Entry e = new Entry();
            e.module = all.get(i);
            this.entries[i] = e;
        }
        return true;
    }

    private void updateEntries(float dt, float mul, boolean rescaled) {
        this.visibleCount = 0;
        long nowMs = System.currentTimeMillis();
        boolean anim = this.animations.isEnabled();
        float stepPerSec = dt / 0.22f;
        for (int i = 0; i < this.entries.length; ++i) {
            boolean stale;
            boolean on;
            Entry e = this.entries[i];
            Module m = e.module;
            boolean bl = on = m.isEnabled() && m != this && !m.isMomentary() && !m.isAlwaysOn() && m.showInArrayList();
            if (anim) {
                e.anim = e.anim + (on ? stepPerSec : -stepPerSec);
                if (e.anim < 0.0f) {
                    e.anim = 0.0f;
                } else if (e.anim > 1.0f) {
                    e.anim = 1.0f;
                }
            } else {
                float f = e.anim = on ? 1.0f : 0.0f;
            }
            if (e.anim <= 0.0f) {
                e.positioned = false;
                continue;
            }
            boolean bl2 = stale = e.measuredMul != mul || !this.lastTextKey.equals(e.measuredKey);
            if (rescaled || stale || nowMs - e.lastSuffixMs >= 200L) {
                e.lastSuffixMs = nowMs;
                this.refreshText(e, mul, rescaled || stale);
            }
            this.visible[this.visibleCount++] = e;
        }
    }

    private void updateBrand(float dt) {
        boolean on = this.watermark.isEnabled();
        if (this.animations.isEnabled()) {
            this.brandAnim += (on ? dt : -dt) / 0.22f;
            if (this.brandAnim < 0.0f) {
                this.brandAnim = 0.0f;
            } else if (this.brandAnim > 1.0f) {
                this.brandAnim = 1.0f;
            }
        } else {
            this.brandAnim = on ? 1.0f : 0.0f;
        }
    }

    private void refreshText(Entry e, float mul, boolean rescaled) {
        String suffix;
        String string = suffix = this.showSuffix.isEnabled() ? this.getModuleSuffix(e.module) : "";
        if (!rescaled && suffix.equals(e.suffix) && e.totalWidth > 0) {
            return;
        }
        e.suffix = suffix;
        e.measuredMul = mul;
        e.measuredKey = this.lastTextKey;
        boolean lower = this.lowercase.isEnabled();
        e.softName = SoftHud.prettyName(e.module.getName(), lower);
        e.softValue = SoftHud.bracket(suffix, lower);
        e.softNameW = SoftHud.textWidth(e.softName, mul);
        e.softTotalW = e.softNameW + (e.softValue.isEmpty() ? 0.0f : SoftHud.gap(mul) + SoftHud.textWidth(e.softValue, mul));
        e.totalWidth = Math.max(1, Math.round(e.softTotalW));
    }

    private void sortByWidthDesc() {
        for (int i = 1; i < this.visibleCount; ++i) {
            Entry key = this.visible[i];
            for (int j = i - 1; j >= 0 && this.visible[j].totalWidth < key.totalWidth; --j) {
                this.visible[j + 1] = this.visible[j];
            }
            this.visible[j + 1] = key;
        }
    }

    private void draw(float mul, float dt) {
        Entry e;
        int i;
        float top;
        if (!this.fontLogged) {
            this.fontLogged = true;
            Logger.info("[ArrayList] fuente: " + SoftHud.fontStatus());
        }
        float rowH = SoftHud.rowHeight(mul);
        float pad = SoftHud.padX(mul);
        float slideExtra = SoftHud.edge(mul) + 8.0f;
        float yFactor = 1.0f - (float)Math.exp(-18.0f * dt);
        float wFactor = 1.0f - (float)Math.exp(-16.0f * dt);
        float rightEdge = (float)this.screenWidth() - this.x.getValueFloat();
        float slotY = top = this.y.getValueFloat();
        int opacity = this.softOpacity.getValue();
        String pal = this.palette.getMode();
        boolean shadow = this.textShadow.isEnabled();
        float bbLeft = Float.MAX_VALUE;
        float bbTop = Float.MAX_VALUE;
        float bbRight = -3.4028235E38f;
        float bbBottom = -3.4028235E38f;
        float brandEased = ArrayListModule.ease(this.brandAnim);
        float textRight = rightEdge - pad;
        float brandW = 0.0f;
        float brandSlide = 0.0f;
        if (this.brandAnim > 0.0f) {
            brandW = SoftHud.brandWidth(mul);
            brandSlide = (1.0f - brandEased) * (brandW + pad + slideExtra);
            slotY += SoftHud.brandHeight(mul) * brandEased;
            bbLeft = textRight - brandW;
            bbTop = top;
            bbRight = rightEdge;
            bbBottom = top + SoftHud.brandHeight(mul) * brandEased;
        }
        for (i = 0; i < this.visibleCount; ++i) {
            e = this.visible[i];
            float eased = ArrayListModule.ease(e.anim);
            e.renderWidth = !e.positioned ? e.softTotalW : (e.renderWidth += (e.softTotalW - e.renderWidth) * wFactor);
            float boxW = e.renderWidth + pad * 2.0f;
            float right = rightEdge + (1.0f - eased) * (boxW + slideExtra);
            if (!e.positioned) {
                e.renderY = slotY;
                e.positioned = true;
            } else {
                e.renderY += (slotY - e.renderY) * yFactor;
            }
            float rowTop = e.renderY;
            SoftHud.background(right - boxW, rowTop, boxW, rowH, mul, opacity, eased);
            this.rowX[i] = right - pad - e.softTotalW;
            this.rowY[i] = rowTop;
            this.rowA[i] = eased;
            if (right - boxW < bbLeft) {
                bbLeft = right - boxW;
            }
            if (rowTop < bbTop) {
                bbTop = rowTop;
            }
            if (right > bbRight) {
                bbRight = right;
            }
            if (rowTop + rowH > bbBottom) {
                bbBottom = rowTop + rowH;
            }
            slotY += rowH * eased;
        }
        if (this.brandAnim > 0.0f) {
            SoftHud.brand(textRight + brandSlide, top, mul, pal, brandEased, shadow, this.watermarkGlow.isEnabled());
        }
        for (i = 0; i < this.visibleCount; ++i) {
            e = this.visible[i];
            SoftHud.text(this.rowX[i], this.rowY[i], e.softName, e.softNameW, e.softValue, SoftHud.nameColor(pal, i, this.rowA[i]), mul, this.rowA[i], shadow);
        }
        if (bbLeft != Float.MAX_VALUE) {
            this.hudRX = Math.round(bbLeft);
            this.hudRY = Math.round(bbTop);
            this.hudRW = Math.round(bbRight - bbLeft);
            this.hudRH = Math.round(bbBottom - bbTop);
        }
    }

    private static float ease(float t) {
        return t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f);
    }

    private String getModuleSuffix(Module module) {
        Setting cpsSetting;
        String own = module.getDisplaySuffix();
        if (own != null && !own.isEmpty()) {
            return own;
        }
        Setting modeSetting = module.getSetting("Mode");
        if (modeSetting instanceof ModeSetting) {
            return ((ModeSetting)modeSetting).getMode();
        }
        String name = module.getName().toLowerCase();
        if (name.contains("click") && (cpsSetting = module.getSetting("CPS")) instanceof SliderSetting) {
            int val = (int)((SliderSetting)cpsSetting).getValue();
            return val - 1 + "-" + (val + 1);
        }
        Setting delaySetting = module.getSetting("Delay");
        if (delaySetting instanceof SliderSetting) {
            double val = ((SliderSetting)delaySetting).getValue();
            return val >= 10.0 ? (int)val + "ms" : String.format(Locale.US, "%.2f", val);
        }
        return "";
    }

    private int screenWidth() {
        if (this.resFailed) {
            return this.cachedScreenWidth;
        }
        try {
            this.initRes();
            if (!this.resInit) {
                return this.cachedScreenWidth;
            }
            int dw = this.fDisplayW.getInt(this.mc);
            int dh = this.fDisplayH.getInt(this.mc);
            int gs = this.fGuiScale.getInt(this.fGameSettings.get(this.mc));
            if (dw != this.lastDisplayW || dh != this.lastDisplayH || gs != this.lastGuiScale) {
                this.lastDisplayW = dw;
                this.lastDisplayH = dh;
                this.lastGuiScale = gs;
                Object sr = this.scaledResCtor.newInstance(this.mc);
                this.cachedScreenWidth = (Integer)this.mGetScaledWidth.invoke(sr, new Object[0]);
            }
        }
        catch (Throwable t) {
            this.resFailed = true;
        }
        return this.cachedScreenWidth;
    }

    private void initRes() throws Exception {
        if (this.resInit) {
            return;
        }
        this.mc = MinecraftWrapper.getMC();
        if (this.mc == null) {
            return;
        }
        ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
        Class<?> srClass = Mappings.load("net.minecraft.client.gui.ScaledResolution", loader);
        this.scaledResCtor = srClass.getConstructor(this.mc.getClass());
        this.mGetScaledWidth = ReflectionHelper.findMethod(srClass, new Class[0], "getScaledWidth", "func_78326_a");
        this.fDisplayW = ReflectionHelper.findField(this.mc.getClass(), "displayWidth", "field_71443_c");
        this.fDisplayH = ReflectionHelper.findField(this.mc.getClass(), "displayHeight", "field_71440_d");
        this.fGameSettings = ReflectionHelper.findField(this.mc.getClass(), "gameSettings", "field_71474_y");
        Object gs = this.fGameSettings.get(this.mc);
        this.fGuiScale = ReflectionHelper.findField(gs.getClass(), "guiScale", "field_74335_Z");
        this.resInit = true;
    }

    public float styleMarginX() {
        return this.x.getValueFloat();
    }

    public float styleTopY() {
        return this.y.getValueFloat();
    }

    public float styleScale() {
        return this.scale.getValueFloat();
    }

    public int styleOpacity() {
        return this.softOpacity.getValue();
    }

    public String stylePalette() {
        return this.palette.getMode();
    }

    public boolean styleShadow() {
        return this.textShadow.isEnabled();
    }

    public boolean styleLowercase() {
        return this.lowercase.isEnabled();
    }

    @Override
    public String hudName() {
        return this.getName();
    }

    @Override
    public int hudX() {
        return this.hudRX;
    }

    @Override
    public int hudY() {
        return this.hudRY;
    }

    @Override
    public int hudWidth() {
        return this.hudRW;
    }

    @Override
    public int hudHeight() {
        return this.hudRH;
    }

    @Override
    public void hudSetPosition(int nx, int ny) {
        int width = this.hudRW > 0 ? this.hudRW : 0;
        this.x.setValue(ScreenScale.width() - (nx + width));
        this.y.setValue(ny);
    }

    private static final class Entry {
        Module module;
        String suffix = "";
        int totalWidth;
        String softName = "";
        String softValue = "";
        float softNameW;
        float softTotalW;
        float measuredMul = -1.0f;
        String measuredKey = "";
        float anim;
        float renderY;
        float renderWidth;
        boolean positioned;
        long lastSuffixMs;

        private Entry() {
        }
    }
}

