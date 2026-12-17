/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl.tnttag;

import java.util.ArrayDeque;
import java.util.Arrays;

public final class TntTagFeed {
    public static volatile boolean armed = false;
    private static final int MAX_QUEUED = 32;
    private static final long DEDUPE_MS = 250L;
    private static final ArrayDeque<Object[]> queue = new ArrayDeque();
    private static final int RECENT = 8;
    private static final String[] recentText = new String[8];
    private static final long[] recentMs = new long[8];
    private static int recentIdx = 0;
    private static final Object[][] EMPTY = new Object[0][];

    private TntTagFeed() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void chat(String text) {
        if (!armed || text == null || text.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        ArrayDeque<Object[]> arrayDeque = queue;
        synchronized (arrayDeque) {
            for (int i = 0; i < 8; ++i) {
                if (!text.equals(recentText[i]) || now - recentMs[i] >= 250L) continue;
                return;
            }
            TntTagFeed.recentText[TntTagFeed.recentIdx] = text;
            TntTagFeed.recentMs[TntTagFeed.recentIdx] = now;
            recentIdx = (recentIdx + 1) % 8;
            if (queue.size() >= 32) {
                queue.pollFirst();
            }
            queue.addLast(new Object[]{text, now});
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Object[][] drain() {
        ArrayDeque<Object[]> arrayDeque = queue;
        synchronized (arrayDeque) {
            if (queue.isEmpty()) {
                return EMPTY;
            }
            Object[][] out = (Object[][])queue.toArray((T[])new Object[queue.size()][]);
            queue.clear();
            return out;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void clear() {
        ArrayDeque<Object[]> arrayDeque = queue;
        synchronized (arrayDeque) {
            queue.clear();
            Arrays.fill(recentText, null);
            Arrays.fill(recentMs, 0L);
            recentIdx = 0;
        }
    }
}

