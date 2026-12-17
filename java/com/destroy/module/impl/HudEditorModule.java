/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.gui.HudEditor;
import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.util.Logger;

public class HudEditorModule
extends Module {
    public HudEditorModule() {
        super("HUD Editor", ModuleCategory.RENDER);
    }

    @Override
    protected void onEnable() {
        HudEditor.open();
        Logger.info("[HudEditor] ON");
    }

    @Override
    protected void onDisable() {
        HudEditor.close();
        Logger.info("[HudEditor] OFF");
    }

    @Override
    public void onUpdate() {
        if (!HudEditor.isOpen()) {
            this.disable();
        }
    }
}

