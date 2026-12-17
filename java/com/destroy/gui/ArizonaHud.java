/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.ArrayListRender;
import java.util.Calendar;

public final class ArizonaHud {
    private static final int MAIN = 9150463;
    private static final int BG = 856880;
    private static final int TEXT = 13489663;
    private static final int TEXT2 = 9216511;
    private static final float FILL_ALPHA = 0.7f;
    private static final float OUTLINE_ALPHA = 0.1f;
    private static final float SHADOW_ALPHA = 0.15f;
    private static final float SHADOW_SPREAD = 0.21f;
    private static final float WM_PANEL_H = 2.55f;
    private static final float WM_RADIUS = 0.32f;
    private static final float WM_PANEL_GAP = 0.6f;
    private static final float WM_PAD_X = 0.8f;
    private static final float WM_ITEM_GAP = 0.65f;
    private static final float WM_SEP_W = 0.18f;
    private static final float WM_SEP_H = 0.78f;
    private static final float WM_SEP_ALPHA = 0.8f;
    private static final float WM_GROUP_GAP = 0.55f;
    private static final float AL_PILL_H = 1.45f;
    private static final float AL_RADIUS = 0.3f;
    private static final float AL_PAD_X = 0.42f;
    private static final float AL_ROW_STEP = 1.2f;
    private static final float AL_TEXT_GAP = 0.4f;

    private ArizonaHud() {
    }

    private static int rgba(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        return a << 24 | rgb & 0xFFFFFF;
    }

    private static void panel(int px, int py, int pw, int ph, int radius, float alpha, boolean shadow) {
        if (shadow) {
            ArrayListRender.drawGlowRounded(px, py, pw, ph, ArizonaHud.rgba(0, alpha * 0.15f), Math.max(1, Math.round(0.21f * (float)ph)));
        }
        ArrayListRender.drawRoundedRect(px - 1, py - 1, pw + 2, ph + 2, radius + 1, ArizonaHud.rgba(9150463, alpha * 0.1f));
        ArrayListRender.drawRoundedRect(px, py, pw, ph, radius, ArizonaHud.rgba(856880, alpha * 0.7f));
    }

    private static void separator(int sx, int cy, int lineH) {
        int w = Math.max(1, Math.round(0.18f * (float)lineH));
        int h = Math.max(2, Math.round(0.78f * (float)lineH));
        ArrayListRender.drawRoundedRect(sx, cy - h / 2, w, h, Math.max(1, w / 2), ArizonaHud.rgba(9150463, 0.8f));
    }

    private static int textW(String s, float mul) {
        return ArrayListRender.getTextWidth(s, mul);
    }

    private static void text(String s, int tx, int ty, int argb, float mul) {
        ArrayListRender.drawText(s, tx, ty, argb, mul);
    }

