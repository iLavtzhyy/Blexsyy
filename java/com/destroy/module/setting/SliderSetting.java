/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;

public class SliderSetting
extends Setting {
    private double value;
    private final double min;
    private final double max;
    private final double step;

    public SliderSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = this.clamp(defaultValue);
    }

    public double getValue() {
        return this.value;
    }

    public float getValueFloat() {
        return (float)this.value;
    }

    public int getValueInt() {
        return (int)Math.round(this.value);
    }

    public void setValue(double v) {
        if (this.step > 0.0) {
            v = (double)Math.round(v / this.step) * this.step;
        }
        double oldValue = this.value;
        this.value = this.clamp(v);
        if (oldValue != this.value) {
            this.notifyChange();
        }
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public double getStep() {
        return this.step;
    }

    public double getPercent() {
        if (this.max == this.min) {
            return 0.0;
        }
        return (this.value - this.min) / (this.max - this.min);
    }

    public void setFromPercent(double percent) {
        if (percent < 0.0) {
            percent = 0.0;
        }
        if (percent > 1.0) {
            percent = 1.0;
        }
        double oldValue = this.value;
        this.setValue(this.min + (this.max - this.min) * percent);
    }

    private double clamp(double v) {
        if (v < this.min) {
            return this.min;
        }
        if (v > this.max) {
            return this.max;
        }
        return v;
    }
}

