/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.Module;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.ModeSetting;

public abstract class Setting {
    private final String name;
    private Module parentModule;
    private Setting parentSetting;
    private String[] parentValues;

    public Setting(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setParentModule(Module module) {
        this.parentModule = module;
    }

    public Setting visibleWhen(ModeSetting mode, String ... values) {
        this.parentSetting = mode;
        this.parentValues = values;
        return this;
    }

    public Setting visibleWhen(BooleanSetting flag) {
        this.parentSetting = flag;
        this.parentValues = null;
        return this;
    }

    public boolean isVisible() {
        if (this.parentSetting == null) {
            return true;
        }
        if (!this.parentSetting.isVisible()) {
            return false;
        }
        if (this.parentSetting instanceof ModeSetting) {
            if (this.parentValues == null || this.parentValues.length == 0) {
                return true;
            }
            String current = ((ModeSetting)this.parentSetting).getMode();
            for (String v : this.parentValues) {
                if (v == null || !v.equalsIgnoreCase(current)) continue;
                return true;
            }
            return false;
        }
        if (this.parentSetting instanceof BooleanSetting) {
            return ((BooleanSetting)this.parentSetting).isEnabled();
        }
        return true;
    }

    protected void notifyChange() {
        if (this.parentModule != null) {
            this.parentModule.onSettingChange();
        }
    }
}

