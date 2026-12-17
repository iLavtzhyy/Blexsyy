/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.Client;
import com.destroy.gui.ClickGui;
import com.destroy.gui.GuiRender;
import com.destroy.gui.IconAtlas;
import com.destroy.gui.ItemSelector;
import com.destroy.gui.SmoothFont;
import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.module.impl.ColorsModule;
import com.destroy.module.impl.InterfaceModule;
import com.destroy.module.impl.InvManagerModule;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.ItemListSetting;
import com.destroy.module.setting.ModeSetting;
import com.destroy.module.setting.Setting;
import com.destroy.module.setting.SliderSetting;
import com.destroy.wrapper.MinecraftWrapper;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class DestroyGui {
    private static int ACCENT = -4241153;
    private static final int WIN_TOP = -15461091;
    private static final int WIN_BOT = -16119025;
    private static final int CARDB_TOP = -15263711;
    private static final int CARDB_BOT = -15855851;
    private static final int SEL_ACTIVE = -15329505;
    private static final int TOP_BAR = -15460835;
    private static final int STROKE_BAR = -14802647;
    private static final int ELEMENT = -14737112;
    private static final int KEYBIND_BG = -15197662;
    private static final int SEPARATOR = -15066076;
    private static final int COMBO = -15526885;
    private static final int WHITE = -855048;
    private static final int TEXT = -14013129;
    private static final int TEXT_MUTED = -8748914;
    private static final int BACKDROP = -16382197;
    private static final int LP = 128;
    private static final int M = 14;
    private static final int COL_GAP = 10;
    private static final int CARD_HDR = 24;
    private static final int PAD = 10;
    private static final int ROW_GAP = 5;
    private static final int SEL_H = 26;
    private static final int SEL_GAP = 6;
    private static final int R_ENABLE = 0;
    private static final int R_BOOL = 1;
    private static final int R_SLIDER = 2;
    private static final int R_MODE = 3;
    private static final int R_ITEM = 4;
    private static final int R_KEY = 5;
    private static ModuleCategory activeCat = ModuleCategory.COMBAT;
    private static Module binding = null;
    private static SliderSetting dragSlider = null;
    private static int sLeft;
    private static int sRight;
    private static ModeSetting openCombo;
    private static final int COMBO_OPT_H = 16;
    private static boolean cbShow;
    private static int cbX;
    private static int cbY;
    private static int cbW;
    private static float cbA;
    private static long openTime;
    private static long catSwitchTime;
    private static long lastTime;
    private static float dt;
    private static int screenW;
    private static int screenH;
    private static float scroll;
    private static int scrollMax;
    private static int winX;
    private static int winY;
    private static int winW;
    private static int winH;
    private static int bodyTop;
    private static int bodyBot;
    private static int col1X;
    private static int col2X;
    private static int colW;
    private static int pickerDrag;
    private static float pickH;
    private static float pickS;
    private static float pickV;
    private static int svX;
    private static int svY;
    private static int svW;
    private static int svH;
    private static int hbX;
    private static int hbY;
    private static int hbW;
    private static int hbH;
    private static int palX0;
    private static int palY;
    private static int palSize;
    private static int palGap;
    private static Card colorsCard;
    private static final int COLORS_SV_H = 78;
    private static final int COLORS_HB_H = 12;
    private static final int COLORS_PAL_SIZE = 18;
    private static Card invCard;
    private static int invRx;
    private static int invRw;
    private static int invPresetLabelY;
    private static final int[] invBtnX;
    private static int invBtnY;
    private static int invBtnW;
    private static int invBtnH;
    private static int invSaveX;
    private static int invSaveY;
    private static int invSaveW;
    private static int invSaveH;
    private static final int[] invSlotX;
    private static int invSlotY;
    private static int invSlotSize;
    private static final List<Object[]> pendingIcons;
    private static final Map<String, Float> AF;
    private static List<El> catEls;
    private static List<Card> cards;

    private DestroyGui() {
    }

    static void onOpen() {
        openTime = System.currentTimeMillis();
        lastTime = 0L;
        binding = null;
        dragSlider = null;
        pickerDrag = 0;
        openCombo = null;
        scroll = 0.0f;
        catSwitchTime = openTime;
    }

    private static boolean isColors(Module m) {
        return m != null && "Colors".equals(m.getName());
    }

    private static boolean isInvManager(Module m) {
        return m != null && "InvManager".equals(m.getName());
    }

    private static List<ModuleCategory> cats() {
        ArrayList<ModuleCategory> out = new ArrayList<ModuleCategory>();
        for (ModuleCategory c : ModuleCategory.values()) {
            if (Client.getInstance().getModuleManager().getModulesByCategory(c).isEmpty()) continue;
            out.add(c);
        }
        return out;
    }

    private static int rowH(int t) {
        if (t == 2) {
            return 28;
        }
        if (t == 0 || t == 1) {
            return 20;
        }
        return 22;
    }

    private static int rowTypeFor(Setting s) {
        if (s instanceof SliderSetting) {
            return 2;
        }
        if (s instanceof ItemListSetting) {
            return 4;
        }
        if (s instanceof ModeSetting) {
            return 3;
        }
        return 1;
    }

    private static int cardHeight(Module m) {
        if (DestroyGui.isColors(m)) {
            return 200;
        }
        if (DestroyGui.isInvManager(m)) {
            int h = 34;
            h += DestroyGui.rowH(2) + 5;
            h += DestroyGui.rowH(1) + 5;
            h += DestroyGui.rowH(5) + 5;
            h += 13;
            h += 26;
            h += 32;
            h += 27;
            h += 12;
            return h += 10;
        }
        int h = 34;
        h += DestroyGui.rowH(0) + 5;
        for (Setting s : m.getSettings()) {
            h += DestroyGui.rowH(DestroyGui.rowTypeFor(s)) + 5;
        }
        h += DestroyGui.rowH(5);
        return h += 10;
    }

    private static void layout() {
        int sw = screenW;
        int sh = screenH;
        List<ModuleCategory> cs = DestroyGui.cats();
        if (!cs.isEmpty() && (activeCat == null || Client.getInstance().getModuleManager().getModulesByCategory(activeCat).isEmpty())) {
            activeCat = cs.get(0);
        }
        int w = Math.min(480, sw - 60);
        List<Module> mods = Client.getInstance().getModuleManager().getModulesByCategory(activeCat);
        cards = new ArrayList<Card>();
        int col0 = 0;
        int col1 = 0;
        for (Module m : mods) {
            int ch = DestroyGui.cardHeight(m);
            Card card = new Card();
            card.m = m;
            if (col0 <= col1) {
                card.col = 0;
                card.yOff = col0;
                col0 += ch + 10;
            } else {
                card.col = 1;
                card.yOff = col1;
                col1 += ch + 10;
            }
            card.h = ch;
            cards.add(card);
        }
        int contentH = Math.max(col0, col1);
        if (contentH > 0) {
            contentH -= 10;
        }
        int railH = 76 + cs.size() * 32;
        int needed = Math.max(Math.max(railH, contentH), 390) + 28;
        int h = Math.max(300, Math.min(needed, sh - 30));
        winW = w;
        winH = h;
        winX = (sw - w) / 2;
        winY = (sh - h) / 2;
        colW = (winW - 128 - 28 - 10) / 2;
        if (colW < 150) {
            colW = 150;
        }
        col1X = winX + 128 + 14;
        col2X = col1X + colW + 10;
        bodyTop = winY + 14;
        bodyBot = winY + winH - 14;
        int visH = winH - 28;
        scrollMax = Math.max(0, contentH - visH);
        if (scroll < 0.0f) {
            scroll = 0.0f;
        }
        if (scroll > (float)scrollMax) {
            scroll = scrollMax;
        }
        catEls = new ArrayList<El>();
        int selX = winX + 12;
        int selW = 104;
        int cy = winY + 72;
        for (ModuleCategory c : cs) {
            El e = new El();
            e.c = c;
            e.x = selX;
            e.y = cy;
            e.w = selW;
            e.h = 26;
            catEls.add(e);
            cy += 32;
        }
        colorsCard = null;
        invCard = null;
        for (Card card : cards) {
            card.x = card.col == 0 ? col1X : col2X;
            card.w = colW;
            card.y = bodyTop + card.yOff - Math.round(scroll);
            DestroyGui.buildRows(card);
            if (DestroyGui.isColors(card.m)) {
                colorsCard = card;
            }
            if (!DestroyGui.isInvManager(card.m)) continue;
            invCard = card;
        }
    }

    private static void buildRows(Card card) {
        card.rows.clear();
        int rx = card.x + 10;
        int rw = card.w - 20;
        int y = card.y + 24 + 10;
        if (DestroyGui.isColors(card.m)) {
            svX = rx;
            svY = y += 13;
            svW = rw;
            svH = 78;
            hbX = rx;
            hbY = svY + svH + 8;
            hbW = rw;
            hbH = 12;
            int n = ColorsModule.PALETTE.length;
            palGap = 4;
            palSize = (rw - (n - 1) * palGap) / n;
            if (palSize < 8) {
                palSize = 8;
            }
            if (palSize > 18) {
                palSize = 18;
            }
            palX0 = rx;
            palY = hbY + hbH + 12 + 15;
            return;
        }
        if (DestroyGui.isInvManager(card.m)) {
            int by;
            Module m = card.m;
            y = DestroyGui.addRow(card, 2, m.getSetting("Click Delay"), rx, y, rw);
            y = DestroyGui.addRow(card, 1, m.getSetting("Retry on Fail"), rx, y, rw);
            y = DestroyGui.addRow(card, 5, null, rx, y, rw);
            invRx = rx;
            invRw = rw;
            invPresetLabelY = y;
            invBtnY = by = y + 13;
            invBtnH = 18;
            int bgap = 6;
            invBtnW = (rw - 3 * bgap) / 4;
            for (int i = 0; i < 4; ++i) {
                DestroyGui.invBtnX[i] = rx + i * (invBtnW + bgap);
            }
            invSaveX = rx;
            invSaveW = rw;
            invSaveH = 20;
            invSaveY = by + invBtnH + 8;
            int sgap = 3;
            invSlotSize = Math.min(16, (rw - 8 * sgap) / 9);
            if (invSlotSize < 10) {
                invSlotSize = 10;
            }
            int totalW = 9 * invSlotSize + 8 * sgap;
            invSlotY = invSaveY + invSaveH + 12;
            int sx0 = rx + (rw - totalW) / 2;
            for (int i = 0; i < 9; ++i) {
                DestroyGui.invSlotX[i] = sx0 + i * (invSlotSize + sgap);
            }
            return;
        }
        y = DestroyGui.addRow(card, 0, null, rx, y, rw);
        for (Setting s : card.m.getSettings()) {
            y = DestroyGui.addRow(card, DestroyGui.rowTypeFor(s), s, rx, y, rw);
        }
        DestroyGui.addRow(card, 5, null, rx, y, rw);
    }

    private static int addRow(Card card, int type, Setting s, int rx, int y, int rw) {
        Row r = new Row();
        r.t = type;
        r.s = s;
        r.x = rx;
        r.y = y;
        r.w = rw;
        r.h = DestroyGui.rowH(type);
        if (type == 0 || type == 1) {
            r.cw = 14;
            r.ch = 14;
            r.cx = rx + rw - 14;
            r.cy = y + (r.h - 14) / 2;
        } else if (type == 2) {
            r.cx = rx;
            r.cy = y + 20;
            r.cw = rw;
            r.ch = 3;
        } else {
            r.cx = rx;
            r.cy = y;
            r.cw = rw;
            r.ch = r.h;
        }
        card.rows.add(r);
        return y + r.h + 5;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void render(int mx, int my, int sw, int sh) {
        screenW = sw;
        screenH = sh;
        ACCENT = InterfaceModule.accentColor();
        boolean anim = InterfaceModule.anims();
        long now = System.currentTimeMillis();
        if (lastTime == 0L) {
            lastTime = now;
        }
        if ((dt = (float)(now - lastTime) / 1000.0f) < 0.0f) {
            dt = 0.0f;
        }
        if (dt > 0.05f) {
            dt = 0.05f;
        }
        lastTime = now;
        float openA = anim ? DestroyGui.ease(DestroyGui.clamp((float)(now - openTime) / 190.0f)) : 1.0f;
        float selA = anim ? DestroyGui.ease(DestroyGui.clamp((float)(now - catSwitchTime) / 160.0f)) : 1.0f;
        int dw = DestroyGui.wheel();
        if (dw != 0) {
            scroll -= (float)dw * 0.16f;
        }
        DestroyGui.layout();
        GuiRender.begin();
        float dim = 0.8f + 0.19f * InterfaceModule.blur();
        ClickGui.drawRect(0, 0, 10000, 10000, GuiRender.alpha(-16382197, dim * openA));
        GuiRender.gradientRoundedV(winX, winY, winW, winH, 8, GuiRender.alpha(-15461091, openA), GuiRender.alpha(-16119025, openA));
        GuiRender.roundedRect(winX + 1, winY + 1, winW - 2, 1, 0, GuiRender.alpha(-14013128, openA * 0.7f));
        ClickGui.drawRect(winX + 128, winY + 12, winX + 128 + 1, winY + winH - 12, GuiRender.alpha(-14802647, openA));
        DestroyGui.drawWordmark(winX, winY, openA);
        for (El el : catEls) {
            DestroyGui.drawSelection(el, mx, my, openA);
        }
        float ca = openA * selA;
        cbShow = false;
        pendingIcons.clear();
        SmoothFont.pushScissor(winX + 128, bodyTop, winW - 128, bodyBot - bodyTop, screenW, screenH);
        try {
            for (Card card : cards) {
                if (card.y + card.h <= bodyTop || card.y >= bodyBot) continue;
                DestroyGui.drawCard(card, mx, my, ca);
            }
            if (cbShow && openCombo != null) {
                DestroyGui.drawComboList(mx, my);
            }
        }
        finally {
            SmoothFont.popScissor();
        }
        if (scrollMax > 0) {
            int n = bodyTop + 2;
            int trackBot = bodyBot - 2;
            int trackH = trackBot - n;
            int th = Math.max(20, (int)((float)trackH * (float)trackH / (float)(trackH + scrollMax)));
            int ty = n + (int)((float)(trackH - th) * (scroll / (float)scrollMax));
            GuiRender.roundedRect(winX + winW - 5, ty, 3, th, 1, GuiRender.alpha(-14737112, openA));
        }
        GuiRender.end();
        if (!pendingIcons.isEmpty()) {
            for (Object[] p : pendingIcons) {
                ItemSelector.renderIcon(p[0], (Integer)p[1], (Integer)p[2], (Integer)p[3]);
            }
            pendingIcons.clear();
        }
    }

    private static int rawAccent() {
        return InterfaceModule.accentColor();
    }

    private static float[] currentHSV() {
        int c = DestroyGui.rawAccent();
        return Color.RGBtoHSB(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, null);
    }

    private static void applyPicker() {
        int rgb = Color.HSBtoRGB(pickH, pickS, pickV);
        InterfaceModule.setAccent(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF);
        ACCENT = 0xFF000000 | rgb & 0xFFFFFF;
    }

    private static void pickerUpdate(int mx, int my) {
        if (pickerDrag == 1) {
            pickS = DestroyGui.clamp((float)(mx - svX) / (float)svW);
            pickV = 1.0f - DestroyGui.clamp((float)(my - svY) / (float)svH);
            DestroyGui.applyPicker();
        } else if (pickerDrag == 2) {
            pickH = DestroyGui.clamp((float)(mx - hbX) / (float)hbW);
            DestroyGui.applyPicker();
        }
    }

    private static void drawSVHue(float a) {
        int cols = 26;
        int rows = 16;
        float cw = (float)svW / (float)cols;
        float chp = (float)svH / (float)rows;
        for (int i = 0; i < cols; ++i) {
            for (int j = 0; j < rows; ++j) {
                float s = (float)i / ((float)cols - 1.0f);
                float v = 1.0f - (float)j / ((float)rows - 1.0f);
                int col = 0xFF000000 | Color.HSBtoRGB(pickH, s, v) & 0xFFFFFF;
                int cx = svX + (int)((float)i * cw);
                int cy = svY + (int)((float)j * chp);
                ClickGui.drawRect(cx, cy, svX + (int)((float)(i + 1) * cw) + 1, svY + (int)((float)(j + 1) * chp) + 1, GuiRender.alpha(col, a));
            }
        }
        int mxp = svX + Math.round(pickS * (float)svW);
        int myp = svY + Math.round((1.0f - pickV) * (float)svH);
        GuiRender.circle(mxp, myp, 4.5f, GuiRender.alpha(-855048, a));
        GuiRender.circle(mxp, myp, 3.0f, GuiRender.alpha(0xFF000000 | Color.HSBtoRGB(pickH, pickS, pickV) & 0xFFFFFF, a));
        int hn = 64;
        float hw = (float)hbW / (float)hn;
        for (int k = 0; k < hn; ++k) {
            int col = 0xFF000000 | Color.HSBtoRGB((float)k / ((float)hn - 1.0f), 1.0f, 1.0f) & 0xFFFFFF;
            ClickGui.drawRect(hbX + (int)((float)k * hw), hbY, hbX + (int)((float)(k + 1) * hw) + 1, hbY + hbH, GuiRender.alpha(col, a));
        }
        int hxp = hbX + Math.round(pickH * (float)hbW);
        GuiRender.roundedRect(hxp - 1, hbY - 2, 3, hbH + 4, 1, GuiRender.alpha(-855048, a));
    }

    private static void drawColorsExtra(float a) {
        if (pickerDrag == 0) {
            float[] hsv = DestroyGui.currentHSV();
            pickH = hsv[0];
            pickS = hsv[1];
            pickV = hsv[2];
        }
        DestroyGui.drawStr("Accent", svX, svY - 13, GuiRender.alpha(-8748914, a), 0.8f);
        DestroyGui.drawSVHue(a);
        DestroyGui.drawStr("Palette", palX0, palY - 15, GuiRender.alpha(-8748914, a), 0.8f);
        for (int i = 0; i < ColorsModule.PALETTE.length; ++i) {
            boolean sel;
            int px = palX0 + i * (palSize + palGap);
            int col = 0xFF000000 | ColorsModule.PALETTE[i] & 0xFFFFFF;
            boolean bl = sel = (DestroyGui.rawAccent() & 0xFFFFFF) == (col & 0xFFFFFF);
            if (sel) {
                DestroyGui.neonRoundedRect(px, palY, palSize, palSize, 4, GuiRender.alpha(col, a));
                continue;
            }
            GuiRender.roundedRect(px, palY, palSize, palSize, 4, GuiRender.alpha(col, a));
        }
    }

    private static void drawWordmark(int x, int y, float a) {
        int sx0;
        int badge = 32;
        int embX = sx0 = x + (128 - badge) / 2;
        int sy = y + 18;
        int lh = Math.round(9.5f);
        int by = sy + lh / 2 - badge / 2;
        DestroyGui.drawLogoNeon(embX, by, badge, a);
    }

    private static int wordWidth(String s, float mul, int gap) {
        int w = 0;
        for (int i = 0; i < s.length(); ++i) {
            w += DestroyGui.tw(String.valueOf(s.charAt(i)), mul);
            if (i >= s.length() - 1) continue;
            w += gap;
        }
        return w;
    }

    private static void drawSpacedWord(String s, int x, int y, float mul, int gap, int color) {
        int cx = x;
        for (int i = 0; i < s.length(); ++i) {
            String ch = String.valueOf(s.charAt(i));
            DestroyGui.drawStr(ch, cx, y, color, mul);
            cx += DestroyGui.tw(ch, mul) + gap;
        }
    }

    private static void drawLogoNeon(int bx, int by, int badge, float a) {
        IconAtlas.drawLogoGlow(bx, by, badge, badge, GuiRender.alpha(ACCENT, a * 0.42f));
        IconAtlas.drawLogoGlow(bx, by, badge, badge, GuiRender.alpha(ACCENT, a * 0.3f));
        IconAtlas.drawLogo(bx, by, badge, badge, GuiRender.alpha(ACCENT, a));
    }

    private static void drawIconNeon(String name, int x, int y, int size, int color, float glowA) {
        if (glowA > 0.02f) {
            int layers = 5;
            float maxGrow = 0.28f;
            for (int i = layers; i >= 1; --i) {
                float t = (float)i / (float)layers;
                float fall = (1.0f - t) * (1.0f - t);
                int gs = Math.round((float)size * (1.0f + maxGrow * t));
                int off = (gs - size) / 2;
                IconAtlas.draw(name, x - off, y - off, gs, GuiRender.alpha(ACCENT, glowA * 0.4f * fall));
            }
        }
        IconAtlas.draw(name, x, y, size, color);
    }

    private static void neonRoundedRect(int x, int y, int w, int h, int r, int argb) {
        GuiRender.glowRounded(x, y, w, h, GuiRender.alpha(argb, 0.24f), 10);
        GuiRender.glowRounded(x, y, w, h, GuiRender.alpha(argb, 0.42f), 4);
        GuiRender.roundedRect(x, y, w, h, r, argb);
    }

    private static void neonCircle(float cx, float cy, float rad, int argb) {
        GuiRender.glowSoftCircle(cx, cy, rad, GuiRender.alpha(argb, 0.22f), 9);
        GuiRender.glowSoftCircle(cx, cy, rad, GuiRender.alpha(argb, 0.4f), 4);
        GuiRender.circle(cx, cy, rad, argb);
    }

    private static void drawSelection(El e, int mx, int my, float openA) {
        boolean active = e.c == activeCat;
        boolean hover = DestroyGui.inside(mx, my, e.x, e.y, e.w, e.h);
        float af = DestroyGui.anim("cat_" + e.c.name(), active ? 1.0f : 0.0f, 10.0f);
        if (af > 0.01f) {
            GuiRender.roundedRect(e.x - 1, e.y - 1, e.w + 2, e.h + 2, 5, GuiRender.alpha(DestroyGui.lerpCol(-14802647, ACCENT, 0.2f), openA * af));
            GuiRender.roundedRect(e.x, e.y, e.w, e.h, 4, GuiRender.alpha(DestroyGui.lerpCol(-15329505, ACCENT, 0.14f), openA * af));
            DestroyGui.neonRoundedRect(e.x + e.w - 5, e.y + (e.h - 16) / 2, 3, 16, 2, GuiRender.alpha(ACCENT, openA * af));
        } else if (hover) {
            GuiRender.roundedRect(e.x, e.y, e.w, e.h, 4, GuiRender.alpha(-15329505, openA * 0.5f));
        }
        int iconCol = DestroyGui.lerpCol(-8748914, ACCENT, af);
        int labCol = DestroyGui.lerpCol(-8748914, -855048, af);
        DestroyGui.drawIconNeon(DestroyGui.categoryIcon(e.c), e.x + 6, e.y + 6, 13, GuiRender.alpha(iconCol, openA), openA * af);
        DestroyGui.drawStr(e.c.getDisplayName(), e.x + 26, e.y + 8, GuiRender.alpha(labCol, openA), 0.9f);
    }

    private static void drawCard(Card card, int mx, int my, float a) {
        Module m = card.m;
        GuiRender.roundedRect(card.x - 1, card.y - 1, card.w + 2, card.h + 2, 7, GuiRender.alpha(-14802647, a * 0.85f));
        GuiRender.gradientRoundedV(card.x, card.y, card.w, card.h, 6, GuiRender.alpha(-15263711, a), GuiRender.alpha(-15855851, a));
        GuiRender.roundedRect(card.x, card.y, card.w, 24, 6, GuiRender.alpha(-15460835, a));
        GuiRender.roundedRect(card.x + 1, card.y + 1, card.w - 2, 1, 0, GuiRender.alpha(-14407889, a));
        ClickGui.drawRect(card.x, card.y + 24, card.x + card.w, card.y + 24 + 1, GuiRender.alpha(-14802647, a));
        DestroyGui.drawIconNeon(DestroyGui.categoryIcon(m.getCategory()), card.x + 6, card.y + 6, 12, GuiRender.alpha(ACCENT, a), a * 0.28f);
        DestroyGui.drawStr(m.getName(), card.x + 24, card.y + 7, GuiRender.alpha(-855048, a), 0.88f);
        IconAtlas.draw("grip", card.x + card.w - 17, card.y + 6, 12, GuiRender.alpha(-8748914, a * 0.6f));
        float dot = DestroyGui.anim("dot_" + m.getName(), m.isEnabled() ? 1.0f : 0.0f, 12.0f);
        if (dot > 0.02f) {
            GuiRender.circle(card.x + card.w - 25, (float)card.y + 12.0f, 2.5f, GuiRender.alpha(ACCENT, a * dot));
        }
        for (Row r : card.rows) {
            switch (r.t) {
                case 0: {
                    boolean on = m.isEnabled();
                    float f = DestroyGui.anim("en_" + m.getName(), on ? 1.0f : 0.0f, 12.0f);
                    DestroyGui.drawStr("Enabled", r.x, r.y + (r.h - 9) / 2, GuiRender.alpha(DestroyGui.lerpCol(-8748914, -855048, f), a), 0.8f);
                    DestroyGui.drawCheckbox(r.cx, r.cy, r.cw, f, a);
                    break;
                }
                case 1: {
                    boolean on = ((BooleanSetting)r.s).isEnabled();
                    float f = DestroyGui.anim("sb_" + m.getName() + "_" + r.s.getName(), on ? 1.0f : 0.0f, 12.0f);
                    DestroyGui.drawStr(r.s.getName(), r.x, r.y + (r.h - 9) / 2, GuiRender.alpha(DestroyGui.lerpCol(-8748914, -855048, f), a), 0.8f);
                    DestroyGui.drawCheckbox(r.cx, r.cy, r.cw, f, a);
                    break;
                }
                case 2: {
                    SliderSetting s = (SliderSetting)r.s;
                    DestroyGui.drawStr(r.s.getName(), r.x, r.y + 1, GuiRender.alpha(-8748914, a), 0.8f);
                    String val = DestroyGui.fmt(s.getValue());
                    DestroyGui.drawStr(val, r.x + r.w - DestroyGui.tw(val, 0.8f), r.y + 1, GuiRender.alpha(-855048, a), 0.8f);
                    GuiRender.roundedRect(r.cx, r.cy, r.cw, r.ch, 2, GuiRender.alpha(-14737112, a));
                    int fill = (int)((double)r.cw * s.getPercent());
                    if (fill > 1) {
                        GuiRender.glowRounded(r.cx, r.cy, fill, r.ch, GuiRender.alpha(ACCENT, a * 0.28f), 6);
                        GuiRender.roundedRect(r.cx, r.cy, fill, r.ch, 2, GuiRender.alpha(ACCENT, a));
                        GuiRender.roundedRect(r.cx, r.cy + r.ch / 2, fill, 1, 0, GuiRender.alpha(DestroyGui.lerpCol(ACCENT, -855048, 0.4f), a * 0.8f));
                    }
                    float kx = r.cx + fill;
                    float ky = (float)r.cy + (float)r.ch / 2.0f;
                    GuiRender.glowSoftCircle(kx, ky, 4.6f, GuiRender.alpha(ACCENT, a * 0.3f), 8);
                    GuiRender.glowSoftCircle(kx, ky, 4.6f, GuiRender.alpha(ACCENT, a * 0.48f), 3);
                    GuiRender.circle(kx, ky, 4.6f, GuiRender.alpha(DestroyGui.lerpCol(ACCENT, -855048, 0.32f), a));
                    GuiRender.circle(kx, ky, 3.7f, GuiRender.alpha(ACCENT, a));
                    GuiRender.circle(kx, ky, 1.8f, GuiRender.alpha(DestroyGui.lerpCol(ACCENT, -855048, 0.75f), a));
                    break;
                }
                case 3: {
                    ModeSetting mo = (ModeSetting)r.s;
                    boolean open = mo == openCombo;
                    DestroyGui.drawStr(r.s.getName(), r.x, r.y + (r.h - 9) / 2, GuiRender.alpha(-8748914, a), 0.8f);
                    String v = mo.getMode();
                    int cw = DestroyGui.tw(v, 0.8f) + 24;
                    if (open) {
                        cw = Math.max(cw, DestroyGui.comboListW(mo));
                    }
                    int bx = r.x + r.w - cw;
                    int by = r.y + (r.h - 18) / 2;
                    GuiRender.roundedRect(bx, by, cw, 18, 4, GuiRender.alpha(open ? -15329505 : -14737112, a));
                    DestroyGui.drawStr(v, bx + 8, by + 5, GuiRender.alpha(-855048, a), 0.8f);
                    IconAtlas.draw("tri", bx + cw - 15, by + 6, 7, GuiRender.alpha(open ? ACCENT : -8748914, a));
                    if (!open) break;
                    cbShow = true;
                    cbX = bx;
                    cbY = by;
                    cbW = cw;
                    cbA = a;
                    break;
                }
                case 4: {
                    ItemListSetting il = (ItemListSetting)r.s;
                    DestroyGui.drawStr(r.s.getName(), r.x, r.y + (r.h - 9) / 2, GuiRender.alpha(-8748914, a), 0.8f);
                    String v = "[" + il.size() + "]";
                    int cw = DestroyGui.tw(v, 0.8f) + 18;
                    int bx = r.x + r.w - cw;
                    int by = r.y + (r.h - 18) / 2;
                    GuiRender.roundedRect(bx, by, cw, 18, 4, GuiRender.alpha(-14737112, a));
                    DestroyGui.drawStr(v, bx + 8, by + 5, GuiRender.alpha(-855048, a), 0.8f);
                    break;
                }
                case 5: {
                    ClickGui.drawRect(r.x, r.y - 6, r.x + r.w, r.y - 5, GuiRender.alpha(-15066076, a));
                    DestroyGui.drawStr("Bind", r.x, r.y + (r.h - 9) / 2, GuiRender.alpha(-8748914, a), 0.8f);
                    String k = m == binding ? "..." : (m.getKeyBind() > 0 ? DestroyGui.keyName(m.getKeyBind()) : "none");
                    int cw = DestroyGui.tw(k, 0.8f) + 18;
                    int bx = r.x + r.w - cw;
                    int by = r.y + (r.h - 18) / 2;
                    GuiRender.roundedRect(bx, by, cw, 18, 4, GuiRender.alpha(-15197662, a));
                    int kc = m == binding || m.getKeyBind() > 0 ? ACCENT : -8748914;
                    DestroyGui.drawStr(k, bx + 9, by + 5, GuiRender.alpha(kc, a), 0.8f);
                    break;
                }
            }
        }
        if (DestroyGui.isColors(m)) {
            DestroyGui.drawColorsExtra(a);
        }
        if (DestroyGui.isInvManager(m)) {
            DestroyGui.drawInvManagerExtra(card, mx, my, a);
        }
    }

    private static void drawInvManagerExtra(Card card, int mx, int my, float a) {
        InvManagerModule inv = (InvManagerModule)card.m;
        int active = inv.getActivePreset();
        DestroyGui.drawStr("PRESET", invRx, invPresetLabelY, GuiRender.alpha(-8748914, a), 0.7f);
        for (int i = 0; i < 4; ++i) {
            boolean sel = i == active;
            int bx = invBtnX[i];
            if (sel) {
                GuiRender.roundedRect(bx, invBtnY, invBtnW, invBtnH, 4, GuiRender.alpha(DestroyGui.lerpCol(-14737112, ACCENT, 0.3f), a));
            } else {
                boolean hov = DestroyGui.inside(mx, my, bx, invBtnY, invBtnW, invBtnH);
                GuiRender.roundedRect(bx, invBtnY, invBtnW, invBtnH, 4, GuiRender.alpha(hov ? -15329505 : -14737112, a));
            }
            String lbl = String.valueOf(i + 1);
            DestroyGui.drawStr(lbl, bx + (invBtnW - DestroyGui.tw(lbl, 0.8f)) / 2, invBtnY + (invBtnH - 9) / 2, GuiRender.alpha(sel ? -855048 : -8748914, a), 0.8f);
        }
        boolean empty = inv.isActivePresetEmpty();
        String sb = empty ? "Save Hotbar" : "Overwrite";
        boolean shov = DestroyGui.inside(mx, my, invSaveX, invSaveY, invSaveW, invSaveH);
        GuiRender.roundedRect(invSaveX, invSaveY, invSaveW, invSaveH, 4, GuiRender.alpha(shov ? -15329505 : -15197662, a));
        DestroyGui.drawStr(sb, invSaveX + (invSaveW - DestroyGui.tw(sb, 0.8f)) / 2, invSaveY + (invSaveH - 9) / 2, GuiRender.alpha(-855048, a), 0.8f);
        for (int i = 0; i < 9; ++i) {
            int bx = invSlotX[i];
            int by = invSlotY;
            GuiRender.roundedRect(bx - 1, by - 1, invSlotSize + 2, invSlotSize + 2, 3, GuiRender.alpha(-14802647, a * 0.8f));
            GuiRender.roundedRect(bx, by, invSlotSize, invSlotSize, 3, GuiRender.alpha(-14737112, a));
            Object st = inv.getPresetStack(active, i);
            if (st != null && by >= bodyTop && by + invSlotSize <= bodyBot) {
                pendingIcons.add(new Object[]{st, bx, by, invSlotSize});
            }
            String num = String.valueOf(i + 1);
            DestroyGui.drawStr(num, bx + (invSlotSize - DestroyGui.tw(num, 0.6f)) / 2, by + invSlotSize + 1, GuiRender.alpha(-8748914, a * 0.8f), 0.6f);
        }
        if (empty) {
            DestroyGui.drawStr("Press keybind to save current hotbar", invRx, invSlotY + invSlotSize + 12, GuiRender.alpha(-8748914, a * 0.7f), 0.7f);
        }
    }

    private static void drawCheckbox(int x, int y, int size, float factor, float a) {
        GuiRender.roundedRect(x, y, size, size, 3, GuiRender.alpha(-14737112, a));
        if (factor > 0.02f) {
            int inset = Math.round((1.0f - factor) * ((float)size / 2.0f));
            DestroyGui.neonRoundedRect(x + inset, y + inset, size - 2 * inset, size - 2 * inset, 3, GuiRender.alpha(ACCENT, a));
            IconAtlas.draw("check", x + 2, y + 2, size - 4, GuiRender.alpha(-855048, a * factor));
        }
    }

    private static int comboListW(ModeSetting mo) {
        int w = DestroyGui.tw(mo.getMode(), 0.8f) + 24;
        for (String m : mo.getModes()) {
            w = Math.max(w, DestroyGui.tw(m, 0.8f) + 24);
        }
        return w;
    }

    private static void drawComboList(int mx, int my) {
        ModeSetting mo = openCombo;
        List<String> opts = mo.getModes();
        int lx = cbX;
        int ly = cbY + 18 + 2;
        int lw = cbW;
        int lh = opts.size() * 16 + 2;
        GuiRender.roundedRect(lx - 1, ly - 1, lw + 2, lh + 2, 4, GuiRender.alpha(-14802647, cbA));
        GuiRender.roundedRect(lx, ly, lw, lh, 4, GuiRender.alpha(-15526885, cbA));
        for (int i = 0; i < opts.size(); ++i) {
            String opt = opts.get(i);
            int oy = ly + 1 + i * 16;
            boolean sel = opt.equals(mo.getMode());
            boolean hov = DestroyGui.inside(mx, my, lx, oy, lw, 16);
            if (sel) {
                GuiRender.roundedRect(lx + 2, oy, lw - 4, 16, 3, GuiRender.alpha(DestroyGui.lerpCol(-14737112, ACCENT, 0.2f), cbA));
            } else if (hov) {
                GuiRender.roundedRect(lx + 2, oy, lw - 4, 16, 3, GuiRender.alpha(-14737112, cbA));
            }
            int col = sel ? ACCENT : (hov ? -855048 : -8748914);
            DestroyGui.drawStr(opt, lx + 8, oy + 3, GuiRender.alpha(col, cbA), 0.8f);
        }
    }

    static void click(int mx, int my, int button) {
        DestroyGui.layout();
        if (openCombo != null) {
            if (cbShow) {
                List<String> opts = openCombo.getModes();
                int lx = cbX;
                int ly = cbY + 18 + 2;
                int lw = cbW;
                if (button == 0) {
                    for (int i = 0; i < opts.size(); ++i) {
                        int oy = ly + 1 + i * 16;
                        if (!DestroyGui.inside(mx, my, lx, oy, lw, 16)) continue;
                        openCombo.setMode((String)opts.get(i));
                        openCombo = null;
                        return;
                    }
                    if (DestroyGui.inside(mx, my, cbX, cbY, cbW, 18)) {
                        openCombo = null;
                        return;
                    }
                }
            }
            openCombo = null;
        }
        for (El e : catEls) {
            if (button != 0 || !DestroyGui.inside(mx, my, e.x, e.y, e.w, e.h)) continue;
            if (activeCat != e.c) {
                activeCat = e.c;
                catSwitchTime = System.currentTimeMillis();
                scroll = 0.0f;
                binding = null;
            }
            return;
        }
        if (colorsCard != null && svY >= bodyTop && palY + palSize <= bodyBot + 2) {
            if (button == 0 && DestroyGui.inside(mx, my, svX, svY, svW, svH)) {
                pickerDrag = 1;
                DestroyGui.pickerUpdate(mx, my);
                return;
            }
            if (button == 0 && DestroyGui.inside(mx, my, hbX, hbY, hbW, hbH)) {
                pickerDrag = 2;
                DestroyGui.pickerUpdate(mx, my);
                return;
            }
            if (button == 0) {
                for (int i = 0; i < ColorsModule.PALETTE.length; ++i) {
                    int px = palX0 + i * (palSize + palGap);
                    if (!DestroyGui.inside(mx, my, px, palY, palSize, palSize)) continue;
                    int col = ColorsModule.PALETTE[i];
                    InterfaceModule.setAccent(col >> 16 & 0xFF, col >> 8 & 0xFF, col & 0xFF);
                    return;
                }
            }
        }
        if (invCard != null && button == 0 && DestroyGui.invCard.y + DestroyGui.invCard.h > bodyTop && DestroyGui.invCard.y < bodyBot) {
            InvManagerModule inv = (InvManagerModule)DestroyGui.invCard.m;
            for (int i = 0; i < 4; ++i) {
                if (!DestroyGui.inside(mx, my, invBtnX[i], invBtnY, invBtnW, invBtnH)) continue;
                inv.setActivePreset(i);
                return;
            }
            if (DestroyGui.inside(mx, my, invSaveX, invSaveY, invSaveW, invSaveH)) {
                inv.guiSave();
                return;
            }
        }
        for (Card card : cards) {
            if (card.y + card.h <= bodyTop || card.y >= bodyBot) continue;
            for (Row r : card.rows) {
                if (r.y + r.h / 2 < bodyTop || r.y + r.h / 2 > bodyBot || !DestroyGui.inside(mx, my, r.x, r.y, r.w, r.h + (r.t == 2 ? 4 : 0))) continue;
                switch (r.t) {
                    case 0: {
                        if (button == 0) {
                            card.m.toggle();
                        }
                        return;
                    }
                    case 1: {
                        if (button == 0) {
                            ((BooleanSetting)r.s).toggle();
                        }
                        return;
                    }
                    case 2: {
                        if (button == 0) {
                            SliderSetting s = (SliderSetting)r.s;
                            sLeft = r.cx;
                            sRight = r.cx + r.cw;
                            dragSlider = s;
                            s.setFromPercent((double)(mx - sLeft) / (double)(sRight - sLeft));
                        }
                        return;
                    }
                    case 3: {
                        if (button == 0) {
                            openCombo = (ModeSetting)r.s;
                        }
                        return;
                    }
                    case 4: {
                        if (button == 0) {
                            ItemSelector.open((ItemListSetting)r.s);
                        }
                        return;
                    }
                    case 5: {
                        if (button == 0) {
                            binding = binding == card.m ? null : card.m;
                        }
                        return;
                    }
                }
            }
        }
    }

    static void release() {
        dragSlider = null;
        pickerDrag = 0;
    }

    static void drag(int mx, int my) {
        if (pickerDrag != 0) {
            DestroyGui.pickerUpdate(mx, my);
            return;
        }
        if (dragSlider != null && sRight > sLeft) {
            dragSlider.setFromPercent((double)(mx - sLeft) / (double)(sRight - sLeft));
        }
    }

    static void key(char typedChar, int keyCode) {
        if (binding != null) {
            binding.setKeyBind(keyCode == 1 ? 0 : keyCode);
            binding = null;
        }
    }

    private static String categoryIcon(ModuleCategory c) {
        switch (c) {
            case COMBAT: {
                return "combat";
            }
            case MOVEMENT: {
                return "movement";
            }
            case PLAYER: {
                return "player";
            }
            case RENDER: {
                return "render";
            }
            case UTILITY: {
                return "utility";
            }
        }
        return "misc";
    }

    private static float anim(String id, float target, float speed) {
        Float cur = AF.get(id);
        if (cur == null) {
            AF.put(id, Float.valueOf(target));
            return target;
        }
        float f = speed * dt;
        if (f < 0.0f) {
            f = 0.0f;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        float nv = cur.floatValue() + (target - cur.floatValue()) * f;
        AF.put(id, Float.valueOf(nv));
        return nv;
    }

    private static int lerpCol(int a, int b, float t) {
        return GuiRender.lerp(a, b, t < 0.0f ? 0.0f : (t > 1.0f ? 1.0f : t));
    }

    private static void drawStr(String s, int x, int y, int color) {
        DestroyGui.drawStr(s, x, y, color, 1.0f);
    }

    private static void drawStr(String s, int x, int y, int color, float mul) {
        if (!SmoothFont.draw(s, x, y, color, mul)) {
            ClickGui.drawString(s, x, y, color);
        }
    }

    private static int tw(String s) {
        return DestroyGui.tw(s, 1.0f);
    }

    private static int tw(String s, float mul) {
        return SmoothFont.ready() ? SmoothFont.width(s, mul) : ClickGui.stringWidth(s);
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static int wheel() {
        try {
            Class<?> m = Class.forName("org.lwjgl.input.Mouse", true, MinecraftWrapper.getMinecraftClassLoader());
            return (Integer)m.getMethod("getDWheel", new Class[0]).invoke(null, new Object[0]);
        }
        catch (Throwable t) {
            return 0;
        }
    }

    private static float clamp(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    private static float ease(float t) {
        return 1.0f - (1.0f - t) * (1.0f - t);
    }

    private static String fmt(double v) {
        double r = (double)Math.round(v * 100.0) / 100.0;
        if (r == Math.floor(r)) {
            return String.valueOf((int)r);
        }
        return String.valueOf(r);
    }

    private static String keyName(int code) {
        try {
            Class<?> kb = Class.forName("org.lwjgl.input.Keyboard", true, MinecraftWrapper.getMinecraftClassLoader());
            return (String)kb.getMethod("getKeyName", Integer.TYPE).invoke(null, code);
        }
        catch (Exception e) {
            return String.valueOf(code);
        }
    }

    static {
        openCombo = null;
        cbShow = false;
        openTime = 0L;
        catSwitchTime = 0L;
        lastTime = 0L;
        dt = 0.0f;
        screenW = 0;
        screenH = 0;
        scroll = 0.0f;
        scrollMax = 0;
        pickerDrag = 0;
        pickH = 0.63f;
        pickS = 0.45f;
        pickV = 0.99f;
        colorsCard = null;
        invCard = null;
        invBtnX = new int[4];
        invSlotX = new int[9];
        pendingIcons = new ArrayList<Object[]>();
        AF = new HashMap<String, Float>();
        catEls = new ArrayList<El>();
        cards = new ArrayList<Card>();
    }

    private static final class Card {
        Module m;
        int x;
        int y;
        int w;
        int h;
        int col;
        int yOff;
        final List<Row> rows = new ArrayList<Row>();

        private Card() {
        }
    }

    private static final class Row {
        int t;
        Setting s;
        int x;
        int y;
        int w;
        int h;
        int cx;
        int cy;
        int cw;
        int ch;

        private Row() {
        }
    }

    private static final class El {
        ModuleCategory c;
        int x;
        int y;
        int w;
        int h;

        private El() {
        }
    }
}

