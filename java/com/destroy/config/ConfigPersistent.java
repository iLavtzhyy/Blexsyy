/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.config;

import org.json.JSONObject;

public interface ConfigPersistent {
    public void writeExtra(JSONObject var1);

    public void readExtra(JSONObject var1);
}

