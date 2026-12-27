package com.chevron.mod.item;

import com.chevron.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.projectile.ProjectileUtil;

import java.util.List;
import java.util.Set;

/**
 * Asgard beaming device. Right-click beams the user to the block you look at within 32 blocks.
 * Sneak-right-click beams a mob you look at within 16 blocks to that spot instead.
 * The spot must be in a loaded chunk, have room for a standing entity, and have a clear
 * line of sight from the user. Cooldown: 10 seconds.
 */
public final class AsgardBeamItem extends Item {
    public static final double RANGE = 32.0;
    public static final double MOB_RANGE = 16.0;
    public static final int COOLDOWN_TICKS = 200;

    public AsgardBeamItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        ServerLevel server = (ServerLevel) level;
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(RANGE));
        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.MISS) {
            player.displayClientMessage(Component.translatable("message.chevron.beam_no_target"), true);
            return InteractionResultHolder.fail(stack);
        }
        BlockPos dest = hit.getBlockPos().relative(hit.getDirection());
        if (hit.getDirection() == Direction.DOWN) {
            dest = hit.getBlockPos().below();
        }
        if (!level.isLoaded(dest) || !level.hasChunkAt(dest)) {
            player.displayClientMessage(Component.translatable("message.chevron.beam_unloaded"), true);
            return InteractionResultHolder.fail(stack);
        }
        Vec3 landing = new Vec3(dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5);
        if (!hasRoom(level, dest)) {
            player.displayClientMessage(Component.translatable("message.chevron.beam_no_room"), true);
            return InteractionResultHolder.fail(stack);
        }
        Vec3 landingEye = landing.add(0.0, 1.0, 0.0);
        BlockHitResult sight = level.clip(new ClipContext(start, landingEye, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (sight.getType() != HitResult.Type.MISS) {
            player.displayClientMessage(Component.translatable("message.chevron.beam_blocked"), true);
            return InteractionResultHolder.fail(stack);
        }

        Entity target = player;
        if (player.isShiftKeyDown()) {
            Vec3 mobEnd = start.add(look.scale(MOB_RANGE));
            AABB box = player.getBoundingBox().expandTowards(look.scale(MOB_RANGE)).inflate(1.0);
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, mobEnd, box,
                    candidate -> candidate instanceof LivingEntity && candidate != player && candidate.isAlive());
            if (entityHit == null) {
                player.displayClientMessage(Component.translatable("message.chevron.beam_no_mob"), true);
                return InteractionResultHolder.fail(stack);
            }
            target = entityHit.getEntity();
        }

        Vec3 from = target.position();
        boolean moved = target.teleportTo(server, landing.x, landing.y, landing.z, Set.of(), player.getYRot(), 0.0F);
        if (!moved) {
            player.displayClientMessage(Component.translatable("message.chevron.beam_failed"), true);
            return InteractionResultHolder.fail(stack);
        }
        server.sendParticles(ParticleTypes.END_ROD, from.x, from.y + 1.0, from.z, 24, 0.35, 0.8, 0.35, 0.05);
        server.sendParticles(ParticleTypes.END_ROD, landing.x, landing.y + 1.0, landing.z, 24, 0.35, 0.8, 0.35, 0.05);
        server.playSound(null, from.x, from.y, from.z, ModSounds.ASGARD_BEAM.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        server.playSound(null, landing.x, landing.y, landing.z, ModSounds.ASGARD_BEAM.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.displayClientMessage(Component.translatable(target == player
                ? "message.chevron.beamed_self" : "message.chevron.beamed_mob"), true);
        player.swing(hand, true);
        return InteractionResultHolder.success(stack);
    }

    private static boolean hasRoom(Level level, BlockPos dest) {
        BlockPos floor = dest.below();
        if (!level.getBlockState(floor).isSolidRender(level, floor)) {
            return false;
        }
        return level.getBlockState(dest).getCollisionShape(level, dest).isEmpty()
                && level.getBlockState(dest.above()).getCollisionShape(level, dest.above()).isEmpty();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.beam_range", (int) RANGE, (int) MOB_RANGE, COOLDOWN_TICKS / 20)
                .withStyle(ChatFormatting.GRAY));
    }
}
