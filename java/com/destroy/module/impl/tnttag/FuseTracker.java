/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl.tnttag;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class FuseTracker {
    public static final int SEED_MAX = 30;
    private static final long STEP_MIN = 600L;
    private static final long STEP_MAX = 1600L;
    private static final long STALE_MS = 1700L;
    private static final int REQ_STREAK = 1;
    private final Map<String, Cand> cands = new HashMap<String, Cand>();
    private static final int[] EMPTY = new int[0];

    public void reset() {
        this.cands.clear();
    }

    public void feed(String source, boolean personal, String text, long now) {
        this.feed(source, personal, FuseTracker.numbers(text), now);
    }

    public void feed(String source, boolean personal, int value, long now) {
        this.feed(source, personal, new int[]{value}, now);
    }

    public void feed(String source, boolean personal, int[] ints, long now) {
        Cand c = this.cands.get(source);
        if (c != null) {
            long dt = now - c.atMs;
            if (ints.length == 0) {
                if (dt > 1700L) {
                    c = null;
                }
            } else if (FuseTracker.contains(ints, c.value)) {
                if (dt > 1700L) {
                    c = null;
                }
            } else if (FuseTracker.contains(ints, c.value - 1) && dt >= 600L && dt <= 1600L) {
                --c.value;
                c.atMs = now;
                ++c.streak;
                if (c.value < 0) {
                    c = null;
                }
            } else {
                c = null;
            }
            if (c == null) {
                this.cands.remove(source);
            }
        }
        if (c == null) {
            int seed = FuseTracker.smallestSeed(ints);
            if (seed >= 0) {
                c = new Cand();
                c.value = seed;
                c.atMs = now;
                c.streak = 0;
                c.personal = personal;
                this.cands.put(source, c);
            }
        } else {
            c.personal = personal;
        }
    }

    public Lock best(long now, int maxValue, boolean personalOnly) {
        Lock out = null;
        for (Map.Entry<String, Cand> e : this.cands.entrySet()) {
            Cand c = e.getValue();
            if (c.streak < 1 || c.value > maxValue || personalOnly && !c.personal || now - c.atMs > 1700L) continue;
            Lock lk = new Lock(e.getKey(), c);
            if (out != null && lk.explosionMs() >= out.explosionMs()) continue;
            out = lk;
        }
        return out;
    }

    public String describe() {
        if (this.cands.isEmpty()) {
            return "(sin candidatos)";
        }
        StringBuilder sb = new StringBuilder();
        ArrayList<String> keys = new ArrayList<String>(this.cands.keySet());
        Collections.sort(keys);
        for (int i = 0; i < keys.size(); ++i) {
            String k = (String)keys.get(i);
            Cand c = this.cands.get(k);
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append(k).append('=').append(c.value).append("s/streak").append(c.streak);
            if (c.personal) continue;
            sb.append("(compartida)");
        }
        return sb.toString();
    }

    public static int[] numbers(String text) {
        if (text == null || text.isEmpty()) {
            return EMPTY;
        }
        String s = FuseTracker.strip(text);
        int[] buf = new int[16];
        int n = 0;
        int i = 0;
        while (i < s.length() && n < buf.length) {
            int j;
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') {
                ++i;
                continue;
            }
            int v = 0;
            for (j = i; j < s.length() && s.charAt(j) >= '0' && s.charAt(j) <= '9'; ++j) {
                v = v * 10 + (s.charAt(j) - 48);
            }
            if (j - i <= 3) {
                buf[n++] = v;
            }
            i = j;
        }
        if (n == 0) {
            return EMPTY;
        }
        int[] out = new int[n];
        System.arraycopy(buf, 0, out, 0, n);
        return out;
    }

    public static String strip(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (c == '\u00a7' && i + 1 < s.length()) {
                ++i;
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public static String normalize(String s) {
        String n = Normalizer.normalize(FuseTracker.strip(s == null ? "" : s), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    private static int smallestSeed(int[] ints) {
        int best = -1;
        for (int i = 0; i < ints.length; ++i) {
            int v = ints[i];
            if (v < 1 || v > 30 || best >= 0 && v >= best) continue;
            best = v;
        }
        return best;
    }

    private static boolean contains(int[] ints, int v) {
        for (int i = 0; i < ints.length; ++i) {
            if (ints[i] != v) continue;
            return true;
        }
        return false;
    }

    public static final class Lock {
        public final String source;
        public final int value;
        public final long atMs;
        public final int streak;
        public final boolean personal;

        Lock(String source, Cand c) {
            this.source = source;
            this.value = c.value;
            this.atMs = c.atMs;
            this.streak = c.streak;
            this.personal = c.personal;
        }

        public long explosionMs() {
            return this.atMs + (long)this.value * 1000L;
        }

        public String toString() {
            return this.source + "=" + this.value + "s(streak" + this.streak + ")";
        }
    }

    private static final class Cand {
        int value;
        long atMs;
        int streak;
        boolean personal;

        private Cand() {
        }
    }
}

