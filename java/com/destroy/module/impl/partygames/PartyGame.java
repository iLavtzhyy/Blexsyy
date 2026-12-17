/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl.partygames;

public enum PartyGame {
    NONE(""),
    BLOCK_PARTY("Fiesta de Bloques"),
    FLOOR_PAINT("Suelo Colorido"),
    COLOR_WALL("ColorWall"),
    PUZZLE("Puzzle"),
    COOKIE("Cookie"),
    CHAIRS("AutoCart"),
    QUAKE("SnowGun"),
    SNOW_WAR("SnowGun"),
    GLASS_BRIDGE("GlassBridge"),
    SHEEP("SheepShear"),
    CHICKENS("ChickenShot"),
    FREE_FALL("FreeFall"),
    MINEFIELD("MineBlink");

    private final String shortName;

    private PartyGame(String shortName) {
        this.shortName = shortName;
    }

    public String shortName() {
        return this.shortName;
    }
}

