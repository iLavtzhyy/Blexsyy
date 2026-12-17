/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.util;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Logger {
    private static PrintWriter fileWriter;
    private static final SimpleDateFormat DATE_FORMAT;
    private static boolean INITIALIZED;

    public static void init() {
        if (INITIALIZED) {
            return;
        }
        try {
            String minecraftDir = System.getProperty("user.dir");
            File logsDir = new File(minecraftDir, "logs");
            if (!logsDir.exists()) {
                logsDir.mkdirs();
            }
            File logFile = new File(logsDir, "destroy.log");
            fileWriter = new PrintWriter(new FileWriter(logFile, true), true);
            INITIALIZED = true;
            String sessionTimestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            fileWriter.println("\n========================================");
            fileWriter.println("[" + sessionTimestamp + "] [Destroy] New session started");
            fileWriter.println("[" + DATE_FORMAT.format(new Date()) + "] [Destroy] Minecraft dir: " + minecraftDir);
            fileWriter.println("[" + DATE_FORMAT.format(new Date()) + "] [Destroy] Log file: " + logFile.getAbsolutePath());
            fileWriter.println("========================================");
            fileWriter.flush();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String formatMessage(String level, String message) {
        return "[" + DATE_FORMAT.format(new Date()) + "] [" + level + "] [Destroy] " + message;
    }

    public static void info(String message) {
        String formatted = Logger.formatMessage("INFO", message);
        if (INITIALIZED && fileWriter != null) {
            try {
                fileWriter.println(formatted);
                fileWriter.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        System.out.println(formatted);
    }

    public static void warn(String message) {
        String formatted = Logger.formatMessage("WARN", message);
        if (INITIALIZED && fileWriter != null) {
            try {
                fileWriter.println(formatted);
                fileWriter.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        System.out.println(formatted);
    }

    public static void error(String message) {
        String formatted = Logger.formatMessage("ERROR", message);
        if (INITIALIZED && fileWriter != null) {
            try {
                fileWriter.println(formatted);
                fileWriter.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        System.err.println(formatted);
    }

    public static void error(String message, Throwable throwable) {
        Logger.error(message);
        if (throwable != null && INITIALIZED && fileWriter != null) {
            try {
                throwable.printStackTrace(fileWriter);
                fileWriter.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        if (throwable != null) {
            throwable.printStackTrace();
        }
    }

    public static void close() {
        if (fileWriter != null) {
            try {
                fileWriter.println("========================================");
                fileWriter.println("[" + DATE_FORMAT.format(new Date()) + "] [Destroy] Logger closing");
                fileWriter.println("========================================");
                fileWriter.close();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    static {
        DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");
        INITIALIZED = false;
    }
}

