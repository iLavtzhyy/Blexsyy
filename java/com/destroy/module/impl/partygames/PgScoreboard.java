/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.impl.partygames;

import com.destroy.mapping.Mappings;
import com.destroy.module.impl.partygames.PartyGame;
import com.destroy.util.Logger;
import com.destroy.util.ReflectionHelper;
import com.destroy.wrapper.MinecraftWrapper;
import java.lang.reflect.Method;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class PgScoreboard {
    private static boolean init;
    private static boolean failed;
    private static Method mGetScoreboard;
    private static Method mObjInSlot;
    private static Method mDisplayName;
    private static Method mSortedScores;
    private static Method mScoreName;
    private static Method mPlayersTeam;
    private static Method mFormatName;

    private PgScoreboard() {
    }

    public static Sidebar read() {
        PgScoreboard.ensure();
        if (!init) {
            return null;
        }
        try {
            Object world = MinecraftWrapper.getWorld();
            if (world == null) {
                return null;
            }
            Object sb = mGetScoreboard.invoke(world, new Object[0]);
            if (sb == null) {
                return null;
            }
            Object obj = mObjInSlot.invoke(sb, 1);
            if (obj == null) {
                return null;
            }
            Sidebar out = new Sidebar();
            out.title = PgScoreboard.strip((String)mDisplayName.invoke(obj, new Object[0]));
            Collection scores = (Collection)mSortedScores.invoke(sb, obj);
            ArrayList<String> bottomUp = new ArrayList<String>();
            if (scores != null) {
                for (Object score : scores) {
                    String name = (String)mScoreName.invoke(score, new Object[0]);
                    if (name == null || name.startsWith("#")) continue;
                    Object team = mPlayersTeam.invoke(sb, name);
                    bottomUp.add(PgScoreboard.strip((String)mFormatName.invoke(null, team, name)));
                }
            }
            Collections.reverse(bottomUp);
            out.lines.addAll(bottomUp);
            return out;
        }
        catch (Throwable t) {
            return null;
        }
    }

    public static String gameName(Sidebar sb) {
        if (sb == null) {
            return null;
        }
        for (int i = 0; i < sb.lines.size(); ++i) {
            String line = sb.lines.get(i).trim();
            String low = PgScoreboard.normalize(line);
            if (!low.startsWith("juego:") && !low.startsWith("juego :")) continue;
            String rest = line.substring(line.indexOf(58) + 1).trim();
            if (!rest.isEmpty()) {
                return rest;
            }
            for (int j = i + 1; j < sb.lines.size(); ++j) {
                String next = sb.lines.get(j).trim();
                if (next.isEmpty()) continue;
                return next;
            }
        }
        return null;
    }

    public static boolean isCountdown(Sidebar sb) {
        if (sb == null) {
            return false;
        }
        for (String line : sb.lines) {
            if (!PgScoreboard.normalize(line).contains("iniciando")) continue;
            return true;
        }
        return false;
    }

    public static PartyGame classify(String rawName) {
        if (rawName == null) {
            return PartyGame.NONE;
        }
        String n = PgScoreboard.normalize(rawName);
        if (n.equals("fiesta de bloques") || n.equals("block party")) return PartyGame.BLOCK_PARTY;
        if (n.equals("suelo colorido")) return PartyGame.FLOOR_PAINT;
        if (n.contains("muro") && n.contains("color")) {
            return PartyGame.COLOR_WALL;
        }
        if (n.contains("rompecabeza") || n.contains("puzzle") || n.startsWith("fiebre")) {
            return PartyGame.PUZZLE;
        }
        if (n.contains("galleta")) {
            return PartyGame.COOKIE;
        }
        if (n.contains("silla")) {
            return PartyGame.CHAIRS;
        }
        if (n.contains("quake")) {
            return PartyGame.QUAKE;
        }
        if (n.contains("guerra de nieve")) {
            return PartyGame.SNOW_WAR;
        }
        if (n.contains("cristales")) {
            return PartyGame.GLASS_BRIDGE;
        }
        if (n.contains("oveja")) {
            return PartyGame.SHEEP;
        }
        if (n.contains("pollo")) {
            return PartyGame.CHICKENS;
        }
        if (n.contains("caida libre")) {
            return PartyGame.FREE_FALL;
        }
        if (n.contains("zona de minas")) {
            return PartyGame.MINEFIELD;
        }
        return PartyGame.NONE;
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
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    private static void ensure() {
        if (init || failed) {
            return;
        }
        try {
            ClassLoader loader = MinecraftWrapper.getMinecraftClassLoader();
            if (loader == null) {
                return;
            }
            Class<?> world = Mappings.load("net.minecraft.world.World", loader);
            Class<?> scoreboard = Mappings.load("net.minecraft.scoreboard.Scoreboard", loader);
            Class<?> objective = Mappings.load("net.minecraft.scoreboard.ScoreObjective", loader);
            Class<?> score = Mappings.load("net.minecraft.scoreboard.Score", loader);
            Class<?> playerTeam = Mappings.load("net.minecraft.scoreboard.ScorePlayerTeam", loader);
            Class<?> team = Mappings.load("net.minecraft.scoreboard.Team", loader);
            mGetScoreboard = ReflectionHelper.findMethod(world, new Class[0], "getScoreboard", "func_96441_U");
            mObjInSlot = ReflectionHelper.findMethod(scoreboard, new Class[]{Integer.TYPE}, "getObjectiveInDisplaySlot", "func_96539_a");
            mDisplayName = ReflectionHelper.findMethod(objective, new Class[0], "getDisplayName", "func_96678_d");
            mSortedScores = ReflectionHelper.findMethod(scoreboard, new Class[]{objective}, "getSortedScores", "func_96534_i");
            mScoreName = ReflectionHelper.findMethod(score, new Class[0], "getPlayerName", "func_96653_e");
            mPlayersTeam = ReflectionHelper.findMethod(scoreboard, new Class[]{String.class}, "getPlayersTeam", "func_96509_i");
            mFormatName = ReflectionHelper.findMethod(playerTeam, new Class[]{team, String.class}, "formatPlayerName", "func_96667_a");
            init = true;
        }
        catch (Throwable t) {
            failed = true;
            Logger.error("[PartyGames] reflexion del scoreboard fallo -> no se detecta el minijuego", t);
        }
    }

    public static final class Sidebar {
        public String title = "";
        public final List<String> lines = new ArrayList<String>();

        public String toString() {
            StringBuilder sb = new StringBuilder("[").append(this.title).append("]");
            for (String l : this.lines) {
                sb.append(" | ").append(l);
            }
            return sb.toString();
        }
    }
}

