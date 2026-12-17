/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.config;

import com.destroy.config.AutoLoadState;
import com.destroy.config.ConfigSerializer;
import com.destroy.config.ConfigStorage;
import com.destroy.util.Logger;
import java.io.File;
import java.util.Collections;
import java.util.List;
import org.json.JSONObject;

public final class ConfigManager {
    private ConfigManager() {
    }

    public static List<String> list() {
        try {
            return ConfigStorage.listNames();
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo listar: " + t);
            return Collections.emptyList();
        }
    }

    public static boolean exists(String name) {
        try {
            String n = ConfigStorage.sanitize(name);
            return !n.isEmpty() && ConfigStorage.exists(n);
        }
        catch (Throwable t) {
            return false;
        }
    }

    public static boolean save(String name) {
        try {
            String n = ConfigStorage.sanitize(name);
            if (n.isEmpty()) {
                return false;
            }
            JSONObject json = ConfigSerializer.toJson();
            boolean ok = ConfigStorage.writeText(n, json.toString(2));
            if (ok) {
                AutoLoadState.setActiveConfig(n);
                Logger.info("[Config] guardado '" + n + "'");
            }
            return ok;
        }
        catch (Throwable t) {
            Logger.error("[Config] fallo al guardar '" + name + "'", t);
            return false;
        }
    }

    public static boolean load(String name) {
        try {
            String n = ConfigStorage.sanitize(name);
            if (n.isEmpty()) {
                return false;
            }
            String text = ConfigStorage.readText(n);
            if (text == null) {
                return false;
            }
            JSONObject json = new JSONObject(text);
            ConfigSerializer.applyJson(json);
            AutoLoadState.setActiveConfig(n);
            Logger.info("[Config] cargado '" + n + "'");
            return true;
        }
        catch (Throwable t) {
            Logger.error("[Config] fallo al cargar '" + name + "' (archivo corrupto?)", t);
            return false;
        }
    }

    public static boolean delete(String name) {
        try {
            String n = ConfigStorage.sanitize(name);
            if (n.isEmpty()) {
                return false;
            }
            boolean ok = ConfigStorage.delete(n);
            if (ok && n.equalsIgnoreCase(AutoLoadState.getActiveConfig())) {
                AutoLoadState.setActiveConfig("");
            }
            return ok;
        }
        catch (Throwable t) {
            Logger.error("[Config] fallo al borrar '" + name + "'", t);
            return false;
        }
    }

    public static boolean rename(String oldName, String newName) {
        try {
            String o = ConfigStorage.sanitize(oldName);
            String n = ConfigStorage.sanitize(newName);
            if (o.isEmpty() || n.isEmpty() || o.equalsIgnoreCase(n)) {
                return false;
            }
            if (ConfigStorage.exists(n)) {
                return false;
            }
            boolean ok = ConfigStorage.rename(o, n);
            if (ok && o.equalsIgnoreCase(AutoLoadState.getActiveConfig())) {
                AutoLoadState.setActiveConfig(n);
            }
            return ok;
        }
        catch (Throwable t) {
            Logger.error("[Config] fallo al renombrar '" + oldName + "' -> '" + newName + "'", t);
            return false;
        }
    }

    public static boolean openFolder() {
        try {
            File dir = ConfigStorage.dir();
            if (dir == null) {
                return false;
            }
            if (!dir.isDirectory() && !dir.mkdirs()) {
                Logger.warn("[Config] no pude crear la carpeta para abrirla: " + dir);
                return false;
            }
            new ProcessBuilder("explorer.exe", dir.getAbsolutePath()).start();
            Logger.info("[Config] abriendo " + dir.getAbsolutePath());
            return true;
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo abrir la carpeta: " + t);
            return false;
        }
    }

    public static String getActiveConfig() {
        try {
            return AutoLoadState.getActiveConfig();
        }
        catch (Throwable t) {
            return "";
        }
    }

    public static boolean isAutoLoadEnabled() {
        try {
            return AutoLoadState.isEnabled();
        }
        catch (Throwable t) {
            return false;
        }
    }

    public static void setAutoLoadEnabled(boolean on) {
        try {
            AutoLoadState.setEnabled(on);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void autoLoadOnStartup() {
        try {
            if (!ConfigManager.isAutoLoadEnabled()) {
                return;
            }
            String active = ConfigManager.getActiveConfig();
            if (active == null || active.isEmpty() || !ConfigManager.exists(active)) {
                return;
            }
            boolean ok = ConfigManager.load(active);
            Logger.info("[Config] Auto Load " + (ok ? "OK -> '" + active + "'" : "fallo, arrancando con los valores por defecto"));
        }
        catch (Throwable t) {
            Logger.error("[Config] Auto Load fallo (no critico, el cliente sigue arrancando)", t);
        }
    }
}

