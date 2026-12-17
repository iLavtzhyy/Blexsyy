/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.util;

import org.json.JSONObject;

public final class BodyProfile {
    private static final int MIN_VISIBLE_SIZE = 2;
    private static final float MAX_DROOP = 40.0f;
    private int size = 75;
    private int separation = 0;
    private int height = 0;
    private int depth = 0;
    private int rotation = 0;
    private boolean dualPhysics = false;

    public BodyProfile() {
    }

    public BodyProfile(BodyProfile other) {
        this.copyFrom(other);
    }

    public void copyFrom(BodyProfile o) {
        if (o == null) {
            return;
        }
        this.size = o.size;
        this.separation = o.separation;
        this.height = o.height;
        this.depth = o.depth;
        this.rotation = o.rotation;
        this.dualPhysics = o.dualPhysics;
    }

    public int size() {
        return this.size;
    }

    public void size(int v) {
        this.size = BodyProfile.clamp(v, 0, 100);
    }

    public int separation() {
        return this.separation;
    }

    public void separation(int v) {
        this.separation = BodyProfile.clamp(v, -10, 10);
    }

    public int height() {
        return this.height;
    }

    public void height(int v) {
        this.height = BodyProfile.clamp(v, -10, 10);
    }

    public int depth() {
        return this.depth;
    }

    public void depth(int v) {
        this.depth = BodyProfile.clamp(v, -10, 0);
    }

    public int rotation() {
        return this.rotation;
    }

    public void rotation(int v) {
        this.rotation = BodyProfile.clamp(v, 0, 10);
    }

    public boolean dualPhysics() {
        return this.dualPhysics;
    }

    public void dualPhysics(boolean v) {
        this.dualPhysics = v;
    }

    public boolean visible() {
        return this.size >= 2;
    }

    public float sizeFactor() {
        return (float)this.size / 100.0f;
    }

    public float separationPixels() {
        return (float)this.separation / 10.0f;
    }

    public float heightPixels() {
        return (float)this.height / 10.0f;
    }

    public float depthPixels() {
        return 1.0f - this.sizeFactor() - (float)this.depth / 10.0f * 0.68f;
    }

    public float droopDegrees() {
        return 40.0f * this.sizeFactor();
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        o.put("size", this.size);
        o.put("separation", this.separation);
        o.put("height", this.height);
        o.put("depth", this.depth);
        o.put("rotation", this.rotation);
        o.put("dual", this.dualPhysics);
        return o;
    }

    public static BodyProfile fromJson(JSONObject o) {
        BodyProfile p = new BodyProfile();
        if (o == null) {
            return p;
        }
        p.size(o.optInt("size", p.size));
        p.separation(o.optInt("separation", p.separation));
        p.height(o.optInt("height", p.height));
        p.depth(o.optInt("depth", p.depth));
        p.rotation(o.optInt("rotation", p.rotation));
        p.dualPhysics(o.optBoolean("dual", p.dualPhysics));
        return p;
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : (v > max ? max : v);
    }
}

