package com.chevron.mod.item;

import com.chevron.mod.gate.GateSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Locator eye, gate compass and gate map helper. Each points to the nearest gate. */
public final class LocatorItem extends Item {
    public enum Mode { LOCATOR, COMPASS, MAP }

    public final Mode mode;

    public LocatorItem(Properties properties, Mode mode) {
        super(properties);
        this.mode = mode;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            BlockPos nearest = nearestGate(serverLevel, player.position());
            if (nearest == null) {
                player.displayClientMessage(Component.translatable("message.chevron.locator_none"), true);
            } else {
                double dx = nearest.getX() + 0.5 - player.getX();
                double dy = nearest.getY() - player.getY();
                double dz = nearest.getZ() + 0.5 - player.getZ();
                int dist = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                Direction dir = Direction.getNearest(dx, 0.0, dz);
                String key = switch (mode) {
                    case LOCATOR -> "message.chevron.locator_eye";
                    case COMPASS -> "message.chevron.gate_compass";
                    case MAP -> "message.chevron.gate_map";
                };
                if (mode == Mode.MAP) {
                    player.displayClientMessage(Component.translatable(key, nearest.getX(), nearest.getY(), nearest.getZ(),
                            dist, dir.getName()), false);
                } else {
                    player.displayClientMessage(Component.translatable(key, dir.getName(), dist), false);
                }
                serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.4, player.getZ(),
                        8, 0.25, 0.25, 0.25, 0.02);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.success(stack);
    }

    public static BlockPos nearestGate(ServerLevel level, net.minecraft.world.phys.Vec3 from) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : GateSavedData.get(level).positions(level)) {
            if (!(level.getBlockEntity(pos) instanceof com.chevron.mod.block.entity.StargateBlockEntity)) {
                continue;
            }
            double d = pos.distToCenterSqr(from);
            if (d < bestDist) {
                bestDist = d;
                best = pos;
            }
        }
        return best;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.locator_" + mode.name().toLowerCase()).withStyle(ChatFormatting.AQUA));
    }
}
