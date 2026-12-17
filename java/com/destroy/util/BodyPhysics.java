/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.util;

import com.destroy.util.BodyProfile;
import java.util.Map;
import java.util.WeakHashMap;

public final class BodyPhysics {
    private static final float LIMIT_Y = 3.5f;
    private static final float LIMIT_X = 1.5f;
    private static final float LIMIT_ROT = 25.0f;
    private static final float SPRING_K = 0.3375f;
    private static final float SPRING_C = 0.3625f;
    private final Axis[] left = new Axis[]{new Axis(), new Axis(), new Axis()};
    private final Axis[] right = new Axis[]{new Axis(), new Axis(), new Axis()};
    private static final int Y = 0;
    private static final int X = 1;
    private static final int ROT = 2;
    private int lastTick = Integer.MIN_VALUE;
    private boolean lastSneak;
    private static final Map<Object, BodyPhysics> STATES = new WeakHashMap<Object, BodyPhysics>();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static BodyPhysics of(Object entity) {
        Map<Object, BodyPhysics> map = STATES;
        synchronized (map) {
            BodyPhysics s = STATES.get(entity);
            if (s == null) {
                s = new BodyPhysics();
                STATES.put(entity, s);
            }
            return s;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void clearAll() {
        Map<Object, BodyPhysics> map = STATES;
        synchronized (map) {
            STATES.clear();
        }
    }

    public void tick(int ticksExisted, double motionY, float yawDelta, float limbSwing, float limbSwingAmount, boolean sneaking, BodyProfile p) {
        if (ticksExisted == this.lastTick) {
            return;
        }
        boolean first = this.lastTick == Integer.MIN_VALUE || ticksExisted - this.lastTick > 4 || ticksExisted < this.lastTick;
        this.lastTick = ticksExisted;
        if (first) {
            this.lastSneak = sneaking;
            return;
        }
        float gain = p.sizeFactor();
        float driveY = (float)(-motionY) * 6.0f;
        driveY += (float)Math.sin(limbSwing * 0.6662f) * limbSwingAmount * 1.5f;
        if (sneaking != this.lastSneak) {
            driveY += sneaking ? -1.5f : 1.5f;
            this.lastSneak = sneaking;
        }
        float driveX = -yawDelta * 0.05f * gain;
        float driveRot = -yawDelta * 0.8f * gain;
        BodyPhysics.step(this.left, driveY *= gain, driveX, driveRot, 0.3375f, 0.3625f);
        if (p.dualPhysics()) {
            BodyPhysics.step(this.right, driveY * 0.88f, driveX * 0.88f, driveRot * 0.88f, 0.35775f, 0.3625f);
        } else {
            BodyPhysics.copy(this.left, this.right);
        }
    }

    private static void step(Axis[] a, float dy, float dx, float dr, float k, float c) {
        a[0].step(dy, k, c, 3.5f);
        a[1].step(dx, k, c, 1.5f);
        a[2].step(dr, k, c, 25.0f);
    }

    private static void copy(Axis[] from, Axis[] to) {
        for (int i = 0; i < 3; ++i) {
            to[i].pos = from[i].pos;
            to[i].prev = from[i].prev;
            to[i].vel = from[i].vel;
        }
    }

    public float y(boolean isLeft, float partial) {
        return (isLeft ? this.left : this.right)[0].at(partial);
    }

    public float x(boolean isLeft, float partial) {
        return (isLeft ? this.left : this.right)[1].at(partial);
    }

    public float rot(boolean isLeft, float partial) {
        return (isLeft ? this.left : this.right)[2].at(partial);
    }

    private static final class Axis {
        float pos;
        float prev;
        float vel;

        private Axis() {
        }

        void step(float target, float k, float c, float limit) {
            this.prev = this.pos;
            this.vel += (target - this.pos) * k - this.vel * c;
            this.pos += this.vel;
            if (this.pos < -limit) {
                this.pos = -limit;
                if (this.vel < 0.0f) {
                    this.vel = 0.0f;
                }
            } else if (this.pos > limit) {
                this.pos = limit;
                if (this.vel > 0.0f) {
                    this.vel = 0.0f;
                }
            }
        }

        float at(float partial) {
            return this.prev + (this.pos - this.prev) * partial;
        }
    }
}

