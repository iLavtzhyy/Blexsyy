/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;

public class ColorsModule
extends Module {
    public static ColorsModule INSTANCE;
    public static final int[] PALETTE;

    public ColorsModule() {
        super("Colors", ModuleCategory.MISC);
        INSTANCE = this;
    }

    static {
        PALETTE = new int[]{-1, -50618, -29670, -8161, -12976278, -14688001, -12948481, -4241153};
    }
}

