/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;
import java.util.LinkedHashSet;
import java.util.Set;

public class ItemListSetting
extends Setting {
    private final Set<String> selected = new LinkedHashSet<String>();

    public ItemListSetting(String name) {
        super(name);
    }

    public boolean contains(String regName) {
        return regName != null && this.selected.contains(regName);
    }

    public void toggle(String regName) {
        if (regName == null) {
            return;
        }
        if (!this.selected.remove(regName)) {
            this.selected.add(regName);
        }
    }

    public void set(String regName, boolean on) {
        if (regName == null) {
            return;
        }
        if (on) {
            this.selected.add(regName);
        } else {
            this.selected.remove(regName);
        }
    }

    public boolean isEmpty() {
        return this.selected.isEmpty();
    }

    public int size() {
        return this.selected.size();
    }

    public Set<String> getSelected() {
        return this.selected;
    }
}

