/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.gui.ArrayListRender;
import com.destroy.gui.HudElement;
import com.destroy.mapping.Mappings;
import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.IntSliderSetting;
import com.destroy.module.setting.ModeSetting;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.util.ScreenScale;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Method;

public class ArmorStatusModule
extends Module
implements HudElement {
    private static final int WIDTH_DETAILED = 54;
    private static final int WIDTH_COMPACT = 26;
    private static final int HEIGHT_DETAILED = 20;
    private static final int HEIGHT_COMPACT = 22;
    private static final int BAR_WIDTH = 20;
    private static final float WARN_THRESHOLD = 0.1f;
    private static final int NEAR_BREAK_PERCENT = 2;
    private static final long BROKEN_DISPLAY_MS = 4000L;
    private static final int[] ARMOR_SLOTS = new int[]{4, 3, 2, 1};
    private final BooleanSetting compact = new BooleanSetting("Compact", false);
    private final ModeSetting anchor = new ModeSetting("Anchor", "Top Right", "Top Left", "Top Right", "Bottom Left", "Bottom Right");
    private final IntSliderSetting offsetX = new IntSliderSetting("X", 4, 0, 400);
    private final IntSliderSetting offsetY = new IntSliderSetting("Y", 4, 0, 300);
    private final boolean[] nearBreak = new boolean[4];
    private final boolean[] broken = new boolean[4];
    private final long[] brokenSince = new long[4];
    private volatile Snapshot snapshot;
    private boolean init;
    private boolean initFailed;
    private Method mGetEquip;
    private Method mGetMaxDamage;
    private Method mGetItemDamage;
    private Method mIsDamageable;
    private Method mRenderItemGui;
    private Method mEnableGuiLight;
    private Method mDisableGuiLight;
    private Object renderItem;
    private boolean dbgErr;
    private int hudRX;
    private int hudRY;
    private int hudRW;
    private int hudRH;

    public ArmorStatusModule() {
        super("Armor Status", ModuleCategory.MODS);
        this.registerSetting(this.compact);
        this.registerSetting(this.anchor);
        this.registerSetting(this.offsetX);
        this.registerSetting(this.offsetY);
    }

    @Override
    protected void onEnable() {
        for (int i = 0; i < 4; ++i) {
            this.nearBreak[i] = false;
            this.broken[i] = false;
        }
        Logger.info("[ArmorStatus] ON (compact=" + this.compact.isEnabled() + " anchor=" + this.anchor.getMode() + ")");
    }

    @Override
    protected void onDisable() {
        Logger.info("[ArmorStatus] OFF");
    }

    @Override
    public void onUpdate() {
        block10: {
            try {
                this.ensureInit();
                if (this.initFailed) {
                    return;
                }
                Object player = MinecraftWrapper.getPlayer();
                if (player == null) {
                    this.snapshot = null;
                    return;
                }
                Snapshot s = new Snapshot();
                long now = System.currentTimeMillis();
                for (int i = 0; i < 4; ++i) {
                    Object stack = this.mGetEquip.invoke(player, ARMOR_SLOTS[i]);
                    int pct = this.durabilityPercent(stack);
                    if (stack != null) {
                        this.broken[i] = false;
                        this.nearBreak[i] = pct >= 0 && pct <= 2;
                    } else if (this.nearBreak[i]) {
                        this.broken[i] = true;
                        this.brokenSince[i] = now;
                        this.nearBreak[i] = false;
                    } else if (this.broken[i] && now - this.brokenSince[i] >= 4000L) {
                        this.broken[i] = false;
                    }
                    s.stacks[i] = stack;
                    s.percents[i] = pct;
                    boolean bl = s.show[i] = stack != null || this.broken[i];
                    if (!s.show[i]) continue;
                    ++s.visible;
                }
                this.snapshot = s;
            }
            catch (Throwable t) {
                if (this.dbgErr) break block10;
                this.dbgErr = true;
                Logger.error("[ArmorStatus] error leyendo la armadura -> modulo degradado: " + t, t);
            }
        }
    }

    public void renderHud() {
        block6: {
            try {
                Snapshot s = this.snapshot;
                if (s == null || s.visible == 0) {
                    return;
                }
                int w = this.compact.isEnabled() ? 26 : 54;
                int itemH = this.compact.isEnabled() ? 22 : 20;
                int h = s.visible * itemH + 4;
                int[] origin = this.resolveOrigin(w, h);
                int x = origin[0];
                int y = origin[1] + 2;
                this.hudRX = origin[0];
                this.hudRY = origin[1];
                this.hudRW = w;
                this.hudRH = h;
                for (int i = 0; i < 4; ++i) {
                    if (!s.show[i]) continue;
                    if (this.compact.isEnabled()) {
                        this.drawCompact(x, y, w, itemH, s.stacks[i], s.percents[i], this.broken[i]);
                    } else {
                        this.drawDetailed(x, y, w, itemH, s.stacks[i], s.percents[i], this.broken[i]);
                    }
                    y += itemH;
                }
            }
            catch (Throwable t) {
                if (this.dbgErr) break block6;
                this.dbgErr = true;
                Logger.error("[ArmorStatus] error dibujando -> modulo degradado: " + t, t);
            }
        }
    }

    private int[] resolveOrigin(int w, int h) {
        int sw = ScreenScale.width();
        int sh = ScreenScale.height();
        int ox = this.offsetX.getValue();
        int oy = this.offsetY.getValue();
        int x = this.anchor.getMode().endsWith("Right") ? sw - w - ox : ox;
        int y = this.anchor.getMode().startsWith("Bottom") ? sh - h - oy : oy;
        return new int[]{x, y};
    }

    private void drawDetailed(int x, int y, int w, int h, Object stack, int pct, boolean isBroken) throws Exception {
        if (isBroken) {
            ArrayListRender.drawRect(x - 2, y, w, h, 2029662777);
            ArrayListRender.drawText("0%", x + 26, y + 5, -855049, 0.85f);
            this.drawBar(x + 26, y + 13, 0.0f);
            return;
        }
        if (stack == null || pct < 0) {
            return;
        }
        float ratio = (float)pct / 100.0f;
        this.drawWarning(x, y, w, h, ratio);
        this.drawItem(stack, x + 2, y + 2);
        ArrayListRender.drawText(pct + "%", x + 26, y + 5, -855049, 0.85f);
        this.drawBar(x + 26, y + 13, ratio);
    }

    private void drawCompact(int x, int y, int w, int h, Object stack, int pct, boolean isBroken) throws Exception {
        if (isBroken) {
            ArrayListRender.drawRect(x - 2, y, w, h, 2029662777);
            this.drawBar(x + 1, y + 17, 0.0f);
            return;
        }
        if (stack == null || pct < 0) {
            return;
        }
        float ratio = (float)pct / 100.0f;
        this.drawWarning(x, y, w, h, ratio);
        this.drawItem(stack, x + 3, y);
        this.drawBar(x + 1, y + 17, ratio);
    }

    private void drawWarning(int x, int y, int w, int h, float ratio) {
        if (ratio >= 0.1f) {
            return;
        }
        float strength = (0.1f - ratio) / 0.1f;
        int alpha = (int)(30.0f + 30.0f * strength);
        ArrayListRender.drawRect(x - 2, y, w, h, alpha << 24 | 0xFA3239);
    }

    private void drawBar(int x, int y, float ratio) {
        ArrayListRender.drawRect(x, y, 20, 2, -1728053248);
        int filled = (int)(20.0f * ratio);
        if (filled > 0) {
            ArrayListRender.drawRect(x, y, filled, 2, ArmorStatusModule.barColor(ratio));
        }
    }

    private static int barColor(float ratio) {
        if (ratio >= 0.5f) {
            return ArrayListRender.lerpColor(-11713, -12592789, (ratio - 0.5f) * 2.0f);
        }
        return ArrayListRender.lerpColor(-380359, -11713, ratio * 2.0f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawItem(Object stack, int x, int y) throws Exception {
        if (this.renderItem == null || this.mRenderItemGui == null) {
            return;
        }
        if (this.mEnableGuiLight != null) {
            this.mEnableGuiLight.invoke(null, new Object[0]);
        }
        try {
            this.mRenderItemGui.invoke(this.renderItem, stack, x, y);
        }
        finally {
            if (this.mDisableGuiLight != null) {
                this.mDisableGuiLight.invoke(null, new Object[0]);
            }
        }
    }

    private int durabilityPercent(Object stack) throws Exception {
        if (stack == null) {
            return -1;
        }
        if (this.mIsDamageable != null && !((Boolean)this.mIsDamageable.invoke(stack, new Object[0])).booleanValue()) {
            return -1;
        }
        float max = ((Integer)this.mGetMaxDamage.invoke(stack, new Object[0])).intValue();
        float damage = ((Integer)this.mGetItemDamage.invoke(stack, new Object[0])).intValue();
        if (max <= 0.0f) {
            return -1;
        }
        float remaining = max - damage;
        if (remaining <= 0.0f) {
            return 1;
        }
        if (remaining > max) {
            return 100;
        }
        return (int)Math.ceil(remaining / max * 100.0f);
    }

    private void ensureInit() {
        if (this.init || this.initFailed) {
            return;
        }
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            Object mc = MinecraftWrapper.getMC();
            if (loader == null || mc == null) {
                return;
            }
            Class<?> living = Mappings.load("net.minecraft.entity.EntityLivingBase", loader);
            Class<?> itemStack = Mappings.load("net.minecraft.item.ItemStack", loader);
            this.mGetEquip = ReflectionHelper.findMethod(living, new Class[]{Integer.TYPE}, "getEquipmentInSlot", "func_71124_b");
            this.mGetMaxDamage = ReflectionHelper.findMethod(itemStack, new Class[0], "getMaxDamage", "func_77958_k");
            this.mGetItemDamage = ReflectionHelper.findMethod(itemStack, new Class[0], "getItemDamage", "func_77952_i");
            this.mIsDamageable = ReflectionHelper.findMethod(itemStack, new Class[0], "isItemStackDamageable", "func_77984_f");
            Method getRenderItem = ReflectionHelper.findMethod(mc.getClass(), new Class[0], "getRenderItem", "func_175599_af");
            this.renderItem = getRenderItem.invoke(mc, new Object[0]);
            this.mRenderItemGui = ReflectionHelper.findMethod(this.renderItem.getClass(), new Class[]{itemStack, Integer.TYPE, Integer.TYPE}, "renderItemAndEffectIntoGUI", "func_180450_b");
            Class<?> renderHelper = Mappings.load("net.minecraft.client.renderer.RenderHelper", loader);
            this.mEnableGuiLight = ReflectionHelper.findMethod(renderHelper, new Class[0], "enableGUIStandardItemLighting", "func_74519_b");
            this.mDisableGuiLight = ReflectionHelper.findMethod(renderHelper, new Class[0], "disableStandardItemLighting", "func_74518_a");
            this.init = true;
            Logger.info("[ArmorStatus] reflexion inicializada");
        }
        catch (Throwable t) {
            this.initFailed = true;
            Logger.error("[ArmorStatus] reflexion fallo -> modulo inerte", t);
        }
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
        int sw = ScreenScale.width();
        int sh = ScreenScale.height();
        int w = this.hudRW > 0 ? this.hudRW : 0;
        int h = this.hudRH > 0 ? this.hudRH : 0;
        this.offsetX.setValue(this.anchor.getMode().endsWith("Right") ? sw - w - nx : nx);
        this.offsetY.setValue(this.anchor.getMode().startsWith("Bottom") ? sh - h - ny : ny);
    }

    private static final class Snapshot {
        final Object[] stacks = new Object[4];
        final int[] percents = new int[4];
        final boolean[] show = new boolean[4];
        int visible;

        private Snapshot() {
        }
    }
}

