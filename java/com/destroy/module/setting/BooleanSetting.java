/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;

public class BooleanSetting
extends Setting {
    private boolean value;

    public BooleanSetting(String name, boolean defaultValue) {
        super(name);
        this.value = defaultValue;
    }

    public boolean isEnabled() {
        return this.value;
    }

    public void setEnabled(boolean value) {
        boolean oldValue = this.value;
        this.value = value;
        if (oldValue != this.value) {
            this.notifyChange();
        }
    }

    public void toggle() {
        this.value = !this.value;
        this.notifyChange();
    }
}

