/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.config;

import com.destroy.config.ConfigStorage;
import com.destroy.util.Logger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

final class AutoLoadState {
    private static final String FILE_NAME = "_autoload.cfg";
    private static volatile boolean enabled = false;
    private static volatile String activeConfig = "";
    private static volatile boolean loaded = false;

    private AutoLoadState() {
    }

    private static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        File f = new File(ConfigStorage.dir(), FILE_NAME);
        if (!f.isFile()) {
            return;
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader((InputStream)new FileInputStream(f), StandardCharsets.UTF_8));){
            String line;
            while ((line = r.readLine()) != null) {
                int i = line.indexOf(61);
                if (i < 0) continue;
                String k = line.substring(0, i).trim();
                String v = line.substring(i + 1).trim();
                if (k.equals("autoLoad")) {
                    enabled = Boolean.parseBoolean(v);
                    continue;
                }
                if (!k.equals("active")) continue;
                activeConfig = v;
            }
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo leer el estado de Auto Load: " + t);
        }
    }

    static boolean isEnabled() {
        AutoLoadState.ensureLoaded();
        return enabled;
    }

    static String getActiveConfig() {
        AutoLoadState.ensureLoaded();
        return activeConfig;
    }

    static void setEnabled(boolean on) {
        AutoLoadState.ensureLoaded();
        enabled = on;
        AutoLoadState.persist();
    }

    static void setActiveConfig(String name) {
        AutoLoadState.ensureLoaded();
        activeConfig = name == null ? "" : name;
        AutoLoadState.persist();
    }

    private static synchronized void persist() {
        File f = new File(ConfigStorage.dir(), FILE_NAME);
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter((OutputStream)new FileOutputStream(f), StandardCharsets.UTF_8));){
            w.println("autoLoad=" + enabled);
            w.println("active=" + activeConfig);
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo guardar el estado de Auto Load: " + t);
        }
    }
}

