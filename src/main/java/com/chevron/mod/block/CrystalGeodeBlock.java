package com.chevron.mod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Crystal geode. A rare world block that breaks into raw crystals. */
public final class CrystalGeodeBlock extends Block {
    public static final MapCodec<CrystalGeodeBlock> CODEC = simpleCodec(CrystalGeodeBlock::new);

    public CrystalGeodeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
