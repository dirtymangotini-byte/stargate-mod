package com.chevron.mod;

import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.entity.MalpEntity;
import com.chevron.mod.entity.ShipEntity;
import com.chevron.mod.entity.ShipKind;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateSignal;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.item.MalpRemoteItem;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModItems;
import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Live server self-test for the /chevron selftest command.
 * Uses a small temporary pad high in the sky of the sender's current world and clears it after.
 * It does not stop the server and does not change terrain.
 */
public final class LiveSelfTest {
    public static int run(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        int x = BlockPos.containing(source.getPosition()).getX();
        int z = BlockPos.containing(source.getPosition()).getZ();
        int y = level.getMaxBuildHeight() - 10;
        BlockPos base = new BlockPos(x, y, z);
        List<String> results = new ArrayList<>();
        int passed = 0;
        int failed = 0;
        try {
            clearPad(level, base);

            try {
                GateSavedData saved = GateSavedData.get(level);
                FakePlayer owner = fakePlayer(level, "Owner");
                FakePlayer guest = fakePlayer(level, "Guest");
                level.setBlock(base, ModBlocks.STARGATE.get().defaultBlockState(), 3);
                boolean placed = level.getBlockEntity(base) instanceof StargateBlockEntity;
                saved.setOwnerIfAbsent(level, base, owner);
                saved.setLocked(level, base, true);
                boolean ownerCan = saved.canUse(level, base, owner);
                boolean guestBlocked = !saved.canUse(level, base, guest);
                saved.allow(level, base, guest.getGameProfile().getName());
                boolean guestAllowed = saved.canUse(level, base, guest);
                saved.removeAllowed(level, base, guest.getGameProfile().getName());
                boolean guestBlockedAgain = !saved.canUse(level, base, guest);
                boolean logOk = saved.log().stream().anyMatch(line -> line.startsWith("Lockdown on"))
                        && saved.log().stream().anyMatch(line -> line.startsWith("Allow Guest"));
                CompoundTag tag = new CompoundTag();
                saved.save(tag, level.registryAccess());
                boolean savedLog = tag.contains("Log");
                boolean ok = placed && ownerCan && guestBlocked && guestAllowed && guestBlockedAgain && logOk && savedLog;
                add(results, "live_gate_access_and_log", ok,
                        "owner can use=" + ownerCan + ", guest blocked=" + guestBlocked
                                + ", guest allowed after allow=" + guestAllowed + ", blocked after remove=" + guestBlockedAgain
                                + ", log has lockdown and allow=" + logOk + ", log saved=" + savedLog);
                if (placed) {
                    level.setBlock(base, Blocks.AIR.defaultBlockState(), 3);
                }
            } catch (Throwable t) {
                add(results, "live_gate_access_and_log", false, t.getClass().getSimpleName() + ": " + t.getMessage());
            }

            try {
                boolean ok = GateSignal.value(GateState.IDLE, false, false) == 0
                        && GateSignal.value(GateState.DIALING, false, false) == 3
                        && GateSignal.value(GateState.DIALING, true, false) == 5
                        && GateSignal.value(GateState.OPENING, false, false) == 6
                        && GateSignal.value(GateState.ACTIVE, false, false) == 10
                        && GateSignal.value(GateState.ACTIVE, false, true) == 15;
                add(results, "live_gate_signal", ok,
                        "idle=0, dial=3, incoming=5, opening=6, active=10, active+iris=15 all matched=" + ok);
            } catch (Throwable t) {
                add(results, "live_gate_signal", false, t.getClass().getSimpleName() + ": " + t.getMessage());
            }

            try {
                ShipEntity ship = ModEntities.SHIP.get().create(level);
                boolean ok = false;
                if (ship != null) {
                    ship.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
                    ship.setKind(ShipKind.DEATH_GLIDER);
                    float maxShield = ship.getMaxShield();
                    float hull = ship.getHull();
                    ship.setShield(20.0F);
                    ship.hurtHull(5.0F, level);
                    boolean absorbed = Math.abs(ship.getShield() - 15.0F) < 0.01F && Math.abs(ship.getHull() - hull) < 0.01F;
                    ship.setHostile(true);
                    ship.setShield(10.0F);
                    ship.hurtHull(5.0F, level);
                    for (int i = 0; i < 100; i++) {
                        ship.tickShield();
                    }
                    boolean recharged = ship.getShield() > 5.0F;
                    CompoundTag tag = new CompoundTag();
                    ship.saveWithoutId(tag);
                    ShipEntity copy = ModEntities.SHIP.get().create(level);
                    boolean loaded = false;
                    if (copy != null) {
                        copy.load(tag);
                        loaded = copy.isHostile() && Math.abs(copy.getShield() - ship.getShield()) < 0.01F;
                        copy.discard();
                    }
                    ok = maxShield > 0.0F && absorbed && recharged && loaded;
                    add(results, "live_ship_shield_and_hostile", ok,
                            "max shield=" + maxShield + ", shield absorbed 5 with no hull loss=" + absorbed
                                    + ", shield recharged=" + recharged + ", hostile and shield saved=" + loaded);
                    ship.discard();
                } else {
                    add(results, "live_ship_shield_and_hostile", false, "ship entity could not be created");
                }
            } catch (Throwable t) {
                add(results, "live_ship_shield_and_hostile", false, t.getClass().getSimpleName() + ": " + t.getMessage());
            }

            try {
                boolean diamond = ModBlocks.NAQUADRIA_ORE.get().defaultBlockState().is(BlockTags.NEEDS_DIAMOND_TOOL);
                boolean iron = ModBlocks.TRINIUM_ORE.get().defaultBlockState().is(BlockTags.NEEDS_IRON_TOOL);
                boolean stone = ModBlocks.NAQUADAH_ORE.get().defaultBlockState().is(BlockTags.NEEDS_STONE_TOOL);
                boolean pickaxe = ModBlocks.NAQUADAH_ORE.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE)
                        && ModBlocks.NAQUADRIA_ORE.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE)
                        && ModBlocks.TRINIUM_ORE.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE);
                boolean ok = diamond && iron && stone && pickaxe;
                add(results, "live_ore_tool_tags", ok,
                        "naquadria needs diamond=" + diamond + ", trinium needs iron=" + iron
                                + ", naquadah needs stone=" + stone + ", ores are pickaxe-mineable=" + pickaxe);
            } catch (Throwable t) {
                add(results, "live_ore_tool_tags", false, t.getClass().getSimpleName() + ": " + t.getMessage());
            }

            try {
                MalpEntity malp = ModEntities.MALP.get().create(level);
                boolean ok = false;
                if (malp != null) {
                    malp.setPos(base.getX() + 2.0, base.getY(), base.getZ() + 0.5);
                    level.addFreshEntity(malp);
                    ItemStack remote = new ItemStack(ModItems.MALP_REMOTE.get());
                    MalpRemoteItem.setLinked(remote, malp.getUUID());
                    MalpEntity found = MalpRemoteItem.findLinked(level, remote);
                    malp.applyRemote(1);
                    boolean moved = malp.getRemoteTicks() > 0 && malp.getRemoteTarget() != null;
                    Component scan = MalpRemoteItem.scanMessage(level, malp);
                    malp.applyRemote(0);
                    boolean stopped = malp.getRemoteTicks() == 0;
                    ok = found == malp && moved && scan != null && stopped;
                    add(results, "live_malp_remote", ok,
                            "remote found linked MALP=" + (found == malp) + ", forward command set target=" + moved
                                    + ", scan message built=" + (scan != null) + ", stop cleared target=" + stopped);
                    malp.discard();
                } else {
                    add(results, "live_malp_remote", false, "MALP entity could not be created");
                }
            } catch (Throwable t) {
                add(results, "live_malp_remote", false, t.getClass().getSimpleName() + ": " + t.getMessage());
            }
        } finally {
            clearPad(level, base);
        }
        for (String line : results) {
            if (line.startsWith("PASS ")) {
                passed++;
            } else {
                failed++;
            }
            source.sendSuccess(() -> Component.literal(line), false);
        }
        final int p = passed;
        final int f = failed;
        source.sendSuccess(() -> Component.literal("Chevron live self-test: " + p + " passed, " + f + " failed."), false);
        return failed == 0 ? 1 : 0;
    }

    private static void add(List<String> results, String name, boolean ok, String detail) {
        results.add((ok ? "PASS " : "FAIL ") + name + " - " + detail);
    }

    private static FakePlayer fakePlayer(ServerLevel level, String name) {
        return new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
    }

    private static void clearPad(ServerLevel level, BlockPos base) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 3; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlock(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private LiveSelfTest() {
    }
}
