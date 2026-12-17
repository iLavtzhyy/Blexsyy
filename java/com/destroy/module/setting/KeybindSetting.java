/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.Setting;

public class KeybindSetting
extends Setting {
    private int key;

    public KeybindSetting(String name) {
        super(name);
        this.key = 0;
    }

    public KeybindSetting(String name, int defaultVk) {
        super(name);
        this.key = defaultVk;
    }

    public int getKey() {
        return this.key;
    }

    public void setKey(int key) {
        if (this.key != key) {
            this.key = key;
            this.notifyChange();
        }
    }

    public String getKeyName() {
        return KeybindSetting.keyName(this.key);
    }

    public static String keyName(int vk) {
        if (vk <= 0) {
            return "NONE";
        }
        switch (vk) {
            case 1: {
                return "MOUSE LEFT";
            }
            case 2: {
                return "MOUSE RIGHT";
            }
            case 4: {
                return "MOUSE MIDDLE";
            }
            case 5: {
                return "MOUSE 4";
            }
            case 6: {
                return "MOUSE 5";
            }
        }
        if (vk >= 65 && vk <= 90) {
            return String.valueOf((char)vk);
        }
        if (vk >= 48 && vk <= 57) {
            return String.valueOf((char)vk);
        }
        switch (vk) {
            case 112: {
                return "F1";
            }
            case 113: {
                return "F2";
            }
            case 114: {
                return "F3";
            }
            case 115: {
                return "F4";
            }
            case 116: {
                return "F5";
            }
            case 117: {
                return "F6";
            }
            case 118: {
                return "F7";
            }
            case 119: {
                return "F8";
            }
            case 120: {
                return "F9";
            }
            case 121: {
                return "F10";
            }
            case 122: {
                return "F11";
            }
            case 123: {
                return "F12";
            }
            case 32: {
                return "SPACE";
            }
            case 9: {
                return "TAB";
            }
            case 13: {
                return "ENTER";
            }
            case 8: {
                return "BACKSPACE";
            }
            case 27: {
                return "ESCAPE";
            }
            case 20: {
                return "CAPSLOCK";
            }
            case 160: {
                return "LSHIFT";
            }
            case 161: {
                return "RSHIFT";
            }
            case 162: {
                return "LCONTROL";
            }
            case 163: {
                return "RCONTROL";
            }
            case 164: {
                return "LALT";
            }
            case 165: {
                return "RALT";
            }
            case 18: {
                return "ALT";
            }
            case 192: {
                return "`";
            }
            case 37: {
                return "LEFT";
            }
            case 38: {
                return "UP";
            }
            case 39: {
                return "RIGHT";
            }
            case 40: {
                return "DOWN";
            }
            case 45: {
                return "INSERT";
            }
            case 46: {
                return "DELETE";
            }
            case 36: {
                return "HOME";
            }
            case 35: {
                return "END";
            }
            case 33: {
                return "PAGEUP";
            }
            case 34: {
                return "PAGEDOWN";
            }
        }
        return "K" + vk;
    }
}

