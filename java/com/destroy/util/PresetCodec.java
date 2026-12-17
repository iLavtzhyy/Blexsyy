/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.util;

import com.destroy.util.StackCodec;
import org.json.JSONArray;
import org.json.JSONObject;

public final class PresetCodec {
    private PresetCodec() {
    }

    public static JSONArray write(Object[][] presets, int slots) {
        JSONArray all = new JSONArray();
        for (int p = 0; p < presets.length; ++p) {
            JSONArray one = new JSONArray();
            for (int s = 0; s < slots && s < presets[p].length; ++s) {
                String enc = StackCodec.encode(presets[p][s]);
                one.put(enc == null ? JSONObject.NULL : enc);
            }
            all.put(one);
        }
        return all;
    }

    public static int read(JSONArray all, Object[][] presets, int slots) {
        if (all == null) {
            return 0;
        }
        int restored = 0;
        for (int p = 0; p < presets.length; ++p) {
            for (int s = 0; s < presets[p].length; ++s) {
                presets[p][s] = null;
            }
            JSONArray one = all.optJSONArray(p);
            if (one == null) continue;
            for (int s = 0; s < slots && s < presets[p].length && s < one.length(); ++s) {
                Object stack;
                String enc = one.optString(s, null);
                if (enc == null || enc.isEmpty() || "null".equals(enc) || (stack = StackCodec.decode(enc)) == null) continue;
                presets[p][s] = stack;
                ++restored;
            }
        }
        return restored;
    }
}