    public static void watermark(int ox, int oy, float mul, String brand, String user, String server, int fps, String ping, String time, int[] outSize) {
        int lineH = ArrayListRender.getLineHeight(mul);
        int panelH = Math.round(2.55f * (float)lineH);
        int radius = Math.round(0.32f * (float)panelH);
        int padX = Math.round(0.8f * (float)lineH);
        int itemGap = Math.round(0.65f * (float)lineH);
        int sepW = Math.max(1, Math.round(0.18f * (float)lineH));
        int textY = oy + (panelH - lineH) / 2;
        int cy = oy + panelH / 2;
        int brandW = ArizonaHud.textW(brand, mul);
        int leftW = padX * 2 + brandW;
        ArizonaHud.panel(ox, oy, leftW, panelH, radius, 1.0f, true);
        ArizonaHud.text(brand, ox + padX, textY, ArizonaHud.rgba(9150463, 1.0f), mul);
        String fpsNum = String.valueOf(fps);
        int userW = user == null || user.isEmpty() ? 0 : ArizonaHud.textW(user, mul);
        int fpsNumW = ArizonaHud.textW(fpsNum, mul);
        int fpsUnitW = ArizonaHud.textW("fps", mul);
        int timeW = ArizonaHud.textW(time, mul);
        int rightW = padX * 2 + fpsNumW + fpsUnitW + timeW + sepW * 2 + itemGap * 4;
        if (userW > 0) {
            rightW += userW + sepW + itemGap * 2;
        }
        int rx = ox + leftW + Math.round(0.6f * (float)lineH);
        ArizonaHud.panel(rx, oy, rightW, panelH, radius, 1.0f, true);
        int cx = rx + padX;
        if (userW > 0) {
            ArizonaHud.text(user, cx, textY, ArizonaHud.rgba(13489663, 1.0f), mul);
            ArizonaHud.separator(cx += userW + itemGap, cy, lineH);
            cx += sepW + itemGap;
        }
        ArizonaHud.text(fpsNum, cx, textY, ArizonaHud.rgba(13489663, 1.0f), mul);
        ArizonaHud.text("fps", cx += fpsNumW, textY, ArizonaHud.rgba(9150463, 1.0f), mul);
        ArizonaHud.separator(cx += fpsUnitW + itemGap, cy, lineH);
        ArizonaHud.text(time, cx += sepW + itemGap, textY, ArizonaHud.rgba(13489663, 1.0f), mul);
        int topW = leftW + Math.round(0.6f * (float)lineH) + rightW;
        int by = oy + panelH + Math.round(0.55f * (float)lineH);
        int bTextY = by + (panelH - lineH) / 2;
        int bcy = by + panelH / 2;
        String ipMain = server == null || server.isEmpty() ? "Singleplayer" : server;
        String ipSuffix = "";
        int dot = ipMain.lastIndexOf(46);
        if (dot > 0 && dot < ipMain.length() - 1) {
            ipSuffix = ipMain.substring(dot);
            ipMain = ipMain.substring(0, dot);
        }
        int ipMainW = ArizonaHud.textW(ipMain, mul);
        int ipSufW = ipSuffix.isEmpty() ? 0 : ArizonaHud.textW(ipSuffix, mul);
        int pingNumW = ArizonaHud.textW(ping, mul);
        int pingUnitW = ArizonaHud.textW("ms", mul);
        int botW = padX * 2 + ipMainW + ipSufW + pingNumW + pingUnitW + sepW + itemGap * 2;
        ArizonaHud.panel(ox, by, botW, panelH, radius, 1.0f, true);
        int bx = ox + padX;
        ArizonaHud.text(ipMain, bx, bTextY, ArizonaHud.rgba(13489663, 1.0f), mul);
        bx += ipMainW;
        if (!ipSuffix.isEmpty()) {
            ArizonaHud.text(ipSuffix, bx, bTextY, ArizonaHud.rgba(9150463, 1.0f), mul);
            bx += ipSufW;
        }
        ArizonaHud.separator(bx += itemGap, bcy, lineH);
        ArizonaHud.text(ping, bx += sepW + itemGap, bTextY, ArizonaHud.rgba(13489663, 1.0f), mul);
        ArizonaHud.text("ms", bx += pingNumW, bTextY, ArizonaHud.rgba(9150463, 1.0f), mul);
        if (outSize != null && outSize.length >= 2) {
            outSize[0] = Math.max(topW, botW);
            outSize[1] = by + panelH - oy;
        }
    }

    public static int pillHeight(float mul) {
        return Math.round(1.45f * (float)ArrayListRender.getLineHeight(mul));
    }

    public static int rowStep(float mul) {
        return Math.round(1.2f * (float)ArizonaHud.pillHeight(mul));
    }

    public static int pillWidth(String name, String suffix, float mul) {
        int lineH = ArrayListRender.getLineHeight(mul);
        int w = Math.round(0.42f * (float)lineH) * 2 + ArizonaHud.textW(name, mul);
        if (suffix != null && !suffix.isEmpty()) {
            w += Math.round(0.4f * (float)lineH) + ArizonaHud.textW(suffix, mul);
        }
        return w;
    }

    public static void pill(int px, int py, String name, String suffix, float mul, float alpha) {
        int lineH = ArrayListRender.getLineHeight(mul);
        int pillH = Math.round(1.45f * (float)lineH);
        int padX = Math.round(0.42f * (float)lineH);
        int radius = Math.max(1, Math.round(0.3f * (float)pillH));
        ArizonaHud.panel(px, py, ArizonaHud.pillWidth(name, suffix, mul), pillH, radius, alpha, false);
        int ty = py + (pillH - lineH) / 2;
        ArizonaHud.text(name, px + padX, ty, ArizonaHud.rgba(9150463, alpha), mul);
        if (suffix != null && !suffix.isEmpty()) {
            int sx = px + padX + ArizonaHud.textW(name, mul) + Math.round(0.4f * (float)lineH);
            ArizonaHud.text(suffix, sx, ty, ArizonaHud.rgba(9216511, alpha), mul);
        }
    }

    public static String clockString() {
        Calendar c = Calendar.getInstance();
        return String.format("%d:%02d", c.get(11), c.get(12));
    }
}

