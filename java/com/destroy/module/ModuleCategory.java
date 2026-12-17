/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    PLAYER("Player"),
    RENDER("Render"),
    UTILITY("Utility"),
    MISC("Misc"),
    MODS("Mods"),
    FARM("Farm");

    private final String displayName;

    private ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}

