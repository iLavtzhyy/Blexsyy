/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.event;

import com.destroy.gui.ClickGui;
import java.lang.reflect.Method;

public class KeyInputHandler {
    private static final int KEY_INSERT = 210;
    private static boolean insertPressed = false;

    public void onClientTick(Object event) {
        try {
            this.checkInsertKey();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void checkInsertKey() {
        try {
            Class<?> keyboardClass = Class.forName("org.lwjgl.input.Keyboard");
            Method isKeyDown = keyboardClass.getMethod("isKeyDown", Integer.TYPE);
            boolean isDown = (Boolean)isKeyDown.invoke(null, 210);
            if (isDown && !insertPressed) {
                insertPressed = true;
                this.onInsertPressed();
            } else if (!isDown) {
                insertPressed = false;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void onInsertPressed() {
        try {
            ClickGui.open();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}

