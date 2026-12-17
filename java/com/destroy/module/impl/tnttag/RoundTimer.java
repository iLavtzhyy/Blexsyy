/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl.tnttag;

import com.destroy.module.impl.tnttag.FuseTracker;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RoundTimer {
    private static final Pattern LINE = Pattern.compile("explosi[^:|]*:\\s*(?:(\\d{1,2})\\s*:\\s*)?(\\d{1,3})");
    private static final long GONE_MS = 400L;
    private static final long MAX_ARRIVAL_AGE_MS = 100L;
    private static final int KEEP = 3;
    private static final long STALE_MS = 1500L;
    private int value = -1;
    private int offsetSec;
    private long lastSeenMs;
    private long firstSightPred;
    private final long[] preds = new long[3];
    private int predCount;
    private int predIdx;

    public static int parse(String sidebar) {
        if (sidebar == null || sidebar.isEmpty()) {
            return -1;
        }
        Matcher m = LINE.matcher(FuseTracker.normalize(sidebar));
        if (!m.find()) {
            return -1;
        }
        int secs = Integer.parseInt(m.group(2));
        if (m.group(1) != null) {
            secs += Integer.parseInt(m.group(1)) * 60;
        }
        return secs;
    }

    public static boolean isPartyGames(String sidebar) {
        return sidebar != null && FuseTracker.normalize(sidebar).contains("juego:");
    }

    public void feed(int seconds, long now, boolean partyGames) {
        this.feed(seconds, now, partyGames, 0L);
    }

    public void feed(int seconds, long now, boolean partyGames, long arrivalMs) {
        int off;
        if (seconds < 0) {
            if (this.value >= 0 && now - this.lastSeenMs > 400L) {
                this.reset();
            }
            return;
        }
        this.lastSeenMs = now;
        int n = off = partyGames ? 1 : 0;
        if (this.value < 0 || seconds > this.value || off != this.offsetSec) {
            this.value = seconds;
            this.offsetSec = off;
            this.predCount = 0;
            this.predIdx = 0;
            this.firstSightPred = now + (long)(seconds + off - 1) * 1000L;
            return;
        }
        if (seconds == this.value) {
            return;
        }
        this.value = seconds;
        long changedAt = arrivalMs > 0L && arrivalMs <= now && now - arrivalMs <= 100L ? arrivalMs : now;
        this.preds[this.predIdx] = changedAt + (long)(seconds + off) * 1000L;
        this.predIdx = (this.predIdx + 1) % 3;
        if (this.predCount < 3) {
            ++this.predCount;
        }
    }

    public void reset() {
        this.value = -1;
        this.offsetSec = 0;
        this.lastSeenMs = 0L;
        this.firstSightPred = 0L;
        this.predCount = 0;
        this.predIdx = 0;
    }

    public boolean active() {
        return this.value >= 0;
    }

    public long explosionMs(long now) {
        long est;
        if (this.value < 0) {
            return 0L;
        }
        if (this.predCount == 0) {
            est = this.firstSightPred;
        } else {
            est = Long.MAX_VALUE;
            for (int i = 0; i < this.predCount; ++i) {
                est = Math.min(est, this.preds[i]);
            }
            if (this.predCount < 2) {
                est = Math.min(est, this.firstSightPred);
            }
        }
        if (now - est > 1500L) {
            return 0L;
        }
        return est;
    }

    public String toString() {
        if (this.value < 0) {
            return "sin reloj";
        }
        return (this.offsetSec == 1 ? "partygames " : "") + "ronda=" + this.value + "s" + (this.predCount == 0 ? "(fase?)" : "");
    }
}

