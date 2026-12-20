package com.strikecannon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class StrikeMod implements ModInitializer {
    // ---- server-side safety limits (edit these before building) ----
    public static final int MAX_TNT = 500, MAX_SKULLS = 100, MAX_STAB = 64;
    public static final int COOLDOWN_TICKS = 40;
    /** Who may fire: creative-mode players, plus anyone listed here by exact username. */
    public static final boolean ALLOW_CREATIVE_PLAYERS = true;
    public static final Set<String> ALLOWED_PLAYERS = Set.of(/* "YourUsername", "Friend" */);
    /** Set true to let EVERY player fire (only for a private, trusted server). */
    public static final boolean ALLOW_EVERYONE = false;

    private final Map<UUID, Long> lastFire = new HashMap<>();

    private static boolean mayFire(ServerPlayerEntity p) {
        return ALLOW_EVERYONE
            || (ALLOW_CREATIVE_PLAYERS && p.isCreative())
            || ALLOWED_PLAYERS.contains(p.getName().getString());
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(StrikePayload.ID, StrikePayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server -> StrikeManager.tick());

        ServerPlayNetworking.registerGlobalReceiver(StrikePayload.ID, (payload, ctx) -> {
            ServerPlayerEntity player = ctx.player();
            ServerWorld world = (ServerWorld) player.getEntityWorld();
            if (!mayFire(player)) {
                player.sendMessage(Text.literal("§cYou aren't allowed to fire the cannon."), true);
                return;
            }
            long now = world.getTime();
            if (now - lastFire.getOrDefault(player.getUuid(), -9999L) < COOLDOWN_TICKS) return;
            lastFire.put(player.getUuid(), now);

            Vec3d target = new Vec3d(payload.x(), payload.y(), payload.z());
            if (player.getPos().distanceTo(target) > 400) return; // sanity check
            int radius = MathHelper.clamp(payload.radius(), 1, 40);
            int height = MathHelper.clamp(payload.height(), 10, 250);

            switch (payload.mode()) {
                case 0 -> StrikeManager.nuke(world, player, target, MathHelper.clamp(payload.count(), 1, MAX_TNT), radius, height);
                case 1 -> StrikeManager.stabShot(world, player, target, MathHelper.clamp(payload.count(), 1, MAX_STAB));
                case 2 -> StrikeManager.witherCannon(world, player, target, MathHelper.clamp(payload.count(), 1, MAX_SKULLS), radius, height);
            }
        });
    }
}
