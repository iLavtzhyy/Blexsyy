/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;

public class ColorSetting
extends Setting {
    private int r;
    private int g;
    private int b;

    public ColorSetting(String name, int r, int g, int b) {
        super(name);
        this.r = ColorSetting.clamp(r);
        this.g = ColorSetting.clamp(g);
        this.b = ColorSetting.clamp(b);
    }

    public int getR() {
        return this.r;
    }

    public int getG() {
        return this.g;
    }

    public int getB() {
        return this.b;
    }

    public int getRGB() {
        return 0xFF000000 | this.r << 16 | this.g << 8 | this.b;
    }

    public void setRGB(int r, int g, int b) {
        int nr = ColorSetting.clamp(r);
        int ng = ColorSetting.clamp(g);
        int nb = ColorSetting.clamp(b);
        boolean changed = nr != this.r || ng != this.g || nb != this.b;
        this.r = nr;
        this.g = ng;
        this.b = nb;
        if (changed) {
            this.notifyChange();
        }
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }
}

