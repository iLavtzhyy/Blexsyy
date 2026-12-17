/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl;

import com.destroy.module.Module;
import com.destroy.module.ModuleCategory;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.ColorSetting;
import com.destroy.module.setting.ModeSetting;
import com.destroy.module.setting.SliderSetting;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;

public class InterfaceModule
extends Module {
    public static InterfaceModule INSTANCE;
    private final ModeSetting style = new ModeSetting("Estilo", "Default", "Classic", "Default", "Test2");
    public static final int STYLE_CLASSIC = 0;
    public static final int STYLE_DEFAULT = 1;
    public static final int STYLE_TEST2 = 2;
    private final BooleanSetting smoke = new BooleanSetting("Smoke", true);
    private final BooleanSetting animations = new BooleanSetting("Animaciones", true);
    private final SliderSetting blur = new SliderSetting("Blur", 60.0, 0.0, 100.0, 5.0);
    private final ColorSetting accent = new ColorSetting("Accent", 255, 47, 158);
    private static final File CFG;

    @Override
    public boolean isAlwaysOn() {
        return true;
    }

    public InterfaceModule() {
        super("Interface", ModuleCategory.MISC);
        INSTANCE = this;
        this.registerSetting(this.style);
        this.registerSetting(this.smoke);
        this.registerSetting(this.animations);
        this.registerSetting(this.blur);
        this.registerSetting(this.accent);
        this.load();
    }

    public static boolean useDestroy() {
        return INSTANCE == null || !InterfaceModule.INSTANCE.style.is("Classic");
    }

    public static int styleIndex() {
        return INSTANCE == null ? 1 : InterfaceModule.INSTANCE.style.getIndex();
    }

    public static boolean smoke() {
        return INSTANCE == null || InterfaceModule.INSTANCE.smoke.isEnabled();
    }

    public static boolean anims() {
        return INSTANCE != null && InterfaceModule.INSTANCE.animations.isEnabled();
    }

    public static float blur() {
        return INSTANCE == null ? 0.6f : InterfaceModule.INSTANCE.blur.getValueFloat() / 100.0f;
    }

    public static int accentColor() {
        if (INSTANCE == null) {
            return -7629832;
        }
        return InterfaceModule.INSTANCE.accent.getRGB();
    }

    public static void setAccent(int r, int g, int b) {
        if (INSTANCE == null) {
            return;
        }
        InterfaceModule.INSTANCE.accent.setRGB(r, g, b);
    }

    public void save() {
        try (PrintWriter w = new PrintWriter(new FileWriter(CFG));){
            w.println("style=" + this.style.getMode());
            w.println("accent=" + this.accent.getR() + "," + this.accent.getG() + "," + this.accent.getB());
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void load() {
        try {
            if (!CFG.exists()) {
                return;
            }
            try (BufferedReader r = new BufferedReader(new FileReader(CFG));){
                String l;
                while ((l = r.readLine()) != null) {
                    String[] p;
                    int i = l.indexOf(61);
                    if (i < 0) continue;
                    String k = l.substring(0, i).trim();
                    String v = l.substring(i + 1).trim();
                    if (k.equals("style")) {
                        if (v.equals("Test") || v.equals("Old") || v.equals("Destroy")) {
                            v = "Default";
                        }
                        this.style.setMode(v);
                        continue;
                    }
                    if (!k.equals("accent") || (p = v.split(",")).length != 3) continue;
                    this.accent.setRGB(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()));
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        CFG = new File(System.getProperty("user.home") + File.separator + "Documents" + File.separator + "Destroy" + File.separator + "Destroy client" + File.separator + "logs" + File.separator + "interface.cfg");
    }
}

