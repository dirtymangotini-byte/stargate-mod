package com.chevron.mod.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Simple hitscan helper for the staff weapon and Zat. Finds the first living entity
 * along the player's line of sight, blocked by solid blocks.
 */
public final class WeaponTrace {
    public record Result(@Nullable LivingEntity target, Vec3 hitPos, double distance) {
    }

    public static Result trace(Player player, double range) {
        Level level = player.level();
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        Vec3 end = start.add(direction.scale(range));

        BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double blockDistance = range;
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            blockDistance = start.distanceTo(blockHit.getLocation());
        }

        LivingEntity best = null;
        double bestDistance = blockDistance;
        AABB search = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0);
        List<Entity> candidates = level.getEntities(player, search,
                entity -> entity instanceof LivingEntity && entity.isAlive() && !entity.isSpectator());
        for (Entity candidate : candidates) {
            AABB box = candidate.getBoundingBox().inflate(0.35);
            Optional<Vec3> hit = box.clip(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceTo(hit.get());
                if (distance < bestDistance && candidate instanceof LivingEntity living) {
                    bestDistance = distance;
                    best = living;
                }
            }
        }
        Vec3 hitPos = start.add(direction.scale(bestDistance));
        return new Result(best, hitPos, bestDistance);
    }

    private WeaponTrace() {
    }
}
