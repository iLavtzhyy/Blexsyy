/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.event.impl;

import com.destroy.event.Event;

public class Render2DEvent
extends Event {
    private final float partialTicks;
    private final int screenWidth;
    private final int screenHeight;

    public Render2DEvent(float partialTicks, int screenWidth, int screenHeight) {
        this.partialTicks = partialTicks;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public int getScreenWidth() {
        return this.screenWidth;
    }

    public int getScreenHeight() {
        return this.screenHeight;
    }
}

