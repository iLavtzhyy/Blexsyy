/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.Client;
import com.destroy.gui.ArrayListRender;
import com.destroy.gui.ClickGui;
import com.destroy.gui.HudElement;
import com.destroy.gui.HudTheme;
import com.destroy.mapping.Mappings;
import com.destroy.module.Module;
import com.destroy.util.Logger;
import com.destroy.util.ScreenScale;
import com.destroy.wrapper.MinecraftWrapper;
import java.util.ArrayList;
import java.util.List;

public final class HudEditor {
    private static final int SNAP_PX = 4;
    private static final int FALLBACK_W = 80;
    private static final int FALLBACK_H = 20;
    private static Object screen;
    private static HudElement dragging;
    private static int grabDX;
    private static int grabDY;
    private static int guideX;
    private static int guideY;

    private HudEditor() {
    }

    public static void open() {
        try {
            Object mc = MinecraftWrapper.getMC();
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            if (mc == null || loader == null) {
                return;
            }
            screen = ClickGui.createScreen(loader);
            dragging = null;
            ClickGui.displayScreenAsync(mc, Mappings.load("net.minecraft.client.gui.GuiScreen", loader), screen);
            Logger.info("[HudEditor] abierto (" + HudEditor.elements().size() + " elementos)");
        }
        catch (Throwable t) {
            screen = null;
            Logger.error("[HudEditor] no se pudo abrir", t);
        }
    }

    public static Object screen() {
        return screen;
    }

    public static boolean isOpen() {
        if (screen == null) {
            return false;
        }
        try {
            Object mc = MinecraftWrapper.getMC();
            return mc != null && ClickGui.currentScreenOf(mc) == screen;
        }
        catch (Throwable t) {
            return false;
        }
    }

    public static void close() {
        screen = null;
        dragging = null;
    }

    public static void onRender(int mouseX, int mouseY) {
        block7: {
            try {
                ArrayListRender.drawRect(0, 0, ScreenScale.width(), ScreenScale.height(), 0x66000000);
                List<HudElement> els = HudEditor.elements();
                for (int i = 0; i < els.size(); ++i) {
                    HudElement e = els.get(i);
                    int x = e.hudX();
                    int y = e.hudY();
                    int w = HudEditor.widthOf(e);
                    int h = HudEditor.heightOf(e);
                    boolean hot = e == dragging || HudEditor.inside(mouseX, mouseY, x, y, w, h);
                    int border = hot ? HudTheme.accent() : 0x66FFFFFF;
                    HudEditor.outline(x, y, w, h, border);
                    ArrayListRender.drawText(e.hudName(), x, y - 10, hot ? -855049 : -7696222, 0.8f);
                }
                if (guideX >= 0) {
                    ArrayListRender.drawRect(guideX, 0, 1, ScreenScale.height(), HudTheme.accent());
                }
                if (guideY >= 0) {
                    ArrayListRender.drawRect(0, guideY, ScreenScale.width(), 1, HudTheme.accent());
                }
                if (els.isEmpty()) {
                    ArrayListRender.drawText("No hay elementos de HUD activos: prende alguno (Watermark, ArrayList, Target HUD...) y volve a entrar.", 20.0f, ScreenScale.height() / 2, -7696222, 1.0f);
                } else {
                    ArrayListRender.drawText("Arrastra para mover  \u00b7  las lineas alinean con los demas  \u00b7  ESC para salir", 8.0f, ScreenScale.height() - 14, -7696222, 0.9f);
                }
            }
            catch (Throwable t) {
                if (!(Math.random() < 0.01)) break block7;
                Logger.error("[HudEditor] error dibujando", t);
            }
        }
    }

