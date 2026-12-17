/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.Client;
import com.destroy.gui.HudElement;
import com.destroy.gui.HudTheme;
import com.destroy.gui.SoftHud;
import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.module.impl.ArrayListModule;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.SliderSetting;
import com.destroy.util.Logger;
import com.destroy.wrapper.MinecraftWrapper;
import java.util.Locale;
import java.util.Objects;

public class WatermarkModule
extends Module
implements HudElement {
    private static final String BRAND = "Destroyer";
    private final BooleanSetting freePosition = new BooleanSetting("Free Position", false);
    private final SliderSetting x = new SliderSetting("X", HudTheme.AL_MARGIN_X, 0.0, 500.0, 1.0);
    private final SliderSetting y = new SliderSetting("Y", HudTheme.AL_MARGIN_Y, 0.0, 500.0, 1.0);
    private final SliderSetting scale = new SliderSetting("Scale", 1.0, 0.5, 2.0, 0.1);
    private final BooleanSetting showVersion = new BooleanSetting("Show Version", true);
    private final BooleanSetting showUser = new BooleanSetting("Show User", true);
    private final BooleanSetting showFps = new BooleanSetting("Show FPS", true);
    private final BooleanSetting showServer = new BooleanSetting("Show Server", true);
    private static final int MAX_SEGS = 5;
    private final String[] segText = new String[5];
    private final float[] segWidth = new float[5];
    private final int[] segColor = new int[5];
    private final boolean[] segDivider = new boolean[5];
    private int segCount;
    private float contentWidth;
    private boolean lastInGame = false;
    private int lastFps = Integer.MIN_VALUE;
    private String lastServerIp = null;
    private String lastUser = null;
    private float lastScale = -1.0f;
    private boolean lastShowVersion = true;
    private boolean lastShowUser = true;
    private boolean lastShowFps = true;
    private boolean lastShowServer = true;
    private boolean lastLower = true;
    private boolean lastFontReady = false;
    private int lastTone = 0;
    private volatile ArrayListModule cachedList;
    private boolean dbgErr = false;
    private int hudRX;
    private int hudRY;
    private int hudRW;
    private int hudRH;

    @Override
    public boolean showInArrayList() {
        return false;
    }

    public WatermarkModule() {
        super("Watermark", ModuleCategory.RENDER);
        this.x.visibleWhen(this.freePosition);
        this.y.visibleWhen(this.freePosition);
        this.scale.visibleWhen(this.freePosition);
        this.registerSetting(this.freePosition);
        this.registerSetting(this.x);
        this.registerSetting(this.y);
        this.registerSetting(this.scale);
        this.registerSetting(this.showVersion);
        this.registerSetting(this.showUser);
        this.registerSetting(this.showFps);
        this.registerSetting(this.showServer);
    }

    public void renderHud() {
        block3: {
            try {
                ArrayListModule list = this.list();
                boolean aligned = !this.freePosition.isEnabled() && list != null;
                float mul = aligned ? list.styleScale() : this.scale.getValueFloat();
                boolean lower = list == null || list.styleLowercase();
                String palette = list == null ? "Lilac" : list.stylePalette();
                int opacity = list == null ? 43 : list.styleOpacity();
                boolean shadow = list == null || list.styleShadow();
                boolean inGame = MinecraftWrapper.isInGame();
                int fps = MinecraftWrapper.getFPS();
                String serverIp = inGame ? MinecraftWrapper.getServerAddress() : null;
                boolean sv = this.showVersion.isEnabled();
                boolean su = this.showUser.isEnabled();
                boolean sf = this.showFps.isEnabled();
                boolean ss = this.showServer.isEnabled();
                String user = inGame && su ? MinecraftWrapper.getPlayerName() : null;
                boolean fontReady = SoftHud.fontReady();
                int tone = SoftHud.tone(palette);
                if (inGame != this.lastInGame || fps != this.lastFps || mul != this.lastScale || sv != this.lastShowVersion || su != this.lastShowUser || sf != this.lastShowFps || ss != this.lastShowServer || lower != this.lastLower || fontReady != this.lastFontReady || tone != this.lastTone || !Objects.equals(serverIp, this.lastServerIp) || !Objects.equals(user, this.lastUser)) {
                    this.rebuild(inGame, fps, serverIp, user, mul, sv, sf, ss, lower, tone);
                    this.lastInGame = inGame;
                    this.lastFps = fps;
                    this.lastServerIp = serverIp;
                    this.lastUser = user;
                    this.lastScale = mul;
                    this.lastShowVersion = sv;
                    this.lastShowUser = su;
                    this.lastShowFps = sf;
                    this.lastShowServer = ss;
                    this.lastLower = lower;
                    this.lastFontReady = fontReady;
                    this.lastTone = tone;
                }
                this.draw(list, aligned, mul, opacity, shadow);
            }
            catch (Throwable t) {
                if (this.dbgErr) break block3;
                this.dbgErr = true;
                Logger.error("[Watermark] render error", t);
            }
        }
    }

    private void rebuild(boolean inGame, int fps, String serverIp, String user, float mul, boolean wantVersion, boolean wantFps, boolean wantServer, boolean lower, int tone) {
        this.segCount = 0;
        this.add(BRAND, tone, false, mul, lower);
        if (wantVersion) {
            this.add("v" + Client.getInstance().getVersion(), -3881525, false, mul, lower);
        }
        if (!inGame) {
            this.add("Main Menu", -3881525, true, mul, lower);
        } else {
            if (user != null && !user.isEmpty()) {
                this.add(user, -3881525, true, mul, lower);
            }
            if (wantServer) {
                this.add(serverIp == null || serverIp.isEmpty() ? "Singleplayer" : serverIp, -3881525, true, mul, lower);
            }
            if (wantFps) {
                this.add(fps + " fps", -3881525, true, mul, lower);
            }
        }
        float w = 0.0f;
        for (int i = 0; i < this.segCount; ++i) {
            if (i > 0) {
                w += this.segDivider[i] ? SoftHud.separatorWidth(mul) : SoftHud.gap(mul);
            }
            w += this.segWidth[i];
        }
        this.contentWidth = w;
    }

    private void add(String text, int color, boolean divider, float mul, boolean lower) {
        String s;
        if (this.segCount >= 5 || text == null || text.isEmpty()) {
            return;
        }
        this.segText[this.segCount] = s = lower ? text.toLowerCase(Locale.ROOT) : text;
        this.segColor[this.segCount] = color;
        this.segDivider[this.segCount] = divider && this.segCount > 0;
        this.segWidth[this.segCount] = SoftHud.textWidth(s, mul);
        ++this.segCount;
    }

    private void draw(ArrayListModule list, boolean aligned, float mul, int opacity, boolean shadow) {
        float rowTop;
        float boxX;
        if (this.segCount == 0) {
            return;
        }
        float rowH = SoftHud.rowHeight(mul);
        float pad = SoftHud.padX(mul);
        float boxW = pad * 2.0f + this.contentWidth;
        if (aligned) {
            boxX = list.styleMarginX();
            rowTop = SoftHud.rowTopAlignedWithBrand(list.styleTopY(), mul);
        } else {
            boxX = this.x.getValueFloat();
            rowTop = this.y.getValueFloat();
        }
        this.hudRX = Math.round(boxX);
        this.hudRY = Math.round(rowTop);
        this.hudRW = Math.round(boxW);
        this.hudRH = Math.round(rowH);
        SoftHud.background(boxX, rowTop, boxW, rowH, mul, opacity, 1.0f);
        float cx = boxX + pad;
        for (int i = 0; i < this.segCount; ++i) {
            if (i > 0) {
                if (this.segDivider[i]) {
                    SoftHud.separator(cx, rowTop, mul, 1.0f);
                    cx += SoftHud.separatorWidth(mul);
                } else {
                    cx += SoftHud.gap(mul);
                }
            }
            SoftHud.segment(cx, rowTop, this.segText[i], this.segColor[i], mul, 1.0f, shadow);
            cx += this.segWidth[i];
        }
    }

    private ArrayListModule list() {
        ArrayListModule l = this.cachedList;
        if (l == null) {
            Client c = Client.getInstance();
            if (c == null || c.getModuleManager() == null) {
                return null;
            }
            this.cachedList = l = c.getModuleManager().getModule(ArrayListModule.class);
        }
        return l;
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
        if (!this.freePosition.isEnabled()) {
            ArrayListModule l = this.list();
            if (l != null) {
                this.scale.setValue(l.styleScale());
            }
            this.freePosition.toggle();
        }
        this.x.setValue(nx);
        this.y.setValue(ny);
    }
}

