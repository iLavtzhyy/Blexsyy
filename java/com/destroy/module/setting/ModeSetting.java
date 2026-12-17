/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;
import java.util.Arrays;
import java.util.List;

public class ModeSetting
extends Setting {
    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String ... modes) {
        super(name);
        this.modes = Arrays.asList(modes);
        int i = this.modes.indexOf(defaultMode);
        this.index = i < 0 ? 0 : i;
    }

    public String getMode() {
        return this.modes.get(this.index);
    }

    public boolean is(String mode) {
        return this.getMode().equalsIgnoreCase(mode);
    }

    public void cycle() {
        this.index = (this.index + 1) % this.modes.size();
        this.notifyChange();
    }

    public void setMode(String mode) {
        int oldIndex = this.index;
        for (int i = 0; i < this.modes.size(); ++i) {
            if (!this.modes.get(i).equalsIgnoreCase(mode)) continue;
            this.index = i;
            break;
        }
        if (oldIndex != this.index) {
            this.notifyChange();
        }
    }

    public List<String> getModes() {
        return this.modes;
    }

    public int getIndex() {
        return this.index;
    }
}