    public static void onMouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return;
        }
        try {
            List<HudElement> els = HudEditor.elements();
            for (int i = els.size() - 1; i >= 0; --i) {
                int y;
                HudElement e = els.get(i);
                int x = e.hudX();
                if (!HudEditor.inside(mouseX, mouseY, x, y = e.hudY(), HudEditor.widthOf(e), HudEditor.heightOf(e))) continue;
                dragging = e;
                grabDX = mouseX - x;
                grabDY = mouseY - y;
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void onMouseDragged(int mouseX, int mouseY) {
        if (dragging == null) {
            return;
        }
        try {
            int w = HudEditor.widthOf(dragging);
            int h = HudEditor.heightOf(dragging);
            int x = mouseX - grabDX;
            int y = mouseY - grabDY;
            guideY = -1;
            guideX = -1;
            x = HudEditor.snapX(x, w);
            y = HudEditor.snapY(y, h);
            int sw = ScreenScale.width();
            int sh = ScreenScale.height();
            if (x < 0) {
                x = 0;
            }
            if (y < 0) {
                y = 0;
            }
            if (x > sw - w) {
                x = sw - w;
            }
            if (y > sh - h) {
                y = sh - h;
            }
            dragging.hudSetPosition(x, y);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void onMouseReleased() {
        dragging = null;
        guideY = -1;
        guideX = -1;
    }

    private static int snapX(int x, int w) {
        int best = Integer.MAX_VALUE;
        int result = x;
        int line = -1;
        for (int cand : HudEditor.verticalCandidates()) {
            int[][] tries = new int[][]{{x, cand}, {x + w / 2, cand}, {x + w, cand}};
            int[] offsets = new int[]{0, -w / 2, -w};
            for (int i = 0; i < 3; ++i) {
                int d = Math.abs(tries[i][0] - cand);
                if (d > 4 || d >= best) continue;
                best = d;
                result = cand + offsets[i];
                line = cand;
            }
        }
        guideX = line;
        return result;
    }

    private static int snapY(int y, int h) {
        int best = Integer.MAX_VALUE;
        int result = y;
        int line = -1;
        for (int cand : HudEditor.horizontalCandidates()) {
            int[] edges = new int[]{y, y + h / 2, y + h};
            int[] offsets = new int[]{0, -h / 2, -h};
            for (int i = 0; i < 3; ++i) {
                int d = Math.abs(edges[i] - cand);
                if (d > 4 || d >= best) continue;
                best = d;
                result = cand + offsets[i];
                line = cand;
            }
        }
        guideY = line;
        return result;
    }

    private static List<Integer> verticalCandidates() {
        ArrayList<Integer> out = new ArrayList<Integer>();
        int sw = ScreenScale.width();
        out.add(0);
        out.add(sw / 2);
        out.add(sw);
        for (HudElement e : HudEditor.elements()) {
            if (e == dragging) continue;
            int x = e.hudX();
            int w = HudEditor.widthOf(e);
            out.add(x);
            out.add(x + w / 2);
            out.add(x + w);
        }
        return out;
    }

    private static List<Integer> horizontalCandidates() {
        ArrayList<Integer> out = new ArrayList<Integer>();
        int sh = ScreenScale.height();
        out.add(0);
        out.add(sh / 2);
        out.add(sh);
        for (HudElement e : HudEditor.elements()) {
            if (e == dragging) continue;
            int y = e.hudY();
            int h = HudEditor.heightOf(e);
            out.add(y);
            out.add(y + h / 2);
            out.add(y + h);
        }
        return out;
    }

    private static List<HudElement> elements() {
        ArrayList<HudElement> out = new ArrayList<HudElement>();
        try {
            Client c = Client.getInstance();
            if (c == null || c.getModuleManager() == null) {
                return out;
            }
            for (Module m : c.getModuleManager().getModules()) {
                if (!(m instanceof HudElement) || !m.isEnabled()) continue;
                out.add((HudElement)((Object)m));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return out;
    }

    private static int widthOf(HudElement e) {
        int w = e.hudWidth();
        return w > 0 ? w : 80;
    }

    private static int heightOf(HudElement e) {
        int h = e.hudHeight();
        return h > 0 ? h : 20;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static void outline(int x, int y, int w, int h, int color) {
        ArrayListRender.drawRect(x, y, w, 1, color);
        ArrayListRender.drawRect(x, y + h - 1, w, 1, color);
        ArrayListRender.drawRect(x, y, 1, h, color);
        ArrayListRender.drawRect(x + w - 1, y, 1, h, color);
    }

    static {
        guideX = -1;
        guideY = -1;
    }
}

