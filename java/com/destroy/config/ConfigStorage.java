/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.config;

import com.destroy.util.Logger;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class ConfigStorage {
    private static final String EXT = ".json";
    private static final File DIR = new File(System.getProperty("user.home") + File.separator + "Documents" + File.separator + "Destroy" + File.separator + "Destroy client" + File.separator + "configs");

    private ConfigStorage() {
    }

    static File dir() {
        try {
            if (!DIR.exists()) {
                DIR.mkdirs();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return DIR;
    }

    private static File fileFor(String name) {
        return new File(ConfigStorage.dir(), name + EXT);
    }

    static List<String> listNames() {
        ArrayList<String> names = new ArrayList<String>();
        try {
            File[] files = ConfigStorage.dir().listFiles((d, n) -> n.toLowerCase(Locale.ROOT).endsWith(EXT));
            if (files != null) {
                for (File f : files) {
                    String n2 = f.getName();
                    names.add(n2.substring(0, n2.length() - EXT.length()));
                }
            }
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo listar la carpeta de configs: " + t);
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    static boolean exists(String name) {
        return ConfigStorage.fileFor(name).isFile();
    }

    static boolean writeText(String name, String content) {
        try {
            ConfigStorage.dir();
            try (OutputStreamWriter w = new OutputStreamWriter((OutputStream)new FileOutputStream(ConfigStorage.fileFor(name)), StandardCharsets.UTF_8);){
                w.write(content);
            }
            return true;
        }
        catch (Throwable t) {
            Logger.error("[Config] no se pudo escribir '" + name + "'", t);
            return false;
        }
    }

    static String readText(String name) {
        File f = ConfigStorage.fileFor(name);
        if (!f.isFile()) {
            return null;
        }
        try {
            byte[] bytes = Files.readAllBytes(f.toPath());
            return new String(bytes, StandardCharsets.UTF_8);
        }
        catch (Throwable t) {
            Logger.error("[Config] no se pudo leer '" + name + "'", t);
            return null;
        }
    }

    static boolean delete(String name) {
        try {
            File f = ConfigStorage.fileFor(name);
            return !f.exists() || f.delete();
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo borrar '" + name + "': " + t);
            return false;
        }
    }

    static boolean rename(String oldName, String newName) {
        try {
            File src = ConfigStorage.fileFor(oldName);
            File dst = ConfigStorage.fileFor(newName);
            if (!src.isFile() || dst.exists()) {
                return false;
            }
            return src.renameTo(dst);
        }
        catch (Throwable t) {
            Logger.warn("[Config] no se pudo renombrar '" + oldName + "' -> '" + newName + "': " + t);
            return false;
        }
    }

    static String sanitize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().replaceAll("[\\\\/:*?\"<>|]", "");
        if (s.length() > 48) {
            s = s.substring(0, 48);
        }
        return s;
    }
}

