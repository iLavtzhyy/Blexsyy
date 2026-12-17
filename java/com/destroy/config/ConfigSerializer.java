/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.config;

import com.destroy.Client;
import com.destroy.config.ConfigPersistent;
import com.destroy.module.Module;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.ColorSetting;
import com.destroy.module.setting.IntSliderSetting;
import com.destroy.module.setting.ItemListSetting;
import com.destroy.module.setting.KeybindSetting;
import com.destroy.module.setting.ModeSetting;
import com.destroy.module.setting.Setting;
import com.destroy.module.setting.SliderSetting;
import com.destroy.util.Logger;
import java.util.Collection;
import org.json.JSONArray;
import org.json.JSONObject;

final class ConfigSerializer {
    private static final int FORMAT_VERSION = 1;

    private ConfigSerializer() {
    }

    static JSONObject toJson() {
        JSONObject root = new JSONObject();
        root.put("version", 1);
        JSONArray modules = new JSONArray();
        for (Module m : Client.getInstance().getModuleManager().getModules()) {
            modules.put(ConfigSerializer.moduleToJson(m));
        }
        root.put("modules", modules);
        return root;
    }

    private static JSONObject moduleToJson(Module m) {
        JSONObject jm = new JSONObject();
        jm.put("name", m.getName());
        jm.put("enabled", m.isEnabled());
        jm.put("keyBind", m.getKeyBind());
        jm.put("cardOpen", m.isCardOpen());
        JSONObject settings = new JSONObject();
        for (Setting s : m.getSettings()) {
            Object value = ConfigSerializer.settingToValue(s);
            if (value == null) continue;
            settings.put(s.getName(), value);
        }
        jm.put("settings", settings);
        if (m instanceof ConfigPersistent) {
            try {
                JSONObject extra = new JSONObject();
                ((ConfigPersistent)((Object)m)).writeExtra(extra);
                if (extra.length() > 0) {
                    jm.put("extra", extra);
                }
            }
            catch (Throwable t) {
                Logger.warn("[Config] no pude guardar el estado extra de '" + m.getName() + "': " + t);
            }
        }
        return jm;
    }

    private static Object settingToValue(Setting s) {
        if (s instanceof BooleanSetting) {
            return ((BooleanSetting)s).isEnabled();
        }
        if (s instanceof SliderSetting) {
            return ((SliderSetting)s).getValue();
        }
        if (s instanceof IntSliderSetting) {
            return ((IntSliderSetting)s).getValue();
        }
        if (s instanceof ModeSetting) {
            return ((ModeSetting)s).getMode();
        }
        if (s instanceof KeybindSetting) {
            return ((KeybindSetting)s).getKey();
        }
        if (s instanceof ColorSetting) {
            ColorSetting c = (ColorSetting)s;
            JSONObject color = new JSONObject();
            color.put("r", c.getR());
            color.put("g", c.getG());
            color.put("b", c.getB());
            return color;
        }
        if (s instanceof ItemListSetting) {
            return new JSONArray((Collection<?>)((ItemListSetting)s).getSelected());
        }
        return null;
    }

    static void applyJson(JSONObject root) {
        JSONArray modules = root.optJSONArray("modules");
        if (modules == null) {
            return;
        }
        for (int i = 0; i < modules.length(); ++i) {
            try {
                ConfigSerializer.applyModule(modules.optJSONObject(i));
                continue;
            }
            catch (Throwable t) {
                Logger.warn("[Config] entrada de modulo invalida en la posicion " + i + ": " + t);
            }
        }
    }

    private static void applyModule(JSONObject jm) {
        JSONObject extra;
        JSONObject settings;
        if (jm == null) {
            return;
        }
        String name = jm.optString("name", null);
        if (name == null || name.isEmpty()) {
            return;
        }
        Module m = Client.getInstance().getModuleManager().getModule(name);
        if (m == null) {
            return;
        }
        boolean wantEnabled = jm.optBoolean("enabled", m.isEnabled());
        if (wantEnabled != m.isEnabled()) {
            if (wantEnabled) {
                m.enable();
            } else {
                m.disable();
            }
        }
        if (jm.has("keyBind")) {
            try {
                m.setKeyBind(jm.getInt("keyBind"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        if (jm.has("cardOpen")) {
            try {
                m.setCardOpen(jm.getBoolean("cardOpen"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        if ((settings = jm.optJSONObject("settings")) != null) {
            for (Setting s : m.getSettings()) {
                if (!settings.has(s.getName())) continue;
                try {
                    ConfigSerializer.applySetting(s, settings.get(s.getName()));
                }
                catch (Throwable t) {
                    Logger.warn("[Config] setting invalido '" + m.getName() + "." + s.getName() + "': " + t);
                }
            }
        }
        if (m instanceof ConfigPersistent && (extra = jm.optJSONObject("extra")) != null) {
            try {
                ((ConfigPersistent)((Object)m)).readExtra(extra);
            }
            catch (Throwable t) {
                Logger.warn("[Config] estado extra invalido en '" + m.getName() + "': " + t);
            }
        }
    }

    private static void applySetting(Setting s, Object value) {
        if (s instanceof BooleanSetting && value instanceof Boolean) {
            ((BooleanSetting)s).setEnabled((Boolean)value);
        } else if (s instanceof SliderSetting && value instanceof Number) {
            ((SliderSetting)s).setValue(((Number)value).doubleValue());
        } else if (s instanceof IntSliderSetting && value instanceof Number) {
            ((IntSliderSetting)s).setValue(((Number)value).intValue());
        } else if (s instanceof ModeSetting && value instanceof String) {
            ((ModeSetting)s).setMode((String)value);
        } else if (s instanceof KeybindSetting && value instanceof Number) {
            ((KeybindSetting)s).setKey(((Number)value).intValue());
        } else if (s instanceof ColorSetting && value instanceof JSONObject) {
            JSONObject c = (JSONObject)value;
            ((ColorSetting)s).setRGB(c.optInt("r", 0), c.optInt("g", 0), c.optInt("b", 0));
        } else if (s instanceof ItemListSetting && value instanceof JSONArray) {
            ItemListSetting il = (ItemListSetting)s;
            JSONArray arr = (JSONArray)value;
            il.getSelected().clear();
            for (int i = 0; i < arr.length(); ++i) {
                Object v = arr.opt(i);
                if (v == null) continue;
                il.getSelected().add(v.toString());
            }
        }
    }
}

