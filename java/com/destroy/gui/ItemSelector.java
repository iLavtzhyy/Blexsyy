/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.gui;

import com.destroy.gui.ClickGui;
import com.destroy.mapping.Mappings;
import com.destroy.module.setting.ItemListSetting;
import com.destroy.module.setting.OptionListSetting;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ItemSelector {
    private static final int X = 130;
    private static final int Y = 24;
    private static final int W = 214;
    private static final int H = 204;
    private static final int SEARCH_H = 16;
    private static final int ROW_H = 18;
    private static final int COL_BG = -267250663;
    private static final int COL_BAR = -14800328;
    private static final int COL_ROW = -15460837;
    private static final int COL_ROWH = -14273985;
    private static final int COL_BOX = -15987182;
    private static final int COL_ON = -12941569;
    private static final int COL_TEXT = -1;
    private static final int COL_SUB = -4669236;
    private static ItemListSetting setting = null;
    private static String search = "";
    private static int scroll = 0;
    private static List<Entry> allItems = null;
    private static List<Entry> filtered = new ArrayList<Entry>();
    private static final Map<OptionListSetting, List<Entry>> optionEntries = new IdentityHashMap<OptionListSetting, List<Entry>>();
    private static boolean itemRenderInit = false;
    private static Object renderItem;
    private static Method mRenderItemGui;
    private static Method mEnableGuiLight;
    private static Method mDisableGuiLight;
    private static Method mGlColor4f;
    private static Method mGetDWheel;
    private static Method mGsmColor;
    private static Method mPushMatrix;
    private static Method mPopMatrix;
    private static Method mTranslatef;
    private static Method mScalef;
    private static final int CATALOG_MAX = 64;
    private static final List<Entry> catalog;
    private static volatile ItemListSetting catalogTarget;

    private static List<Entry> entriesFor(ItemListSetting s) {
        if (s instanceof OptionListSetting) {
            OptionListSetting os = (OptionListSetting)s;
            List<Entry> list = optionEntries.get(os);
            if (list == null) {
                list = new ArrayList<Entry>();
                for (String o : os.getOptions()) {
                    list.add(new Entry(null, o, o));
                }
                optionEntries.put(os, list);
            }
            return list;
        }
        ItemSelector.ensureItems();
        return allItems;
    }

    public static boolean isOpen() {
        return setting != null;
    }

    public static void open(ItemListSetting s) {
        setting = s;
        search = "";
        scroll = 0;
        ItemSelector.refilter();
    }

    public static void close() {
        setting = null;
    }

    public static void render(int mouseX, int mouseY) {
        if (setting == null) {
            return;
        }
        try {
            ClickGui.drawRect(130, 24, 344, 228, -267250663);
            ClickGui.drawRect(130, 24, 344, 40, -14800328);
            String shown = search.isEmpty() ? "\u00a77Buscar item..." : "\u00a7f" + search + "\u00a77_";
            ClickGui.drawString("\u00a7b\u2315 \u00a7r" + shown, 134, 28, -1);
            ClickGui.drawString("\u00a77[" + setting.size() + "]", 322, 28, -4669236);
            ItemSelector.pollScroll();
            int visible = 10;
            int maxScroll = Math.max(0, filtered.size() - visible);
            if (scroll > maxScroll) {
                scroll = maxScroll;
            }
            if (scroll < 0) {
                scroll = 0;
            }
            int rowY = 40;
            for (int i = scroll; i < filtered.size() && i < scroll + visible; ++i) {
                String n;
                Entry e = filtered.get(i);
                boolean hover = mouseX >= 130 && mouseX <= 344 && mouseY >= rowY && mouseY <= rowY + 18;
                ClickGui.drawRect(130, rowY, 344, rowY + 18, hover ? -14273985 : -15460837);
                if (e.stack != null) {
                    ItemSelector.drawIcon(e.stack, 132, rowY + 1);
                }
                if ((n = e.name).length() > 26) {
                    n = n.substring(0, 25) + "..";
                }
                ClickGui.drawString(n, 152, rowY + 5, -1);
                boolean on = setting.contains(e.reg);
                int bx = 328;
                int by = rowY + 3;
                ClickGui.drawRect(bx, by, bx + 12, by + 12, -15987182);
                if (on) {
                    ClickGui.drawRect(bx + 2, by + 2, bx + 10, by + 10, -12941569);
                }
                rowY += 18;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void onClick(int mouseX, int mouseY, int button) {
        if (setting == null) {
            return;
        }
        if (mouseX < 130 || mouseX > 344 || mouseY < 24 || mouseY > 228) {
            ItemSelector.close();
            return;
        }
        if (mouseY < 40) {
            return;
        }
        int visible = 10;
        int idx = scroll + (mouseY - 40) / 18;
        if (idx < 0 || idx >= filtered.size()) {
            return;
        }
        if (idx >= scroll + visible) {
            return;
        }
        Entry e = filtered.get(idx);
        setting.toggle(e.reg);
    }

    public static void onKey(char typedChar, int keyCode) {
        if (setting == null) {
            return;
        }
        if (keyCode == 1) {
            ItemSelector.close();
            return;
        }
        if (keyCode == 14) {
            if (!search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
            }
            scroll = 0;
            ItemSelector.refilter();
            return;
        }
        if (typedChar >= ' ' && typedChar != '\u007f') {
            search = search + typedChar;
            scroll = 0;
            ItemSelector.refilter();
        }
    }

    private static void pollScroll() {
        try {
            int dw;
            if (mGetDWheel == null) {
                Class<?> mouse = Class.forName("org.lwjgl.input.Mouse", true, MinecraftWrapper.getMinecraftClassLoader());
                mGetDWheel = mouse.getMethod("getDWheel", new Class[0]);
            }
            if ((dw = ((Integer)mGetDWheel.invoke(null, new Object[0])).intValue()) > 0) {
                --scroll;
            } else if (dw < 0) {
                ++scroll;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void refilter() {
        filtered = new ArrayList<Entry>();
        List<Entry> source = ItemSelector.entriesFor(setting);
        if (source == null) {
            return;
        }
        String q = search.toLowerCase(Locale.ROOT).trim();
        for (Entry e : source) {
            if (!q.isEmpty() && !e.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            filtered.add(e);
        }
    }

    public static void setCatalogTarget(ItemListSetting s) {
        catalogTarget = s;
    }

    public static int catalogFilter(String query) {
        catalog.clear();
        List<Entry> source = ItemSelector.entriesFor(catalogTarget);
        if (source == null) {
            return 0;
        }
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        int total = 0;
        for (Entry e : source) {
            if (!q.isEmpty() && !e.name.toLowerCase(Locale.ROOT).contains(q) && !e.reg.toLowerCase(Locale.ROOT).contains(q)) continue;
            ++total;
            if (catalog.size() >= 64) continue;
            catalog.add(e);
        }
        return total;
    }

    public static String catalogName(int i) {
        return i < 0 || i >= catalog.size() ? "" : ItemSelector.catalog.get((int)i).name;
    }

    public static String catalogReg(int i) {
        return i < 0 || i >= catalog.size() ? "" : ItemSelector.catalog.get((int)i).reg;
    }

    private static void ensureItems() {
        if (allItems != null) {
            return;
        }
        ArrayList<Entry> list = new ArrayList<Entry>();
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            Class<?> itemClass = Mappings.load("net.minecraft.item.Item", loader);
            Field regField = ReflectionHelper.findField(itemClass, "itemRegistry", "field_150901_e");
            Object registry = regField.get(null);
            Class<?> itemStackClass = Mappings.load("net.minecraft.item.ItemStack", loader);
            Constructor<?> stackCtor = itemStackClass.getConstructor(itemClass);
            Method getDisplayName = ReflectionHelper.findMethod(itemStackClass, new Class[0], "getDisplayName", "func_82833_r");
            Method getNameForObject = ReflectionHelper.findMethod(registry.getClass(), new Class[]{Object.class}, "getNameForObject", "func_177774_c");
            Method getIdFromItem = ReflectionHelper.findMethod(itemClass, new Class[]{itemClass}, "getIdFromItem", "func_150891_b");
            Method iterator = registry.getClass().getMethod("iterator", new Class[0]);
            Iterator it = (Iterator)iterator.invoke(registry, new Object[0]);
            ArrayList<Object[]> tmp = new ArrayList<Object[]>();
            while (it.hasNext()) {
                Object item = it.next();
                if (item == null) continue;
                try {
                    Object stack = stackCtor.newInstance(item);
                    String dn = (String)getDisplayName.invoke(stack, new Object[0]);
                    if (dn == null || dn.isEmpty()) continue;
                    Object resLoc = getNameForObject.invoke(registry, item);
                    String reg = resLoc == null ? dn : resLoc.toString();
                    int id = (Integer)getIdFromItem.invoke(null, item);
                    tmp.add(new Object[]{id, new Entry(stack, dn, reg)});
                }
                catch (Throwable stack) {}
            }
            tmp.sort((a, b) -> Integer.compare((Integer)a[0], (Integer)b[0]));
            for (Object[] o : tmp) {
                list.add((Entry)o[1]);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        allItems = list;
    }

    private static void ensureRenderInit() throws Exception {
        if (itemRenderInit) {
            return;
        }
        ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
        Object mc = MinecraftWrapper.getMC();
        Class<?> itemStackClass = Mappings.load("net.minecraft.item.ItemStack", loader);
        Method getRenderItem = ReflectionHelper.findMethod(mc.getClass(), new Class[0], "getRenderItem", "func_175599_af");
        renderItem = getRenderItem.invoke(mc, new Object[0]);
        mRenderItemGui = ReflectionHelper.findMethod(renderItem.getClass(), new Class[]{itemStackClass, Integer.TYPE, Integer.TYPE}, "renderItemAndEffectIntoGUI", "func_180450_b");
        Class<?> renderHelper = Mappings.load("net.minecraft.client.renderer.RenderHelper", loader);
        mEnableGuiLight = ReflectionHelper.findMethod(renderHelper, new Class[0], "enableGUIStandardItemLighting", "func_74519_b");
        mDisableGuiLight = ReflectionHelper.findMethod(renderHelper, new Class[0], "disableStandardItemLighting", "func_74518_a");
        Class<?> gl11 = Class.forName("org.lwjgl.opengl.GL11", true, loader);
        mGlColor4f = gl11.getMethod("glColor4f", Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
        mPushMatrix = gl11.getMethod("glPushMatrix", new Class[0]);
        mPopMatrix = gl11.getMethod("glPopMatrix", new Class[0]);
        mTranslatef = gl11.getMethod("glTranslatef", Float.TYPE, Float.TYPE, Float.TYPE);
        mScalef = gl11.getMethod("glScalef", Float.TYPE, Float.TYPE, Float.TYPE);
        try {
            Class<?> gsm = Mappings.load("net.minecraft.client.renderer.GlStateManager", MinecraftWrapper.getMinecraftClassLoader());
            mGsmColor = ReflectionHelper.findMethod(gsm, new Class[]{Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE}, "color", "func_179131_c");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        itemRenderInit = true;
    }

    private static void resetColor() throws Exception {
        mGlColor4f.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
        if (mGsmColor != null) {
            mGsmColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
        }
    }

    private static void drawIcon(Object stack, int x, int y) {
        try {
            ItemSelector.ensureRenderInit();
            mEnableGuiLight.invoke(null, new Object[0]);
            mRenderItemGui.invoke(renderItem, stack, x, y);
            mDisableGuiLight.invoke(null, new Object[0]);
            ItemSelector.resetColor();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void renderIcon(Object stack, int x, int y, int size) {
        if (stack == null) {
            return;
        }
        try {
            ItemSelector.ensureRenderInit();
            float s = (float)size / 16.0f;
            mEnableGuiLight.invoke(null, new Object[0]);
            mPushMatrix.invoke(null, new Object[0]);
            mTranslatef.invoke(null, Float.valueOf(x), Float.valueOf(y), Float.valueOf(0.0f));
            mScalef.invoke(null, Float.valueOf(s), Float.valueOf(s), Float.valueOf(1.0f));
            mRenderItemGui.invoke(renderItem, stack, 0, 0);
            mPopMatrix.invoke(null, new Object[0]);
            mDisableGuiLight.invoke(null, new Object[0]);
            ItemSelector.resetColor();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        catalog = new ArrayList<Entry>();
    }

    static class Entry {
        final Object stack;
        final String name;
        final String reg;

        Entry(Object stack, String name, String reg) {
            this.stack = stack;
            this.name = name;
            this.reg = reg;
        }
    }
}

