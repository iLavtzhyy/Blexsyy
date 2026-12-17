/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.ClickGui;
import com.destroy.gui.FrostedPanel;
import com.destroy.gui.GuiRender;
import com.destroy.gui.SmoothFont;

public class ArrayListRender {
    public static boolean isFontReady() {
        SmoothFont.ensure();
        return SmoothFont.ready();
    }

    public static void drawText(String text, float x, float y, int argb, float scale) {
        if (SmoothFont.draw(text, x, y, argb, scale)) {
            return;
        }
        ClickGui.drawString(text, (int)x, (int)y, argb);
    }

    public static int getTextWidth(String text, float scale) {
        SmoothFont.ensure();
        if (SmoothFont.ready()) {
            return SmoothFont.width(text, scale);
        }
        int w = ClickGui.stringWidth(text);
        return w > 0 ? w : (int)((float)(text.length() * 6) * scale);
    }

    public static void drawRoundedRect(int x, int y, int width, int height, int radius, int argb) {
        GuiRender.roundedRect(x, y, width, height, radius, argb);
    }

    public static void drawRect(int x, int y, int width, int height, int argb) {
        if (width <= 0 || height <= 0) {
            return;
        }
        ClickGui.drawRect(x, y, x + width, y + height, argb);
    }

    public static int getLineHeight(float scale) {
        return SmoothFont.lineHeight(scale);
    }

    public static void drawHudText(String text, float x, float y, int argb, float scale, boolean bold) {
        if (SmoothFont.drawHud(text, x, y, argb, scale, bold)) {
            return;
        }
        ArrayListRender.drawText(text, x, y, argb, scale);
    }

    public static int getHudTextWidth(String text, float scale, boolean bold) {
        if (SmoothFont.hudReady()) {
            return SmoothFont.widthHud(text, scale, bold);
        }
        return ArrayListRender.getTextWidth(text, scale);
    }

    public static int getHudLineHeight(float scale) {
        if (SmoothFont.hudReady()) {
            return SmoothFont.lineHeightHud(scale);
        }
        return ArrayListRender.getLineHeight(scale);
    }

    public static boolean isHudFontReady() {
        return SmoothFont.hudReady();
    }

    public static String hudFontStatus() {
        return SmoothFont.hudStatus();
    }

    public static float getHudFontSize(float scale) {
        return SmoothFont.hudFontSize(scale);
    }

    public static boolean isFrostedAvailable() {
        return FrostedPanel.isAvailable();
    }

    public static String frostedStatus() {
        return FrostedPanel.status();
    }

    public static boolean drawFrostedRect(int x, int y, int width, int height, int radius, int tintArgb, float blur, int glowArgb, int glowSpread, int edgeArgb) {
        return FrostedPanel.draw(x, y, width, height, radius, tintArgb, blur, glowArgb, glowSpread, edgeArgb);
    }

    public static void drawGradientRoundedV(int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        GuiRender.gradientRoundedV(x, y, width, height, radius, colorTop, colorBottom);
    }

    public static void drawGradientRoundedH(int x, int y, int width, int height, int radius, int colorLeft, int colorRight) {
        GuiRender.gradientRoundedH(x, y, width, height, radius, colorLeft, colorRight);
    }

    public static void drawGlowRounded(int x, int y, int width, int height, int argb, int spread) {
        GuiRender.glowRounded(x, y, width, height, argb, spread);
    }

    public static void drawCircle(float cx, float cy, float radius, int argb) {
        GuiRender.circle(cx, cy, radius, argb);
    }

    public static int lerpColor(int color1, int color2, float t) {
        return GuiRender.lerp(color1, color2, t);
    }

    public static int alphaColor(int argb, float multiplier) {
        return GuiRender.alpha(argb, multiplier);
    }
}

