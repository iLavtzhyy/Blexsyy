/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module;

import com.destroy.Client;
import com.destroy.gui.Toasts;
import com.destroy.module.ModuleCategory;
import com.destroy.module.setting.Setting;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private final String name;
    private final ModuleCategory category;
    private volatile boolean enabled = false;
    private int keyBind = 0;
    private final List<Setting> settings = new ArrayList<Setting>();
    private volatile boolean cardOpen = false;

    public Module(String name, ModuleCategory category) {
        this.name = name;
        this.category = category;
    }

    protected void registerSetting(Setting setting) {
        setting.setParentModule(this);
        this.settings.add(setting);
    }

    public List<Setting> getSettings() {
        return this.settings;
    }

    public Setting getSetting(String name) {
        for (Setting s : this.settings) {
            if (!s.getName().equalsIgnoreCase(name)) continue;
            return s;
        }
        return null;
    }

    public void enable() {
        if (this.enabled) {
            return;
        }
        this.enabled = true;
        Client.getInstance().getEventBus().register(this);
        this.onEnable();
        this.notifyToggle(true);
    }

    public void disable() {
        if (this.isAlwaysOn()) {
            return;
        }
        if (!this.enabled) {
            return;
        }
        this.enabled = false;
        Client.getInstance().getEventBus().unregister(this);
        this.onDisable();
        this.notifyToggle(false);
    }

    private void notifyToggle(boolean on) {
        try {
            Toasts.push(this.getName(), on);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public void toggle() {
        if (this.isAlwaysOn()) {
            return;
        }
        if (this.enabled) {
            this.disable();
        } else {
            this.enable();
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onUpdate() {
    }

    public void onSettingChange() {
    }

    public boolean isMomentary() {
        return false;
    }

    public String getDisplaySuffix() {
        return "";
    }

    public boolean worksInContainerGui() {
        return false;
    }

    public String getName() {
        return this.name;
    }

    public ModuleCategory getCategory() {
        return this.category;
    }

    public boolean isAlwaysOn() {
        return false;
    }

    public boolean showInArrayList() {
        return true;
    }

    public boolean isEnabled() {
        return this.isAlwaysOn() || this.enabled;
    }

    public int getKeyBind() {
        return this.keyBind;
    }

    public void setKeyBind(int keyBind) {
        this.keyBind = keyBind;
    }

    public boolean isCardOpen() {
        return this.cardOpen;
    }

    public void setCardOpen(boolean open) {
        this.cardOpen = open;
    }
}

