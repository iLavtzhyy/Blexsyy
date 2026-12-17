/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl.partygames;

import com.destroy.module.impl.partygames.PgScoreboard;
import java.util.ArrayDeque;

public final class PgChat {
    private static final int MAX_QUEUED = 48;
    private static final ArrayDeque<Object[]> queue = new ArrayDeque();
    private static final Object[][] EMPTY = new Object[0][];

    private PgChat() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void push(String text, long at) {
        if (text == null || text.isEmpty()) {
            return;
        }
        String plain = PgScoreboard.strip(text);
        ArrayDeque<Object[]> arrayDeque = queue;
        synchronized (arrayDeque) {
            if (queue.size() >= 48) {
                queue.pollFirst();
            }
            queue.addLast(new Object[]{plain, at});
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
        }
    }
}

