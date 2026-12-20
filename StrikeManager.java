package com.strikecannon;

import net.minecraft.entity.TntEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class StrikeManager {
    private static final class Task { int delay; final Runnable run; Task(int d, Runnable r) { delay = d; run = r; } }
    private static final List<Task> TASKS = new ArrayList<>();
    private static final double GOLDEN_ANGLE = 2.399963229728653;

    public static void later(int ticks, Runnable r) { TASKS.add(new Task(ticks, r)); }

    public static void tick() {
        if (TASKS.isEmpty()) return;
        List<Task> snapshot = new ArrayList<>(TASKS);
        TASKS.clear();
        for (Task t : snapshot) {
            if (--t.delay <= 0) t.run.run(); else TASKS.add(t);
        }
    }

    /** Ticks a TNT entity needs to free-fall `height` blocks (so it detonates right as it lands). */
    private static int fallTicks(int height) {
        double y = 0, vy = 0; int n = 0;
        while (y > -height && n < 400) { vy -= 0.04; y += vy; vy *= 0.98; n++; }
        return n;
    }

    /** NUKE: a filled disc of TNT dropped from high above, all landing on the same tick. */
    public static void nuke(ServerWorld w, ServerPlayerEntity p, Vec3d t, int count, int radius, int height) {
        int fuse = fallTicks(height);
        double top = t.y + height;
        for (int i = 0; i < count; i++) {
            double r = radius * Math.sqrt((i + 0.5) / count);
            double a = i * GOLDEN_ANGLE;
            TntEntity tnt = new TntEntity(w, t.x + Math.cos(a) * r, top, t.z + Math.sin(a) * r, p);
            tnt.setVelocity(Vec3d.ZERO);
            tnt.setFuse(fuse);
            w.spawnEntity(tnt);
        }
    }

    /** STAB SHOT: a narrow column of explosions drilling straight down. */
    public static void stabShot(ServerWorld w, ServerPlayerEntity p, Vec3d t, int steps) {
        for (int i = 0; i < steps; i++) {
            final double y = t.y - i * 3.0;
            if (y < w.getBottomY()) break;
            later(1 + i * 2, () -> w.createExplosion(null, t.x, y, t.z, 6.0f, World.ExplosionSourceType.TNT));
        }
    }

    /** WITHER CANNON: a barrage of charged (blue) wither skulls raining on the target. */
    public static void witherCannon(ServerWorld w, ServerPlayerEntity p, Vec3d t, int count, int radius, int height) {
        double top = t.y + Math.min(height, 40);
        for (int i = 0; i < count; i++) {
            final double r = radius * Math.sqrt((i + 0.5) / count);
            final double a = i * GOLDEN_ANGLE;
            later(1 + i / 4, () -> {
                WitherSkullEntity skull = new WitherSkullEntity(w, p, new Vec3d(0, -1.5, 0));
                skull.setCharged(true);
                skull.setPosition(t.x + Math.cos(a) * r, top, t.z + Math.sin(a) * r);
                w.spawnEntity(skull);
            });
        }
    }
}
