package com.chevron.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Desert pack animal. It wanders the desert worlds, can be fed and never attacks.
 */
public final class PackBeastEntity extends PathfinderMob {
    private int fed;

    public PackBeastEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.2));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    private static boolean isFood(ItemStack stack) {
        return stack.get(net.minecraft.core.component.DataComponents.FOOD) != null
                || stack.is(net.minecraft.world.item.Items.WHEAT);
    }

    public int fedCount() {
        return fed;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isFood(stack)) {
            return InteractionResult.PASS;
        }
        feed(player, stack);
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** Feeds the beast from the stack. Returns true when the food is edible. */
    public boolean feed(Player player, ItemStack stack) {
        if (!isFood(stack)) {
            return false;
        }
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.heal(4.0F);
            this.fed++;
            serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.2, this.getZ(),
                    6, 0.3, 0.3, 0.3, 0.01);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.CAMEL_EAT, SoundSource.NEUTRAL, 0.9F, 1.0F);
            player.displayClientMessage(Component.translatable("message.chevron.pack_beast_fed"), true);
        }
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fed", fed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        fed = tag.getInt("Fed");
    }
}
