/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module;

public interface PresetHolder {
    public int slotCount();

    public int getActivePreset();

    public void setActivePreset(int var1);

    public void guiSave();

    public Object getPresetStack(int var1, int var2);

    public String stackName(Object var1);

    public void clearPreset(int var1);
}

