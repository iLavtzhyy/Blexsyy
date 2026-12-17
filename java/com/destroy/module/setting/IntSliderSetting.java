/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;

public class IntSliderSetting
extends Setting {
    private int value;
    private final int min;
    private final int max;

    public IntSliderSetting(String name, int defaultValue, int min, int max) {
        super(name);
        this.min = min;
        this.max = max;
        this.value = this.clamp(defaultValue);
    }

    public int getValue() {
        return this.value;
    }

    public double getValueDouble() {
        return this.value;
    }

    public void setValue(int v) {
        int oldValue = this.value;
        this.value = this.clamp(v);
        if (oldValue != this.value) {
            this.notifyChange();
        }
    }

    public int getMin() {
        return this.min;
    }

    public int getMax() {
        return this.max;
    }

    public double getPercent() {
        if (this.max == this.min) {
            return 0.0;
        }
        return (double)(this.value - this.min) / (double)(this.max - this.min);
    }

    public void setFromPercent(double percent) {
        if (percent < 0.0) {
            percent = 0.0;
        }
        if (percent > 1.0) {
            percent = 1.0;
        }
        int newValue = this.min + (int)Math.round((double)(this.max - this.min) * percent);
        this.setValue(newValue);
    }

    private int clamp(int v) {
        if (v < this.min) {
            return this.min;
        }
        if (v > this.max) {
            return this.max;
        }
        return v;
    }
}

