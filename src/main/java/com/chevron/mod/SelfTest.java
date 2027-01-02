package com.chevron.mod;

import com.chevron.mod.block.CityShieldCoreBlock;
import com.chevron.mod.block.DialingComputerBlock;
import com.chevron.mod.block.IrisControlBlock;
import com.chevron.mod.block.ReactorControllerBlock;
import com.chevron.mod.block.TransportRingsBlock;
import com.chevron.mod.block.entity.CityShieldBlockEntity;
import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.block.entity.ReactorControllerBlockEntity;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateProtection;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ZpmCharging;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModItems;
import com.chevron.mod.registry.ModEntities;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import com.chevron.mod.block.StargateBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Headless self-test for the FE integration. Runs only when the JVM system property
 * "chevron.selftest" is "true"; the Gradle runServer task sets it with -PchevronSelfTest.
 * Writes PASS/FAIL lines to the file named by "chevron.selftest.out", then stops the server.
 */
public final class SelfTest {
    public static final String ENABLE_PROPERTY = "chevron.selftest";
    public static final String OUT_PROPERTY = "chevron.selftest.out";
    public static final String PREP_WORLD_PROPERTY = "chevron.prepworld";
    private static final int EXPECTED_CHECKS = 9;
    private static final int NEW_CHECKS = 130;

    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        // Prepare a clean world for the headless client test, then stop at once.
        if (Boolean.getBoolean(PREP_WORLD_PROPERTY)) {
            server.execute(() -> {
                // Build the Abydos target gate now so the client DHD dial does not wait for world generation.
                ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
                if (abydos != null) {
                    com.chevron.mod.gate.Abydos.ensureGate(abydos);
                }
                Chevron.LOGGER.info("Chevron world prep: server started, stopping to hand the world to the client test.");
                server.halt(false);
            });
            return;
        }
        if (!Boolean.getBoolean(ENABLE_PROPERTY)) {
            return;
        }
        server.execute(() -> run(server));
    }

    private static void run(MinecraftServer server) {
        List<String> lines = new ArrayList<>();
        boolean failed = false;
        BlockPos base = BlockPos.ZERO;
        boolean rigPlaced = false;
        try {
            ServerLevel level = server.overworld();
            BlockPos spawn = level.getSharedSpawnPos();
            int x = spawn.getX() + 8;
            int z = spawn.getZ() + 8;
            int y = Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 6, 80);
            base = new BlockPos(x, y, z);
            clear(level, base);
            rigPlaced = true;

            // 1. Generator pushes FE to an adjacent receiver.
            BlockPos genPos = base;
            BlockPos sink1Pos = base.east();
            level.setBlock(genPos, ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState(), 3);
            level.setBlock(sink1Pos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            NaquadahGeneratorBlockEntity generator = (NaquadahGeneratorBlockEntity) level.getBlockEntity(genPos);
            ReactorControllerBlockEntity sink1 = (ReactorControllerBlockEntity) level.getBlockEntity(sink1Pos);
            generator.getEnergyStorage().setEnergy(0);
            sink1.getEnergyStorage().setEnergy(0);
            generator.addFuel(1000);
            for (int i = 0; i < 5; i++) {
                NaquadahGeneratorBlockEntity.tick(level, genPos, level.getBlockState(genPos), generator);
            }
            int sink1Energy = sink1.getEnergyStorage().getEnergyStored();
            failed |= check(lines, "generator_pushes_fe", sink1Energy == 200,
                    "Generator ran 5 ticks at 40 FE/tick. Adjacent receiver has " + sink1Energy + " FE (expected 200). "
                            + "Generator buffer left: " + generator.getEnergyStorage().getEnergyStored()
                            + ", fuel ticks left: " + generator.getFuelTicks() + ".");

            // 2. Online reactor pushes FE to an adjacent receiver.
            BlockPos reactorPos = base.offset(0, 0, 4);
            BlockPos sink2Pos = reactorPos.east();
            level.setBlock(reactorPos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            level.setBlock(sink2Pos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            ReactorControllerBlockEntity reactor = (ReactorControllerBlockEntity) level.getBlockEntity(reactorPos);
            ReactorControllerBlockEntity sink2 = (ReactorControllerBlockEntity) level.getBlockEntity(sink2Pos);
            reactor.getEnergyStorage().setEnergy(0);
            sink2.getEnergyStorage().setEnergy(0);
            reactor.setActive(true);
            for (int i = 0; i < 5; i++) {
                ReactorControllerBlockEntity.tick(level, reactorPos, level.getBlockState(reactorPos), reactor);
            }
            int sink2Energy = sink2.getEnergyStorage().getEnergyStored();
            failed |= check(lines, "reactor_pushes_fe_while_online", reactor.isActive() && sink2Energy == 2000,
                    "Reactor was online for 5 ticks at 400 FE/tick. Adjacent receiver has " + sink2Energy
                            + " FE (expected 2000). Active=" + reactor.isActive() + ".");

            // 3. Charging a ZPM takes 200 FE per 0.1% charge (one charge unit).
            BlockPos chargePos = base.offset(0, 0, 8);
            level.setBlock(chargePos, ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState(), 3);
            NaquadahGeneratorBlockEntity charger = (NaquadahGeneratorBlockEntity) level.getBlockEntity(chargePos);
            charger.getEnergyStorage().setEnergy(0);
            charger.getEnergyStorage().addEnergy(20_000);
            ItemStack zpm = new ItemStack(ModItems.ZPM.get());
            zpm.setDamageValue(ZpmItem.MAX_CHARGE); // an empty ZPM (0%)
            int startCharge = ZpmItem.getCharge(zpm);
            int unitsAdded = ZpmCharging.charge(charger.getEnergyStorage(), zpm);
            int chargeAfter = ZpmItem.getCharge(zpm);
            int feLeft = charger.getEnergyStorage().getEnergyStored();
            ItemStack lowZpm = new ItemStack(ModItems.ZPM.get());
            lowZpm.setDamageValue(ZpmItem.MAX_CHARGE); // an empty ZPM (0%)
            charger.getEnergyStorage().addEnergy(199);
            int lowUnits = ZpmCharging.charge(charger.getEnergyStorage(), lowZpm);
            int lowFeLeft = charger.getEnergyStorage().getEnergyStored();
            boolean zpmOk = startCharge == 0 && unitsAdded == 100 && chargeAfter == 100 && feLeft == 0
                    && lowUnits == 0 && ZpmItem.getCharge(lowZpm) == 0 && lowFeLeft == 199;
            failed |= check(lines, "zpm_charge_cost_200_fe_per_tenth_percent", zpmOk,
                    "20,000 FE charged the ZPM by " + unitsAdded + " units (" + chargeAfter / 10.0
                            + "%), expected 100 units (10.0%) at 200 FE per 0.1%; FE left " + feLeft
                            + " (expected 0). With 199 FE: " + lowUnits + " units added, FE left " + lowFeLeft
                            + " (expected 0 units and 199 FE).");

            // 4. A single consumer pull respects the source's per-call transfer limit.
            // The test source (reactor controller) can give at most 400 FE per extract call.
            BlockPos consumerPos = base.offset(0, 0, 12);
            BlockPos sourcePos = consumerPos.east();
            level.setBlock(sourcePos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            ReactorControllerBlockEntity source = (ReactorControllerBlockEntity) level.getBlockEntity(sourcePos);
            source.getEnergyStorage().setEnergy(0);
            source.getEnergyStorage().addEnergy(5_000);
            boolean hasSource = ChevronEnergy.hasAdjacentFeSource(level, consumerPos);
            int available = ChevronEnergy.availableAdjacentFe(level, consumerPos, 1_000);
            boolean tookTooMuch = ChevronEnergy.consumeAdjacentFe(level, consumerPos, 1_000);
            int afterTooMuch = source.getEnergyStorage().getEnergyStored();
            boolean tookOneCall = ChevronEnergy.consumeAdjacentFe(level, consumerPos, 400);
            int afterOneCall = source.getEnergyStorage().getEnergyStored();
            boolean consumerOk = hasSource && available == 400 && !tookTooMuch && afterTooMuch == 5_000
                    && tookOneCall && afterOneCall == 4_600;
            failed |= check(lines, "consumer_pull_respects_source_transfer_limit", consumerOk,
                    "Source had 5000 FE, max 400 FE per extract call. Detected=" + hasSource
                            + ", available in one pull for 1000 FE cost=" + available + " (expected 400). "
                            + "Trying to take 1000 FE at once: took=" + tookTooMuch + ", left=" + afterTooMuch
                            + " (expected false and unchanged 5000). Taking 400 FE: took=" + tookOneCall
                            + ", left=" + afterOneCall + " (expected true and 4600).");

            // 5. Transport rings buffer charges over ticks at the source's transfer rate.
            BlockPos bufferPos = base.offset(0, 0, 16);
            BlockPos bufferSourcePos = bufferPos.east();
            level.setBlock(bufferPos, ModBlocks.TRANSPORT_RINGS.get().defaultBlockState(), 3);
            level.setBlock(bufferSourcePos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            TransportRingsBlockEntity rings = (TransportRingsBlockEntity) level.getBlockEntity(bufferPos);
            ReactorControllerBlockEntity bufferSource = (ReactorControllerBlockEntity) level.getBlockEntity(bufferSourcePos);
            rings.getEnergyStorage().setEnergy(0);
            bufferSource.getEnergyStorage().setEnergy(0);
            bufferSource.getEnergyStorage().addEnergy(1_000);
            TransportRingsBlockEntity.tick(level, bufferPos, level.getBlockState(bufferPos), rings);
            int bufferAfterOne = rings.getEnergyStorage().getEnergyStored();
            int sourceAfterOne = bufferSource.getEnergyStorage().getEnergyStored();
            for (int i = 0; i < 2; i++) {
                TransportRingsBlockEntity.tick(level, bufferPos, level.getBlockState(bufferPos), rings);
            }
            int bufferAfterThree = rings.getEnergyStorage().getEnergyStored();
            int sourceAfterThree = bufferSource.getEnergyStorage().getEnergyStored();
            boolean bufferOk = bufferAfterOne == 400 && sourceAfterOne == 600
                    && bufferAfterThree == 1_000 && sourceAfterThree == 0;
            failed |= check(lines, "rings_buffer_charges_at_source_rate", bufferOk,
                    "Rings platform next to a 1000 FE source capped at 400 FE per extract call. "
                            + "After 1 tick: buffer=" + bufferAfterOne + ", source=" + sourceAfterOne
                            + " (expected 400 and 600). After 3 ticks: buffer=" + bufferAfterThree
                            + ", source=" + sourceAfterThree + " (expected 1000 and 0).");

            // 6. Iris control buffer charges over ticks at the source rate, then pays its 1,000 FE cost.
            BlockPos irisPos = base.offset(0, 0, 20);
            BlockPos irisSourcePos = irisPos.east();
            level.setBlock(irisPos, ModBlocks.IRIS_CONTROL.get().defaultBlockState(), 3);
            level.setBlock(irisSourcePos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            IrisControlBlockEntity irisConsole = (IrisControlBlockEntity) level.getBlockEntity(irisPos);
            ReactorControllerBlockEntity irisSource = (ReactorControllerBlockEntity) level.getBlockEntity(irisSourcePos);
            irisConsole.getEnergyStorage().setEnergy(0);
            irisSource.getEnergyStorage().setEnergy(0);
            irisSource.getEnergyStorage().addEnergy(1_500);
            IrisControlBlockEntity.tick(level, irisPos, level.getBlockState(irisPos), irisConsole);
            int irisAfterOne = irisConsole.getEnergyStorage().getEnergyStored();
            int irisSourceAfterOne = irisSource.getEnergyStorage().getEnergyStored();
            for (int i = 0; i < 2; i++) {
                IrisControlBlockEntity.tick(level, irisPos, level.getBlockState(irisPos), irisConsole);
            }
            int irisBufferAfterThree = irisConsole.getEnergyStorage().getEnergyStored();
            int irisSourceAfterThree = irisSource.getEnergyStorage().getEnergyStored();
            int irisPaid = irisConsole.getEnergyStorage().useEnergy(ChevronConfig.IRIS_MOVE_COST.get());
            int irisAfterCost = irisBufferAfterThree - irisPaid;
            boolean irisOk = irisAfterOne == 400 && irisSourceAfterOne == 1_100
                    && irisBufferAfterThree == 1_200 && irisSourceAfterThree == 300
                    && irisPaid == 1_000 && irisAfterCost == 200;
            failed |= check(lines, "iris_buffer_charges_and_pays_1000_fe_cost", irisOk,
                    "Iris console next to a 1500 FE source capped at 400 FE per extract call. "
                            + "After 1 tick: buffer=" + irisAfterOne + ", source=" + irisSourceAfterOne
                            + " (expected 400 and 1100). After 3 ticks: buffer=" + irisBufferAfterThree
                            + ", source=" + irisSourceAfterThree + " (expected 1200 and 300). "
                            + "After paying the " + ChevronConfig.IRIS_MOVE_COST.get() + " FE iris cost: buffer="
                            + irisAfterCost + " (expected 200).");

            // 7. City shield core buffer charges over ticks at the source rate, then pays its 10,000 FE raise cost.
            BlockPos shieldPos = base.offset(0, 0, 24);
            BlockPos shieldSourcePos = shieldPos.east();
            level.setBlock(shieldPos, ModBlocks.CITY_SHIELD_CORE.get().defaultBlockState(), 3);
            level.setBlock(shieldSourcePos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            CityShieldBlockEntity shield = (CityShieldBlockEntity) level.getBlockEntity(shieldPos);
            ReactorControllerBlockEntity shieldSource = (ReactorControllerBlockEntity) level.getBlockEntity(shieldSourcePos);
            shield.getEnergyStorage().setEnergy(0);
            shieldSource.getEnergyStorage().setEnergy(0);
            shieldSource.getEnergyStorage().addEnergy(12_000);
            for (int i = 0; i < 25; i++) {
                CityShieldBlockEntity.tick(level, shieldPos, level.getBlockState(shieldPos), shield);
            }
            int shieldAfter25 = shield.getEnergyStorage().getEnergyStored();
            int shieldSourceAfter25 = shieldSource.getEnergyStorage().getEnergyStored();
            int shieldPaid = shield.getEnergyStorage().useEnergy(ChevronConfig.SHIELD_RAISE_COST.get());
            int shieldAfterCost = shieldAfter25 - shieldPaid;
            for (int i = 0; i < 5; i++) {
                CityShieldBlockEntity.tick(level, shieldPos, level.getBlockState(shieldPos), shield);
            }
            int shieldAfter30 = shield.getEnergyStorage().getEnergyStored();
            int shieldSourceAfter30 = shieldSource.getEnergyStorage().getEnergyStored();
            boolean shieldOk = shieldAfter25 == 10_000 && shieldSourceAfter25 == 2_000
                    && shieldPaid == 10_000 && ChevronConfig.SHIELD_DRAIN_PER_SECOND.get() == 100
                    && shieldAfterCost == 0 && shieldAfter30 == 2_000 && shieldSourceAfter30 == 0;
            failed |= check(lines, "shield_buffer_charges_and_pays_10000_fe_raise_cost", shieldOk,
                    "Shield core next to a 12,000 FE source capped at 400 FE per extract call. "
                            + "After 25 ticks: buffer=" + shieldAfter25 + ", source=" + shieldSourceAfter25
                            + " (expected 10,000 and 2,000). After paying the "
                            + ChevronConfig.SHIELD_RAISE_COST.get() + " FE raise cost: buffer=" + shieldAfterCost
                            + " (expected 0). After 5 more ticks: buffer=" + shieldAfter30 + ", source="
                            + shieldSourceAfter30 + " (expected 2,000 and 0). Drain constant="
                            + ChevronConfig.SHIELD_DRAIN_PER_SECOND.get() + " FE/s (expected 100).");

            // 8. An active shield drains 100 FE per second from its buffer and lowers when it cannot pay.
            level.setBlock(shieldPos, level.getBlockState(shieldPos).setValue(CityShieldCoreBlock.ACTIVE, true), 3);
            shield.getEnergyStorage().setEnergy(250);
            boolean drain1 = CityShieldBlockEntity.drainSecond(level, shieldPos, level.getBlockState(shieldPos), shield);
            int shieldAfterDrain1 = shield.getEnergyStorage().getEnergyStored();
            boolean drain2 = CityShieldBlockEntity.drainSecond(level, shieldPos, level.getBlockState(shieldPos), shield);
            int shieldAfterDrain2 = shield.getEnergyStorage().getEnergyStored();
            boolean drain3 = CityShieldBlockEntity.drainSecond(level, shieldPos, level.getBlockState(shieldPos), shield);
            int shieldAfterDrain3 = shield.getEnergyStorage().getEnergyStored();
            boolean shieldLowered = !level.getBlockState(shieldPos).getValue(CityShieldCoreBlock.ACTIVE);
            boolean drainOk = drain1 && drain2 && !drain3 && shieldAfterDrain1 == 150
                    && shieldAfterDrain2 == 50 && shieldAfterDrain3 == 50 && shieldLowered;
            failed |= check(lines, "shield_drains_100_fe_per_second_and_lowers_when_empty", drainOk,
                    "Active shield with 250 FE in its buffer and an adjacent (empty) FE source. "
                            + "After 1 second: up=" + drain1 + ", buffer=" + shieldAfterDrain1
                            + " (expected true and 150). After 2 seconds: up=" + drain2 + ", buffer="
                            + shieldAfterDrain2 + " (expected true and 50). At 50 FE, below the 100 FE upkeep: up="
                            + drain3 + ", buffer=" + shieldAfterDrain3 + " (expected false, buffer unchanged 50). "
                            + "Shield block active after empty=" + !shieldLowered + " (expected false).");

            // 9. The power failure messages select the right language keys and fill in the numbers.
            JsonObject lang = loadLang();
            boolean ringsMsg = messageMatches(lang, TransportRingsBlock.noPowerMessage(800),
                    "message.chevron.rings_no_power", "5000", "800", "buffer");
            boolean irisMsg = messageMatches(lang, IrisControlBlock.noPowerMessage(300),
                    "message.chevron.iris_no_power", "1000", "300", "buffer");
            boolean shieldMsg = messageMatches(lang, CityShieldCoreBlock.noPowerMessage(4000),
                    "message.chevron.shield_no_power", "10000", "4000", "buffer");
            boolean outMsg = messageMatches(lang, CityShieldBlockEntity.outOfPowerMessage(),
                    "message.chevron.shield_out_of_power", "buffer");
            boolean messagesOk = ringsMsg && irisMsg && shieldMsg && outMsg;
            failed |= check(lines, "machine_power_messages_match_language_text", messagesOk,
                    "Rings no-power message (5000 needed, 800 in buffer) ok=" + ringsMsg
                            + ". Iris no-power message (1000 needed, 300 in buffer) ok=" + irisMsg
                            + ". Shield no-power message (10000 needed, 4000 in buffer) ok=" + shieldMsg
                            + ". Shield out-of-power message ok=" + outMsg
                            + ". Each must use its language key and show the right numbers and the word buffer.");

            // ---- v0.16.0 checks ----
            // 10. Config defaults match the documented FE values.
            boolean configOk = ChevronConfig.GENERATOR_FE_PER_TICK.get() == 40
                    && ChevronConfig.GENERATOR_CAPACITY.get() == 100_000
                    && ChevronConfig.REACTOR_FE_PER_TICK.get() == 400
                    && ChevronConfig.REACTOR_CAPACITY.get() == 1_000_000
                    && ChevronConfig.ZPM_FE_PER_UNIT.get() == 200
                    && ChevronConfig.RINGS_TELEPORT_COST.get() == 5_000
                    && ChevronConfig.IRIS_MOVE_COST.get() == 1_000
                    && ChevronConfig.SHIELD_RAISE_COST.get() == 10_000
                    && ChevronConfig.SHIELD_DRAIN_PER_SECOND.get() == 100;
            failed |= check(lines, "config_defaults_match_documented_values", configOk,
                    "Config defaults: generator " + ChevronConfig.GENERATOR_FE_PER_TICK.get() + " FE/t, reactor "
                            + ChevronConfig.REACTOR_FE_PER_TICK.get() + " FE/t, ZPM " + ChevronConfig.ZPM_FE_PER_UNIT.get()
                            + " FE/0.1%, rings " + ChevronConfig.RINGS_TELEPORT_COST.get() + " FE, iris "
                            + ChevronConfig.IRIS_MOVE_COST.get() + " FE, shield raise " + ChevronConfig.SHIELD_RAISE_COST.get()
                            + " FE, drain " + ChevronConfig.SHIELD_DRAIN_PER_SECOND.get() + " FE/s (expected 40, 400, 200, 5000, 1000, 10000, 100).");

            // 11. Gun ammo: rounds go down on use, a matching magazine refills the gun.
            ItemStack p90 = new ItemStack(ModItems.P90.get());
            boolean gunStart = com.chevron.mod.entity.GunAmmo.getRounds(p90) == 0;
            com.chevron.mod.entity.GunAmmo.setRounds(p90, 3);
            boolean usedRound = com.chevron.mod.entity.GunAmmo.consumeRound(p90);
            int afterRound = com.chevron.mod.entity.GunAmmo.getRounds(p90);
            ItemStack mag = new ItemStack(ModItems.P90_MAGAZINE.get(), 2);
            List<ItemStack> bag = new ArrayList<>(List.of(mag));
            boolean wrongMag = com.chevron.mod.entity.GunAmmo.reloadFrom(p90, List.of(new ItemStack(ModItems.MP5_MAGAZINE.get())));
            boolean reloaded = com.chevron.mod.entity.GunAmmo.reloadFrom(p90, bag);
            int afterReload = com.chevron.mod.entity.GunAmmo.getRounds(p90);
            boolean ammoOk = gunStart && usedRound && afterRound == 2 && !wrongMag && reloaded
                    && afterReload == com.chevron.mod.entity.GunAmmo.P90_MAGAZINE && mag.getCount() == 1;
            failed |= check(lines, "gun_ammo_and_reload_from_magazine", ammoOk,
                    "New P90 has 0 rounds=" + gunStart + ". Set 3 rounds and fired: rounds=" + afterRound
                            + " (expected 2). Wrong magazine loaded=" + wrongMag + " (expected false). P90 magazine loaded="
                            + reloaded + ", rounds=" + afterReload + " (expected 30), magazines left=" + mag.getCount()
                            + " (expected 1).");

            // 12. Ship has a cargo hold that saves and loads, and every ship kind has a weapon.
            com.chevron.mod.entity.ShipEntity ship = ModEntities.SHIP.get().create(level);
            boolean shipOk = false;
            boolean weaponOk = true;
            if (ship != null) {
                ship.setKind(com.chevron.mod.entity.ShipKind.HAATAK);
                ship.getCargo().setItem(0, new ItemStack(ModItems.NAQUADAH_INGOT.get(), 7));
                CompoundTag shipTag = new CompoundTag();
                ship.saveWithoutId(shipTag);
                com.chevron.mod.entity.ShipEntity copy = ModEntities.SHIP.get().create(level);
                if (copy != null) {
                    copy.load(shipTag);
                    ItemStack cargoStack = copy.getCargo().getItem(0);
                    shipOk = copy.getKind() == com.chevron.mod.entity.ShipKind.HAATAK
                            && cargoStack.is(ModItems.NAQUADAH_INGOT.get()) && cargoStack.getCount() == 7;
                }
                ship.discard();
            }
            for (com.chevron.mod.entity.ShipKind kind : com.chevron.mod.entity.ShipKind.values()) {
                weaponOk &= kind.weaponDamage() > 0.0F;
            }
            failed |= check(lines, "ship_cargo_saves_and_all_kinds_have_weapons", shipOk && weaponOk,
                    "Ship cargo hold saved 7 naquadah ingots and loaded back=" + shipOk
                            + ". All 7 ship kinds have a weapon damage above 0=" + weaponOk + ".");

            // 13. Raised city shield reports its zone and removes projectiles inside it.
            level.setBlock(shieldPos, level.getBlockState(shieldPos).setValue(CityShieldCoreBlock.ACTIVE, true), 3);
            shield.getEnergyStorage().setEnergy(1_000);
            CityShieldBlockEntity.tick(level, shieldPos, level.getBlockState(shieldPos), shield);
            Vec3 inside = shieldPos.getCenter().add(5.0, 1.0, 0.0);
            Vec3 outside = shieldPos.getCenter().add(30.0, 1.0, 0.0);
            boolean shieldInside = CityShieldBlockEntity.isShielded(level, inside);
            boolean shieldOutside = CityShieldBlockEntity.isShielded(level, outside);
            net.minecraft.world.entity.projectile.Arrow arrow = new net.minecraft.world.entity.projectile.Arrow(level,
                    shieldPos.getX() + 5.5, shieldPos.getY() + 1.0, shieldPos.getZ() + 0.5,
                    ItemStack.EMPTY, new ItemStack(net.minecraft.world.item.Items.ARROW));
            level.addFreshEntity(arrow);
            int removedArrow = CityShieldBlockEntity.clearProjectiles(level, new AABB(shieldPos).inflate(CityShieldBlockEntity.SHIELD_RADIUS));
            boolean projectileOk = shieldInside && !shieldOutside && removedArrow >= 1 && !arrow.isAlive();
            failed |= check(lines, "city_shield_blocks_projectiles", projectileOk,
                    "Raised shield at " + shieldPos.toShortString() + ": point 5 blocks away shielded=" + shieldInside
                            + " (expected true), point 30 blocks away shielded=" + shieldOutside
                            + " (expected false). Projectiles removed inside the zone=" + removedArrow
                            + " (expected at least 1), arrow alive=" + arrow.isAlive() + " (expected false).");

            // 14. Natural spawns: gate world biomes list local enemies.
            var biomeRegistry = server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
            boolean jaffaChulak = biomeHasMonster(biomeRegistry, "chulak_highlands", ModEntities.JAFFA.get());
            boolean primeChulak = biomeHasMonster(biomeRegistry, "chulak_highlands", ModEntities.FIRST_PRIME.get());
            boolean lordDakara = biomeHasMonster(biomeRegistry, "dakara_valley", ModEntities.SYSTEM_LORD.get());
            boolean wraithLantea = biomeHasMonster(biomeRegistry, "lantea_sea", ModEntities.WRAITH.get());
            boolean queenLantea = biomeHasMonster(biomeRegistry, "lantea_sea", ModEntities.WRAITH_QUEEN.get());
            boolean spawnOk = jaffaChulak && primeChulak && lordDakara && wraithLantea && queenLantea;
            failed |= check(lines, "natural_mob_spawns_in_gate_worlds", spawnOk,
                    "Biome monster spawn lists: chulak jaffa=" + jaffaChulak + ", first prime=" + primeChulak
                            + "; dakara system lord=" + lordDakara + "; lantea wraith=" + wraithLantea
                            + ", wraith queen=" + queenLantea + " (all expected true).");

            // 15. Gate world landmarks build once and leave a marker.
            BlockPos landmark = base.offset(0, 30, 0);
            com.chevron.mod.gate.GateSites.ensure(level, com.chevron.mod.gate.GateSites.ABYDOS, landmark.offset(-10, 0, 4), Direction.SOUTH);
            boolean landmarkBuilt = level.getBlockState(landmark.below()).is(ModBlocks.ABYDOS_SANDSTONE.get())
                    && level.getBlockState(landmark.offset(-3, 0, -3)).is(net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE)
                    && level.getBlockState(landmark).is(net.minecraft.world.level.block.Blocks.CHISELED_SANDSTONE);
            // A second call must not rebuild or replace a block.
            level.setBlock(landmark.above(1), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
            com.chevron.mod.gate.GateSites.ensure(level, com.chevron.mod.gate.GateSites.ABYDOS, landmark.offset(-10, 0, 4), Direction.SOUTH);
            boolean landmarkKept = level.getBlockState(landmark.above(1)).is(net.minecraft.world.level.block.Blocks.DIRT);
            for (int dx = -4; dx <= 4; dx++) {
                for (int dy = -1; dy <= 5; dy++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        level.setBlock(landmark.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            failed |= check(lines, "gate_world_landmark_builds_once", landmarkBuilt && landmarkKept,
                    "Abydos landmark at " + landmark.toShortString() + ": floor, corner pillar and centre built="
                            + landmarkBuilt + ", second call kept the block above=" + landmarkKept + " (both expected true).");

            // 16. Admin helpers: /chevron fe fills nearby machine buffers and /chevron rig builds a working rig.
            int filled = com.chevron.mod.command.ChevronCommands.fillNearbyFe(level, genPos, 3, 777);
            int genAfterFill = generator.getEnergyStorage().getEnergyStored();
            BlockPos rigPos = base.offset(0, 26, 0);
            com.chevron.mod.command.ChevronCommands.buildRig(level, rigPos);
            boolean rigBuilt = level.getBlockState(rigPos.offset(-3, 0, 0)).is(ModBlocks.NAQUADAH_GENERATOR.get())
                    && level.getBlockState(rigPos.offset(-2, 0, 0)).is(ModBlocks.REACTOR_CONTROLLER.get())
                    && level.getBlockState(rigPos.offset(0, 0, 0)).is(ModBlocks.TRANSPORT_RINGS.get())
                    && level.getBlockState(rigPos.offset(4, 0, 0)).is(ModBlocks.TRANSPORT_RINGS.get())
                    && level.getBlockState(rigPos.offset(-3, 0, 2)).is(ModBlocks.IRIS_CONTROL.get())
                    && level.getBlockState(rigPos.offset(-1, 0, 2)).is(ModBlocks.CITY_SHIELD_CORE.get());
            boolean rigFuelled = level.getBlockEntity(rigPos.offset(-3, 0, 0)) instanceof NaquadahGeneratorBlockEntity rigGen
                    && rigGen.getFuelTicks() > 0;
            for (int dx = -5; dx <= 6; dx++) {
                for (int dy = -1; dy <= 2; dy++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        level.setBlock(rigPos.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            boolean adminOk = filled > 0 && genAfterFill == 777 && rigBuilt && rigFuelled;
            failed |= check(lines, "admin_helpers_fill_fe_and_build_rig", adminOk,
                    "fillNearbyFe filled " + filled + " machines, generator buffer=" + genAfterFill
                            + " (expected 777). Rig blocks placed=" + rigBuilt + ", generator fuelled=" + rigFuelled
                            + " (both expected true).");

            // ---- v0.17.0 checks ----
            // 17. New config defaults for v0.17.0.
            boolean v17ConfigOk = ChevronConfig.GATE_OPEN_SECONDS.get() == 30
                    && ChevronConfig.SHIP_HULL_HEALTH.get() == 100
                    && ChevronConfig.SHIP_CRASH_DAMAGE.get() == 8
                    && ChevronConfig.REACTOR_MAX_HEAT.get() == 100
                    && ChevronConfig.RELAY_CAPACITY.get() == 5_000
                    && ChevronConfig.RELAY_TRANSFER.get() == 200
                    && ChevronConfig.COMPUTER_DIAL_COST.get() == 500;
            failed |= check(lines, "v17_config_defaults", v17ConfigOk,
                    "New config defaults: gateOpenSeconds=" + ChevronConfig.GATE_OPEN_SECONDS.get()
                            + ", shipHullHealth=" + ChevronConfig.SHIP_HULL_HEALTH.get()
                            + ", shipCrashDamage=" + ChevronConfig.SHIP_CRASH_DAMAGE.get()
                            + ", reactorMaxHeat=" + ChevronConfig.REACTOR_MAX_HEAT.get()
                            + ", relayCapacity=" + ChevronConfig.RELAY_CAPACITY.get()
                            + ", relayTransfer=" + ChevronConfig.RELAY_TRANSFER.get()
                            + ", computerDialCost=" + ChevronConfig.COMPUTER_DIAL_COST.get()
                            + " (expected 30, 100, 8, 100, 5000, 200, 500).");

            // 18. Reactor heat rises while running, overheats at the limit, then cools when offline.
            BlockPos heatPos = base.offset(0, 12, 3);
            level.setBlock(heatPos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
            ReactorControllerBlockEntity heatReactor = (ReactorControllerBlockEntity) level.getBlockEntity(heatPos);
            heatReactor.setHeat(0);
            heatReactor.setActive(true);
            for (int i = 0; i < 10; i++) {
                ReactorControllerBlockEntity.tick(level, heatPos, level.getBlockState(heatPos), heatReactor);
            }
            int heatAfterRun = heatReactor.getHeat();
            heatReactor.setActive(false);
            for (int i = 0; i < 20; i++) {
                ReactorControllerBlockEntity.tick(level, heatPos, level.getBlockState(heatPos), heatReactor);
            }
            int heatAfterCool = heatReactor.getHeat();
            heatReactor.setHeat(ChevronConfig.REACTOR_MAX_HEAT.get());
            heatReactor.setActive(true);
            ReactorControllerBlockEntity.tick(level, heatPos, level.getBlockState(heatPos), heatReactor);
            boolean overheatedOff = !heatReactor.isActive();
            boolean heatOk = heatAfterRun == 1 && heatAfterCool == 0 && overheatedOff;
            failed |= check(lines, "reactor_heat_rises_cools_and_overheats", heatOk,
                    "Reactor ran 10 ticks: heat=" + heatAfterRun + " (expected 1). Offline for 20 ticks: heat="
                            + heatAfterCool + " (expected 0). At max heat it went offline=" + overheatedOff
                            + " (expected true).");

            // 19. Power Relay pushes FE to an adjacent machine and balances FE with a linked relay.
            BlockPos relayPos = base.offset(0, 6, 0);
            BlockPos relaySinkPos = relayPos.east();
            level.setBlock(relayPos, ModBlocks.POWER_RELAY.get().defaultBlockState(), 3);
            level.setBlock(relaySinkPos, ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState(), 3);
            com.chevron.mod.block.entity.PowerRelayBlockEntity relay =
                    (com.chevron.mod.block.entity.PowerRelayBlockEntity) level.getBlockEntity(relayPos);
            NaquadahGeneratorBlockEntity relaySink = (NaquadahGeneratorBlockEntity) level.getBlockEntity(relaySinkPos);
            relay.getEnergyStorage().setEnergy(1_000);
            relaySink.getEnergyStorage().setEnergy(0);
            com.chevron.mod.block.entity.PowerRelayBlockEntity.tick(level, relayPos,
                    level.getBlockState(relayPos), relay);
            int relayLeft = relay.getEnergyStorage().getEnergyStored();
            int relayGiven = relaySink.getEnergyStorage().getEnergyStored();
            BlockPos relayBPos = base.offset(0, 6, 3);
            BlockPos relayCPos = base.offset(3, 6, 3);
            level.setBlock(relayBPos, ModBlocks.POWER_RELAY.get().defaultBlockState(), 3);
            level.setBlock(relayCPos, ModBlocks.POWER_RELAY.get().defaultBlockState(), 3);
            com.chevron.mod.block.entity.PowerRelayBlockEntity relayB =
                    (com.chevron.mod.block.entity.PowerRelayBlockEntity) level.getBlockEntity(relayBPos);
            com.chevron.mod.block.entity.PowerRelayBlockEntity relayC =
                    (com.chevron.mod.block.entity.PowerRelayBlockEntity) level.getBlockEntity(relayCPos);
            CompoundTag relayBTag = new CompoundTag();
            relayBTag.putInt("Energy", 1_000);
            relayBTag.putLong("Partner", relayCPos.asLong());
            relayB.loadWithComponents(relayBTag, level.registryAccess());
            CompoundTag relayCTag = new CompoundTag();
            relayCTag.putInt("Energy", 0);
            relayCTag.putLong("Partner", relayBPos.asLong());
            relayC.loadWithComponents(relayCTag, level.registryAccess());
            com.chevron.mod.block.entity.PowerRelayBlockEntity.tick(level, relayBPos,
                    level.getBlockState(relayBPos), relayB);
            int relayBLeft = relayB.getEnergyStorage().getEnergyStored();
            int relayCGot = relayC.getEnergyStorage().getEnergyStored();
            boolean relayOk = relayLeft == 800 && relayGiven == 200 && relayB.hasPartner()
                    && relayBLeft == 800 && relayCGot == 200;
            failed |= check(lines, "power_relay_transfers_and_links", relayOk,
                    "Relay with 1000 FE next to an empty generator: relay=" + relayLeft + ", sink=" + relayGiven
                            + " (expected 800 and 200). Linked relay with 1000 FE balancing with an empty relay: donor="
                            + relayBLeft + ", receiver=" + relayCGot + ", partner set=" + relayB.hasPartner()
                            + " (expected 800, 200, true).");

            // 20. Ship hull saves and Ship Hull blocks repair damage.
            com.chevron.mod.entity.ShipEntity hullShip = ModEntities.SHIP.get().create(level);
            boolean hullOk = false;
            if (hullShip != null) {
                hullShip.setKind(com.chevron.mod.entity.ShipKind.DEATH_GLIDER);
                float maxHull = hullShip.getMaxHull();
                hullShip.setHull(10.0F);
                boolean repaired = hullShip.repair(com.chevron.mod.entity.ShipEntity.REPAIR_PER_HULL_BLOCK);
                float afterRepair = hullShip.getHull();
                CompoundTag hullTag = new CompoundTag();
                hullShip.saveWithoutId(hullTag);
                com.chevron.mod.entity.ShipEntity hullCopy = ModEntities.SHIP.get().create(level);
                boolean loaded = false;
                if (hullCopy != null) {
                    hullCopy.load(hullTag);
                    loaded = Math.abs(hullCopy.getHull() - afterRepair) < 0.01F;
                    hullCopy.discard();
                }
                hullOk = maxHull >= 35.0F && repaired && Math.abs(afterRepair - 35.0F) < 0.01F && loaded;
                hullShip.discard();
            }
            failed |= check(lines, "ship_hull_repairs_and_saves", hullOk,
                    "Death Glider hull set to 10, repaired by one Ship Hull block (+25), saved and loaded back with the same hull="
                            + hullOk + " (expected true).");

            // 21. Random gate addresses resolve to gate worlds; data-pack address registry works.
            int[] randomSymbols = {0, 1, 2, 3, 4, 5, 6};
            com.chevron.mod.gate.GateAddress randomResolved = com.chevron.mod.gate.GateAddresses.resolve(randomSymbols);
            boolean randomOk = com.chevron.mod.gate.GateAddresses.bySymbols(randomSymbols) == null
                    && randomResolved != null
                    && randomResolved.dimension().location().getNamespace().equals(Chevron.MOD_ID);
            boolean knownOk = com.chevron.mod.gate.GateAddresses.resolve(com.chevron.mod.gate.GateAddresses.ABYDOS.symbols())
                    .dimension().equals(com.chevron.mod.gate.GateAddresses.ABYDOS.dimension());
            int[] badSymbols = {1, 2, 3, 4, 5, 6, 99};
            boolean invalidOk = com.chevron.mod.gate.GateAddresses.resolve(badSymbols) == null;
            int extraBefore = com.chevron.mod.compat.ExtraGateAddresses.all().size();
            int[] extraSymbols = {1, 2, 3, 4, 5, 6, 7};
            com.chevron.mod.compat.ExtraGateAddresses.add(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "selftest_address"),
                    com.chevron.mod.gate.Abydos.DIMENSION, extraSymbols, "Selftest");
            boolean extraOk = com.chevron.mod.compat.ExtraGateAddresses.all().size() == extraBefore + 1
                    && com.chevron.mod.compat.ExtraGateAddresses.all().stream().anyMatch(e ->
                    e.symbols().length == 7 && e.dimension().equals(com.chevron.mod.gate.Abydos.DIMENSION)
                            && java.util.Arrays.equals(e.symbols(), extraSymbols));
            com.chevron.mod.compat.ExtraGateAddresses.clear();
            failed |= check(lines, "random_and_datapack_gate_addresses", randomOk && knownOk && invalidOk && extraOk,
                    "Unknown 7-symbol address resolves to " + (randomResolved == null ? "null"
                            : randomResolved.dimension().location()) + "=" + randomOk
                            + ", known Abydos still resolves=" + knownOk + ", invalid symbols return null=" + invalidOk
                            + ", ExtraGateAddresses add/list/clear=" + extraOk + ".");

            // 22. Dialing computer stores FE and a stored address, and lights while charged.
            BlockPos computerPos = base.offset(0, 14, 0);
            level.setBlock(computerPos, ModBlocks.DIALING_COMPUTER.get().defaultBlockState()
                    .setValue(DialingComputerBlock.FACING, Direction.NORTH), 3);
            com.chevron.mod.block.entity.DialingComputerBlockEntity computer =
                    (com.chevron.mod.block.entity.DialingComputerBlockEntity) level.getBlockEntity(computerPos);
            computer.getEnergyStorage().setEnergy(500);
            computer.setStoredAddress(com.chevron.mod.gate.GateAddresses.ABYDOS);
            com.chevron.mod.block.entity.DialingComputerBlockEntity.tick(level, computerPos,
                    level.getBlockState(computerPos), computer);
            boolean computerPowered = level.getBlockState(computerPos).getValue(DialingComputerBlock.POWERED);
            boolean computerOk = computer.getEnergyStorage().getEnergyStored() == 500
                    && com.chevron.mod.gate.GateAddresses.ABYDOS.csv().equals(computer.getStoredCsv())
                    && computerPowered;
            failed |= check(lines, "dialing_computer_state", computerOk,
                    "Dialing computer with 500 FE and stored Abydos address: FE="
                            + computer.getEnergyStorage().getEnergyStored() + ", stored=" + computer.getStoredCsv()
                            + ", powered state=" + computerPowered + " (expected 500, " + com.chevron.mod.gate.GateAddresses.ABYDOS.csv()
                            + ", true).");

            // 23-25. v0.17 gate checks: lockdown access, gate-room protection and the living gate flow.
            failed |= runGateChecks(lines, level, server, base);
            failed |= runV20Checks(lines, level, server, base);
            failed |= runV21Checks(lines, level, server, base);
            failed |= runV22Checks(lines, level, server, base);
            failed |= runV23Checks(lines, level, server, base);
            failed |= runV24Checks(lines, level, server, base);
            failed |= runV25Checks(lines, level, server, base);
            failed |= runV26Checks(lines, level, server, base);
            failed |= runV27Checks(lines, level, server, base);

            // ---- v0.18.0 checks ----
            // 26. MALP remote links, scans and accepts movement commands.
            com.chevron.mod.entity.MalpEntity testMalp = ModEntities.MALP.get().create(level);
            boolean malpOk = false;
            if (testMalp != null) {
                testMalp.setPos(genPos.getX() + 2.0, genPos.getY() + 1.0, genPos.getZ() + 0.5);
                level.addFreshEntity(testMalp);
                ItemStack malpRemote = new ItemStack(ModItems.MALP_REMOTE.get());
                com.chevron.mod.item.MalpRemoteItem.setLinked(malpRemote, testMalp.getUUID());
                boolean found = com.chevron.mod.item.MalpRemoteItem.findLinked(level, malpRemote) == testMalp;
                testMalp.applyRemote(1);
                boolean forward = testMalp.getRemoteTicks() > 0 && testMalp.getRemoteTarget() != null;
                Component scan = com.chevron.mod.item.MalpRemoteItem.scanMessage(level, testMalp);
                testMalp.applyRemote(0);
                malpOk = found && forward && scan != null && testMalp.getRemoteTicks() == 0;
                testMalp.discard();
            }
            failed |= check(lines, "malp_remote_links_scans_and_moves", malpOk,
                    "MALP remote link found the MALP=" + malpOk + " (expected true). A forward command sets a target and a stop command clears it.");

            // 27. Gate ripple effect ticks down and comparator signal matches every gate state.
            BlockPos ripplePos = base.offset(0, 16, 6);
            level.setBlock(ripplePos, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            boolean rippleOk = false;
            if (level.getBlockEntity(ripplePos) instanceof StargateBlockEntity rippleGate) {
                rippleGate.ripple();
                int rippleStart = rippleGate.getRippleTicks();
                CompoundTag rippleTag = rippleGate.getUpdateTag(level.registryAccess());
                StargateBlockEntity.tick(level, ripplePos, level.getBlockState(ripplePos), rippleGate);
                int rippleAfter = rippleGate.getRippleTicks();
                boolean signalOk = com.chevron.mod.gate.GateSignal.value(GateState.IDLE, false, false) == 0
                        && com.chevron.mod.gate.GateSignal.value(GateState.DIALING, false, false) == 3
                        && com.chevron.mod.gate.GateSignal.value(GateState.DIALING, true, false) == 5
                        && com.chevron.mod.gate.GateSignal.value(GateState.OPENING, false, false) == 6
                        && com.chevron.mod.gate.GateSignal.value(GateState.ACTIVE, false, false) == 10
                        && com.chevron.mod.gate.GateSignal.value(GateState.ACTIVE, false, true) == 15;
                rippleOk = rippleStart == 20 && rippleAfter == 19 && rippleTag.getInt("RippleTicks") == 20 && signalOk;
                level.setBlock(ripplePos, Blocks.AIR.defaultBlockState(), 3);
            }
            failed |= check(lines, "gate_ripple_and_comparator_signal", rippleOk,
                    "Ripple set to 20, ticked down to 19, saved in NBT, and comparator values 0/3/5/6/10/15 matched=" + rippleOk + ".");

            // 28. Gate access actions change use rights and add log lines that save.
            GateSavedData logData = GateSavedData.get(level);
            BlockPos logPos = base.offset(4, 16, 6);
            FakePlayer logOwner = fakePlayer(level, "11111111-1111-1111-1111-111111111111", "LogOwner");
            FakePlayer logGuest = fakePlayer(level, "22222222-2222-2222-2222-222222222222", "LogGuest");
            logData.setOwnerIfAbsent(level, logPos, logOwner);
            logData.setLocked(level, logPos, true);
            boolean lockBlocks = !logData.canUse(level, logPos, logGuest) && logData.canUse(level, logPos, logOwner);
            logData.allow(level, logPos, "LogGuest");
            boolean allowWorks = logData.canUse(level, logPos, logGuest);
            logData.removeAllowed(level, logPos, "LogGuest");
            boolean removeWorks = !logData.canUse(level, logPos, logGuest);
            CompoundTag savedLogTag = logData.save(new CompoundTag(), level.registryAccess());
            boolean logSaved = savedLogTag.getList("Log", 8).size() >= 4
                    && logData.log().stream().anyMatch(line -> line.startsWith("Allow LogGuest"))
                    && logData.log().stream().anyMatch(line -> line.startsWith("Lockdown on"));
            logData.unregister(level.dimension(), logPos);
            boolean logOk = lockBlocks && allowWorks && removeWorks && logSaved;
            failed |= check(lines, "gate_access_actions_and_log_save", logOk,
                    "Lock blocks guest and allows owner=" + lockBlocks + ", allow lets guest use=" + allowWorks
                            + ", remove blocks guest again=" + removeWorks + ", log lines saved=" + logSaved + ".");

            // 29. Ship shield absorbs damage before hull, recharges after the delay and saves.
            com.chevron.mod.entity.ShipEntity shieldShip = ModEntities.SHIP.get().create(level);
            boolean shipShieldOk = false;
            if (shieldShip != null) {
                shieldShip.setKind(com.chevron.mod.entity.ShipKind.DEATH_GLIDER);
                float maxShield = shieldShip.getMaxShield();
                float hullStart = shieldShip.getHull();
                shieldShip.setShield(20.0F);
                shieldShip.hurtHull(5.0F, level);
                boolean absorbed = Math.abs(shieldShip.getShield() - 15.0F) < 0.01F
                        && Math.abs(shieldShip.getHull() - hullStart) < 0.01F;
                shieldShip.setShield(10.0F);
                shieldShip.hurtHull(5.0F, level);
                for (int i = 0; i < 100; i++) {
                    shieldShip.tickShield();
                }
                boolean recharged = shieldShip.getShield() > 5.0F;
                shieldShip.setHostile(true);
                CompoundTag shieldTag = new CompoundTag();
                shieldShip.saveWithoutId(shieldTag);
                com.chevron.mod.entity.ShipEntity shieldCopy = ModEntities.SHIP.get().create(level);
                boolean loaded = false;
                if (shieldCopy != null) {
                    shieldCopy.load(shieldTag);
                    loaded = shieldCopy.isHostile()
                            && Math.abs(shieldCopy.getShield() - shieldShip.getShield()) < 0.01F;
                    shieldCopy.discard();
                }
                shipShieldOk = maxShield > 0.0F && absorbed && recharged && loaded;
                shieldShip.discard();
            }
            failed |= check(lines, "ship_shield_absorbs_regenerates_and_saves", shipShieldOk,
                    "Shield absorbed 5 damage with no hull loss, recharged after the delay, and the shield value and hostile flag saved and loaded="
                            + shipShieldOk + " (expected true).");

            // 30. Ore and metal blocks have the right tool tier tags.
            boolean naquadahStone = ModBlocks.NAQUADAH_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_STONE_TOOL)
                    && ModBlocks.DEEPSLATE_NAQUADAH_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_STONE_TOOL)
                    && ModBlocks.NAQUADAH_BLOCK.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_STONE_TOOL);
            boolean triniumIron = ModBlocks.TRINIUM_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_IRON_TOOL)
                    && ModBlocks.DEEPSLATE_TRINIUM_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_IRON_TOOL)
                    && ModBlocks.TRINIUM_BLOCK.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_IRON_TOOL);
            boolean naquadriaDiamond = ModBlocks.NAQUADRIA_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_DIAMOND_TOOL)
                    && ModBlocks.NAQUADRIA_BLOCK.get().defaultBlockState().is(net.minecraft.tags.BlockTags.NEEDS_DIAMOND_TOOL);
            boolean pickaxe = ModBlocks.NAQUADAH_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                    && ModBlocks.NAQUADRIA_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                    && ModBlocks.TRINIUM_ORE.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                    && ModBlocks.SHIP_HULL.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE);
            boolean toolsOk = naquadahStone && triniumIron && naquadriaDiamond && pickaxe;
            failed |= check(lines, "ore_tool_tier_tags", toolsOk,
                    "Naquadah needs stone=" + naquadahStone + ", trinium needs iron=" + triniumIron
                            + ", naquadria needs diamond=" + naquadriaDiamond + ", all are pickaxe-mineable=" + pickaxe + ".");

            // 17. Optional cross-mod FE transfer: runs when a known FE mod block is installed.
            Boolean crossMod = crossModFeCheck(level, base.offset(0, 0, 60));
            int totalChecks = EXPECTED_CHECKS + NEW_CHECKS;
            if (crossMod != null) {
                totalChecks++;
                failed |= check(lines, "cross_mod_fe_transfer", crossMod,
                        crossModDetail);
            }
            lines.add("SUMMARY " + (failed ? "FAIL" : "PASS") + " checks=" + totalChecks);
        } catch (Throwable t) {
            lines.add("FAIL self_test_exception " + t.getClass().getSimpleName() + ": " + t.getMessage());
            lines.add("SUMMARY FAIL checks=" + (EXPECTED_CHECKS + NEW_CHECKS));
            failed = true;
            Chevron.LOGGER.error("Chevron FE self-test crashed", t);
        } finally {
            try {
                if (rigPlaced && server.overworld() != null) {
                    clear(server.overworld(), base);
                }
            } catch (Throwable ignored) {
                // Cleanup is best effort.
            }
            writeResult(lines);
            for (String line : lines) {
                Chevron.LOGGER.info("Chevron FE self-test: {}", line);
            }
            Chevron.LOGGER.info("Chevron FE self-test finished: {}", failed ? "FAIL" : "PASS");
            server.halt(false);
        }
    }

    private static String crossModDetail = "No known third-party FE block installed; check skipped.";

    /**
     * Tries to push FE from a fuelled Chevron generator into a real block from another mod.
     * Returns true on transfer, false when a candidate block exists but took no FE, and null
     * when no known FE mod block is installed.
     */
    private static Boolean crossModFeCheck(ServerLevel level, BlockPos spot) {
        String[] candidates = {
                "mekanism:energized_smelter", "mekanism:metallurgic_infuser", "mekanism:electrolytic_separator",
                "mekanism:enrichment_chamber", "mekanism:basic_energy_cube",
                "powah:energy_cell_starter", "powah:energy_cell_basic", "powah:energy_cell_hardened",
                "powah:energy_hopper_starter", "fluxnetworks:flux_controller", "energymeter:energy_meter"
        };
        StringBuilder detail = new StringBuilder();
        boolean found = false;
        for (String id : candidates) {
            var block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                    net.minecraft.resources.ResourceLocation.parse(id));
            if (block == null || block == net.minecraft.world.level.block.Blocks.AIR) {
                continue;
            }
            found = true;
            clear(level, spot);
            BlockPos genPos = spot;
            BlockPos otherPos = spot.east();
            level.setBlock(genPos, ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState(), 3);
            level.setBlock(otherPos, block.defaultBlockState(), 3);
            if (!(level.getBlockEntity(genPos) instanceof NaquadahGeneratorBlockEntity gen)) {
                detail.append(id).append(": no generator; ");
                continue;
            }
            // Let the other mod's block entity tick a few times so it finishes setup (configs, energy object).
            net.minecraft.world.level.block.entity.BlockEntity otherBe = level.getBlockEntity(otherPos);
            if (otherBe != null && block instanceof net.minecraft.world.level.block.EntityBlock entityBlock) {
                @SuppressWarnings({"rawtypes", "unchecked"})
                net.minecraft.world.level.block.entity.BlockEntityTicker ticker = entityBlock.getTicker(
                        level, otherBe.getBlockState(), (net.minecraft.world.level.block.entity.BlockEntityType) otherBe.getType());
                if (ticker != null) {
                    for (int t = 0; t < 3; t++) {
                        ticker.tick(level, otherPos, otherBe.getBlockState(), otherBe);
                    }
                }
            }
            net.neoforged.neoforge.energy.IEnergyStorage other = level.getCapability(
                    net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, otherPos, Direction.WEST);
            if (other == null) {
                other = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, otherPos, null);
            }
            if (other == null) {
                detail.append(id).append(": no FE capability; ");
                continue;
            }
            int before = other.getEnergyStored();
            int simulated = other.receiveEnergy(80, true);
            gen.getEnergyStorage().setEnergy(0);
            gen.addFuel(100);
            for (int i = 0; i < 5; i++) {
                NaquadahGeneratorBlockEntity.tick(level, genPos, level.getBlockState(genPos), gen);
            }
            int after = other.getEnergyStored();
            int direct = after == before ? other.receiveEnergy(80, false) : 0;
            int afterDirect = other.getEnergyStored();
            detail.append(id).append(": canReceive=").append(other.canReceive()).append(", simulated80=").append(simulated)
                    .append(", FE ").append(before).append(" -> ").append(after)
                    .append(", directReceive80=").append(direct).append(" -> ").append(afterDirect).append("; ");
            if (after > before) {
                // Reverse direction: pull FE from the other mod's block into the Chevron generator.
                int canGive = 0;
                net.neoforged.neoforge.energy.IEnergyStorage donor = other;
                for (Direction side : Direction.values()) {
                    net.neoforged.neoforge.energy.IEnergyStorage candidate = level.getCapability(
                            net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, otherPos, side);
                    if (candidate != null && candidate.extractEnergy(40, true) > 0) {
                        donor = candidate;
                        canGive = candidate.extractEnergy(40, true);
                        break;
                    }
                }
                if (canGive == 0) {
                    canGive = other.extractEnergy(40, true);
                }
                gen.getEnergyStorage().setEnergy(0);
                net.neoforged.neoforge.energy.IEnergyStorage genCap = level.getCapability(
                        net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, genPos, Direction.WEST);
                if (genCap == null) {
                    genCap = gen.getEnergyStorage();
                }
                int accepted = canGive > 0 ? genCap.receiveEnergy(canGive, true) : 0;
                int reverseMoved = 0;
                if (accepted > 0) {
                    int got = genCap.receiveEnergy(accepted, false);
                    reverseMoved = donor.extractEnergy(got, false);
                }
                boolean reverseOk = reverseMoved > 0 && gen.getEnergyStorage().getEnergyStored() > 0;
                detail.append(id).append(": reverse extractSim=").append(canGive).append(", genReceiveSim=")
                        .append(accepted).append(", reverseMoved=").append(reverseMoved)
                        .append(", generatorFE=").append(gen.getEnergyStorage().getEnergyStored()).append("; ");
                crossModDetail = "Generator pushed FE into another mod's block and reverse transfer ok=" + reverseOk
                        + ". " + detail;
                clear(level, spot);
                return reverseOk;
            }
        }
        clear(level, spot);
        if (!found) {
            return null;
        }
        crossModDetail = "A known FE mod block is installed but took no FE from the generator. " + detail;
        return false;
    }

    private static boolean biomeHasMonster(net.minecraft.core.Registry<net.minecraft.world.level.biome.Biome> registry,
                                           String biomeName, net.minecraft.world.entity.EntityType<?> type) {
        var biome = registry.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, biomeName));
        if (biome == null) {
            return false;
        }
        for (net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData data
                : biome.getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap()) {
            if (data.type == type) {
                return true;
            }
        }
        return false;
    }


    /**
     * Builds a test gate in the overworld and uses the real Abydos gate as the target.
     * Checks lockdown access rules, gate-room block protection and the incoming/timer flow.
     */
    private static boolean runGateChecks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        GateSavedData data = GateSavedData.get(level);
        BlockPos gatePos = base.offset(0, 0, 80);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 0; dy <= 6; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlock(gatePos.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(gatePos, ModBlocks.STARGATE.get().defaultBlockState()
                .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
        data.register(level.dimension(), gatePos);
        StargateBlockEntity origin = level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate ? gate : null;
        ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
        StargateBlockEntity target = null;
        BlockPos targetPos = null;
        boolean lockdownOk = false;
        boolean roomOk = false;
        boolean livingOk = false;
        String lockdownDetail = "test did not run";
        String roomDetail = "test did not run";
        String livingDetail = "test did not run";
        try {
            if (abydos != null) {
                targetPos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(targetPos) instanceof StargateBlockEntity gate) {
                    target = gate;
                }
            }
            if (origin == null || target == null || targetPos == null) {
                lockdownDetail = "Could not build test gates: origin=" + origin + ", target=" + target;
            } else {
                closeIfOpen(origin);
                closeIfOpen(target);
                GateSavedData targetData = GateSavedData.get(abydos);
                FakePlayer owner = fakePlayer(level, "00000000-0000-0000-0000-0000000000a1", "ChevronOwner");
                FakePlayer guest = fakePlayer(level, "00000000-0000-0000-0000-0000000000a2", "ChevronGuest");
                int[] abydosSymbols = com.chevron.mod.gate.GateAddresses.ABYDOS.symbols();

                // 23. Lockdown access: owner, allowed list, redstone/null and locked target.
                data.setOwnerIfAbsent(level, gatePos, owner);
                data.setLocked(level, gatePos, true);
                boolean ownerAllowed = data.canUse(level, gatePos, owner);
                boolean guestBlocked = !data.canUse(level, gatePos, guest);
                boolean redstoneBlocked = !data.canUse(level, gatePos, null);
                String guestDial = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS, abydosSymbols, guest);
                boolean lockedDialBlocked = "message.chevron.gate_locked".equals(guestDial);
                data.allow(level, gatePos, "ChevronGuest");
                boolean allowedWorks = data.canUse(level, gatePos, guest);
                data.removeAllowed(level, gatePos, "ChevronGuest");
                boolean removedWorks = !data.canUse(level, gatePos, guest);
                data.setLocked(level, gatePos, false);
                targetData.setOwnerIfAbsent(abydos, targetPos, owner);
                targetData.setLocked(abydos, targetPos, true);
                String targetDial = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS, abydosSymbols, guest);
                boolean targetBlocked = "message.chevron.gate_locked".equals(targetDial);
                targetData.setLocked(abydos, targetPos, false);
                lockdownOk = ownerAllowed && guestBlocked && redstoneBlocked && lockedDialBlocked
                        && allowedWorks && removedWorks && targetBlocked;
                lockdownDetail = "Owner allowed=" + ownerAllowed + ", guest blocked=" + guestBlocked
                        + ", redstone/null dial blocked=" + redstoneBlocked + ", locked gate dial key=" + guestDial
                        + ", allowed list worked=" + allowedWorks + ", removed list blocked=" + removedWorks
                        + ", locked target dial key=" + targetDial + ".";

                // 24. Gate-room protection: locked gate blocks nearby breaks for non-allowed players only.
                data.setLocked(level, gatePos, true);
                BlockPos nearRoom = gatePos.offset(2, 0, 2);
                boolean nearGuestProtected = data.isProtectedFrom(level, nearRoom, guest, 8);
                boolean nearOwnerProtected = data.isProtectedFrom(level, nearRoom, owner, 8);
                boolean farGuestProtected = data.isProtectedFrom(level, gatePos.offset(20, 0, 0), guest, 8);
                BlockPos breakPos = gatePos.offset(2, 1, 2);
                level.setBlock(breakPos, Blocks.STONE.defaultBlockState(), 2);
                BlockEvent.BreakEvent breakEvent = new BlockEvent.BreakEvent(level, breakPos,
                        level.getBlockState(breakPos), guest);
                GateProtection.onBreak(breakEvent);
                boolean eventCancelled = breakEvent.isCanceled();
                level.setBlock(breakPos, Blocks.AIR.defaultBlockState(), 2);
                roomOk = nearGuestProtected && !nearOwnerProtected && !farGuestProtected && eventCancelled;
                roomDetail = "Near guest protected=" + nearGuestProtected + ", owner protected=" + nearOwnerProtected
                        + ", far position protected=" + farGuestProtected + ", break event cancelled=" + eventCancelled + ".";
                data.setLocked(level, gatePos, false);

                // 25. Living gate: dial, incoming warning on the target, vortex opening, timer and close.
                String dialResult = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS, abydosSymbols, owner);
                boolean dialStarted = dialResult == null && origin.getState() == GateState.DIALING && !origin.isIncoming();
                int dialTicks = 0;
                while (origin.getState() == GateState.DIALING && dialTicks < 400) {
                    StargateBlockEntity.tick(level, gatePos, level.getBlockState(gatePos), origin);
                    dialTicks++;
                }
                boolean incomingStarted = origin.getState() == GateState.OPENING
                        && target.getState() == GateState.DIALING && target.isIncoming();
                int targetTicks = 0;
                while (target.getState() != GateState.ACTIVE && targetTicks < 200) {
                    StargateBlockEntity.tick(abydos, targetPos, abydos.getBlockState(targetPos), target);
                    targetTicks++;
                }
                boolean targetActive = target.getState() == GateState.ACTIVE && !target.isIncoming();
                int expectedOpenTicks = Math.max(0, ChevronConfig.GATE_OPEN_SECONDS.get()) * 20;
                int maxActiveTicks = 0;
                int timerTicks = 0;
                int timerLimit = expectedOpenTicks + 400;
                while ((origin.getState() == GateState.OPENING || origin.getState() == GateState.ACTIVE)
                        && timerTicks < timerLimit) {
                    StargateBlockEntity.tick(level, gatePos, level.getBlockState(gatePos), origin);
                    maxActiveTicks = Math.max(maxActiveTicks, origin.getActiveTicks());
                    timerTicks++;
                }
                boolean timerClosed = expectedOpenTicks > 0
                        && origin.getState() == GateState.IDLE && target.getState() == GateState.IDLE
                        && maxActiveTicks >= expectedOpenTicks - 5;
                livingOk = dialStarted && incomingStarted && targetActive && timerClosed;
                livingDetail = "Dial started=" + dialStarted + " (result=" + dialResult + "), incoming warning="
                        + incomingStarted + ", target opened=" + targetActive + ", timer closed both=" + timerClosed
                        + ", max active ticks=" + maxActiveTicks + " (expected about " + expectedOpenTicks + ").";
            }
        } catch (Throwable error) {
            lockdownDetail = "Gate test error: " + error.getClass().getSimpleName() + ": " + error.getMessage();
            roomDetail = lockdownDetail;
            livingDetail = lockdownDetail;
        } finally {
            if (target != null) {
                closeIfOpen(target);
                if (targetPos != null && abydos != null) {
                    GateSavedData.get(abydos).unregister(abydos.dimension(), targetPos);
                }
            }
            if (origin != null) {
                closeIfOpen(origin);
            }
            data.unregister(level.dimension(), gatePos);
            level.setBlock(gatePos, Blocks.AIR.defaultBlockState(), 2);
        }
        boolean failed = check(lines, "gate_lockdown_access", lockdownOk, lockdownDetail);
        failed |= check(lines, "gate_room_protection", roomOk, roomDetail);
        failed |= check(lines, "living_gate_incoming_timer_flow", livingOk, livingDetail);
        return failed;
    }

    private static boolean runV20Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        com.chevron.mod.gate.GateSavedData saved = GateSavedData.get(level);
        try {
            // 1. Network model: galaxies and regions cover every known dimension.
            boolean dimsOk = true;
            for (com.chevron.mod.gate.GateAddress address : com.chevron.mod.gate.GateAddresses.ALL) {
                String galaxy = com.chevron.mod.gate.GateNetwork.galaxyOf(address.dimension());
                String region = com.chevron.mod.gate.GateNetwork.regionOf(address.dimension());
                dimsOk &= com.chevron.mod.gate.GateNetwork.galaxy(galaxy) != null
                        && com.chevron.mod.gate.GateNetwork.region(region) != null;
            }
            boolean modelOk = dimsOk && com.chevron.mod.gate.GateNetwork.galaxies().size() >= 4
                    && com.chevron.mod.gate.GateNetwork.regions().size() >= 10
                    && "pegasus".equals(com.chevron.mod.gate.GateNetwork.galaxyOf(com.chevron.mod.gate.Lantea.DIMENSION))
                    && "universe".equals(com.chevron.mod.gate.GateNetwork.galaxyOf(com.chevron.mod.gate.Destiny.DIMENSION));
            failed |= check(lines, "v20_network_galaxies_regions", modelOk,
                    "galaxies=" + com.chevron.mod.gate.GateNetwork.galaxies().size() + ", regions="
                            + com.chevron.mod.gate.GateNetwork.regions().size() + ", all show dimensions mapped=" + dimsOk
                            + ", Lantea=pegasus and Destiny=universe=" + modelOk + ".");

            // 2. Seven, eight and nine symbol rules by gate type pair and dimension.
            var mw = com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY;
            var pg = com.chevron.mod.gate.GateNetwork.GateKind.PEGASUS;
            var over = net.minecraft.world.level.Level.OVERWORLD;
            var abydosDim = com.chevron.mod.gate.Abydos.DIMENSION;
            var othalaDim = com.chevron.mod.gate.Othala.DIMENSION;
            var lanteaDim = com.chevron.mod.gate.Lantea.DIMENSION;
            var destinyDim = com.chevron.mod.gate.Destiny.DIMENSION;
            boolean r7same = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, abydosDim, 7) == null;
            boolean r7wrong = com.chevron.mod.gate.GateNetwork.validate(mw, mw, abydosDim, lanteaDim, 7)
                    == com.chevron.mod.gate.DialFeedback.WRONG_GALAXY;
            boolean r7earth = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, lanteaDim, 7) == null;
            boolean r8ok = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, othalaDim, 8) == null;
            boolean r8same = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, abydosDim, 8)
                    == com.chevron.mod.gate.DialFeedback.EIGHT_SAME_GALAXY;
            boolean r9ok = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, destinyDim, 9) == null;
            boolean r9only = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, destinyDim, 7)
                    == com.chevron.mod.gate.DialFeedback.NINE_CHEVRON_ONLY;
            boolean mathOk = com.chevron.mod.gate.GateNetwork.validate(mw, mw, over, abydosDim, 6)
                    == com.chevron.mod.gate.DialFeedback.INVALID_ADDRESS;
            boolean kindOk = pg == com.chevron.mod.gate.GateNetwork.GateKind.of(
                    ModBlocks.PEGASUS_STARGATE.get().defaultBlockState());
            failed |= check(lines, "v20_seven_eight_nine_rules",
                    r7same && r7wrong && r7earth && r8ok && r8same && r9ok && r9only && mathOk && kindOk,
                    "7 same galaxy=" + r7same + ", 7 Abydos to Lantea rejected=" + r7wrong
                            + ", 7 Earth to Lantea allowed=" + r7earth + ", 8 Earth to Othala=" + r8ok
                            + ", 8 Earth to Abydos rejected=" + r8same + ", 9 to Destiny=" + r9ok
                            + ", 7 to Destiny needs 9=" + r9only + ", 6 symbols invalid=" + mathOk
                            + ", Pegasus block kind=" + kindOk + ".");

            // 3. Preferred gate uses usage and a nearby DHD.
            BlockPos prefGate1 = base.offset(10, 0, 20);
            BlockPos prefGate2 = base.offset(10, 0, 26);
            level.setBlock(prefGate1, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            level.setBlock(prefGate2, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            saved.setOneWay(level, prefGate1, false);
            saved.setOneWay(level, prefGate1, true);
            saved.setAddressFilter(level, prefGate1, true);
            saved.addUsage(level, prefGate2);
            saved.addUsage(level, prefGate2);
            BlockPos picked = com.chevron.mod.gate.GateNetwork.pickPreferred(level, saved, prefGate1, null, null);
            boolean prefOk = prefGate2.equals(picked);
            level.setBlock(prefGate1, Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(prefGate2, Blocks.AIR.defaultBlockState(), 2);
            saved.unregister(level.dimension(), prefGate1);
            saved.unregister(level.dimension(), prefGate2);
            failed |= check(lines, "v20_preferred_gate_and_usage", prefOk,
                    "Two idle gates share the address; the more used gate was picked=" + prefOk + " (" + picked + ").");

            // 4. Feedback codes have readable text.
            JsonObject lang = loadLang();
            boolean feedbackOk = lang != null;
            if (lang != null) {
                for (com.chevron.mod.gate.DialFeedback feedback : com.chevron.mod.gate.DialFeedback.values()) {
                    feedbackOk &= lang.has(feedback.messageKey()) && !feedback.id().isBlank();
                }
            }
            boolean legacyOk = com.chevron.mod.gate.DialFeedback.fromLegacyKey("message.chevron.gate_busy")
                    == com.chevron.mod.gate.DialFeedback.GATE_BUSY
                    && com.chevron.mod.gate.DialFeedback.fromLegacyKey("message.chevron.needs_zpm")
                    == com.chevron.mod.gate.DialFeedback.NEEDS_ZPM;
            failed |= check(lines, "v20_dial_feedback_codes", feedbackOk && legacyOk,
                    "All " + com.chevron.mod.gate.DialFeedback.values().length
                            + " feedback codes have language text=" + feedbackOk + ", legacy keys map=" + legacyOk
                            + ", codes include gate_busy, no_gate_at_address, not_enough_power, iris_closed, unknown_symbol, wrong_galaxy.");

            // 5. Gate dial: one-way, chunk load, busy, iris closed, auto-close and power.
            BlockPos originPos = base.offset(4, 0, 20);
            BlockPos dhdPos = base.offset(4, 0, 23);
            level.setBlock(originPos, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            level.setBlock(dhdPos, ModBlocks.DHD.get().defaultBlockState(), 3);
            StargateBlockEntity origin = (StargateBlockEntity) level.getBlockEntity(originPos);
            ServerLevel abydos = server.getLevel(abydosDim);
            BlockPos abydosPos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
            StargateBlockEntity abydosGate = (StargateBlockEntity) abydos.getBlockEntity(abydosPos);
            FakePlayer op = fakePlayer(level, "00000000-0000-0000-0000-0000000000c1", "V20Tester");
            origin.setGateEnergy(0);
            saved.setOneWay(level, originPos, true);
            if (abydosGate.isIrisClosed()) {
                abydosGate.toggleIris();
            }
            String oneDial = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), op);
            String busyFail = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), op);
            for (int i = 0; i < 230 && origin.getState() != GateState.IDLE; i++) {
                StargateBlockEntity.tick(level, originPos, level.getBlockState(originPos), origin);
                if (origin.getState() == GateState.OPENING) {
                    break;
                }
            }
            boolean oneWay = oneDial == null && "message.chevron.gate_busy".equals(busyFail)
                    && abydosGate.isReturnBlocked() && origin.isLinkChunkForced()
                    && abydos.hasChunkAt(abydosPos);
            failed |= check(lines, "v20_one_way_chunk_load_and_busy", oneWay,
                    "Dial failure=" + oneDial + ", second dial busy=" + "message.chevron.gate_busy".equals(busyFail)
                            + ", target return blocked=" + abydosGate.isReturnBlocked()
                            + ", destination chunk forced=" + origin.isLinkChunkForced()
                            + " and loaded=" + abydos.hasChunkAt(abydosPos) + ".");
            origin.close(true, false);
            saved.setOneWay(level, originPos, false);
            if (!abydosGate.isIrisClosed()) {
                abydosGate.toggleIris();
            }
            String irisFail = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), op);
            boolean irisOk = "message.chevron.iris_closed".equals(irisFail);
            abydosGate.toggleIris();
            failed |= check(lines, "v20_iris_closed_feedback", irisOk,
                    "Dial to a gate with closed iris returned '" + irisFail + "' (expected message.chevron.iris_closed).");

            // 6. DHD inventory, link range, fuel FE feed and upgrade crystals.
            var dhd = (com.chevron.mod.block.entity.DhdBlockEntity) level.getBlockEntity(dhdPos);
            dhd.setDhdEnergy(0);
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_FUEL,
                    new ItemStack(ModItems.NAQUADAH_INGOT.get()));
            origin.setGateEnergy(0);
            com.chevron.mod.block.entity.DhdBlockEntity.tick(level, dhdPos, level.getBlockState(dhdPos), dhd);
            int fed = origin.getGateEnergy();
            boolean fuelSlotOk = dhd.getContainer().canPlaceItem(
                    com.chevron.mod.block.entity.DhdBlockEntity.SLOT_FUEL, new ItemStack(ModItems.NAQUADAH_INGOT.get()))
                    && !dhd.getContainer().canPlaceItem(
                    com.chevron.mod.block.entity.DhdBlockEntity.SLOT_FUEL, new ItemStack(ModItems.RANGE_CRYSTAL.get()));
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_RANGE,
                    new ItemStack(ModItems.RANGE_CRYSTAL.get()));
            boolean rangeOk = dhd.linkRange() == com.chevron.mod.ChevronConfig.DHD_RANGE_CRYSTAL.get() && dhd.hasRangeCrystal();
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_EFFICIENCY,
                    new ItemStack(ModItems.EFFICIENCY_CRYSTAL.get()));
            origin.setGateEnergy(0);
            dhd.setDhdEnergy(500);
            int beforeFeed = origin.getGateEnergy();
            com.chevron.mod.block.entity.DhdBlockEntity.tick(level, dhdPos, level.getBlockState(dhdPos), dhd);
            int transfer = origin.getGateEnergy() - beforeFeed;
            boolean effFeedOk = transfer == com.chevron.mod.ChevronConfig.DHD_TRANSFER_PER_TICK.get() * 2;
            origin.setGateEnergy(1000);
            dhd.setDhdEnergy(0);
            boolean paid = com.chevron.mod.gate.GatePower.payDialCost(level, originPos, origin, 100);
            boolean effCostOk = paid && origin.getGateEnergy() == 950;
            failed |= check(lines, "v20_dhd_inventory_link_fuel_feed", fed > 0 && fuelSlotOk && rangeOk && effFeedOk && effCostOk,
                    "DHD fuel gave FE to gate=" + fed + ", slot filters=" + fuelSlotOk
                            + ", range crystal link range 16=" + rangeOk + ", efficiency transfer=" + transfer
                            + " FE/t doubled=" + effFeedOk + ", efficiency halved 100 FE dial cost to 50=" + effCostOk + ".");

            // 7. Extended-address and auto-close crystals.
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_EXTENDED,
                    new ItemStack(ModItems.EXTENDED_ADDRESS_CRYSTAL.get()));
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_AUTO_CLOSE,
                    new ItemStack(ModItems.AUTO_CLOSE_CRYSTAL.get()));
            boolean extOk = com.chevron.mod.block.entity.DhdBlockEntity.hasExtendedCrystalNear(level, originPos)
                    && dhd.hasExtendedCrystal();
            String autoDial = origin.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), op);
            int autoTicks = origin.getAutoCloseTicks();
            int effective = origin.getEffectiveOpenTicks();
            boolean autoOk = autoDial == null && autoTicks == com.chevron.mod.ChevronConfig.DHD_AUTO_CLOSE_SECONDS.get() * 20
                    && effective == autoTicks;
            origin.close(true, false);
            failed |= check(lines, "v20_extended_and_auto_close_crystals", extOk && autoOk,
                    "Extended crystal detected near gate=" + extOk + ", auto-close ticks=" + autoTicks
                            + " (expected " + (com.chevron.mod.ChevronConfig.DHD_AUTO_CLOSE_SECONDS.get() * 20)
                            + "), effective open ticks=" + effective + ".");

            // 8. Portable dialer saved list.
            ItemStack dialer = new ItemStack(ModItems.PORTABLE_DIALER.get());
            boolean saveOk = com.chevron.mod.item.PortableDialerItem.save(dialer, "Abydos",
                    com.chevron.mod.gate.GateAddresses.ABYDOS.csv())
                    && com.chevron.mod.item.PortableDialerItem.save(dialer, "Chulak",
                    com.chevron.mod.gate.GateAddresses.CHULAK.csv());
            var savedEntries = com.chevron.mod.item.PortableDialerItem.entries(dialer);
            String encoded = com.chevron.mod.item.PortableDialerItem.encode(savedEntries);
            boolean roundTrip = com.chevron.mod.item.PortableDialerItem.decode(encoded).size() == 2
                    && "Chulak".equals(savedEntries.get(0).name());
            int max = com.chevron.mod.ChevronConfig.PORTABLE_DIALER_SAVES.get();
            for (int i = savedEntries.size(); i < max; i++) {
                com.chevron.mod.item.PortableDialerItem.save(dialer, "Extra" + i, "" + (30 + i) + ",1,2,3,4,5,6");
            }
            boolean full = !com.chevron.mod.item.PortableDialerItem.save(dialer, "Overflow", "30,2,3,4,5,6,7");
            failed |= check(lines, "v20_portable_dialer_saved_list", saveOk && roundTrip && full,
                    "Saved 2 addresses=" + saveOk + ", encode/decode round trip=" + roundTrip
                            + ", list caps at " + max + "=" + full + ".");

            // 9. Commands: network, power audit, operator gate tools, debug givebook.
            var source = op.createCommandSourceStack().withPermission(4);
            int q = runCmd(server, source, "chevron network query");
            int l = runCmd(server, source, "chevron network list");
            int r = runCmd(server, source, "chevron network rebuild");
            int a = runCmd(server, source, "chevron power audit");
            int scan = runCmd(server, source, "chevron gate scan");
            int near = runCmd(server, source, "chevron gate nearest");
            int tp = runCmd(server, source, "chevron gate teleport");
            int book = runCmd(server, source, "chevron debug givebook");
            boolean hasBook = false;
            int notes = 0;
            for (ItemStack stack : op.getInventory().items) {
                if (stack.is(ModItems.ADDRESS_BOOK.get())) {
                    hasBook = true;
                }
                if (stack.is(ModItems.ADDRESS_NOTE.get())) {
                    notes += stack.getCount();
                }
            }
            boolean cmdOk = q > 0 && l > 0 && r > 0 && a > 0 && scan > 0 && near > 0 && tp > 0 && book > 0
                    && hasBook && notes >= 9;
            failed |= check(lines, "v20_commands_network_power_gate_debug", cmdOk,
                    "network query=" + q + ", list=" + l + ", rebuild=" + r + ", power audit=" + a
                            + ", gate scan=" + scan + ", nearest=" + near + ", teleport=" + tp
                            + ", debug givebook=" + book + ", book in inventory=" + hasBook + ", notes=" + notes + ".");

            // 10. Random dialing gamerule.
            var rule = level.getGameRules().getRule(com.chevron.mod.ModGameRules.RANDOM_DIALING);
            boolean ruleDefaultOff = !rule.get();
            rule.set(true, server);
            var randomAddr = com.chevron.mod.block.entity.DialingComputerBlockEntity.randomAddress(level);
            int ruleCmd = runCmd(server, source, "gamerule chevronRandomDialing false");
            boolean gameRuleOk = ruleDefaultOff && randomAddr != null && randomAddr.id().startsWith("gen_")
                    && ruleCmd >= 0 && !rule.get();
            failed |= check(lines, "v20_random_dialing_gamerule", gameRuleOk,
                    "chevronRandomDialing default off=" + ruleDefaultOff + ", random address="
                            + (randomAddr == null ? "null" : randomAddr.id()) + ", gamerule command result=" + ruleCmd
                            + ", off after command=" + !rule.get() + ".");

            // 11. Data pack schema categories.
            boolean dpOk = com.chevron.mod.gate.GateNetwork.galaxy("example_galaxy") != null
                    && com.chevron.mod.gate.GateNetwork.region("example_region") != null
                    && com.chevron.mod.gate.GateNetwork.symbolSet("example_symbols") != null
                    && com.chevron.mod.gate.GateNetwork.addressTables().containsKey("example_table")
                    && com.chevron.mod.gate.GateNetwork.variants().containsKey("example_variant")
                    && com.chevron.mod.gate.GateNetwork.generation().containsKey("example_generation")
                    && "01".equals(com.chevron.mod.gate.GateNetwork.pointOfOrigin("example_galaxy"));
            failed |= check(lines, "v20_datapack_network_schema", dpOk,
                    "Data pack example entries loaded: " + com.chevron.mod.gate.GateNetwork.summary()
                            + " (galaxy, region, symbols, point_of_origin, address_table, variant, gate_generation).");

            // 12. Block and biome tags.
            var stargateTag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "stargates"));
            var dhdTag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "dhd_link"));
            var biomeTag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "gate_worlds"));
            boolean blockTagsOk = ModBlocks.STARGATE.get().defaultBlockState().is(stargateTag)
                    && ModBlocks.PEGASUS_STARGATE.get().defaultBlockState().is(stargateTag)
                    && ModBlocks.DHD.get().defaultBlockState().is(dhdTag)
                    && !ModBlocks.NAQUADAH_ORE.get().defaultBlockState().is(stargateTag);
            boolean biomeTagOk = false;
            try {
                if (abydos != null) {
                    biomeTagOk = abydos.getBiome(abydosPos).is(biomeTag);
                }
            } catch (RuntimeException ignored) {
            }
            boolean tagResource = SelfTest.class.getResourceAsStream("/data/chevron/tags/worldgen/biome/gate_worlds.json") != null;
            failed |= check(lines, "v20_block_and_biome_tags", blockTagsOk && biomeTagOk && tagResource,
                    "Block tags chevron:stargates and chevron:dhd_link=" + blockTagsOk
                            + ", Abydos biome in chevron:gate_worlds=" + biomeTagOk
                            + ", biome tag file present=" + tagResource + ".");

            // 13. Per-gate settings save and load.
            saved.setOneWay(level, originPos, true);
            saved.setAddressFilter(level, originPos, true);
            saved.addUsage(level, originPos);
            CompoundTag tag = saved.save(new CompoundTag(), level.registryAccess());
            GateSavedData reloaded = GateSavedData.load(tag, level.registryAccess());
            boolean settingsOk = reloaded.isOneWay(level, originPos) && reloaded.isAddressFilter(level, originPos)
                    && reloaded.usage(level, originPos) >= 1;
            saved.setOneWay(level, originPos, false);
            saved.setAddressFilter(level, originPos, false);
            failed |= check(lines, "v20_per_gate_settings", settingsOk,
                    "Per-gate one-way, address filter and usage count survive save and load=" + settingsOk + ".");

            // 14. Generated worlds feed the same network model.
            int[] unknown = {38, 37, 36, 35, 34, 33, 32};
            var planet = com.chevron.mod.gate.GeneratedWorlds.fromSymbols(unknown);
            var resolved = com.chevron.mod.gate.GateAddresses.resolve(unknown);
            saved.storeGenerated(planet);
            var again = com.chevron.mod.gate.GeneratedWorlds.fromSymbols(unknown);
            var stored = saved.generated(planet.key());
            boolean genOk = resolved != null && resolved.dimension().equals(planet.dimension())
                    && again.key().equals(planet.key()) && again.dimension().equals(planet.dimension())
                    && stored != null && stored.csv().equals(planet.csv())
                    && com.chevron.mod.gate.GateNetwork.galaxyOf(planet.dimension()).equals(
                    com.chevron.mod.gate.GateNetwork.galaxyOf(again.dimension()));
            failed |= check(lines, "v20_generated_world_network_model", genOk,
                    "Unknown address resolves to " + (resolved == null ? "null" : resolved.dimension().location())
                            + ", generated planet " + planet.key() + " in galaxy "
                            + com.chevron.mod.gate.GateNetwork.galaxyOf(planet.dimension())
                            + ", repeat and stored world match=" + genOk + ".");

            // 15. Config switches for the new rules.
            boolean cfgOk = com.chevron.mod.ChevronConfig.GATE_ALLOW_CROSS_TYPE.get()
                    && com.chevron.mod.ChevronConfig.GATE_ALLOW_EIGHT_CROSS_TYPE.get()
                    && !com.chevron.mod.ChevronConfig.GATE_ALLOW_EIGHT_SAME_GALAXY.get()
                    && com.chevron.mod.ChevronConfig.GATE_ALLOW_SEVEN_FROM_EARTH.get()
                    && !com.chevron.mod.ChevronConfig.GATE_ALLOW_SAME_WORLD.get()
                    && !com.chevron.mod.ChevronConfig.GATE_ONE_WAY.get()
                    && com.chevron.mod.ChevronConfig.GATE_PREFERRED_ENABLED.get()
                    && com.chevron.mod.ChevronConfig.GATE_CHUNK_LOAD.get()
                    && com.chevron.mod.ChevronConfig.IRIS_BLOCKS_DIAL.get()
                    && com.chevron.mod.ChevronConfig.GATE_DIAL_FE_COST.get() == 0
                    && com.chevron.mod.ChevronConfig.GATE_CAPACITY.get() == 10_000
                    && com.chevron.mod.ChevronConfig.DHD_BASE_RANGE.get() == 6
                    && com.chevron.mod.ChevronConfig.DHD_RANGE_CRYSTAL.get() == 16
                    && com.chevron.mod.ChevronConfig.DHD_CAPACITY.get() == 20_000
                    && com.chevron.mod.ChevronConfig.DHD_TRANSFER_PER_TICK.get() == 100
                    && com.chevron.mod.ChevronConfig.DHD_AUTO_CLOSE_SECONDS.get() == 10
                    && com.chevron.mod.ChevronConfig.PORTABLE_DIALER_SAVES.get() == 5;
            failed |= check(lines, "v20_config_switches", cfgOk,
                    "New config defaults: crossType, eightCross, eightSameGalaxy=false, sevenFromEarth, sameWorld=false, oneWay=false, preferred, chunkLoad, irisBlocksDial, gateDialFeCost=0, gateCapacity=10000, dhdRange 6/16, dhdCapacity=20000, dhdTransfer=100, autoClose=10s, portableSaves=5.");

            // 16. Gate scan command result on a gate placed nearby.
            BlockPos scanGate = base.offset(-6, 0, 20);
            level.setBlock(scanGate, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            int scan2 = runCmd(server, source, "chevron gate scan");
            level.setBlock(scanGate, Blocks.AIR.defaultBlockState(), 2);
            saved.unregister(level.dimension(), scanGate);
            failed |= check(lines, "v20_operator_gate_scan", scan2 > 0,
                    "/chevron gate scan found " + scan2 + " gate(s) near the operator.");
        } catch (Throwable error) {
            failed |= check(lines, "v20_checks_exception", false,
                    error.getClass().getSimpleName() + ": " + error.getMessage());
        } finally {
            for (int dx = -6; dx <= 12; dx++) {
                for (int dz = 18; dz <= 28; dz++) {
                    BlockPos p = base.offset(dx, 0, dz);
                    if (level.getBlockState(p).is(ModBlocks.STARGATE.get())
                            || level.getBlockState(p).is(ModBlocks.DHD.get())) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                        saved.unregister(level.dimension(), p);
                    }
                }
            }
        }
        return failed;
    }

    private static net.minecraft.world.InteractionResult useOn(FakePlayer player, ItemStack stack, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
    }

    private static boolean runV21Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        GateSavedData saved = GateSavedData.get(level);
        FakePlayer player = fakePlayer(level, "00000000-0000-0000-0000-0000000000d1", "V21Tester");
        try {
            // 1. Rare generated gate sites in four dimensions, pedestal and buried, with DHD, cartouche and chest.
            int overworldSites = 0;
            int abydosSites = 0;
            for (int cx = 0; cx < 100; cx++) {
                for (int cz = 0; cz < 100; cz++) {
                    if (com.chevron.mod.worldgen.WorldGateSites.siteTypeFor(net.minecraft.world.level.Level.OVERWORLD, cx, cz) != null) {
                        overworldSites++;
                    }
                    if (com.chevron.mod.worldgen.WorldGateSites.siteTypeFor(com.chevron.mod.gate.Abydos.DIMENSION, cx, cz) != null) {
                        abydosSites++;
                    }
                }
            }
            boolean otherDimNone = com.chevron.mod.worldgen.WorldGateSites.siteTypeFor(
                    com.chevron.mod.gate.Destiny.DIMENSION, 3, 4) == null;
            BlockPos ped = com.chevron.mod.worldgen.WorldGateSites.buildSite(level,
                    com.chevron.mod.worldgen.WorldGateSites.SiteType.PEDESTAL, base.offset(80, 0, 80), Direction.NORTH, false);
            BlockPos bur = com.chevron.mod.worldgen.WorldGateSites.buildSite(level,
                    com.chevron.mod.worldgen.WorldGateSites.SiteType.BURIED, base.offset(100, 0, 100), Direction.SOUTH, false);
            boolean s1 = level.getBlockState(ped).is(ModBlocks.STARGATE.get());
            boolean s2 = level.getBlockState(ped.offset(2, 0, 2)).is(ModBlocks.DHD.get());
            boolean s3 = level.getBlockState(ped.offset(-2, 0, 2)).is(ModBlocks.CARTOUCHE.get());
            boolean s4 = level.getBlockState(ped.offset(2, 0, 0)).is(Blocks.CHEST);
            boolean s5 = level.getBlockState(bur).is(ModBlocks.STARGATE.get());
            boolean s6 = level.getBlockState(bur.offset(2, 0, 2)).is(ModBlocks.DHD.get());
            boolean s7 = level.getBlockState(bur.offset(-2, 0, 2)).is(ModBlocks.CARTOUCHE.get());
            boolean s8 = level.getBlockState(bur.offset(1, 4, 0)).is(Blocks.AIR);
            boolean s9 = level.getBlockState(bur.offset(3, 0, 0)).is(Blocks.SANDSTONE);
            boolean sitesBuilt = s1 && s2 && s3 && s4 && s5 && s6 && s7 && s8 && s9;
            boolean rareOk = overworldSites > 0 && overworldSites < 150 && abydosSites > 0 && otherDimNone;
            failed |= check(lines, "v21_generated_gate_sites", rareOk && sitesBuilt,
                    "Sites in 10,000 chunks: Overworld=" + overworldSites + ", Abydos=" + abydosSites
                            + ", Destiny none=" + otherDimNone + ", build checks="
                            + s1 + "/" + s2 + "/" + s3 + "/" + s4 + "/" + s5 + "/" + s6 + "/" + s7 + "/" + s8 + "/" + s9
                            + ", pedState=" + level.getBlockState(ped) + ", burState=" + level.getBlockState(bur)
                            + ", burWall=" + level.getBlockState(bur.offset(3, 0, 0)) + ".");

            // 2. Cartouche forms: 6, 7 and 8 symbols, with or without origin, and missing symbols.
            BlockPos c6 = base.offset(40, 0, 60);
            BlockPos c7 = base.offset(42, 0, 60);
            BlockPos c8 = base.offset(44, 0, 60);
            level.setBlock(c6, ModBlocks.CARTOUCHE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 6)
                    .setValue(com.chevron.mod.block.CartoucheBlock.ORIGIN, false), 3);
            level.setBlock(c7, ModBlocks.CARTOUCHE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 7)
                    .setValue(com.chevron.mod.block.CartoucheBlock.ORIGIN, true)
                    .setValue(com.chevron.mod.block.CartoucheBlock.MISSING, true), 3);
            level.setBlock(c8, ModBlocks.CARTOUCHE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 8)
                    .setValue(com.chevron.mod.block.CartoucheBlock.ORIGIN, true), 3);
            var e6 = com.chevron.mod.block.CartoucheBlock.entries(level.getBlockState(c6));
            var e7 = com.chevron.mod.block.CartoucheBlock.entries(level.getBlockState(c7));
            var e8 = com.chevron.mod.block.CartoucheBlock.entries(level.getBlockState(c8));
            String l6 = e6.isEmpty() ? "" : com.chevron.mod.block.CartoucheBlock.line(e6.get(0));
            String l7 = e7.isEmpty() ? "" : com.chevron.mod.block.CartoucheBlock.line(e7.get(0));
            String l8 = e8.isEmpty() ? "" : com.chevron.mod.block.CartoucheBlock.line(e8.get(0));
            boolean cartoucheOk = e6.size() == 3 && e6.get(0).symbols().length == 6 && l6.contains("??") && l6.contains("(no PoO)")
                    && !e7.isEmpty() && l7.contains("??") && l7.contains("(PoO)") && !e7.get(0).complete()
                    && !e8.isEmpty() && e8.get(0).symbols().length == 8 && !l8.contains("??") && e8.get(0).complete();
            saved.forgetDiscovery(com.chevron.mod.gate.GateAddresses.ABYDOS.id());
            var shown6 = com.chevron.mod.block.CartoucheBlock.reveal(level, player, level.getBlockState(c6));
            boolean noDiscover6 = !saved.isDiscovered(com.chevron.mod.gate.GateAddresses.ABYDOS.id());
            var shown8 = com.chevron.mod.block.CartoucheBlock.reveal(level, player, level.getBlockState(c8));
            boolean discovered8 = !e8.isEmpty() && saved.isDiscovered(e8.get(0).worldId());
            failed |= check(lines, "v21_cartouche_forms", cartoucheOk && shown6.size() == 3 && noDiscover6 && discovered8,
                    "6-symbol entries=" + e6.size() + " line=\"" + l6 + "\"; 7-symbol missing line=\"" + l7
                            + "\"; 8-symbol line=\"" + l8 + "\"; 6-symbol list=" + shown6.size()
                            + ", 6-symbol does not discover=" + noDiscover6 + ", 8-symbol list=" + shown8.size()
                            + ", 8-symbol discovers=" + discovered8 + ".");

            // 3. Notebook records lines from a cartouche.
            ItemStack notebook = new ItemStack(ModItems.NOTEBOOK.get());
            int recorded = com.chevron.mod.item.NotebookItem.record(notebook, e8);
            int recordedAgain = com.chevron.mod.item.NotebookItem.record(notebook, e8);
            var nb = com.chevron.mod.item.NotebookItem.entries(notebook);
            boolean notebookOk = recorded == e8.size() && recordedAgain == 0 && nb.size() == e8.size();
            failed |= check(lines, "v21_notebook", notebookOk,
                    "Notebook recorded " + recorded + " line(s) first time and " + recordedAgain
                            + " second time; stored lines=" + nb.size() + ".");

            // 4. Chalk marks a gate; hammer chips a cartouche into a page item.
            BlockPos chalkGate = base.offset(50, 0, 60);
            level.setBlock(chalkGate, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            useOn(player, new ItemStack(ModItems.CHALK.get()), chalkGate);
            boolean chalkOk = level.getBlockEntity(chalkGate) instanceof StargateBlockEntity cg && cg.isChalked()
                    && saved.isChalked(level, chalkGate);
            BlockPos chipPos = base.offset(52, 0, 60);
            level.setBlock(chipPos, ModBlocks.CARTOUCHE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 8)
                    .setValue(com.chevron.mod.block.CartoucheBlock.MISSING, true), 3);
            useOn(player, new ItemStack(ModItems.HAMMER.get()), chipPos);
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new AABB(chipPos).inflate(2.0));
            boolean pageDrop = !drops.isEmpty() && drops.get(0).getItem().is(ModItems.CARTOUCHE_PAGE.get())
                    && com.chevron.mod.item.CartouchePageItem.text(drops.get(0).getItem()).contains("??");
            boolean hammerOk = level.getBlockState(chipPos).isAir() && pageDrop;
            failed |= check(lines, "v21_chalk_hammer", chalkOk && hammerOk,
                    "Chalk marked gate=" + chalkOk + ", hammer removed cartouche=" + level.getBlockState(chipPos).isAir()
                            + " and dropped page with address=" + pageDrop + ".");

            // 5. Address tablets and books are in gate and temple loot, and a tablet adds discovery.
            String gateLootText = resourceText("/data/chevron/loot_table/chests/gate_cache.json");
            String landmarkLootText = resourceText("/data/chevron/loot_table/chests/landmark.json");
            boolean gateLootOk = gateLootText.contains("chevron:address_tablet") && gateLootText.contains("chevron:notebook")
                    && gateLootText.contains("chevron:chalk") && gateLootText.contains("chevron:cartouche_page")
                    && gateLootText.contains("chevron:address_book");
            boolean landmarkLootOk = landmarkLootText.contains("chevron:address_tablet")
                    && landmarkLootText.contains("chevron:notebook") && landmarkLootText.contains("chevron:address_book");
            saved.forgetDiscovery(com.chevron.mod.gate.GateAddresses.ABYDOS.id());
            ItemStack tablet = com.chevron.mod.item.AddressTabletItem.example();
            player.setItemInHand(InteractionHand.MAIN_HAND, tablet);
            tablet.use(level, player, InteractionHand.MAIN_HAND);
            boolean tabletDiscovers = saved.isDiscovered(com.chevron.mod.gate.GateAddresses.ABYDOS.id());
            failed |= check(lines, "v21_loot_tablets", gateLootOk && landmarkLootOk && tabletDiscovers,
                    "Gate cache chest loot has tablet, notebook, chalk and page=" + gateLootOk
                            + ", temple landmark loot has tablet, notebook and book=" + landmarkLootOk
                            + ", using a tablet discovers Abydos=" + tabletDiscovers + ".");

            // 6. Locator eye, gate compass and gate map point to the nearest gate.
            BlockPos locGate = base.offset(0, 0, 76);
            level.setBlock(locGate, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            player.moveTo(locGate.getX() + 2.0, locGate.getY(), locGate.getZ() + 1.0, 0.0F, 0.0F);
            BlockPos nearest = com.chevron.mod.item.LocatorItem.nearestGate(level, player.position());
            boolean nearestOk = locGate.equals(nearest);
            boolean locUse = true;
            for (var item : new net.minecraft.world.item.Item[]{ModItems.LOCATOR_EYE.get(), ModItems.GATE_COMPASS.get(), ModItems.GATE_MAP.get()}) {
                ItemStack locStack = new ItemStack(item);
                player.setItemInHand(InteractionHand.MAIN_HAND, locStack);
                locStack.use(level, player, InteractionHand.MAIN_HAND);
                locUse &= player.getCooldowns().isOnCooldown(item);
            }
            boolean cool = player.getCooldowns().isOnCooldown(ModItems.GATE_MAP.get());
            boolean locOk = nearestOk && locUse && cool;
            failed |= check(lines, "v21_locator_map_compass", locOk,
                    "Nearest gate to test point=" + nearest + " (expected " + locGate + "), locator/compass/map all used=" + locUse
                            + ", cooldown set=" + cool + ".");

            // 7. Gate-keeper villager profession, point of interest and trades.
            var keeper = com.chevron.mod.worldgen.WorldGateSites.spawnGatekeeper(level, base.offset(5, 0, 60));
            boolean keeperProf = keeper != null
                    && keeper.getVillagerData().getProfession() == com.chevron.mod.registry.ModVillagers.GATE_KEEPER.get();
            boolean poiOk = com.chevron.mod.registry.ModVillagers.GATE_KEEPER_POI.get()
                    .is(ModBlocks.CARTOUCHE.get().defaultBlockState());
            boolean tradesOk = com.chevron.mod.registry.ModVillagers.registeredTrades >= 5;
            failed |= check(lines, "v21_gatekeeper_trades", keeperProf && poiOk && tradesOk,
                    "Gate-keeper spawned with profession=" + keeperProf + ", cartouche POI=" + poiOk
                            + ", trade listings=" + com.chevron.mod.registry.ModVillagers.registeredTrades + ".");

            // 8. Five gate families with their own symbol limit and dialing flags.
            var mw = com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY;
            var pg = com.chevron.mod.gate.GateNetwork.GateKind.PEGASUS;
            var un = com.chevron.mod.gate.GateNetwork.GateKind.UNIVERSE;
            var tl = com.chevron.mod.gate.GateNetwork.GateKind.TOLLAN;
            var cl = com.chevron.mod.gate.GateNetwork.GateKind.CLASSIC;
            boolean kindsOk = com.chevron.mod.gate.GateNetwork.GateKind.values().length == 5
                    && mw.symbolLimit == 39 && pg.symbolLimit == 36 && un.symbolLimit == 36
                    && mw.allows(9) && !pg.allows(9) && un.allows(9) && !un.allows(7) && tl.allows(8) && !cl.allows(8)
                    && com.chevron.mod.gate.GateNetwork.validate(pg, pg, net.minecraft.world.level.Level.OVERWORLD,
                    com.chevron.mod.gate.Othala.DIMENSION, 9) == com.chevron.mod.gate.DialFeedback.GATE_TYPE_MISMATCH
                    && com.chevron.mod.gate.GateNetwork.GateKind.of(ModBlocks.UNIVERSE_STARGATE.get().defaultBlockState()) == un
                    && com.chevron.mod.gate.GateNetwork.GateKind.of(ModBlocks.TOLLAN_STARGATE.get().defaultBlockState()) == tl
                    && com.chevron.mod.gate.GateNetwork.GateKind.of(ModBlocks.CLASSIC_STARGATE.get().defaultBlockState()) == cl;
            failed |= check(lines, "v21_gate_families", kindsOk,
                    "Families=" + com.chevron.mod.gate.GateNetwork.GateKind.values().length
                            + "; limits MW 39, Pegasus 36 (no 9), Universe 36 (no 7), Tollan 38, Classic 39 (no 8); block kind mapping=" + kindsOk + ".");

            // 9. Gate frame multiblock faces all six ways and merges into a gate.
            BlockPos frameCore = base.offset(60, 0, 60);
            Direction frameFacing = Direction.UP;
            for (int a = -2; a <= 2; a++) {
                for (int b = -2; b <= 2; b++) {
                    if (Math.max(Math.abs(a), Math.abs(b)) == 2) {
                        level.setBlock(com.chevron.mod.block.GateBuilder.ringPos(frameCore, frameFacing, a, b),
                                ModBlocks.GATE_FRAME.get().defaultBlockState()
                                        .setValue(com.chevron.mod.block.GateFrameBlock.FACING, frameFacing), 3);
                    }
                }
            }
            level.setBlock(frameCore, ModBlocks.GATE_FRAME.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.GateFrameBlock.FACING, frameFacing)
                    .setValue(com.chevron.mod.block.GateFrameBlock.CORE, true), 3);
            boolean sixWays = com.chevron.mod.block.GateFrameBlock.FACING.getPossibleValues().size() == 6;
            useOn(player, new ItemStack(ModItems.SCREWDRIVER.get()), frameCore);
            boolean frameOk = sixWays && level.getBlockState(frameCore).is(ModBlocks.STARGATE.get())
                    && level.getBlockEntity(frameCore) instanceof StargateBlockEntity fg && fg.getFrameFacing() == Direction.UP
                    && level.getBlockState(com.chevron.mod.block.GateBuilder.ringPos(frameCore, frameFacing, 2, 0))
                    .is(ModBlocks.GATE_FRAME.get());
            failed |= check(lines, "v21_gate_frame_multiblock", frameOk,
                    "Frame faces six ways=" + sixWays + ", screwdriver merged core into gate="
                            + level.getBlockState(frameCore).is(ModBlocks.STARGATE.get())
                            + ", stored facing=" + (level.getBlockEntity(frameCore) instanceof StargateBlockEntity fg2 ? fg2.getFrameFacing() : null)
                            + ", outer ring frame kept=" + !level.getBlockState(com.chevron.mod.block.GateBuilder.ringPos(frameCore, frameFacing, 2, 0)).isAir() + ".");

            // 10. Visual variants, upgrade crystal, destination-colour glow and active particles.
            BlockPos familyGate = base.offset(66, 0, 60);
            level.setBlock(familyGate, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            useOn(player, new ItemStack(ModItems.SCREWDRIVER.get()), familyGate);
            boolean variantOk = level.getBlockState(familyGate).getValue(StargateBlock.VARIANT) == 1;
            useOn(player, new ItemStack(ModItems.GATE_UPGRADE_CRYSTAL.get()), familyGate);
            boolean pegOk = level.getBlockState(familyGate).is(ModBlocks.PEGASUS_STARGATE.get());
            useOn(player, new ItemStack(ModItems.GATE_UPGRADE_CRYSTAL.get()), familyGate);
            boolean uniOk = level.getBlockState(familyGate).is(ModBlocks.UNIVERSE_STARGATE.get());
            useOn(player, new ItemStack(ModItems.GATE_UPGRADE_CRYSTAL.get()), familyGate);
            boolean tolOk = level.getBlockState(familyGate).is(ModBlocks.TOLLAN_STARGATE.get());
            useOn(player, new ItemStack(ModItems.GATE_UPGRADE_CRYSTAL.get()), familyGate);
            boolean clsOk = level.getBlockState(familyGate).is(ModBlocks.CLASSIC_STARGATE.get());
            useOn(player, new ItemStack(ModItems.GATE_UPGRADE_CRYSTAL.get()), familyGate);
            boolean backOk = level.getBlockState(familyGate).is(ModBlocks.STARGATE.get());
            boolean glowOk = level.getBlockEntity(familyGate) instanceof StargateBlockEntity gg && gg.glowColor() != 0;
            failed |= check(lines, "v21_gate_variants_glow", variantOk && pegOk && uniOk && tolOk && clsOk && backOk && glowOk,
                    "Variant 0 to 1=" + variantOk + ", upgrade cycle Pegasus=" + pegOk + ", Universe=" + uniOk
                            + ", Tollan=" + tolOk + ", Classic=" + clsOk + ", back to Milky Way=" + backOk
                            + ", destination glow colour set=" + glowOk + ".");

            // 11. One-use Orlin gate closes and removes itself after first use.
            BlockPos orlinPos = base.offset(70, 0, 60);
            level.setBlock(orlinPos, ModBlocks.ORLIN_GATE.get().defaultBlockState(), 3);
            String orlinFail = "no gate";
            if (level.getBlockEntity(orlinPos) instanceof StargateBlockEntity og) {
                orlinFail = og.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS, com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                if (orlinFail == null) {
                    og.close(true, false);
                    if (level.getBlockEntity(com.chevron.mod.gate.Abydos.ensureGate(server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION)))
                            instanceof StargateBlockEntity target && target.getState() != GateState.IDLE) {
                        target.close(false, false);
                    }
                }
            }
            boolean orlinOk = orlinFail == null && level.getBlockState(orlinPos).isAir();
            failed |= check(lines, "v21_orlin_gate", orlinOk,
                    "Orlin gate dial failure=" + orlinFail + ", removed after close=" + level.getBlockState(orlinPos).isAir() + ".");

            // 12. Naquadah and trinium building family.
            boolean naqOk = true;
            for (var block : new net.minecraft.world.level.block.Block[]{
                    ModBlocks.NAQUADAH_CHISELLED.get(), ModBlocks.NAQUADAH_STAIRS.get(), ModBlocks.NAQUADAH_SLAB.get(),
                    ModBlocks.NAQUADAH_PILLAR.get(), ModBlocks.NAQUADAH_LAMP.get(), ModBlocks.TRINIUM_CHISELLED.get(),
                    ModBlocks.TRINIUM_STAIRS.get(), ModBlocks.TRINIUM_SLAB.get(), ModBlocks.TRINIUM_PILLAR.get(),
                    ModBlocks.TRINIUM_LAMP.get()}) {
                naqOk &= level.setBlock(base.offset(40, 0, 70), block.defaultBlockState(), 3)
                        && level.getBlockState(base.offset(40, 0, 70)).is(block);
            }
            boolean lampsOk = ModBlocks.NAQUADAH_LAMP.get().defaultBlockState().getLightEmission(level, base) == 14
                    && ModBlocks.TRINIUM_LAMP.get().defaultBlockState().getLightEmission(level, base) == 14
                    && ModBlocks.NAQUADAH_STAIRS.get() instanceof net.minecraft.world.level.block.StairBlock
                    && ModBlocks.TRINIUM_SLAB.get() instanceof net.minecraft.world.level.block.SlabBlock;
            failed |= check(lines, "v21_decor_naquadah", naqOk && lampsOk,
                    "All 10 naquadah and trinium family blocks place and read back=" + naqOk
                            + ", lamps light 14 and stairs/slabs types=" + lampsOk + ".");

            // 13. Egyptian decor family.
            BlockPos eStatue = base.offset(42, 0, 70);
            BlockPos eBrazier = base.offset(44, 0, 70);
            BlockPos eSarc = base.offset(46, 0, 70);
            level.setBlock(eStatue, ModBlocks.EGYPTIAN_STATUE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.FacingBlock.FACING, Direction.EAST), 3);
            level.setBlock(eBrazier, ModBlocks.EGYPTIAN_BRAZIER.get().defaultBlockState(), 3);
            level.setBlock(eSarc, ModBlocks.EGYPTIAN_SARCOPHAGUS.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.FacingBlock.FACING, Direction.WEST), 3);
            boolean egyptOk = level.getBlockState(eStatue).getValue(com.chevron.mod.block.FacingBlock.FACING) == Direction.EAST
                    && level.getBlockState(eSarc).getValue(com.chevron.mod.block.FacingBlock.FACING) == Direction.WEST
                    && level.getBlockState(eBrazier).getLightEmission(level, eBrazier) == 13;
            failed |= check(lines, "v21_decor_egyptian", egyptOk,
                    "Statue faces east, sarcophagus faces west, brazier light="
                            + level.getBlockState(eBrazier).getLightEmission(level, eBrazier) + ".");

            // 14. Configurator sets one-way, filter and camouflage on the gate; camouflage block exists.
            BlockPos cfgGate = base.offset(74, 0, 60);
            level.setBlock(cfgGate, ModBlocks.STARGATE.get().defaultBlockState(), 3);
            useOn(player, new ItemStack(ModItems.GATE_CONFIGURATOR.get()), cfgGate);
            boolean cfg1 = saved.isOneWay(level, cfgGate) && !saved.isAddressFilter(level, cfgGate) && !saved.isCamouflaged(level, cfgGate);
            useOn(player, new ItemStack(ModItems.GATE_CONFIGURATOR.get()), cfgGate);
            boolean cfg2 = saved.isAddressFilter(level, cfgGate) && !saved.isCamouflaged(level, cfgGate);
            useOn(player, new ItemStack(ModItems.GATE_CONFIGURATOR.get()), cfgGate);
            boolean cfg3 = saved.isCamouflaged(level, cfgGate);
            useOn(player, new ItemStack(ModItems.GATE_CONFIGURATOR.get()), cfgGate);
            boolean cfg4 = !saved.isOneWay(level, cfgGate) && !saved.isAddressFilter(level, cfgGate) && !saved.isCamouflaged(level, cfgGate);
            boolean camoBlock = level.setBlock(base.offset(48, 0, 70), ModBlocks.GATE_CAMOUFLAGE.get().defaultBlockState(), 3)
                    && level.getBlockState(base.offset(48, 0, 70)).is(ModBlocks.GATE_CAMOUFLAGE.get());
            failed |= check(lines, "v21_gate_camouflage", cfg1 && cfg2 && cfg3 && cfg4 && camoBlock,
                    "Configurator clicks: one-way=" + cfg1 + ", filter=" + cfg2 + ", camouflage=" + cfg3
                            + ", reset=" + cfg4 + ", camouflage block places=" + camoBlock + ".");

            // 15. Tool items exist with durability and use values.
            boolean toolsV21 = ModItems.NOTEBOOK.get() != null && ModItems.CHALK.get().getDefaultInstance().isDamageableItem()
                    && ModItems.HAMMER.get().getDefaultInstance().isDamageableItem()
                    && ModItems.SCREWDRIVER.get().getDefaultInstance().isDamageableItem()
                    && ModItems.GATE_CONFIGURATOR.get() != null
                    && ModItems.CHALK.get().getDefaultInstance().getMaxDamage() == 32
                    && ModItems.HAMMER.get().getDefaultInstance().getMaxDamage() == 64
                    && ModItems.SCREWDRIVER.get().getDefaultInstance().getMaxDamage() == 128;
            failed |= check(lines, "v21_tools", toolsV21,
                    "Notebook, chalk (32 uses), hammer (64 uses), screwdriver (128 uses) and Configurator are present=" + toolsV21 + ".");

            // 16. Naquadah and trinium armour tier with full set bonus.
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(ModItems.NAQUADAH_HELMET.get()));
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(ModItems.NAQUADAH_CHESTPLATE.get()));
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(ModItems.NAQUADAH_LEGGINGS.get()));
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(ModItems.NAQUADAH_BOOTS.get()));
            boolean fullSet = com.chevron.mod.item.ArmorSetBonus.hasFullSet(player);
            boolean ticked = com.chevron.mod.item.ArmorSetBonus.tick(player);
            boolean fireRes = player.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
            boolean noSet = !com.chevron.mod.item.ArmorSetBonus.hasFullSet(player) && !com.chevron.mod.item.ArmorSetBonus.tick(player);
            failed |= check(lines, "v21_armor_bonus", fullSet && ticked && fireRes && noSet,
                    "Full naquadah-trinium set=" + fullSet + ", bonus tick=" + ticked
                            + ", fire resistance=" + fireRes + ", no bonus without helmet=" + noSet + ".");

            // 17. Medical kit heals, clears poison and has four uses.
            player.setHealth(10.0F);
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100, 0));
            ItemStack kit = new ItemStack(ModItems.MEDICAL_KIT.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, kit);
            kit.use(level, player, InteractionHand.MAIN_HAND);
            boolean healed = player.getHealth() > 17.9F && !player.hasEffect(net.minecraft.world.effect.MobEffects.POISON);
            boolean kitDamage = kit.getDamageValue() == 1;
            boolean kitMax = kit.getMaxDamage() == 4;
            failed |= check(lines, "v21_medical_kit", healed && kitDamage && kitMax,
                    "Health after kit=" + player.getHealth() + ", poison cleared=" + !player.hasEffect(net.minecraft.world.effect.MobEffects.POISON)
                            + ", damage used=" + kit.getDamageValue() + "/" + kit.getMaxDamage() + ".");
        } catch (Throwable error) {
            failed |= check(lines, "v21_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        return failed;
    }

    private static boolean runV22Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        FakePlayer player = fakePlayer(level, "00000000-0000-0000-0000-0000000000e1", "V22Tester");
        try {
            BlockPos work = base.offset(140, 0, 140);
            // 1. Liquid naquadah fluid, bucket item and fluid block.
            boolean fluidOk = com.chevron.mod.registry.ModFluids.LIQUID_NAQUADAH_SOURCE.get() != null
                    && com.chevron.mod.registry.ModFluids.LIQUID_NAQUADAH_FLOWING.get() != null
                    && com.chevron.mod.registry.ModFluids.LIQUID_NAQUADAH_BLOCK.get() != null
                    && ModItems.LIQUID_NAQUADAH_BUCKET.get() instanceof net.minecraft.world.item.BucketItem
                    && ModItems.LIQUID_NAQUADAH_BUCKET.get().getDefaultInstance().getItem() != null;
            failed |= check(lines, "v22_liquid_naquadah_fluid", fluidOk,
                    "Liquid naquadah source/flowing fluid, fluid block and bucket item present=" + fluidOk + ".");

            // 2. Liquidizer turns raw naquadah into liquid naquadah; tank fills and drains in 1000 mB steps.
            BlockPos liqPos = work;
            level.setBlock(liqPos, ModBlocks.LIQUIDIZER.get().defaultBlockState(), 3);
            boolean liqOk = false;
            int liqTank = 0;
            int liqRaw = 0;
            if (level.getBlockEntity(liqPos) instanceof com.chevron.mod.block.entity.LiquidizerBlockEntity be) {
                be.addRaw(2);
                for (int i = 0; i < 40; i++) {
                    com.chevron.mod.block.entity.LiquidizerBlockEntity.tick(level, liqPos, level.getBlockState(liqPos), be);
                }
                liqTank = be.getTank();
                liqRaw = be.getRaw();
                int filled = be.addFluid(1000);
                int drained = be.drainFluid(1000);
                liqOk = liqTank == 250 && liqRaw == 1 && filled == 1000 && drained == 1000;
            }
            failed |= check(lines, "v22_liquidizer", liqOk,
                    "Liquidizer after 40 ticks: tank=" + liqTank + " mB, raw left=" + liqRaw + ", bucket fill/drain 1000 mB=" + liqOk + ".");

            // 3. Crystallizer grows crystals from liquid naquadah; crystal geode is a world block with crystal loot.
            BlockPos cryPos = work.offset(2, 0, 0);
            level.setBlock(cryPos, ModBlocks.CRYSTALLIZER.get().defaultBlockState(), 3);
            boolean cryOk = false;
            int grown = 0;
            if (level.getBlockEntity(cryPos) instanceof com.chevron.mod.block.entity.CrystallizerBlockEntity be) {
                be.addFluid(1000);
                for (int i = 0; i < 240; i++) {
                    com.chevron.mod.block.entity.CrystallizerBlockEntity.tick(level, cryPos, level.getBlockState(cryPos), be);
                }
                grown = be.getCrystals();
                int taken = be.takeCrystals(64);
                cryOk = grown == 4 && taken == 4 && be.getTank() == 0;
            }
            BlockPos geodePos = work.offset(4, 0, 0);
            level.setBlock(geodePos, ModBlocks.CRYSTAL_GEODE.get().defaultBlockState(), 3);
            String geodeLoot = resourceText("/data/chevron/loot_table/blocks/crystal_geode.json");
            boolean geodeOk = level.getBlockState(geodePos).is(ModBlocks.CRYSTAL_GEODE.get())
                    && geodeLoot.contains("chevron:crystal") && geodeLoot.contains("\"min\": 2.0");
            failed |= check(lines, "v22_crystallizer_geode", cryOk && geodeOk,
                    "Crystallizer grew " + grown + " crystals from 1000 mB and collected them=" + cryOk
                            + ", crystal geode block and 2-3 crystal loot=" + geodeOk + ".");

            // 4. Alloy chain and concrete uses in DHD crystals, gate upgrade and iris tiers.
            String rangeRecipe = resourceText("/data/chevron/recipe/range_crystal.json");
            String effRecipe = resourceText("/data/chevron/recipe/efficiency_crystal.json");
            String upgradeRecipe = resourceText("/data/chevron/recipe/gate_upgrade_crystal.json");
            String irisRecipe = resourceText("/data/chevron/recipe/iris_plate.json");
            boolean alloysOk = ModItems.NAQUADAH_ALLOY.get() != null && ModItems.TRINIUM_ALLOY.get() != null
                    && ModItems.NAQUADRIA_ALLOY.get() != null
                    && rangeRecipe.contains("chevron:naquadah_alloy")
                    && effRecipe.contains("chevron:naquadah_alloy")
                    && upgradeRecipe.contains("chevron:trinium_alloy")
                    && irisRecipe.contains("chevron:naquadria_alloy");
            failed |= check(lines, "v22_alloy_chain", alloysOk,
                    "Naquadah alloy in range/efficiency crystals=" + (rangeRecipe.contains("naquadah_alloy") && effRecipe.contains("naquadah_alloy"))
                            + ", trinium alloy in gate upgrade=" + upgradeRecipe.contains("chevron:trinium_alloy")
                            + ", naquadria alloy in iris plate=" + irisRecipe.contains("chevron:naquadria_alloy") + ".");

            // 5. Arc Furnace makes plates, rods and nugget-efficient ingots.
            BlockPos arcPos = work.offset(6, 0, 0);
            level.setBlock(arcPos, ModBlocks.ARC_FURNACE.get().defaultBlockState(), 3);
            boolean arcOk = false;
            int recipes = com.chevron.mod.block.entity.ArcFurnaceBlockEntity.recipes().size();
            if (level.getBlockEntity(arcPos) instanceof com.chevron.mod.block.entity.ArcFurnaceBlockEntity be) {
                int inserted = be.insert(new ItemStack(ModItems.NAQUADAH_INGOT.get(), 1));
                for (int i = 0; i < com.chevron.mod.block.entity.ArcFurnaceBlockEntity.TICKS_PER_CRAFT; i++) {
                    com.chevron.mod.block.entity.ArcFurnaceBlockEntity.tick(level, arcPos, level.getBlockState(arcPos), be);
                }
                ItemStack plates = be.collect();
                int nuggets = be.insert(new ItemStack(ModItems.NAQUADAH_NUGGET.get(), 4));
                for (int i = 0; i < com.chevron.mod.block.entity.ArcFurnaceBlockEntity.TICKS_PER_CRAFT; i++) {
                    com.chevron.mod.block.entity.ArcFurnaceBlockEntity.tick(level, arcPos, level.getBlockState(arcPos), be);
                }
                ItemStack ingot = be.collect();
                arcOk = inserted == 1 && plates.is(ModItems.NAQUADAH_PLATE.get()) && plates.getCount() == 2
                        && nuggets == 4 && ingot.is(ModItems.NAQUADAH_INGOT.get()) && ingot.getCount() == 1 && recipes >= 6;
            }
            failed |= check(lines, "v22_arc_furnace", arcOk,
                    "Arc furnace recipes=" + recipes + ", 1 ingot gives 2 plates, 4 nuggets give 1 ingot=" + arcOk + ".");

            // 6. Iris tiers: naquadria iris plate raises Iris Control tier and lowers move cost.
            BlockPos irisPos = work.offset(8, 0, 0);
            level.setBlock(irisPos, ModBlocks.IRIS_CONTROL.get().defaultBlockState(), 3);
            boolean irisOk = false;
            int tier = 0;
            int cost = 0;
            if (level.getBlockEntity(irisPos) instanceof com.chevron.mod.block.entity.IrisControlBlockEntity console) {
                for (int i = 0; i < 4; i++) {
                    ItemStack plate = new ItemStack(ModItems.IRIS_PLATE.get());
                    useOn(player, plate, irisPos);
                }
                tier = console.getTier();
                cost = com.chevron.mod.block.IrisControlBlock.moveCostFor(level, irisPos);
                irisOk = tier == com.chevron.mod.block.entity.IrisControlBlockEntity.MAX_TIER && cost == 250;
            }
            failed |= check(lines, "v22_iris_tiers", irisOk,
                    "Iris tier after four plates=" + tier + "/3, move cost=" + cost + " FE (base 1000, -250 per tier).");

            // 7. Gate energy config defaults: off and cheap.
            boolean defaults = !com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.get()
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.get() == 50
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.get() == 1
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_CLOSE_DISTANCE.get() == 256
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_FAR_DISTANCE.get() == 1024
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_CLOSE_MULTIPLIER.get() == 1.0
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_MID_MULTIPLIER.get() == 2.0
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_FAR_MULTIPLIER.get() == 4.0
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_CROSS_DIM_MULTIPLIER.get() == 2.0
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_EIGHT_SYMBOL_MULTIPLIER.get() == 2.0
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_NINE_SYMBOL_MULTIPLIER.get() == 4.0
                    && com.chevron.mod.gate.GateEnergy.payFrom() == com.chevron.mod.gate.GateEnergy.PayFrom.ORIGIN
                    && com.chevron.mod.ChevronConfig.GATE_ENERGY_HUB_RANGE.get() == 8;
            failed |= check(lines, "v22_energy_config", defaults,
                    "Energy model default off, open=50, sustain=1/t, tiers 256/1024 x1/2/4, cross=2, symbols 8/9 x2/4, pay=origin, hub range 8=" + defaults + ".");

            // 8. Cost scaling: distance tiers, cross-dimension, 8 and 9 symbols.
            boolean scale = com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, true, 7) == 50
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 500, true, 7) == 100
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 2000, true, 7) == 200
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, false, 7) == 100
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, true, 8) == 100
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, true, 9) == 200
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, false, 9) == 400;
            failed |= check(lines, "v22_energy_cost_scaling", scale,
                    "Close 50, mid 100, far 200, cross 100, 8-symbol 100, 9-symbol 200, cross+9-symbol 400=" + scale + ".");

            // 9. Payment from origin, destination or both.
            BlockPos pGateA = work.offset(10, 0, 0);
            BlockPos pGateB = work.offset(12, 0, 0);
            level.setBlock(pGateA, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            level.setBlock(pGateB, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            var payGateA = (StargateBlockEntity) level.getBlockEntity(pGateA);
            var payGateB = (StargateBlockEntity) level.getBlockEntity(pGateB);
            var payDefault = com.chevron.mod.gate.GateEnergy.payFrom();
            com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(com.chevron.mod.gate.GateEnergy.PayFrom.ORIGIN);
            payGateA.setGateEnergy(100);
            payGateB.setGateEnergy(100);
            boolean originPaid = com.chevron.mod.gate.GateEnergy.pay(60, level, pGateA, payGateA, level, pGateB, payGateB)
                    && payGateA.getGateEnergy() == 40 && payGateB.getGateEnergy() == 100;
            com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(com.chevron.mod.gate.GateEnergy.PayFrom.DESTINATION);
            boolean destPaid = com.chevron.mod.gate.GateEnergy.pay(60, level, pGateA, payGateA, level, pGateB, payGateB)
                    && payGateA.getGateEnergy() == 40 && payGateB.getGateEnergy() == 40;
            com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(com.chevron.mod.gate.GateEnergy.PayFrom.BOTH);
            boolean bothPaid = com.chevron.mod.gate.GateEnergy.pay(80, level, pGateA, payGateA, level, pGateB, payGateB)
                    && payGateA.getGateEnergy() == 0 && payGateB.getGateEnergy() == 0;
            com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(payDefault);
            boolean tooMuch = !com.chevron.mod.gate.GateEnergy.pay(80, level, pGateA, payGateA, level, pGateB, payGateB);
            failed |= check(lines, "v22_energy_payment", originPaid && destPaid && bothPaid && tooMuch,
                    "Pay origin=" + originPaid + ", destination=" + destPaid + ", both=" + bothPaid
                            + ", refuses when both empty=" + tooMuch + ".");

            // 10. Gate energy model: dial pays open cost and an open gate closes when sustain power runs out.
            BlockPos leakPos = work.offset(14, 0, 0);
            level.setBlock(leakPos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            var leakGate = (StargateBlockEntity) level.getBlockEntity(leakPos);
            GateSavedData saved = GateSavedData.get(level);
            saved.register(level.dimension(), leakPos);
            var abydosLevel = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            BlockPos abydosPos = abydosLevel == null ? null : com.chevron.mod.gate.Abydos.ensureGate(abydosLevel);
            if (abydosLevel != null && abydosPos != null && abydosLevel.getBlockEntity(abydosPos) instanceof StargateBlockEntity abydosGate
                    && abydosGate.getState() != GateState.IDLE) {
                abydosGate.close(false, false);
            }
            boolean modelCfg = com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.get();
            int openCfg = com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.get();
            int sustainCfg = com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.get();
            com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.set(true);
            com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.set(0);
            com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.set(500);
            leakGate.setGateEnergy(100);
            String leakDial = leakGate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
            boolean sawOpen = false;
            for (int i = 0; i < 400 && leakGate.getState() != GateState.IDLE; i++) {
                if (leakGate.getState() == GateState.OPENING || leakGate.getState() == GateState.ACTIVE) {
                    sawOpen = true;
                }
                com.chevron.mod.block.entity.StargateBlockEntity.tick(level, leakPos, level.getBlockState(leakPos), leakGate);
            }
            StargateBlockEntity abydosPartner = gateAtLevel(abydosLevel);
            boolean closedNoPower = leakDial == null && sawOpen && leakGate.getState() == GateState.IDLE
                    && leakGate.getGateEnergy() == 100
                    && abydosPartner != null && abydosPartner.getState() == GateState.IDLE;
            com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.set(modelCfg);
            com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.set(openCfg);
            com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.set(sustainCfg);
            failed |= check(lines, "v22_energy_model_close", closedNoPower,
                    "Model on, sustain 500/t, gate buffer 100: dial=" + leakDial + ", reached open=" + sawOpen
                            + ", closed on no power=" + (leakGate.getState() == GateState.IDLE)
                            + ", gate FE kept=" + leakGate.getGateEnergy() + ".");

            // 11. ZPM Hub stores ZPMs, shares charge and pays for a nearby gate.
            BlockPos hubPos = work.offset(16, 0, 0);
            BlockPos hubGatePos = work.offset(17, 0, 0);
            level.setBlock(hubPos, ModBlocks.ZPM_HUB.get().defaultBlockState(), 3);
            level.setBlock(hubGatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            boolean hubOk = false;
            int sharedCharge = 0;
            if (level.getBlockEntity(hubPos) instanceof com.chevron.mod.block.entity.ZpmHubBlockEntity hub
                    && level.getBlockEntity(hubGatePos) instanceof StargateBlockEntity hubGate) {
                ItemStack low = new ItemStack(ModItems.ZPM.get());
                low.setDamageValue(900);
                ItemStack high = new ItemStack(ModItems.ZPM.get());
                high.setDamageValue(100);
                hub.addZpm(low);
                hub.addZpm(high);
                hub.shareCharge();
                sharedCharge = hub.totalCharge();
                int before = sharedCharge;
                boolean paid = com.chevron.mod.gate.GateEnergy.pay(2000, level, hubGatePos, hubGate, level, hubGatePos, hubGate);
                hubOk = hub.zpms().size() == 2 && sharedCharge == 1000 && paid
                        && hub.totalCharge() == before - 10 && hubGate.getGateEnergy() == 0;
            }
            failed |= check(lines, "v22_zpm_hub", hubOk,
                    "Two ZPMs (100 and 900 units) shared to total=" + sharedCharge
                            + " units, hub paid 2000 FE for a gate at 0 FE=" + hubOk + ".");

            // 12. ZPM-only route setting on a destination gate.
            if (abydosLevel != null && abydosPos != null) {
                GateSavedData.get(abydosLevel).setZpmOnly(abydosLevel, abydosPos, true);
                if (level.getBlockEntity(hubPos) instanceof com.chevron.mod.block.entity.ZpmHubBlockEntity hubClear) {
                    while (hubClear.removeZpm() != null) {
                        // Empty the hub so only a carried ZPM can pay this route.
                    }
                }
            }
            boolean zpmOnlyOk = false;
            String noZpm = "not run";
            String withZpm = "not run";
            if (abydosLevel != null && abydosPos != null) {
                GateSavedData abydosSaved = GateSavedData.get(abydosLevel);
                abydosSaved.setZpmOnly(abydosLevel, abydosPos, true);
                if (leakGate.getState() != GateState.IDLE) {
                    leakGate.close(false, false);
                }
                if (abydosLevel.getBlockEntity(abydosPos) instanceof StargateBlockEntity abydosGate2
                        && abydosGate2.getState() != GateState.IDLE) {
                    abydosGate2.close(false, false);
                }
                player.getInventory().clearContent();
                noZpm = leakGate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                        com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                if (leakGate.getState() != GateState.IDLE) {
                    leakGate.close(false, false);
                }
                ItemStack zpm = new ItemStack(ModItems.ZPM.get());
                player.getInventory().setItem(0, zpm);
                withZpm = leakGate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                        com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                int afterCharge = ZpmItem.getCharge(player.getInventory().getItem(0));
                zpmOnlyOk = "message.chevron.zpm_required".equals(noZpm) && withZpm == null && afterCharge == 900;
                abydosSaved.setZpmOnly(abydosLevel, abydosPos, false);
                leakGate.close(true, false);
            }
            failed |= check(lines, "v22_zpm_only_route", zpmOnlyOk,
                    "ZPM-only destination: dial without ZPM=" + noZpm + ", dial with ZPM=" + withZpm
                            + ", ZPM charge after=" + ZpmItem.getCharge(player.getInventory().getItem(0)) + ".");

            // 13. Low-charge ZPM and spent ZPM in loot; spent ZPM never refills.
            String cacheLoot = resourceText("/data/chevron/loot_table/chests/gate_cache.json");
            String landmarkLoot = resourceText("/data/chevron/loot_table/chests/landmark.json");
            boolean lootZpm = cacheLoot.contains("chevron:zpm") && cacheLoot.contains("minecraft:damage\": 900")
                    && cacheLoot.contains("chevron:spent_zpm") && landmarkLoot.contains("chevron:zpm")
                    && landmarkLoot.contains("chevron:spent_zpm");
            ItemStack spent = new ItemStack(ModItems.SPENT_ZPM.get());
            boolean noRefill = ZpmItem.addCharge(spent, 100) == 0 && ZpmItem.getCharge(spent) == 0
                    && com.chevron.mod.compat.ZpmCharging.charge(new com.chevron.mod.compat.ChevronEnergyStorage(20000, 0, 0), spent) == 0;
            failed |= check(lines, "v22_zpm_loot_spent", lootZpm && noRefill,
                    "Low-charge ZPM (damage 900) and spent ZPM in gate and landmark loot=" + lootZpm
                            + ", spent ZPM never refills=" + noRefill + ".");

            // 14. Power audit command and gate-screen audit text.
            var source = player.createCommandSourceStack().withPermission(4);
            int auditCode = runCmd(server, source, "chevron power audit");
            String audit = level.getBlockEntity(pGateA) instanceof StargateBlockEntity auditGate
                    ? com.chevron.mod.gate.GateEnergy.audit(level, pGateA, auditGate) : "";
            String summary = com.chevron.mod.gate.GateEnergy.modelSummary();
            boolean auditOk = auditCode > 0 && audit.contains("model=") && audit.contains("hubFE=")
                    && audit.contains("sustain=") && audit.contains("activeSustain=")
                    && summary.contains("payFrom=") && summary.contains("symbols9=");
            failed |= check(lines, "v22_power_audit", auditOk,
                    "Command code=" + auditCode + ", gate audit=\"" + audit + "\", summary has model fields=" + auditOk + ".");
        } catch (Throwable error) {
            failed |= check(lines, "v22_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        return failed;
    }

    private static boolean runV23Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        FakePlayer player = fakePlayer(level, "00000000-0000-0000-0000-0000000000f1", "V23Tester");
        try {
            BlockPos work = base.offset(170, 0, 170);
            BlockPos gatePos = work;
            level.setBlock(gatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            StargateBlockEntity gate = (StargateBlockEntity) level.getBlockEntity(gatePos);
            GateSavedData saved = GateSavedData.get(level);
            saved.register(level.dimension(), gatePos);
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            BlockPos abydosPos = abydos == null ? null : com.chevron.mod.gate.Abydos.ensureGate(abydos);
            if (abydos != null) {
                GateSavedData.get(abydos).setZpmOnly(abydos, abydosPos, false);
                if (abydos.getBlockEntity(abydosPos) instanceof StargateBlockEntity other && other.getState() != GateState.IDLE) {
                    other.close(true, false);
                }
            }

            // 1. Craftable iris emitters in two tiers install and upgrade a gate iris.
            player.getInventory().clearContent();
            player.getInventory().setItem(0, new ItemStack(ModItems.IRIS_ADVANCED.get()));
            player.getInventory().selected = 0;
            useOn(player, new ItemStack(ModItems.IRIS_ADVANCED.get()), gatePos);
            boolean irisItems = ModItems.IRIS_BASIC.get() instanceof com.chevron.mod.item.IrisEmitterItem
                    && ModItems.IRIS_ADVANCED.get() instanceof com.chevron.mod.item.IrisEmitterItem
                    && resourceText("/data/chevron/recipe/iris_basic.json").contains("chevron:iris_basic")
                    && resourceText("/data/chevron/recipe/iris_advanced.json").contains("chevron:iris_advanced");
            boolean installed = gate.getIrisTier() == 2 && gate.getIrisMaxHeat() == com.chevron.mod.ChevronConfig.IRIS_ADVANCED_MAX_HEAT.get();
            failed |= check(lines, "v23_iris_emitters", irisItems && installed,
                    "Iris basic/advanced items and recipes=" + irisItems + ", advanced installed tier=" + gate.getIrisTier()
                            + ", max heat=" + gate.getIrisMaxHeat() + ".");

            // 2. Cheap tier wears out from heat; advanced tier lasts longer.
            BlockPos wearPos = work.offset(0, 0, 4);
            level.setBlock(wearPos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            StargateBlockEntity wearGate = (StargateBlockEntity) level.getBlockEntity(wearPos);
            wearGate.installIris(1);
            int moves = 0;
            while (wearGate.getIrisTier() > 0 && moves < 200) {
                wearGate.toggleIris();
                moves++;
            }
            boolean wearOk = wearGate.getIrisTier() == 0 && wearGate.getIrisOpenness() == 15 && moves >= 2;
            gate.installIris(2);
            gate.setIrisOpenness(0);
            for (int i = 0; i < 2; i++) {
                gate.toggleIris();
            }
            boolean advancedOk = gate.getIrisTier() == 2 && gate.getIrisHeat() > 0;
            failed |= check(lines, "v23_iris_heat_burnout", wearOk && advancedOk,
                    "Basic iris burned out after " + moves + " moves (tier=" + wearGate.getIrisTier()
                            + ", open=" + wearGate.getIrisOpenness() + "); advanced survived 2 moves at tier "
                            + gate.getIrisTier() + " heat=" + gate.getIrisHeat() + ".");

            // 3. Iris openness 0 to 15 and redstone sets it.
            gate.installIris(2);
            gate.setIrisOpenness(4);
            boolean closedAt4 = gate.isIrisClosed() && gate.getIrisOpenness() == 4;
            gate.setIrisOpenness(12);
            boolean openAt12 = !gate.isIrisClosed() && gate.getIrisOpenness() == 12;
            BlockPos redPos = gatePos.east();
            level.setBlock(redPos, net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            int redOn = gate.getIrisOpenness();
            level.setBlock(redPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            int redOff = gate.getIrisOpenness();
            boolean redOk = redOn == 15 && redOff == 0;
            gate.applyRedstoneIris(9);
            boolean mid = gate.getIrisOpenness() == 9 && !gate.isIrisClosed();
            failed |= check(lines, "v23_iris_openness_redstone", closedAt4 && openAt12 && redOk && mid,
                    "Openness 4 closed=" + closedAt4 + ", 12 open=" + openAt12 + ", redstone on=" + redOn
                            + " off=" + redOff + ", direct 9=" + mid + ".");

            // 4. GDO and transceiver: accept, deny and close replies.
            gate.installIris(2);
            gate.setIrisOpenness(0);
            ItemStack gdo = new ItemStack(ModItems.GDO.get());
            ItemStack transceiver = new ItemStack(ModItems.TRANSCEIVER.get());
            useOn(player, gdo, gatePos);
            boolean accepted = gate.getIrisOpenness() == 15;
            com.chevron.mod.item.GdoItem.setCode(gdo, "BAD-CODE");
            gate.setIrisOpenness(0);
            useOn(player, gdo, gatePos);
            boolean denied = gate.getIrisOpenness() == 0;
            com.chevron.mod.item.GdoItem.setCode(transceiver, com.chevron.mod.item.GdoItem.DEFAULT_CODE);
            boolean closeRes = "close".equals(gate.evaluateGdo(com.chevron.mod.item.GdoItem.getCode(transceiver), true))
                    && gate.getIrisOpenness() == 0;
            boolean acceptRes = "accept".equals(gate.evaluateGdo(com.chevron.mod.item.GdoItem.DEFAULT_CODE, false))
                    && gate.getIrisOpenness() == 15;
            boolean trans = ModItems.TRANSCEIVER.get().isTransceiver() && !ModItems.GDO.get().isTransceiver();
            String lang = resourceText("/assets/chevron/lang/en_us.json");
            boolean msgs = lang.contains("message.chevron.gdo_accept") && lang.contains("message.chevron.gdo_deny")
                    && lang.contains("message.chevron.gdo_close") && lang.contains("message.chevron.transceiver_code");
            failed |= check(lines, "v23_gdo_transceiver", accepted && denied && closeRes && acceptRes && trans && msgs,
                    "GDO accept=" + accepted + ", bad code deny=" + denied + ", transceiver close=" + closeRes
                            + ", evaluate accept=" + acceptRes + ", reply messages present=" + msgs + ".");

            // 5. Gate shield tier blocks dials and travel until a bypass is carried.
            gate.setShieldActive(true);
            player.getInventory().clearContent();
            String blockedDial = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
            player.getInventory().setItem(0, new ItemStack(ModItems.SHIELD_BYPASS.get()));
            boolean bypassSeen = gate.hasBypass(player);
            String openDial = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
            if (gate.getState() != GateState.IDLE) {
                gate.close(true, false);
            }
            useOn(player, new ItemStack(ModItems.GATE_SHIELD_EMITTER.get()), gatePos);
            boolean shieldOff = !gate.isShieldActive();
            boolean shieldOk = "message.chevron.shield_blocked".equals(blockedDial) && openDial == null
                    && bypassSeen && shieldOff;
            failed |= check(lines, "v23_gate_shield_bypass", shieldOk,
                    "Shielded dial without bypass='" + blockedDial + "', with bypass='" + openDial
                            + "', bypass seen=" + bypassSeen + ", emitter toggled shield off=" + shieldOff + ".");

            // 6. Server options: return to previous position and preserve inventory.
            player.getInventory().clearContent();
            player.teleportTo(level, gatePos.getX() + 0.5, gatePos.getY(), gatePos.getZ() + 6.5, 0.0F, 0.0F);
            double markX = player.getX();
            double markZ = player.getZ();
            com.chevron.mod.gate.GateOptions.rememberPrevious(player);
            player.teleportTo(level, gatePos.getX() + 8.5, gatePos.getY(), gatePos.getZ() + 6.5, 0.0F, 0.0F);
            boolean returned = com.chevron.mod.gate.GateTravel.returnToPrevious(player)
                    && Math.abs(player.getX() - markX) < 0.1 && Math.abs(player.getZ() - markZ) < 0.1;
            boolean preserveDefault = !com.chevron.mod.gate.GateOptions.preserveInventoryEnabled();
            com.chevron.mod.ChevronConfig.PRESERVE_INVENTORY.set(true);
            try {
                com.chevron.mod.gate.GateOptions.clearPreserved();
                ItemStack gems = new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3);
                com.chevron.mod.gate.GateOptions.preserveDrops(player, List.of(gems));
                boolean savedHas = com.chevron.mod.gate.GateOptions.hasPreserved(player);
                player.getInventory().clearContent();
                int restored = com.chevron.mod.gate.GateOptions.restorePreserved(player);
                boolean inBag = player.getInventory().contains(gems);
                boolean preserveOk = savedHas && restored == 1 && inBag;
                failed |= check(lines, "v23_server_options", returned && preserveDefault && preserveOk,
                        "Return to previous position=" + returned + ", preserve default off=" + preserveDefault
                                + ", preserve/restore inventory=" + preserveOk + ".");
            } finally {
                com.chevron.mod.ChevronConfig.PRESERVE_INVENTORY.set(false);
                com.chevron.mod.gate.GateOptions.clearPreserved();
                player.getInventory().clearContent();
            }

            // 7. City Shield Core owner, guest list and keep chunk loaded.
            BlockPos corePos = work.offset(6, 0, 6);
            level.setBlock(corePos, ModBlocks.CITY_SHIELD_CORE.get().defaultBlockState(), 3);
            boolean cityOk = false;
            if (level.getBlockEntity(corePos) instanceof com.chevron.mod.block.entity.CityShieldBlockEntity core) {
                core.setOwner(player);
                FakePlayer guest = fakePlayer(level, "00000000-0000-0000-0000-0000000000f2", "ShieldGuest");
                FakePlayer stranger = fakePlayer(level, "00000000-0000-0000-0000-0000000000f3", "ShieldStranger");
                boolean ownerOk = core.canControl(player) && !core.canControl(stranger);
                core.addGuest("ShieldGuest");
                boolean guestOk = core.canControl(guest);
                core.removeGuest("ShieldGuest");
                boolean removedOk = !core.canControl(guest);
                core.setKeepLoaded(true);
                level.setBlock(corePos, level.getBlockState(corePos)
                        .setValue(com.chevron.mod.block.CityShieldCoreBlock.ACTIVE, true), 3);
                com.chevron.mod.block.entity.CityShieldBlockEntity.tick(level, corePos, level.getBlockState(corePos), core);
                boolean forced = core.isChunkForced();
                level.setBlock(corePos, level.getBlockState(corePos)
                        .setValue(com.chevron.mod.block.CityShieldCoreBlock.ACTIVE, false), 3);
                com.chevron.mod.block.entity.CityShieldBlockEntity.tick(level, corePos, level.getBlockState(corePos), core);
                boolean released = !core.isChunkForced();
                cityOk = ownerOk && guestOk && removedOk && forced && released;
            }
            failed |= check(lines, "v23_city_shield_owner_keep", cityOk,
                    "City shield owner/guest list, guest add/remove, keep-loaded forces chunk while raised and releases=" + cityOk + ".");

            // 8. Gate Interface faces a gate and holds FE.
            BlockPos facePos = gatePos.west(2);
            level.setBlock(facePos, ModBlocks.GATE_INTERFACE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.GateInterfaceBlock.FACING, Direction.EAST), 3);
            boolean interfaceOk = false;
            if (level.getBlockEntity(facePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                BlockPos found = anInterface.gatePos();
                anInterface.getEnergyStorage().addEnergy(4321);
                var cap = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, facePos, null);
                interfaceOk = gatePos.equals(found) && anInterface.getEnergyStorage().getEnergyStored() == 4321
                        && cap != null && cap.getEnergyStored() == 4321;
            }
            failed |= check(lines, "v23_interface_faces_gate_fe", interfaceOk,
                    "Gate Interface facing a gate finds it, holds 4321 FE and exposes the FE capability=" + interfaceOk + ".");

            // 9. Seven signal modes give redstone and comparator values.
            boolean modesOk = false;
            if (level.getBlockEntity(facePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                gate.setIrisOpenness(9);
                gate.setGateEnergy(5000);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.IRIS);
                int irisSignal = anInterface.computeSignal(level);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.POWER);
                int powerSignal = anInterface.computeSignal(level);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.ROTATION);
                int rotNorth = anInterface.computeSignal(level);
                level.setBlock(gatePos, level.getBlockState(gatePos)
                        .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.EAST), 3);
                int rotEast = anInterface.computeSignal(level);
                level.setBlock(gatePos, level.getBlockState(gatePos)
                        .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
                int beforeOrdinal = anInterface.getMode().ordinal();
                anInterface.cycleMode();
                int afterOrdinal = anInterface.getMode().ordinal();
                boolean cycleOk = afterOrdinal == (beforeOrdinal + 1) % 7;
                // Dial Abydos to move the gate out of IDLE and test the other modes.
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                gate.setIrisOpenness(15);
                String dial = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                        com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.CHEVRON);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.WORMHOLE);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.SEGMENT);
                int chevronSignal = 0;
                int wormholeSignal = 0;
                int segmentSignal = 0;
                for (int i = 0; i < 400; i++) {
                    com.chevron.mod.block.entity.StargateBlockEntity.tick(level, gatePos, level.getBlockState(gatePos), gate);
                    if (gate.getState() == GateState.ACTIVE) {
                        break;
                    }
                }
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.CHEVRON);
                chevronSignal = anInterface.computeSignal(level);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.WORMHOLE);
                wormholeSignal = anInterface.computeSignal(level);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.SEGMENT);
                segmentSignal = anInterface.computeSignal(level);
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.INCOMING);
                int incomingSignal = anInterface.computeSignal(level);
                gate.close(true, false);
                modesOk = irisSignal == 9 && powerSignal >= 7 && powerSignal <= 8 && rotNorth == 0 && rotEast == 5
                        && cycleOk && dial == null && chevronSignal > 0 && wormholeSignal >= 10
                        && segmentSignal > 0 && incomingSignal == 5;
                failed |= check(lines, "v23_interface_modes", modesOk,
                        "Iris=" + irisSignal + ", power=" + powerSignal + ", rotation N/E=" + rotNorth + "/" + rotEast
                                + ", cycle=" + cycleOk + ", chevron=" + chevronSignal + ", wormhole=" + wormholeSignal
                                + ", segment=" + segmentSignal + ", incoming=" + incomingSignal + ".");
            }

            // 10. Computer bridge methods, events and rate limits.
            boolean bridgeOk = false;
            if (level.getBlockEntity(facePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                com.chevron.mod.gate.GateComputerBridge bridge = new com.chevron.mod.gate.GateComputerBridge(anInterface);
                String a0 = bridge.address();
                String s0 = bridge.status();
                int e0 = bridge.energy();
                String iris1 = bridge.iris("open");
                String iris2 = bridge.iris("close");
                String dial1 = bridge.dial("abydos");
                String dial2 = bridge.dial("abydos");
                for (int i = 0; i < 25; i++) {
                    com.chevron.mod.block.entity.GateInterfaceBlockEntity.tick(level, facePos, level.getBlockState(facePos), anInterface);
                }
                String disc1 = bridge.disconnect();
                String disc2 = bridge.disconnect();
                boolean eventsOk = !anInterface.events().isEmpty() && anInterface.pollEvent() != null;
                boolean methodsOk = java.util.Arrays.asList(com.chevron.mod.gate.GateComputerBridge.methodNames())
                        .containsAll(List.of("address", "status", "energy", "iris", "dial", "disconnect"));
                bridgeOk = "idle".equals(a0) && "idle".equals(s0) && e0 == 4321
                        && "ok".equals(iris1) && "rate_limited".equals(iris2)
                        && "ok".equals(dial1) && "rate_limited".equals(dial2)
                        && "ok".equals(disc1) && "rate_limited".equals(disc2)
                        && eventsOk && methodsOk;
                failed |= check(lines, "v23_computer_bridge", bridgeOk,
                        "Bridge address=" + a0 + ", status=" + s0 + ", energy=" + e0 + ", iris=" + iris1 + "/" + iris2
                                + ", dial=" + dial1 + "/" + dial2 + ", disconnect=" + disc1 + "/" + disc2
                                + ", events=" + eventsOk + ", methods=" + methodsOk + ".");
            }

            // 11. Optional mods are absent in this test and all bridges stay safe.
            boolean ccAbsent = !com.chevron.mod.compat.ComputerCraftCompat.isLoaded();
            String ccCall = "none";
            if (level.getBlockEntity(facePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                ccCall = com.chevron.mod.compat.ComputerCraftCompat.call(anInterface, "status");
            }
            boolean ccOk = ccAbsent && ccCall != null
                    && com.chevron.mod.compat.ComputerCraftCompat.methodNames().length == 6;
            failed |= check(lines, "v23_computercraft_absent", ccOk,
                    "ComputerCraft loaded=" + !ccAbsent + ", safe bridge call status='" + ccCall
                            + "', method count=" + com.chevron.mod.compat.ComputerCraftCompat.methodNames().length + ".");
            boolean ocAbsent = !com.chevron.mod.compat.OpenComputersCompat.isLoaded();
            Object ocModule = null;
            if (level.getBlockEntity(facePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                ocModule = com.chevron.mod.compat.OpenComputersCompat.createModule(anInterface);
            }
            failed |= check(lines, "v23_opencomputers_absent", ocAbsent && ocModule == null
                            && com.chevron.mod.compat.OpenComputersCompat.methodNames().length == 6,
                    "OpenComputers loaded=" + !ocAbsent + ", module created=" + (ocModule != null) + ".");
            boolean adAbsent = !com.chevron.mod.compat.AdAstraCompat.isLoaded();
            boolean adSafe = !com.chevron.mod.compat.AdAstraCompat.protectCabin(player, null)
                    && com.chevron.mod.compat.AdAstraCompat.mapWorld(com.chevron.mod.gate.Abydos.DIMENSION) == null
                    && com.chevron.mod.compat.AdAstraCompat.tickShipCabin(null) == 0
                    && !com.chevron.mod.compat.AdAstraCompat.isNoAirWorld(level);
            failed |= check(lines, "v23_adastra_absent", adAbsent && adSafe,
                    "Ad Astra loaded=" + !adAbsent + ", cabin and world mapping calls safe=" + adSafe + ".");
            boolean ftbAbsent = !com.chevron.mod.compat.FtbQuestsCompat.isLoaded();
            com.chevron.mod.compat.FtbQuestsCompat.clearEvents();
            com.chevron.mod.compat.FtbQuestsCompat.setTestMode(true);
            com.chevron.mod.compat.FtbQuestsCompat.record(player, "chevron:gate_dialled:abydos");
            boolean recorded = com.chevron.mod.compat.FtbQuestsCompat.events(player).contains("chevron:gate_dialled:abydos");
            com.chevron.mod.compat.FtbQuestsCompat.setTestMode(false);
            com.chevron.mod.compat.FtbQuestsCompat.record(player, "ignored");
            boolean ignored = com.chevron.mod.compat.FtbQuestsCompat.events(player).size() == 1;
            com.chevron.mod.compat.FtbQuestsCompat.clearEvents();
            boolean ftbOk = ftbAbsent && recorded && ignored
                    && com.chevron.mod.compat.FtbQuestsCompat.entryPoints().length == 7;
            failed |= check(lines, "v23_ftbquests_absent", ftbOk,
                    "FTB Quests loaded=" + !ftbAbsent + ", entry points="
                            + com.chevron.mod.compat.FtbQuestsCompat.entryPoints().length
                            + ", hook records when on=" + recorded + ", off when absent=" + ignored + ".");

            // 12. All new language keys and recipes exist.
            String langKeys = resourceText("/assets/chevron/lang/en_us.json");
            boolean langOk = langKeys.contains("block.chevron.gate_interface") && langKeys.contains("item.chevron.iris_basic")
                    && langKeys.contains("item.chevron.iris_advanced") && langKeys.contains("item.chevron.gdo")
                    && langKeys.contains("item.chevron.transceiver") && langKeys.contains("item.chevron.gate_shield_emitter")
                    && langKeys.contains("item.chevron.shield_bypass") && langKeys.contains("message.chevron.interface_mode")
                    && langKeys.contains("message.chevron.shield_blocked");
            boolean recipesOk = resourceText("/data/chevron/recipe/gate_interface.json").contains("chevron:gate_interface")
                    && resourceText("/data/chevron/recipe/gdo.json").contains("chevron:gdo")
                    && resourceText("/data/chevron/recipe/transceiver.json").contains("chevron:transceiver");
            failed |= check(lines, "v23_lang_recipes", langOk && recipesOk,
                    "New language keys present=" + langOk + ", new recipes present=" + recipesOk + ".");
        } catch (Throwable error) {
            failed |= check(lines, "v23_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        return failed;
    }

    private static void tickGateV24(ServerLevel level, BlockPos pos, StargateBlockEntity gate) {
        com.chevron.mod.block.entity.StargateBlockEntity.tick(level, pos, level.getBlockState(pos), gate);
    }

    @SuppressWarnings("unchecked")
    private static boolean mountV24(net.minecraft.world.entity.Entity vehicle, net.minecraft.world.entity.Entity rider) {
        try {
            java.lang.reflect.Field field = net.minecraft.world.entity.Entity.class.getDeclaredField("vehicle");
            field.setAccessible(true);
            field.set(rider, vehicle);
            java.lang.reflect.Method add = net.minecraft.world.entity.Entity.class.getDeclaredMethod("addPassenger",
                    net.minecraft.world.entity.Entity.class);
            add.setAccessible(true);
            add.invoke(vehicle, rider);
            return vehicle.getPassengers().contains(rider);
        } catch (Throwable error) {
            return false;
        }
    }

    private static boolean runV24Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        FakePlayer player = new TestTeleportPlayer(level,
                new com.mojang.authlib.GameProfile(java.util.UUID.fromString("00000000-0000-0000-0000-0000000000a4"), "V24Tester"));
        int oldLinkLimit = com.chevron.mod.ChevronConfig.RINGS_LINK_LIMIT.get();
        boolean oldGlyph = com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.get();
        try {
            BlockPos work = base.offset(250, 0, 250);
            BlockPos gatePos = work;
            level.setBlock(gatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, Direction.NORTH), 3);
            StargateBlockEntity gate = (StargateBlockEntity) level.getBlockEntity(gatePos);
            GateSavedData saved = GateSavedData.get(level);
            saved.register(level.dimension(), gatePos);
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            BlockPos abydosPos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
            GateSavedData.get(abydos).setZpmOnly(abydos, abydosPos, false);
            if (abydos.getBlockEntity(abydosPos) instanceof StargateBlockEntity destGate) {
                if (destGate.getState() != GateState.IDLE) {
                    destGate.close(true, false);
                }
                destGate.setShieldActive(false);
                destGate.installIris(2);
                destGate.setIrisOpenness(15);
            }
            gate.installIris(2);
            gate.setIrisOpenness(15);
            gate.setShieldActive(false);
            player.getInventory().clearContent();
            String dial = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                    com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
            StargateBlockEntity abydosGate = (StargateBlockEntity) abydos.getBlockEntity(abydosPos);
            for (int i = 0; i < 500 && (gate.getState() != GateState.ACTIVE
                    || abydosGate.getState() != GateState.ACTIVE); i++) {
                tickGateV24(level, gatePos, gate);
                tickGateV24(abydos, abydosPos, abydosGate);
            }
            boolean gateOpen = dial == null && gate.getState() == GateState.ACTIVE
                    && abydosGate.getState() == GateState.ACTIVE;

            // 1. A Chevron ship with a rider passes through an open gate.
            com.chevron.mod.entity.ShipEntity ship = ModEntities.SHIP.get().create(level);
            ship.setKind(com.chevron.mod.entity.ShipKind.PUDDLE_JUMPER);
            ship.setPos(gatePos.getX() + 0.5, gatePos.getY() + 1.0, gatePos.getZ() - 0.4);
            level.addFreshEntity(ship);
            mountV24(ship, player);
            boolean shipMoved = gateOpen && com.chevron.mod.gate.GateTravel.tryShipTravel(ship, level);
            int shipsAtAbydos = abydos.getEntitiesOfClass(com.chevron.mod.entity.ShipEntity.class,
                    new AABB(abydosPos).inflate(24.0)).size();
            boolean shipOk = shipMoved && ship.isRemoved() && shipsAtAbydos > 0 && player.level() == abydos;
            failed |= check(lines, "v24_ship_gate_travel", shipOk,
                    "Puddle Jumper through open gate: moved=" + shipMoved + ", old ship removed=" + ship.isRemoved()
                            + ", ships at Abydos gate=" + shipsAtAbydos + ", rider level="
                            + player.level().dimension().location() + ".");
            player.stopRiding();
            if (player.level() != level) {
                player.teleportTo(level, work.getX() + 0.5, work.getY() + 2, work.getZ() + 12.5, 0.0F, 0.0F);
            }

            // 2. Another mod-style vehicle (vanilla boat) with a player rider passes by bounding box entry.
            net.minecraft.world.entity.Entity boat = net.minecraft.world.entity.EntityType.BOAT.create(level);
            boat.setPos(gatePos.getX() + 0.5, gatePos.getY() + 1.0, gatePos.getZ() - 0.4);
            level.addFreshEntity(boat);
            player.teleportTo(level, gatePos.getX() + 0.5, gatePos.getY() + 1.0, gatePos.getZ() - 0.4, 0.0F, 0.0F);
            boolean boatMounted = mountV24(boat, player);
            com.chevron.mod.gate.GateTravel.tick(gate);
            int boatsAtAbydos = abydos.getEntitiesOfClass(net.minecraft.world.entity.vehicle.Boat.class,
                    new AABB(abydosPos).inflate(24.0)).size();
            boolean boatOk = boatMounted && boat.isRemoved() && boatsAtAbydos > 0 && player.level() == abydos;
            failed |= check(lines, "v24_vehicle_gate_travel", boatOk,
                    "Boat with rider through open gate by bounding box: mounted=" + boatMounted
                            + ", old boat removed=" + boat.isRemoved() + ", boats at Abydos gate=" + boatsAtAbydos
                            + ", rider level=" + player.level().dimension().location() + ".");
            player.stopRiding();
            if (player.level() != level) {
                player.teleportTo(level, work.getX() + 0.5, work.getY() + 2, work.getZ() + 12.5, 0.0F, 0.0F);
            }
            gate.close(true, false);
            abydosGate.close(true, false);

            // 3. Puddle Jumper DHD has a larger dial radius.
            BlockPos pjPos = gatePos.offset(20, 0, 0);
            level.setBlock(pjPos, ModBlocks.PUDDLE_JUMPER_DHD.get().defaultBlockState(), 3);
            int pjRange = com.chevron.mod.block.entity.DhdBlockEntity.dialRangeAt(level, pjPos);
            BlockPos linked = com.chevron.mod.block.entity.DhdBlockEntity.linkedGate(level, pjPos, pjRange);
            boolean pjOk = pjRange == com.chevron.mod.ChevronConfig.PJ_DHD_RANGE.get() && pjRange >= 20
                    && gatePos.equals(linked) && pjRange > com.chevron.mod.ChevronConfig.DHD_BASE_RANGE.get()
                    && resourceText("/data/chevron/recipe/puddle_jumper_dhd.json").contains("chevron:puddle_jumper_dhd");
            failed |= check(lines, "v24_pj_dhd_range", pjOk,
                    "Puddle Jumper DHD range=" + pjRange + " (normal " + com.chevron.mod.ChevronConfig.DHD_BASE_RANGE.get()
                            + "), linked gate=" + gatePos.equals(linked) + ", recipe present=true.");

            // 4. Ship cloak mode with a ZPM power cost.
            com.chevron.mod.entity.ShipEntity cloakShip = ModEntities.SHIP.get().create(level);
            cloakShip.setKind(com.chevron.mod.entity.ShipKind.PUDDLE_JUMPER);
            cloakShip.setPos(work.getX() + 0.5, work.getY() + 2.0, work.getZ() + 18.5);
            level.addFreshEntity(cloakShip);
            ItemStack cloakItem = new ItemStack(ModItems.SHIP_CLOAK.get());
            ItemStack zpm = new ItemStack(ModItems.ZPM.get());
            zpm.setDamageValue(500);
            player.getInventory().clearContent();
            player.getInventory().setItem(0, cloakItem);
            player.getInventory().setItem(1, zpm);
            player.getInventory().selected = 0;
            player.teleportTo(level, work.getX() + 0.5, work.getY() + 2.0, work.getZ() + 18.5, 0.0F, 0.0F);
            boolean cloakedOn = cloakShip.interact(player, InteractionHand.MAIN_HAND).consumesAction() && cloakShip.isCloaked();
            boolean cloakMounted = mountV24(cloakShip, player);
            int passengersBefore = cloakShip.getPassengers().size();
            String controlling = String.valueOf(cloakShip.getControllingPassenger());
            int chargeBefore = ZpmItem.getCharge(player.getInventory().getItem(1));
            for (int i = 0; i < 21; i++) {
                cloakShip.tick();
            }
            int chargeAfter = ZpmItem.getCharge(player.getInventory().getItem(1));
            boolean drained = chargeAfter == chargeBefore - com.chevron.mod.ChevronConfig.SHIP_CLOAK_CHARGE_PER_SECOND.get();
            player.getInventory().getItem(1).setDamageValue(1000);
            for (int i = 0; i < 21; i++) {
                cloakShip.tick();
            }
            boolean cloakOffNoPower = !cloakShip.isCloaked();
            failed |= check(lines, "v24_ship_cloak", cloakedOn && drained && cloakOffNoPower,
                    "Cloak on=" + cloakedOn + ", mounted=" + cloakMounted + ", passengers=" + passengersBefore + ", controlling=" + controlling
                            + ", ZPM charge " + chargeBefore + " -> " + chargeAfter
                            + " after 1 second, cloak off with no ZPM charge=" + cloakOffNoPower + ".");
            player.stopRiding();
            cloakShip.remove(net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            player.getInventory().clearContent();

            // 5. Ship cabins keep players safe on no-air worlds (Ad Astra bridge and independent fallback).
            boolean moonNoAir = com.chevron.mod.compat.AdAstraCompat.isNoAirDimension(
                    net.minecraft.resources.ResourceLocation.parse("ad_astra:moon"));
            boolean endNoAir = com.chevron.mod.compat.AdAstraCompat.isNoAirDimension(
                    net.minecraft.resources.ResourceLocation.parse("minecraft:the_end"));
            boolean overAir = com.chevron.mod.compat.AdAstraCompat.isNoAirDimension(
                    net.minecraft.resources.ResourceLocation.parse("minecraft:overworld"));
            player.setAirSupply(10);
            boolean airSafe = com.chevron.mod.compat.AdAstraCompat.cabinLifeSupport(player)
                    && player.getAirSupply() == player.getMaxAirSupply();
            boolean cabinOk = moonNoAir && endNoAir && !overAir && airSafe;
            failed |= check(lines, "v24_ship_cabin_safety", cabinOk,
                    "No-air check: ad_astra:moon=" + moonNoAir + ", minecraft:the_end=" + endNoAir
                            + ", overworld=" + overAir + ", cabin keeps full air=" + airSafe
                            + " (Ad Astra loaded=" + com.chevron.mod.compat.AdAstraCompat.isLoaded() + ").");

            // 6. Ancient and Goa'uld ring styles, Ring Panel and Ring Remote exist with looks and sounds.
            BlockPos rBase = work.offset(12, 0, -10);
            level.setBlock(rBase, ModBlocks.ANCIENT_RINGS.get().defaultBlockState(), 3);
            BlockPos rB = rBase.offset(4, 0, 0);
            level.setBlock(rB, ModBlocks.GOAULD_RINGS.get().defaultBlockState(), 3);
            BlockPos rPanel = rBase.offset(0, 0, 2);
            level.setBlock(rPanel, ModBlocks.RING_PANEL.get().defaultBlockState(), 3);
            boolean stylesOk = false;
            try (var s1 = SelfTest.class.getResourceAsStream("/assets/chevron/sounds/rings_ancient.ogg");
                 var s2 = SelfTest.class.getResourceAsStream("/assets/chevron/sounds/rings_goauld.ogg")) {
                stylesOk = s1 != null && s2 != null;
            }
            com.chevron.mod.block.entity.TransportRingsBlockEntity ringsA =
                    (com.chevron.mod.block.entity.TransportRingsBlockEntity) level.getBlockEntity(rBase);
            com.chevron.mod.block.entity.TransportRingsBlockEntity ringsB =
                    (com.chevron.mod.block.entity.TransportRingsBlockEntity) level.getBlockEntity(rB);
            boolean styles = ringsA != null && ringsB != null
                    && ringsA.style() == com.chevron.mod.block.TransportRingsBlock.RingStyle.ANCIENT
                    && ringsB.style() == com.chevron.mod.block.TransportRingsBlock.RingStyle.GOAULD
                    && com.chevron.mod.registry.ModSounds.RINGS_ANCIENT.get() != com.chevron.mod.registry.ModSounds.RINGS_GOAULD.get()
                    && ModBlocks.RING_PANEL.get().asItem() == ModItems.RING_PANEL.get()
                    && ModItems.RING_REMOTE.get() instanceof com.chevron.mod.item.RingRemoteItem;
            failed |= check(lines, "v24_ring_styles_assets", styles && stylesOk,
                    "Ring styles: A=" + (ringsA == null ? "none" : ringsA.style())
                            + ", B=" + (ringsB == null ? "none" : ringsB.style())
                            + ", separate sounds present=" + stylesOk + ", Ring Panel and Ring Remote present=" + styles + ".");

            // 7. Ring link limit and access list.
            boolean ringAccessOk = false;
            if (ringsA != null && ringsB != null) {
                BlockPos rC = rBase.offset(8, 0, 0);
                level.setBlock(rC, ModBlocks.TRANSPORT_RINGS.get().defaultBlockState(), 3);
                com.chevron.mod.ChevronConfig.RINGS_LINK_LIMIT.set(1);
                ringsA.setOwner("V24Tester");
                FakePlayer guest = fakePlayer(level, "00000000-0000-0000-0000-0000000000a5", "RingGuest");
                FakePlayer stranger = fakePlayer(level, "00000000-0000-0000-0000-0000000000a6", "RingStranger");
                boolean control = ringsA.canControl(player) && !ringsA.canControl(stranger);
                ringsA.addGuest("RingGuest");
                boolean guestUse = ringsA.canUse(guest) && !ringsA.canUse(stranger) && ringsA.canUse(player);
                ringsA.removeGuest("RingGuest");
                boolean publicAfter = ringsA.canUse(stranger);
                boolean linkOne = ringsA.linkTo(rB) && !ringsA.linkTo(rC) && ringsA.isLinkedTo(rB);
                ringsA.unlink(rB);
                boolean linkTwo = ringsA.linkTo(rC) && ringsA.isLinkedTo(rC);
                ringsA.unlink(rC);
                ringsA.linkTo(rB);
                ringAccessOk = control && guestUse && publicAfter && linkOne && linkTwo;
                failed |= check(lines, "v24_ring_access_link_limit", ringAccessOk,
                        "Owner control=" + control + ", guest allowed and stranger denied=" + guestUse
                                + ", public after guest removed=" + publicAfter + ", link limit 1 blocks second link="
                                + linkOne + ", unlink allows new link=" + linkTwo + ".");
            }

            // 8. Ring transport moves entities between the Ancient and Goa'uld rings.
            boolean ringMoveOk = false;
            if (ringsA != null && ringsB != null) {
                ringsA.getEnergyStorage().setEnergy(com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get());
                boolean started = ringsA.start();
                String linksBefore = ringsA.links().toString();
                net.minecraft.world.entity.item.ItemEntity cargo = new net.minecraft.world.entity.item.ItemEntity(
                        level, rBase.getX() + 0.5, rBase.getY() + 1.0, rBase.getZ() + 0.5,
                        new ItemStack(net.minecraft.world.item.Items.DIRT, 1));
                cargo.setNoPickUpDelay();
                level.addFreshEntity(cargo);
                for (int i = 0; i < com.chevron.mod.block.entity.TransportRingsBlockEntity.CHARGE_TICKS + 2; i++) {
                    com.chevron.mod.block.entity.TransportRingsBlockEntity.tick(level, rBase,
                            level.getBlockState(rBase), ringsA);
                }
                boolean ringsStillActive = ringsA.isActive();
                ringMoveOk = started && cargo.level() == level
                        && Math.abs(cargo.getX() - (rB.getX() + 0.5)) < 0.6
                        && Math.abs(cargo.getZ() - (rB.getZ() + 0.5)) < 0.6;
                failed |= check(lines, "v24_ring_transport", ringMoveOk,
                        "Ancient ring to Goa'uld ring: started=" + started + ", links=" + linksBefore
                                + ", activeAfter=" + ringsStillActive
                                + ", cargo at " + cargo.level().dimension().location()
                                + " x=" + String.format("%.1f", cargo.getX()) + " z=" + String.format("%.1f", cargo.getZ())
                                + " target=" + rB.toShortString() + ".");
                cargo.discard();
            }

            // 9. Optional glyph-address dialing mode and Ring Remote stored address.
            boolean glyphOk = false;
            if (ringsA != null && ringsB != null) {
                com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.set(true);
                ItemStack remote = new ItemStack(ModItems.RING_REMOTE.get());
                com.chevron.mod.item.RingRemoteItem.setStoredAddress(remote, ringsB.ringAddress());
                boolean stored = ringsB.ringAddress().equals(com.chevron.mod.item.RingRemoteItem.getStoredAddress(remote));
                boolean plainFails = !ringsA.start();
                boolean badFails = !ringsA.startWithAddress("ZZZ-ZZZ");
                boolean startsWithAddress = ringsA.startWithAddress(ringsB.ringAddress());
                net.minecraft.world.entity.item.ItemEntity cargo = new net.minecraft.world.entity.item.ItemEntity(
                        level, rBase.getX() + 0.5, rBase.getY() + 1.0, rBase.getZ() + 0.5,
                        new ItemStack(net.minecraft.world.item.Items.DIRT, 1));
                cargo.setNoPickUpDelay();
                level.addFreshEntity(cargo);
                for (int i = 0; i < com.chevron.mod.block.entity.TransportRingsBlockEntity.CHARGE_TICKS + 2; i++) {
                    com.chevron.mod.block.entity.TransportRingsBlockEntity.tick(level, rBase,
                            level.getBlockState(rBase), ringsA);
                }
                boolean moved = Math.abs(cargo.getX() - (rB.getX() + 0.5)) < 0.6;
                cargo.discard();
                glyphOk = stored && plainFails && badFails && startsWithAddress && moved;
                failed |= check(lines, "v24_ring_glyph_mode", glyphOk,
                        "Glyph mode: stored address=" + stored + ", plain use fails=" + plainFails
                                + ", bad address fails=" + badFails + ", good address starts=" + startsWithAddress
                                + ", entity moved=" + moved + ".");
            }

            // 10. Dimensional module allows a cross-dimension ring pair.
            boolean dimOk = false;
            if (ringsA != null && ringsB != null) {
                com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.set(false);
                BlockPos rD = rBase.offset(0, 0, 10);
                level.setBlock(rD, ModBlocks.TRANSPORT_RINGS.get().defaultBlockState(), 3);
                com.chevron.mod.block.entity.TransportRingsBlockEntity ringsD =
                        (com.chevron.mod.block.entity.TransportRingsBlockEntity) level.getBlockEntity(rD);
                BlockPos abydosRingPos = abydosPos.offset(24, 0, 24);
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        abydos.setBlock(abydosRingPos.offset(dx, 0, dz), Blocks.STONE.defaultBlockState(), 3);
                    }
                }
                abydos.setBlock(abydosRingPos, ModBlocks.ANCIENT_RINGS.get().defaultBlockState(), 3);
                abydos.setBlock(abydosRingPos.above(1), Blocks.AIR.defaultBlockState(), 3);
                abydos.setBlock(abydosRingPos.above(2), Blocks.AIR.defaultBlockState(), 3);
                com.chevron.mod.block.entity.TransportRingsBlockEntity ringsAbydos =
                        (com.chevron.mod.block.entity.TransportRingsBlockEntity) abydos.getBlockEntity(abydosRingPos);
                boolean noModuleRejected = ringsD != null && ringsAbydos != null
                        && !ringsD.linkAcrossDimensions(abydos, abydosRingPos);
                player.getInventory().clearContent();
                player.getInventory().selected = 0;
                if (ringsAbydos != null) {
                    player.getInventory().setItem(0, new ItemStack(ModItems.RING_DIMENSIONAL_MODULE.get()));
                    player.getInventory().getItem(0).useOn(new net.minecraft.world.item.context.UseOnContext(
                            abydos, player, InteractionHand.MAIN_HAND, player.getInventory().getItem(0),
                            new BlockHitResult(Vec3.atCenterOf(abydosRingPos), Direction.UP, abydosRingPos, false)));
                }
                if (ringsD != null) {
                    ringsD.setDimensionalModule(true);
                }
                boolean moduleInstalled = ringsAbydos != null && ringsAbydos.hasDimensionalModule();
                boolean linkedCross = ringsD != null && ringsAbydos != null
                        && ringsD.linkAcrossDimensions(abydos, abydosRingPos);
                boolean started = ringsD != null && ringsD.start();
                net.minecraft.world.entity.item.ItemEntity cargo = new net.minecraft.world.entity.item.ItemEntity(
                        level, rD.getX() + 0.5, rD.getY() + 1.0, rD.getZ() + 0.5,
                        new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT, 1));
                cargo.setNoPickUpDelay();
                level.addFreshEntity(cargo);
                for (int i = 0; i < com.chevron.mod.block.entity.TransportRingsBlockEntity.CHARGE_TICKS + 2; i++) {
                    com.chevron.mod.block.entity.TransportRingsBlockEntity.tick(level, rD,
                            level.getBlockState(rD), ringsD);
                }
                boolean moved = cargo.isRemoved() && cargo.getRemovalReason()
                        == net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION;
                dimOk = noModuleRejected && moduleInstalled && linkedCross && started && moved;
                failed |= check(lines, "v24_ring_dimensional_module", dimOk,
                        "Dimensional module: link without module rejected=" + noModuleRejected
                                + ", installed by item=" + moduleInstalled + ", cross-dimension link=" + linkedCross
                                + ", started=" + started + ", cargo changed dimension=" + moved + ".");
            }

            // 11. Supergate multiblock: configurable frame ring around the core with 9 chevrons.
            BlockPos sgPos = work.offset(70, 0, 0);
            level.setBlock(sgPos, ModBlocks.SUPERGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, Direction.NORTH), 3);
            GateSavedData.get(level).register(level.dimension(), sgPos);
            StargateBlockEntity supergate = (StargateBlockEntity) level.getBlockEntity(sgPos);
            supergate.installIris(2);
            supergate.setIrisOpenness(15);
            supergate.setShieldActive(false);
            player.getInventory().clearContent();
            boolean incompleteRejected = "message.chevron.supergate_incomplete".equals(
                    supergate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                            com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player));
            int frameBlocks = com.chevron.mod.gate.Supergate.buildFrame(level, sgPos, Direction.NORTH);
            boolean complete = com.chevron.mod.gate.Supergate.isComplete(level, sgPos);
            boolean frameShape = frameBlocks == com.chevron.mod.gate.Supergate.frameBlockCount()
                    && frameBlocks == 8 * com.chevron.mod.gate.Supergate.radius();
            boolean nineOnly = "message.chevron.supergate_nine_only".equals(
                    supergate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                            com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player));
            boolean sgBase = incompleteRejected && complete && frameShape && nineOnly;
            failed |= check(lines, "v24_supergate_multiblock", sgBase,
                    "Supergate core with radius " + com.chevron.mod.gate.Supergate.radius()
                            + ": incomplete frame rejected=" + incompleteRejected + ", frame blocks=" + frameBlocks
                            + " (expected " + com.chevron.mod.gate.Supergate.frameBlockCount() + "), complete=" + complete
                            + ", 7-symbol address rejected=" + nineOnly + ".");

            // 12. Supergate needs a ZPM, drains the configured cost and dials a 9-chevron address.
            ServerLevel destiny = server.getLevel(com.chevron.mod.gate.Destiny.DIMENSION);
            BlockPos destinyPos = com.chevron.mod.gate.Destiny.ensureGate(destiny);
            if (destiny.getBlockEntity(destinyPos) instanceof StargateBlockEntity destinyGate) {
                if (destinyGate.getState() != GateState.IDLE) {
                    destinyGate.close(true, false);
                }
                destinyGate.setShieldActive(false);
                destinyGate.installIris(2);
                destinyGate.setIrisOpenness(15);
            }
            boolean noZpmRejected = "message.chevron.supergate_zpm_required".equals(
                    supergate.startDial(com.chevron.mod.gate.GateAddresses.DESTINY,
                            com.chevron.mod.gate.GateAddresses.DESTINY.symbols(), player));
            ItemStack superZpm = new ItemStack(ModItems.ZPM.get());
            superZpm.setDamageValue(0);
            player.getInventory().setItem(0, superZpm);
            boolean zpmStart = noZpmRejected && supergate.startDial(com.chevron.mod.gate.GateAddresses.DESTINY,
                    com.chevron.mod.gate.GateAddresses.DESTINY.symbols(), player) == null;
            int superCharge = ZpmItem.getCharge(player.getInventory().getItem(0));
            boolean costPaid = superCharge == ZpmItem.MAX_CHARGE - com.chevron.mod.ChevronConfig.SUPERGATE_ZPM_COST.get();
            StargateBlockEntity destinyGate = (StargateBlockEntity) destiny.getBlockEntity(destinyPos);
            for (int i = 0; i < 600 && (supergate.getState() != GateState.ACTIVE
                    || destinyGate.getState() != GateState.ACTIVE); i++) {
                tickGateV24(level, sgPos, supergate);
                tickGateV24(destiny, destinyPos, destinyGate);
            }
            boolean open = supergate.getState() == GateState.ACTIVE && destinyGate.getState() == GateState.ACTIVE;
            boolean zpmOk = noZpmRejected && zpmStart && costPaid && open;
            failed |= check(lines, "v24_supergate_zpm_nine", zpmOk,
                    "Supergate 9-chevron ZPM dial: no ZPM rejected=" + noZpmRejected + ", dial started=" + zpmStart
                            + ", ZPM charge after=" + superCharge + " (expected "
                            + (ZpmItem.MAX_CHARGE - com.chevron.mod.ChevronConfig.SUPERGATE_ZPM_COST.get()) + "), open=" + open + ".");

            // 13. Supergate passes a ship through its larger horizon and closes slowly.
            com.chevron.mod.entity.ShipEntity superShip = ModEntities.SHIP.get().create(level);
            superShip.setKind(com.chevron.mod.entity.ShipKind.PUDDLE_JUMPER);
            superShip.setPos(sgPos.getX() + 3.5, sgPos.getY() + 1.0, sgPos.getZ() - 0.4);
            level.addFreshEntity(superShip);
            player.stopRiding();
            player.teleportTo(level, sgPos.getX() + 3.5, sgPos.getY() + 1.0, sgPos.getZ() - 0.4, 0.0F, 0.0F);
            mountV24(superShip, player);
            boolean superShipMoved = open && com.chevron.mod.gate.GateTravel.tryShipTravel(superShip, level);
            int shipsAtDestiny = destiny.getEntitiesOfClass(com.chevron.mod.entity.ShipEntity.class,
                    new AABB(destinyPos).inflate(24.0)).size();
            boolean shipArrived = superShip.isRemoved() && shipsAtDestiny > 0 && player.level() == destiny;
            player.stopRiding();
            supergate.close(true, true);
            boolean slowStarted = supergate.getState() == GateState.ACTIVE
                    && supergate.getSlowCloseTicks() > 0;
            int slowStartedTicks = supergate.getSlowCloseTicks();
            int slowTicks = com.chevron.mod.ChevronConfig.SUPERGATE_CLOSE_TICKS.get();
            for (int i = 0; i < slowTicks + 5 && supergate.getState() != GateState.IDLE; i++) {
                tickGateV24(level, sgPos, supergate);
            }
            boolean closedSlow = supergate.getState() == GateState.IDLE;
            boolean slowOk = superShipMoved && shipArrived && slowStarted && closedSlow;
            failed |= check(lines, "v24_supergate_ship_slow_close", slowOk,
                    "Supergate ship at side offset 3: moved=" + superShipMoved + ", arrived in Destiny=" + shipArrived
                            + ", close started slow=" + slowStarted + " with ticks=" + slowStartedTicks
                            + " (config " + slowTicks + "), closed after countdown=" + closedSlow + ".");
            if (destinyGate.getState() != GateState.IDLE) {
                destinyGate.close(true, false);
            }
            if (superShip.level() != level) {
                superShip.remove(net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            }
        } catch (Throwable error) {
            failed |= check(lines, "v24_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        } finally {
            com.chevron.mod.ChevronConfig.RINGS_LINK_LIMIT.set(oldLinkLimit);
            com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.set(oldGlyph);
            player.stopRiding();
            player.getInventory().clearContent();
        }
        return failed;
    }

    private static boolean runV25Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        try {
            // 1. World profiles: every world has its own dimension settings and own sky/fog pair.
            String[] biomes = {"abydos_desert", "chulak_highlands", "lantea_sea", "destiny_hull", "celestis_city",
                    "dakara_valley", "cimmeria_valley", "langara_highlands", "othala_highlands", "ignis_ash", "tempest_storm"};
            java.util.Set<String> skyFog = new java.util.HashSet<>();
            boolean biomeFiles = true;
            for (String biome : biomes) {
                String text = resourceText("/data/chevron/worldgen/biome/" + biome + ".json");
                if (text.isEmpty()) {
                    biomeFiles = false;
                    continue;
                }
                com.google.gson.JsonObject effects = JsonParser.parseString(text).getAsJsonObject().getAsJsonObject("effects");
                skyFog.add(effects.get("sky_color").getAsInt() + ":" + effects.get("fog_color").getAsInt());
            }
            java.util.Set<String> settings = new java.util.HashSet<>();
            for (String world : new String[]{"abydos", "chulak", "lantea", "destiny", "celestis", "dakara", "cimmeria", "langara", "othala"}) {
                String text = resourceText("/data/chevron/dimension/" + world + ".json");
                if (!text.isEmpty()) {
                    settings.add(JsonParser.parseString(text).getAsJsonObject().getAsJsonObject("generator").get("settings").getAsString());
                }
            }
            boolean newDimFiles = resourceText("/data/chevron/dimension/ignis.json").contains("chevron:ignis_ash")
                    && resourceText("/data/chevron/dimension/tempest.json").contains("chevron:tempest_storm")
                    && resourceText("/data/chevron/dimension_type/ignis.json").contains("\"ultrawarm\": true")
                    && resourceText("/data/chevron/dimension_type/tempest.json").contains("chevron") == false
                    && resourceText("/data/chevron/dimension_type/destiny.json").contains("minecraft:the_end");
            boolean profilesOk = biomeFiles && skyFog.size() == biomes.length && settings.size() >= 2 && newDimFiles;
            failed |= check(lines, "v25_world_profiles_sky_fog", profilesOk,
                    "Biomes with own sky/fog=" + skyFog.size() + "/" + biomes.length
                            + ", distinct dimension terrain settings=" + settings + ", new dimension/type files=" + newDimFiles + ".");

            // 2. Large landmark structures for worlds: pyramid, arena, Atlantis platform, corridors, Ori hall.
            BlockPos sw = base.offset(100, 0, 100);
            com.chevron.mod.world.WorldStructures.Site abydosSite = com.chevron.mod.world.WorldStructures.ensure(level, "abydos", sw.offset(0, 0, 30), Direction.SOUTH);
            BlockPos chulakPos = sw.offset(44, 0, 0);
            com.chevron.mod.world.WorldStructures.Site chulakSite = com.chevron.mod.world.WorldStructures.ensure(level, "chulak", chulakPos.offset(0, 0, 30), Direction.SOUTH);
            BlockPos lanteaPos = sw.offset(88, 0, 0);
            com.chevron.mod.world.WorldStructures.Site lanteaSite = com.chevron.mod.world.WorldStructures.ensure(level, "lantea", lanteaPos.offset(0, 0, 30), Direction.SOUTH);
            BlockPos destinyPos = sw.offset(132, 0, 0);
            com.chevron.mod.world.WorldStructures.Site destinySite = com.chevron.mod.world.WorldStructures.ensure(level, "destiny", destinyPos.offset(0, 0, 30), Direction.SOUTH);
            BlockPos celestisPos = sw.offset(176, 0, 0);
            com.chevron.mod.world.WorldStructures.Site celestisSite = com.chevron.mod.world.WorldStructures.ensure(level, "celestis", celestisPos.offset(0, 0, 30), Direction.SOUTH);
            boolean pyramid = level.getBlockState(abydosSite.center().offset(0, 14, 0)).is(Blocks.GOLD_BLOCK)
                    && level.getBlockState(abydosSite.center().offset(17, 22, 17)).is(Blocks.GOLD_BLOCK)
                    && level.getBlockState(abydosSite.chest()).is(Blocks.CHEST);
            boolean arena = level.getBlockState(chulakSite.center()).is(Blocks.GOLD_BLOCK)
                    && level.getBlockState(chulakSite.chest()).is(Blocks.CHEST)
                    && level.getBlockState(chulakSite.center().offset(12, 3, 0)).is(Blocks.DEEPSLATE_BRICKS);
            boolean atlantis = level.getBlockState(lanteaSite.center().offset(4, 2, 4)).is(ModBlocks.ATLANTIS_WALL.get())
                    && level.getBlockState(lanteaSite.center().offset(11, 7, 11)).is(ModBlocks.ATLANTIS_LIGHT.get())
                    && level.getBlockState(lanteaSite.chest()).is(Blocks.CHEST);
            boolean corridors = level.getBlockState(destinySite.center().offset(0, 0, 15)).is(ModBlocks.SHIP_HULL.get())
                    && level.getBlockState(destinySite.center().offset(0, 6, 0)).is(Blocks.DEEPSLATE_TILES)
                    && level.getBlockState(destinySite.chest()).is(Blocks.CHEST);
            boolean ori = level.getBlockState(celestisSite.center().offset(7, 13, 1)).is(Blocks.PURPUR_PILLAR)
                    && level.getBlockState(celestisSite.center().offset(7, 14, 1)).is(Blocks.END_ROD)
                    && level.getBlockState(celestisSite.chest()).is(Blocks.CHEST);
            boolean markers = level.getBlockState(abydosSite.center().below()).is(ModBlocks.ABYDOS_SANDSTONE.get())
                    && level.getBlockState(chulakSite.center().below()).is(Blocks.DEEPSLATE_BRICKS)
                    && level.getBlockState(lanteaSite.center().below()).is(ModBlocks.ATLANTIS_LIGHT.get())
                    && level.getBlockState(destinySite.center().below()).is(ModBlocks.SHIP_HULL.get())
                    && level.getBlockState(celestisSite.center().below()).is(Blocks.QUARTZ_BLOCK);
            boolean structuresOk = pyramid && arena && atlantis && corridors && ori && markers;
            failed |= check(lines, "v25_world_landmark_structures", structuresOk,
                    "Abydos pyramid/spires=" + pyramid + ", Chulak arena=" + arena + ", Atlantis platform=" + atlantis
                            + ", Destiny corridors=" + corridors + ", Celestis Ori hall=" + ori + ", markers=" + markers + ".");

            // 3. New worlds exist, have gates and addresses, and build their landmark structures.
            ServerLevel ignis = server.getLevel(com.chevron.mod.world.Ignis.DIMENSION);
            ServerLevel tempest = server.getLevel(com.chevron.mod.world.Tempest.DIMENSION);
            boolean newWorlds = ignis != null && tempest != null
                    && com.chevron.mod.gate.GateAddresses.ALL.contains(com.chevron.mod.gate.GateAddresses.IGNIS)
                    && com.chevron.mod.gate.GateAddresses.ALL.contains(com.chevron.mod.gate.GateAddresses.TEMPEST)
                    && com.chevron.mod.gate.GateAddresses.byId("ignis") != null 
                    && com.chevron.mod.gate.GateAddresses.byId("tempest") != null;
            BlockPos ignisGate = newWorlds ? com.chevron.mod.world.Ignis.ensureGate(ignis) : null;
            BlockPos tempestGate = newWorlds ? com.chevron.mod.world.Tempest.ensureGate(tempest) : null;
            BlockPos ignisBase = ignisGate == null ? null : com.chevron.mod.world.WorldStructures.baseFor(ignisGate);
            BlockPos tempestBase = tempestGate == null ? null : com.chevron.mod.world.WorldStructures.baseFor(tempestGate);
            boolean newStructures = newWorlds
                    && ignis.getBlockState(ignisGate).is(ModBlocks.STARGATE.get())
                    && tempest.getBlockState(tempestGate).is(ModBlocks.STARGATE.get())
                    && ignis.getBlockState(ignisBase.above(1)).is(ModBlocks.IGNIS_TREASURE.get())
                    && ignis.getBlockState(ignisBase.below()).is(Blocks.MAGMA_BLOCK)
                    && tempest.getBlockState(tempestBase.above(15)).is(Blocks.LIGHTNING_ROD)
                    && tempest.getBlockState(tempestBase.below()).is(Blocks.COPPER_BLOCK);
            failed |= check(lines, "v25_rule_worlds_gates", newWorlds && newStructures,
                    "Ignis/Tempest loaded=" + newWorlds + ", gates + forge treasure + observatory built=" + newStructures + ".");

            // 4. Tempest has one clear hazard: lightning on an exposed player.
            boolean hazardOk = false;
            if (newWorlds) {
                TestTeleportPlayer hazardPlayer = new TestTeleportPlayer(tempest,
                        new com.mojang.authlib.GameProfile(java.util.UUID.fromString("00000000-0000-0000-0000-0000000000a5"), "V25Hazard"));
                hazardPlayer.setPos(tempestBase.getX() + 2.0, tempestBase.getY() + 1.0, tempestBase.getZ() - 2.0);
                var record = com.chevron.mod.world.GalaxyRecordData.get(tempest);
                int before = record.hazardStrikes();
                net.minecraft.world.entity.LightningBolt bolt = com.chevron.mod.world.WorldRules.strikeHazard(tempest, hazardPlayer);
                hazardOk = bolt != null && record.hazardStrikes() == before + 1;
            }
            failed |= check(lines, "v25_tempest_hazard", hazardOk,
                    "Tempest lightning strike spawned and the hazard counter increased=" + hazardOk + ".");

            // 5. Ignis treasure: taking it gives a star shard, turns the world hostile and starts a raid.
            boolean ignisOk = false;
            if (newWorlds) {
                TestTeleportPlayer looter = new TestTeleportPlayer(ignis,
                        new com.mojang.authlib.GameProfile(java.util.UUID.fromString("00000000-0000-0000-0000-0000000000a6"), "V25Looter"));
                looter.setPos(ignisBase.getX() + 0.5, ignisBase.getY() + 1.0, ignisBase.getZ() + 0.5);
                looter.getInventory().clearContent();
                BlockPos treasurePos = ignisBase.above(1);
                boolean took = com.chevron.mod.block.IgnisTreasureBlock.take(ignis, looter, treasurePos);
                int jaffa = ignis.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class,
                        new AABB(ignisBase).inflate(16.0)).size();
                var record = com.chevron.mod.world.GalaxyRecordData.get(ignis);
                ignisOk = took && ignis.getBlockState(treasurePos).isAir()
                        && looter.getInventory().contains(new ItemStack(ModItems.STAR_SHARD.get()))
                        && record.isIgnisHostile() && record.treasuresTaken(looter) >= 1
                        && record.lordsAngered(looter) >= 1 && jaffa >= 1;
            }
            failed |= check(lines, "v25_ignis_treasure_hostile", ignisOk,
                    "Ignis treasure taken, star shard given, world hostile, record updated and raid spawned=" + ignisOk + ".");

            // Environment for life checks.
            BlockPos env = base.offset(0, 0, 150);
            for (int dx = -24; dx <= 24; dx++) {
                for (int dz = -8; dz <= 44; dz++) {
                    level.setBlock(env.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 2);
                    for (int dy = 0; dy <= 8; dy++) {
                        level.setBlock(env.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }

            // 6. Passive feedable wildlife for desert worlds.
            com.chevron.mod.entity.PackBeastEntity beast = ModEntities.PACK_BEAST.get().create(level);
            com.chevron.mod.entity.SandLizardEntity lizard = ModEntities.SAND_LIZARD.get().create(level);
            boolean wildlifeOk = false;
            if (beast != null && lizard != null) {
                beast.setPos(env.getX() - 2.5, env.getY(), env.getZ() + 2.5);
                lizard.setPos(env.getX() + 1.5, env.getY(), env.getZ() + 2.5);
                level.addFreshEntity(beast);
                level.addFreshEntity(lizard);
                TestTeleportPlayer feeder = new TestTeleportPlayer(level,
                        new com.mojang.authlib.GameProfile(java.util.UUID.fromString("00000000-0000-0000-0000-0000000000a7"), "V25Feeder"));
                feeder.setPos(env.getX() + 0.5, env.getY(), env.getZ() + 4.5);
                feeder.getAbilities().instabuild = false;
                ItemStack wheat = new ItemStack(net.minecraft.world.item.Items.WHEAT, 4);
                beast.setHealth(beast.getMaxHealth() - 4.0F);
                lizard.setHealth(lizard.getMaxHealth() - 2.0F);
                boolean beastFed = beast.feed(feeder, wheat);
                boolean lizardFed = lizard.feed(feeder, wheat);
                String abydosBiome = resourceText("/data/chevron/worldgen/biome/abydos_desert.json");
                boolean spawns = abydosBiome.contains("chevron:pack_beast") && abydosBiome.contains("chevron:sand_lizard");
                boolean fedOnce = beast.fedCount() == 1 && lizard.fedCount() == 1;
                boolean foodEaten = wheat.getCount() == 2;
                boolean healed = beast.getHealth() == beast.getMaxHealth() && lizard.getHealth() == lizard.getMaxHealth();
                boolean calm = beast.getType().getCategory() == MobCategory.CREATURE
                        && lizard.getType().getCategory() == MobCategory.CREATURE
                        && beast.getTarget() == null && lizard.getTarget() == null;
                wildlifeOk = beastFed && lizardFed && fedOnce && foodEaten && healed && spawns && calm;
                failed |= check(lines, "v25_wildlife_passive_feed", wildlifeOk,
                        "Pack beast and sand lizard fed=" + (beastFed && lizardFed) + ", fedCount=" + fedOnce
                                + ", food eaten=" + foodEaten + " (count " + wheat.getCount() + ")"
                                + ", healed=" + healed + " (beast " + beast.getHealth() + "/" + beast.getMaxHealth()
                                + ", lizard " + lizard.getHealth() + "/" + lizard.getMaxHealth() + ")"
                                + ", desert spawns=" + spawns + ", passive=" + calm + ".");
            } else {
                failed |= check(lines, "v25_wildlife_passive_feed", false, "Wildlife entities could not be created.");
            }

            // 7. Arena boss: three phases with adds.
            com.chevron.mod.entity.ArenaBossEntity arenaBoss = ModEntities.ARENA_BOSS.get().create(level);
            boolean bossOk = false;
            if (arenaBoss != null) {
                BlockPos bossPos = env.offset(10, 0, 20);
                arenaBoss.setPos(bossPos.getX() + 0.5, bossPos.getY(), bossPos.getZ() + 0.5);
                level.addFreshEntity(arenaBoss);
                AABB bossBox = arenaBoss.getBoundingBox().inflate(16.0);
                arenaBoss.setHealth(arenaBoss.getMaxHealth() * 0.6F);
                arenaBoss.tick();
                int jaffa2 = level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class, bossBox).size();
                boolean phase2 = arenaBoss.phase() == 2 && jaffa2 >= 2;
                arenaBoss.setHealth(arenaBoss.getMaxHealth() * 0.2F);
                arenaBoss.tick();
                int jaffa3 = level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class, bossBox).size();
                boolean phase3 = arenaBoss.phase() == 3 && jaffa3 >= jaffa2 + 3;
                bossOk = phase2 && phase3;
                failed |= check(lines, "v25_arena_boss_phases_adds", bossOk,
                        "Arena Champion phase 2 adds=" + jaffa2 + ", phase 3 adds=" + jaffa3
                                + ", phases 2 and 3 reached=" + bossOk + ".");
                arenaBoss.discard();
            } else {
                failed |= check(lines, "v25_arena_boss_phases_adds", false, "Arena Champion entity could not be created.");
            }

            // 8. Unique landmark boss: Pyramid Warden enrages in a second phase and calls adds.
            com.chevron.mod.entity.PyramidWardenEntity warden = ModEntities.PYRAMID_WARDEN.get().create(level);
            boolean wardenOk = false;
            if (warden != null) {
                BlockPos wardenPos = env.offset(-12, 0, 24);
                warden.setPos(wardenPos.getX() + 0.5, wardenPos.getY(), wardenPos.getZ() + 0.5);
                level.addFreshEntity(warden);
                AABB wardenBox = warden.getBoundingBox().inflate(10.0);
                int before = level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class, wardenBox).size();
                warden.setHealth(warden.getMaxHealth() * 0.4F);
                warden.tick();
                int after = level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class, wardenBox).size();
                wardenOk = warden.phase() == 1 && after >= before + 2;
                warden.discard();
            }
            failed |= check(lines, "v25_landmark_boss_warden", wardenOk,
                    "Pyramid Warden entered phase 1 and called two Jaffa adds=" + wardenOk + ".");

            // 9. Gate-keeper and traveler professions with Stargate trades, placed at structures.
            boolean keeperPlaced = false;
            boolean travelerPlaced = false;
            for (net.minecraft.world.entity.npc.Villager v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,
                    new AABB(lanteaSite.center()).inflate(6.0))) {
                if (v.getVillagerData().getProfession() == com.chevron.mod.registry.ModVillagers.GATE_KEEPER.get()) {
                    keeperPlaced = true;
                }
            }
            for (net.minecraft.world.entity.npc.Villager v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,
                    new AABB(chulakSite.center()).inflate(6.0))) {
                if (v.getVillagerData().getProfession() == com.chevron.mod.registry.ModVillagers.TRAVELER.get()) {
                    travelerPlaced = true;
                }
            }
            boolean tradesOk = com.chevron.mod.registry.ModVillagers.GATE_KEEPER.get().name().equals("chevron:gate_keeper")
                    && com.chevron.mod.registry.ModVillagers.TRAVELER.get().name().equals("chevron:traveler")
                    && resourceText("/assets/chevron/lang/en_us.json").contains("message.chevron.traveler_hint");
            boolean npcOk = keeperPlaced && travelerPlaced && tradesOk;
            failed |= check(lines, "v25_npcs_and_trades", npcOk,
                    "Gate-keeper placed at Lantea=" + keeperPlaced + ", traveler placed at Chulak=" + travelerPlaced
                            + ", both professions and Stargate trades registered=" + tradesOk + ".");

            // 10. Galaxy record tracks actions, drives raids and saves/loads.
            TestTeleportPlayer chronicler = new TestTeleportPlayer(level,
                    new com.mojang.authlib.GameProfile(java.util.UUID.fromString("00000000-0000-0000-0000-0000000000a8"), "V25Chronicler"));
            chronicler.setPos(env.getX() + 0.5, env.getY(), env.getZ() + 8.5);
            var record = com.chevron.mod.world.GalaxyRecordData.get(level);
            com.chevron.mod.world.WorldRules.onGateUsed(chronicler, level);
            record.recordTreasure(chronicler, "test_relic");
            com.chevron.mod.world.WorldRules.angerLord(level, chronicler, "lord_one");
            int jaffaBefore = level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class,
                    new AABB(chronicler.blockPosition()).inflate(24.0)).size();
            int raidsBefore = record.raids();
            int spawned = record.raid(level, chronicler);
            int jaffaAfter = level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class,
                    new AABB(chronicler.blockPosition()).inflate(24.0)).size();
            String summary = record.summary(chronicler);
            CompoundTag savedTag = record.save(new CompoundTag(), server.registryAccess());
            com.chevron.mod.world.GalaxyRecordData reloaded = com.chevron.mod.world.GalaxyRecordData.load(savedTag, server.registryAccess());
            var reloadedEntry = reloaded.entryIfPresent(chronicler.getUUID());
            boolean recordOk = record.gatesUsed(chronicler) == 1 && record.treasuresTaken(chronicler) == 1
                    && record.lordsAngered(chronicler) == 1 && spawned > 0 && jaffaAfter > jaffaBefore
                    && record.raids() == raidsBefore + 1
                    && summary.contains("Gates used: 1") && summary.contains("Treasures taken: 1")
                    && summary.contains("System Lords angered: 1") && summary.contains("Raids")
                    && reloadedEntry != null && reloadedEntry.gatesUsed == 1 && reloadedEntry.treasuresTaken == 1
                    && reloadedEntry.lordsAngered == 1 && reloaded.raids() >= record.raids();
            failed |= check(lines, "v25_galaxy_record_raids", recordOk,
                    "Galaxy record gates/treasures/lords=" + record.gatesUsed(chronicler) + "/"
                            + record.treasuresTaken(chronicler) + "/" + record.lordsAngered(chronicler)
                            + ", raid spawned=" + spawned + ", Jaffa before/after=" + jaffaBefore + "/" + jaffaAfter
                            + ", summary and save/load verified=" + recordOk + ".");

            // 11. Galaxy record book item and readable screen resources.
            boolean bookOk = ModItems.GALAXY_RECORD.get() instanceof com.chevron.mod.item.GalaxyRecordItem
                    && resourceText("/assets/chevron/lang/en_us.json").contains("screen.chevron.galaxy_record")
                    && summary.contains("Ignis hostile") && summary.contains("Tempest lightning")
                    && com.chevron.mod.world.GalaxyRecordData.get(level) != null;
            failed |= check(lines, "v25_galaxy_record_book", bookOk,
                    "Galaxy record book item, screen language key and readable summary are present=" + bookOk + ".");
        } catch (Throwable error) {
            failed |= check(lines, "v25_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        return failed;
    }


    private static boolean runV27Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        try {
            BlockPos turretPos = base.offset(8, 0, 8);
            BlockPos targetPos = turretPos.east(3);
            level.setBlock(turretPos.above(), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(turretPos, ModBlocks.DEFENCE_TURRET.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.DefenceTurretBlock.FACING, Direction.WEST), 3);
            com.chevron.mod.block.entity.DefenceTurretBlockEntity turret =
                    (com.chevron.mod.block.entity.DefenceTurretBlockEntity) level.getBlockEntity(turretPos);
            boolean registered = turret != null
                    && ModItems.DEFENCE_TURRET.get() instanceof net.minecraft.world.item.BlockItem
                    && com.chevron.mod.block.entity.DefenceTurretBlockEntity.CAPACITY == 32000
                    && com.chevron.mod.block.entity.DefenceTurretBlockEntity.SHOT_COST == 200;
            failed |= check(lines, "v27_turret_registered_energy", registered,
                    "Defence turret block, item and FE buffer registered=" + registered
                            + ", capacity=32000, shot cost=200.");

            net.minecraft.world.entity.monster.Zombie zombie = EntityType.ZOMBIE.create(level);
            boolean fired = false;
            boolean cooldownOk = false;
            boolean noPowerOk = false;
            float healthAfter = 20.0F;
            if (turret != null && zombie != null) {
                zombie.setPos(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5);
                zombie.setNoAi(true);
                zombie.setNoGravity(true);
                zombie.setPersistenceRequired();
                zombie.setHealth(20.0F);
                level.addFreshEntity(zombie);
                turret.setEnergy(1000);
                com.chevron.mod.block.entity.DefenceTurretBlockEntity.tick(level, turretPos,
                        level.getBlockState(turretPos), turret);
                healthAfter = zombie.getHealth();
                int shotEnergy = turret.energyStored();
                boolean lit = level.getBlockState(turretPos)
                        .getValue(com.chevron.mod.block.DefenceTurretBlock.LIT);
                fired = healthAfter == 14.0F && turret.energyStored() == 800 && turret.shotsFired() == 1 && lit;
                com.chevron.mod.block.entity.DefenceTurretBlockEntity.tick(level, turretPos,
                        level.getBlockState(turretPos), turret);
                cooldownOk = zombie.getHealth() == healthAfter && turret.shotsFired() == 1
                        && turret.energyStored() == 800;
                turret.setEnergy(0);
                float before = zombie.getHealth();
                boolean firedWithoutPower = com.chevron.mod.block.entity.DefenceTurretBlockEntity.fire(level, turretPos, turret);
                noPowerOk = !firedWithoutPower && zombie.getHealth() == before && turret.energyStored() == 0;
            }
            failed |= check(lines, "v27_turret_fires_and_cools_down",
                    registered && fired && cooldownOk,
                    "Turret with 1000 FE shot a zombie at 3 blocks: health 20 -> " + healthAfter
                            + ", FE 1000 -> 800 (shot spent 200)"
                            + ", cooldown held the next tick=" + cooldownOk + ".");
            failed |= check(lines, "v27_turret_needs_power", noPowerOk,
                    "Turret with 0 FE did not fire and spent no energy=" + noPowerOk + ".");

            boolean pullOk = false;
            if (turret != null && zombie != null) {
                zombie.discard();
                BlockPos sourcePos = turretPos.west();
                level.setBlock(sourcePos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                        .setValue(ReactorControllerBlock.FACING, Direction.NORTH), 3);
                if (level.getBlockEntity(sourcePos) instanceof ReactorControllerBlockEntity source) {
                    turret.setEnergy(0);
                    source.getEnergyStorage().setEnergy(0);
                    source.getEnergyStorage().addEnergy(600);
                    com.chevron.mod.block.entity.DefenceTurretBlockEntity.tick(level, turretPos,
                            level.getBlockState(turretPos), turret);
                    pullOk = turret.energyStored() == 400 && source.getEnergyStorage().getEnergyStored() == 200;
                }
            }
            failed |= check(lines, "v27_turret_pulls_fe_from_neighbour", pullOk,
                    "Turret pulled 400 FE in one tick from an adjacent source holding 600 FE, capped by the source transfer rate=" + pullOk + ".");

            BlockPos decorPos = base.offset(8, 0, 12);
            for (int i = 0; i < 3; i++) {
                level.setBlock(decorPos.offset(i, 1, 0), Blocks.AIR.defaultBlockState(), 3);
            }
            level.setBlock(decorPos, ModBlocks.LANTEAN_PILLAR.get().defaultBlockState(), 3);
            level.setBlock(decorPos.east(), ModBlocks.LANTEAN_GLASS.get().defaultBlockState(), 3);
            level.setBlock(decorPos.east(2), ModBlocks.LANTEAN_TILE.get().defaultBlockState(), 3);
            boolean decorRegistry = level.getBlockState(decorPos).is(ModBlocks.LANTEAN_PILLAR.get())
                    && level.getBlockState(decorPos.east()).is(ModBlocks.LANTEAN_GLASS.get())
                    && level.getBlockState(decorPos.east(2)).is(ModBlocks.LANTEAN_TILE.get())
                    && ModBlocks.LANTEAN_PILLAR.get() instanceof net.minecraft.world.level.block.RotatedPillarBlock
                    && ModItems.LANTEAN_PILLAR.get() != null && ModItems.LANTEAN_GLASS.get() != null
                    && ModItems.LANTEAN_TILE.get() != null;
            String pillarRecipe = resourceText("/data/chevron/recipe/lantean_pillar.json");
            String glassRecipe = resourceText("/data/chevron/recipe/lantean_glass.json");
            String tileRecipe = resourceText("/data/chevron/recipe/lantean_tile.json");
            String turretRecipe = resourceText("/data/chevron/recipe/defence_turret.json");
            String lang = resourceText("/assets/chevron/lang/en_us.json");
            boolean resources = pillarRecipe.contains("chevron:lantean_pillar")
                    && glassRecipe.contains("chevron:lantean_glass")
                    && tileRecipe.contains("chevron:lantean_tile")
                    && turretRecipe.contains("chevron:defence_turret")
                    && lang.contains("Lantean Pillar") && lang.contains("Lantean Glass Panel")
                    && lang.contains("Lantean Floor Tile") && lang.contains("Defence Turret");
            failed |= check(lines, "v27_lantean_decor_registry", decorRegistry,
                    "Lantean pillar, glass and tile blocks and items registered and placed=" + decorRegistry + ".");
            failed |= check(lines, "v27_v27_recipes_and_lang", resources,
                    "Recipes for the turret and three Lantean blocks plus language keys present=" + resources + ".");
        } catch (Throwable error) {
            failed |= check(lines, "v27_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        return failed;
    }

    private static boolean runV26Checks(List<String> lines, ServerLevel level, MinecraftServer server, BlockPos base) {
        boolean failed = false;
        try {
            // 1. Gene trait: rolled once per player, scanner reads it, it survives respawn.
            FakePlayer fresh = fakePlayer(level, "00000000-0000-0000-0000-0000000000b1", "V26Fresh");
            com.chevron.mod.endgame.GeneTrait.resetForTests(fresh);
            boolean rolledBefore = com.chevron.mod.endgame.GeneTrait.rolled(fresh);
            com.chevron.mod.endgame.GeneTrait.ensureRolled(fresh);
            boolean rolledAfter = com.chevron.mod.endgame.GeneTrait.rolled(fresh);
            boolean carrierFirst = com.chevron.mod.endgame.GeneTrait.isCarrier(fresh);
            com.chevron.mod.endgame.GeneTrait.ensureRolled(fresh);
            boolean carrierSecond = com.chevron.mod.endgame.GeneTrait.isCarrier(fresh);
            String scan = com.chevron.mod.endgame.GeneTrait.scan(fresh);
            FakePlayer clone = fakePlayer(level, "00000000-0000-0000-0000-0000000000b2", "V26Clone");
            com.chevron.mod.endgame.GeneTrait.copy(fresh, clone);
            boolean respawnOk = com.chevron.mod.endgame.GeneTrait.rolled(clone)
                    && com.chevron.mod.endgame.GeneTrait.isCarrier(clone) == carrierFirst;
            boolean geneOk = !rolledBefore && rolledAfter && carrierFirst == carrierSecond
                    && scan.startsWith("Gene scan: V26Fresh - ") && respawnOk
                    && ModItems.GENE_SCANNER.get() instanceof com.chevron.mod.item.GeneScannerItem;
            failed |= check(lines, "v26_gene_trait_roll_scanner_respawn", geneOk,
                    "Gene rolled once=" + (!rolledBefore && rolledAfter) + ", carrier stable=" + (carrierFirst == carrierSecond)
                            + ", scan='" + scan + "', respawn copy=" + respawnOk + ".");

            // 2. Temporary gene therapy: lets a non-carrier pass gene locks, then wears off after 2:00.
            FakePlayer nonCarrier = fakePlayer(level, "00000000-0000-0000-0000-0000000000b3", "V26Therapy");
            com.chevron.mod.endgame.GeneTrait.setForTests(nonCarrier, true, false);
            boolean lockedBefore = !com.chevron.mod.endgame.GeneTrait.canUseGeneLocked(nonCarrier);
            boolean applied = com.chevron.mod.endgame.GeneTrait.applyTherapy(nonCarrier);
            int therapyTicks = com.chevron.mod.endgame.GeneTrait.therapyTicks(nonCarrier);
            boolean openDuring = com.chevron.mod.endgame.GeneTrait.canUseGeneLocked(nonCarrier);
            com.chevron.mod.endgame.GeneTrait.setTherapyTicksForTests(nonCarrier, 1);
            com.chevron.mod.endgame.GeneTrait.tickTherapy(nonCarrier);
            boolean lockedAfter = !com.chevron.mod.endgame.GeneTrait.canUseGeneLocked(nonCarrier)
                    && com.chevron.mod.endgame.GeneTrait.therapyTicks(nonCarrier) == 0;
            String therapyLang = resourceText("/assets/chevron/lang/en_us.json");
            boolean tooltipOk = therapyLang.contains("Grants gene access for %s. Then it wears off.")
                    && com.chevron.mod.endgame.GeneTrait.THERAPY_TICKS == 2400
                    && ModItems.GENE_THERAPY.get() instanceof com.chevron.mod.item.GeneTherapyItem;
            boolean therapyOk = lockedBefore && applied && therapyTicks == 2400 && openDuring && lockedAfter && tooltipOk;
            failed |= check(lines, "v26_gene_therapy", therapyOk,
                    "Non-carrier locked before=" + lockedBefore + ", therapy applied=" + applied
                            + ", ticks=" + therapyTicks + " (expected 2400), open during=" + openDuring
                            + ", wears off=" + lockedAfter + ", tooltip and item=" + tooltipOk + ".");

            // 3. Outpost control chair: own power supply, gene carrier only, dials by itself.
            BlockPos testGate = com.chevron.mod.gate.Abydos.ensureGate(level);
            StargateBlockEntity gate = level.getBlockEntity(testGate) instanceof StargateBlockEntity g ? g : null;
            BlockPos outpost = com.chevron.mod.world.EndgameStructures.outpostBaseFor(testGate);
            com.chevron.mod.world.EndgameStructures.ensureOutpost(level, testGate, Direction.SOUTH);
            boolean outpostBlocks = level.getBlockState(outpost).is(ModBlocks.CONTROL_CHAIR.get());
            boolean chairOk = false;
            String chairDetail = "no gate or chair";
            if (gate != null) {
                closeIfOpen(gate);
                gate.setGateEnergy(100000);
                if (level.getBlockEntity(outpost) instanceof com.chevron.mod.block.entity.ControlChairBlockEntity chair) {
                    chair.setEnergy(com.chevron.mod.block.entity.ControlChairBlockEntity.CAPACITY);
                    FakePlayer noGene = fakePlayer(level, "00000000-0000-0000-0000-0000000000b4", "V26NoGene");
                    com.chevron.mod.endgame.GeneTrait.setForTests(noGene, true, false);
                    boolean blocked = !com.chevron.mod.block.entity.ControlChairBlockEntity.useChair(level, outpost, noGene)
                            && chair.energy() == com.chevron.mod.block.entity.ControlChairBlockEntity.CAPACITY;
                    FakePlayer carrier = fakePlayer(level, "00000000-0000-0000-0000-0000000000b5", "V26Carrier");
                    com.chevron.mod.endgame.GeneTrait.setForTests(carrier, true, true);
                    boolean dialled = com.chevron.mod.block.entity.ControlChairBlockEntity.useChair(level, outpost, carrier);
                    boolean started = dialled && gate.getState() == GateState.DIALING;
                    boolean spentOwnPower = chair.energy() == com.chevron.mod.block.entity.ControlChairBlockEntity.CAPACITY
                            - com.chevron.mod.block.entity.ControlChairBlockEntity.DIAL_COST;
                    boolean ownPower = com.chevron.mod.block.entity.ControlChairBlockEntity.RECHARGE > 0
                            && com.chevron.mod.block.entity.ControlChairBlockEntity.CAPACITY > 0;
                    chairOk = outpostBlocks && blocked && started && spentOwnPower && ownPower
                            && com.chevron.mod.gate.GateSavedData.get(level).isDiscovered("ancient_outpost");
                    chairDetail = "outpost=" + outpostBlocks + ", non-carrier blocked=" + blocked + ", carrier dial=" + started
                            + ", chair energy left=" + chair.energy() + ", own power=" + ownPower;
                    closeIfOpen(gate);
                }
            }
            failed |= check(lines, "v26_outpost_control_chair", chairOk, chairDetail + ".");

            // 4. Dormant ship: only a gene carrier can wake it. It is a normal ship after waking.
            com.chevron.mod.entity.ShipEntity ship = ModEntities.DORMANT_SHIP.get().create(level);
            boolean shipOk = false;
            if (ship != null) {
                BlockPos shipPos = outpost.offset(6, 8, 0);
                ship.setKind(com.chevron.mod.entity.ShipKind.ALKESH);
                ship.setDormant(true);
                ship.setPos(shipPos.getX() + 0.5, shipPos.getY(), shipPos.getZ() + 0.5);
                level.addFreshEntity(ship);
                FakePlayer noGene = fakePlayer(level, "00000000-0000-0000-0000-0000000000b6", "V26ShipNoGene");
                com.chevron.mod.endgame.GeneTrait.setForTests(noGene, true, false);
                ship.interact(noGene, net.minecraft.world.InteractionHand.MAIN_HAND);
                boolean stayedDormant = ship.isDormant();
                FakePlayer carrier = fakePlayer(level, "00000000-0000-0000-0000-0000000000b7", "V26ShipCarrier");
                com.chevron.mod.endgame.GeneTrait.setForTests(carrier, true, true);
                ship.interact(carrier, net.minecraft.world.InteractionHand.MAIN_HAND);
                boolean woken = !ship.isDormant();
                shipOk = ship instanceof com.chevron.mod.entity.ShipEntity && stayedDormant && woken
                        && com.chevron.mod.gate.GateSavedData.get(level).isDiscovered("dormant_ship");
                ship.discard();
            }
            failed |= check(lines, "v26_dormant_ship_gene", shipOk,
                    "Dormant ship blocked non-carrier, woken by carrier, saved as a gate-travelling ship=" + shipOk + ".");

            // 5. Both gene-locked sites are readable in the Address Book once found.
            com.chevron.mod.gate.GateSavedData saved = com.chevron.mod.gate.GateSavedData.get(level);
            saved.discover("ancient_outpost");
            saved.discover("dormant_ship");
            String csv = saved.discoveryCsv();
            boolean bookOk = csv.contains("ancient_outpost|") && csv.contains("Ancient Outpost")
                    && csv.contains("dormant_ship|") && csv.contains("Dormant Ship Dock")
                    && com.chevron.mod.gate.GateAddresses.byId("ancient_outpost") != null
                    && com.chevron.mod.gate.GateAddresses.byId("dormant_ship") != null;
            failed |= check(lines, "v26_gene_sites_address_book", bookOk,
                    "Address Book lists Ancient Outpost and Dormant Ship Dock after discovery=" + bookOk + ".");

            // 6. Address hunt: three fragments in three worlds combine into one hidden address.
            FakePlayer hunter = fakePlayer(level, "00000000-0000-0000-0000-0000000000b8", "V26Hunter");
            com.chevron.mod.endgame.AddressHunt.resetForTests(hunter);
            boolean f1 = com.chevron.mod.endgame.AddressHunt.addFragment(hunter, 0);
            boolean combineEarly = !com.chevron.mod.endgame.AddressHunt.combine(hunter);
            com.chevron.mod.endgame.AddressHunt.addFragment(hunter, 1);
            com.chevron.mod.endgame.AddressHunt.addFragment(hunter, 2);
            int progress = Integer.bitCount(com.chevron.mod.endgame.AddressHunt.fragments(hunter));
            boolean learned = com.chevron.mod.endgame.AddressHunt.combine(hunter);
            boolean savedDiscovered = saved.isDiscovered("expedition")
                    && saved.discoveryCsv().contains("Lost Expedition Site");
            boolean huntOk = f1 && combineEarly && progress == 3 && learned
                    && com.chevron.mod.endgame.AddressHunt.hasHidden(hunter) && savedDiscovered
                    && com.chevron.mod.gate.GateAddresses.byId("expedition") != null;
            failed |= check(lines, "v26_address_hunt_fragments_combine", huntOk,
                    "Fragments progress=" + progress + "/3, early combine blocked=" + combineEarly
                            + ", hidden address learned=" + learned + ", Address Book entry=" + savedDiscovered + ".");

            // 7. Hunt sources: Abydos and Lantea landmark chests, and the Chulak Arena Champion drop.
            boolean lootSources = resourceText("/data/chevron/loot_table/chests/landmark_abydos.json").contains("address_fragment_one")
                    && resourceText("/data/chevron/loot_table/chests/landmark_lantea.json").contains("address_fragment_two");
            boolean bossDrop = false;
            com.chevron.mod.entity.ArenaBossEntity arenaBoss = ModEntities.ARENA_BOSS.get().create(level);
            if (arenaBoss != null) {
                BlockPos bossPos = outpost.offset(20, 8, 0);
                arenaBoss.setPos(bossPos.getX() + 0.5, bossPos.getY(), bossPos.getZ() + 0.5);
                level.addFreshEntity(arenaBoss);
                arenaBoss.die(level.damageSources().generic());
                bossDrop = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        new AABB(bossPos).inflate(4.0), item -> item.getItem().is(ModItems.ADDRESS_FRAGMENT_THREE.get()))
                        .size() >= 1;
            }
            failed |= check(lines, "v26_address_hunt_loot_sources", lootSources && bossDrop,
                    "Abydos and Lantea landmark loot tables hold fragments=" + lootSources
                            + ", Arena Champion drops Chulak fragment=" + bossDrop + ".");

            // 8. Expedition world site: reached by gate, three wave beacons, rest point, cache and two reward rooms.
            ServerLevel exp = server.getLevel(com.chevron.mod.world.Expedition.DIMENSION);
            boolean siteOk = false;
            BlockPos expGate = null;
            if (exp != null) {
                expGate = com.chevron.mod.world.Expedition.ensureGate(exp);
                com.chevron.mod.gate.GateSavedData.get(exp).register(exp.dimension(), expGate);
                boolean bGate = exp.getBlockState(expGate).is(ModBlocks.STARGATE.get());
                boolean b1 = exp.getBlockState(com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 1)).is(ModBlocks.EXPEDITION_BEACON_ONE.get());
                boolean b2 = exp.getBlockState(com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 2)).is(ModBlocks.EXPEDITION_BEACON_TWO.get());
                boolean b3 = exp.getBlockState(com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 3)).is(ModBlocks.EXPEDITION_BEACON_THREE.get());
                boolean bRest = exp.getBlockState(com.chevron.mod.world.Expedition.restPos(expGate)).is(ModBlocks.EXPEDITION_REST.get());
                boolean bChest = exp.getBlockState(com.chevron.mod.world.Expedition.chestPos(expGate, 0)).is(net.minecraft.world.level.block.Blocks.CHEST);
                boolean bDeep = exp.getBlockState(com.chevron.mod.world.Expedition.deepestPos(expGate)).is(ModBlocks.EXPEDITION_CACHE.get());
                siteOk = bGate
                        && exp.getBlockState(com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 1)).is(ModBlocks.EXPEDITION_BEACON_ONE.get())
                        && b1 && b2 && b3 && bRest && bChest && bDeep;
            }
            failed |= check(lines, "v26_expedition_site", siteOk,
                    "Expedition dimension loads and builds gate, three beacons, rest point, reward chest and deepest cache=" + siteOk + ".");

            // 9. Three waves, each with enemies, and a rest point between waves.
            boolean wavesOk = false;
            String waveDetail = "no expedition level";
            if (exp != null && expGate != null) {
                FakePlayer runner = fakePlayer(exp, "00000000-0000-0000-0000-0000000000b9", "V26Runner");
                com.chevron.mod.endgame.ExpeditionRun.resetForTests(runner);
                boolean restBefore = !com.chevron.mod.endgame.ExpeditionRun.rest(runner);
                BlockPos b1 = com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 1);
                AABB waveBox = new AABB(b1).inflate(24.0, 12.0, 24.0);
                int before = exp.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, waveBox).size();
                boolean wave1 = com.chevron.mod.endgame.ExpeditionRun.startWave(exp, runner, 1, b1);
                int spawned1 = exp.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, waveBox).size() - before;
                boolean locked3 = !com.chevron.mod.endgame.ExpeditionRun.startWave(exp, runner, 3, b1);
                for (net.minecraft.world.entity.monster.Zombie zombie : exp.getEntitiesOfClass(
                        net.minecraft.world.entity.monster.Zombie.class, waveBox)) {
                    zombie.discard();
                }
                com.chevron.mod.endgame.ExpeditionRun.tick(runner);
                boolean done1 = com.chevron.mod.endgame.ExpeditionRun.completed(runner) == 1
                        && !com.chevron.mod.endgame.ExpeditionRun.waveActive(runner);
                runner.setHealth(5.0F);
                boolean restAfter = com.chevron.mod.endgame.ExpeditionRun.rest(runner)
                        && runner.getHealth() == runner.getMaxHealth();
                BlockPos b2 = com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 2);
                boolean wave2 = com.chevron.mod.endgame.ExpeditionRun.startWave(exp, runner, 2, b2);
                for (net.minecraft.world.entity.monster.Zombie zombie : exp.getEntitiesOfClass(
                        net.minecraft.world.entity.monster.Zombie.class, new AABB(b2).inflate(24.0, 12.0, 24.0))) {
                    zombie.discard();
                }
                com.chevron.mod.endgame.ExpeditionRun.tick(runner);
                BlockPos b3 = com.chevron.mod.world.Expedition.waveBeaconPos(expGate, 3);
                boolean wave3 = com.chevron.mod.endgame.ExpeditionRun.startWave(exp, runner, 3, b3);
                for (net.minecraft.world.entity.monster.Zombie zombie : exp.getEntitiesOfClass(
                        net.minecraft.world.entity.monster.Zombie.class, new AABB(b3).inflate(24.0, 12.0, 24.0))) {
                    zombie.discard();
                }
                com.chevron.mod.endgame.ExpeditionRun.tick(runner);
                boolean allThree = com.chevron.mod.endgame.ExpeditionRun.completed(runner) == 3;
                wavesOk = restBefore && wave1 && spawned1 == 3 && locked3 && done1 && restAfter
                        && wave2 && wave3 && allThree;
                waveDetail = "wave sizes=" + spawned1 + ", locked wave 3 early=" + locked3 + ", rest before/after="
                        + restBefore + "/" + restAfter + ", completed=" + com.chevron.mod.endgame.ExpeditionRun.completed(runner);
            }
            failed |= check(lines, "v26_expedition_waves_rest", wavesOk, waveDetail + ".");

            // 10. Deepest room cache loot starts a hazard; stay hurts, escape is safe.
            boolean hazardOk = false;
            String hazardDetail = "no expedition level";
            if (exp != null && expGate != null) {
                BlockPos deepest = com.chevron.mod.world.Expedition.deepestPos(expGate);
                boolean cacheBlock = exp.getBlockState(deepest).is(ModBlocks.EXPEDITION_CACHE.get())
                        && exp.getBlockState(deepest).hasProperty(com.chevron.mod.block.ExpeditionCacheBlock.OPEN);
                FakePlayer looter = fakePlayer(exp, "00000000-0000-0000-0000-0000000000ba", "V26Looter");
                com.chevron.mod.endgame.ExpeditionHazard.clear(looter);
                looter.setPos(deepest.getX() + 0.5, deepest.getY(), deepest.getZ() + 0.5);
                com.chevron.mod.endgame.ExpeditionRun.lootCache(exp, looter, deepest);
                boolean active = com.chevron.mod.endgame.ExpeditionHazard.active(looter)
                        && looter.getInventory().contains(new ItemStack(ModItems.STAR_SHARD.get()));
                looter.getAbilities().invulnerable = false;
                looter.setInvulnerable(false);
                com.chevron.mod.endgame.ExpeditionHazard.start(looter, deepest, 1);
                float before = looter.getHealth();
                boolean hit = com.chevron.mod.endgame.ExpeditionHazard.detonate(looter);
                boolean damaged = looter.getHealth() <= before - 7.0F;
                looter.setHealth(looter.getMaxHealth());
                looter.setPos(deepest.getX() + 30.0, deepest.getY(), deepest.getZ());
                com.chevron.mod.endgame.ExpeditionHazard.start(looter, deepest, 1);
                float beforeEscape = looter.getHealth();
                boolean safe = !com.chevron.mod.endgame.ExpeditionHazard.detonate(looter);
                boolean escaped = safe && looter.getHealth() == beforeEscape
                        && !com.chevron.mod.endgame.ExpeditionHazard.active(looter);
                hazardOk = cacheBlock && active && hit && damaged && escaped;
                hazardDetail = "cache block=" + cacheBlock + ", loot starts hazard=" + active
                        + ", detonate returned hit=" + hit + ", health " + before + " -> " + looter.getHealth()
                        + " damaged=" + damaged + ", escaping safe=" + escaped;
            }
            failed |= check(lines, "v26_expedition_cache_hazard", hazardOk, hazardDetail + ".");

            // 11. Seeded dungeon runs: same address and seed give the same run, with a title and result.
            com.chevron.mod.endgame.DungeonRuns.Run runA = com.chevron.mod.endgame.DungeonRuns.generate("abydos", 42L);
            com.chevron.mod.endgame.DungeonRuns.Run runB = com.chevron.mod.endgame.DungeonRuns.generate("abydos", 42L);
            com.chevron.mod.endgame.DungeonRuns.Run runC = com.chevron.mod.endgame.DungeonRuns.generate("abydos", 43L);
            com.chevron.mod.endgame.DungeonRuns.Run runD = com.chevron.mod.endgame.DungeonRuns.generate("chulak", 42L);
            boolean seededOk = com.chevron.mod.endgame.DungeonRuns.sameRun(runA, runB)
                    && !com.chevron.mod.endgame.DungeonRuns.sameRun(runA, runC)
                    && !com.chevron.mod.endgame.DungeonRuns.sameRun(runA, runD)
                    && runA.title().contains("Dungeon Run: Abydos #42")
                    && runA.rooms().size() >= 4 && !runA.result().isBlank()
                    && runA.toText().contains("Result: " + runA.result());
            failed |= check(lines, "v26_dungeon_run_seeded", seededOk,
                    "Same seed/address equal=" + com.chevron.mod.endgame.DungeonRuns.sameRun(runA, runB)
                            + ", different seed differs=" + !com.chevron.mod.endgame.DungeonRuns.sameRun(runA, runC)
                            + ", different address differs=" + !com.chevron.mod.endgame.DungeonRuns.sameRun(runA, runD)
                            + ", title='" + runA.title() + "', rooms=" + runA.rooms().size() + ", result='" + runA.result() + "'.");

            // 12. Dungeon-run block stores the address and seed and builds the same run.
            BlockPos runPos = outpost.offset(8, 1, 8);
            level.setBlock(runPos, ModBlocks.DUNGEON_RUN.get().defaultBlockState(), 3);
            boolean runBlockOk = false;
            if (level.getBlockEntity(runPos) instanceof com.chevron.mod.block.entity.DungeonRunBlockEntity be) {
                be.setAddress("abydos");
                be.setSeed(42L);
                runBlockOk = com.chevron.mod.endgame.DungeonRuns.sameRun(be.run(), runA)
                        && resourceText("/assets/chevron/lang/en_us.json").contains("screen.chevron.dungeon_run")
                        && ModItems.DUNGEON_RUN.get() instanceof net.minecraft.world.item.BlockItem;
            }
            failed |= check(lines, "v26_dungeon_run_block", runBlockOk,
                    "Dungeon-run block stores address and seed and returns the same run=" + runBlockOk + ".");

            // 13-16. Addon API: world, gate, trade, galaxy record, events and no-addon baseline.
            com.chevron.mod.api.ChevronApi.clearForTests();
            FakePlayer apiPlayer = fakePlayer(level, "00000000-0000-0000-0000-0000000000bb", "V26Api");
            String baseline = com.chevron.mod.world.GalaxyRecordData.get(level).summary(apiPlayer);
            com.chevron.mod.api.ChevronApi.registerWorld(new com.chevron.mod.api.ChevronApi.WorldDef(
                    "test_addon_world", "chevron:abydos", "Test Addon World", "milky_way", "milky_way"));
            com.chevron.mod.api.ChevronApi.registerGate(new com.chevron.mod.api.ChevronApi.GateDef(
                    "test_addon_world", "test_addon_world", "chevron:abydos", "Test Addon World",
                    new int[]{0, 0, 0, 0, 0, 0, 0}));
            com.chevron.mod.api.ChevronApi.registerTrade(new com.chevron.mod.api.ChevronApi.TradeDef(
                    "chevron:traveler", 1, "minecraft:emerald", 1, "minecraft:apple", 1));
            com.chevron.mod.api.ChevronApi.registerGalaxyRecord(new com.chevron.mod.api.ChevronApi.RecordDef(
                    "test_line", "Addon line", uuid -> "42"));
            boolean registryOk = com.chevron.mod.api.ChevronApi.world("test_addon_world") != null
                    && com.chevron.mod.api.ChevronApiHooks.tradesFor("chevron:traveler").size() == 1
                    && com.chevron.mod.gate.GateAddresses.byId("test_addon_world") != null
                    && com.chevron.mod.gate.GateAddresses.resolve(new int[]{0, 0, 0, 0, 0, 0, 0}) != null
                    && com.chevron.mod.gate.GateAddresses.resolve(new int[]{0, 0, 0, 0, 0, 0, 0}).id().equals("test_addon_world")
                    && com.chevron.mod.api.ChevronApiHooks.extraGalaxyLines(apiPlayer).contains("Addon line: 42");
            failed |= check(lines, "v26_api_registry", registryOk,
                    "API registers a world, gate address, villager trade and galaxy record line=" + registryOk + ".");

            java.util.List<String> fired = new java.util.ArrayList<>();
            com.chevron.mod.api.ChevronApi.on(com.chevron.mod.api.ChevronApi.Event.GATE_TRAVEL, (ev, id, d) -> fired.add(ev + ":" + d));
            com.chevron.mod.api.ChevronApi.on(com.chevron.mod.api.ChevronApi.Event.TREASURE_TAKEN, (ev, id, d) -> fired.add(ev + ":" + d));
            com.chevron.mod.api.ChevronApi.on(com.chevron.mod.api.ChevronApi.Event.RAID_STARTED, (ev, id, d) -> fired.add(ev + ":" + d));
            com.chevron.mod.api.ChevronApi.on(com.chevron.mod.api.ChevronApi.Event.GENE_ROLLED, (ev, id, d) -> fired.add(ev + ":" + d));
            com.chevron.mod.api.ChevronApi.on(com.chevron.mod.api.ChevronApi.Event.DUNGEON_RUN_STARTED, (ev, id, d) -> fired.add(ev + ":" + d));
            com.chevron.mod.api.ChevronApi.on(com.chevron.mod.api.ChevronApi.Event.GALAXY_RECORD_READ, (ev, id, d) -> fired.add(ev + ":" + d));
            com.chevron.mod.api.ChevronApiHooks.gateTravel(apiPlayer, level.dimension());
            com.chevron.mod.api.ChevronApiHooks.treasureTaken(apiPlayer, "test");
            com.chevron.mod.api.ChevronApiHooks.raidStarted(apiPlayer, "test");
            com.chevron.mod.api.ChevronApiHooks.geneRolled(apiPlayer, true);
            com.chevron.mod.api.ChevronApiHooks.dungeonRun(apiPlayer, "test");
            com.chevron.mod.api.ChevronApiHooks.galaxyRecordRead(apiPlayer);
            boolean eventsOk = fired.size() == 6 && fired.stream().anyMatch(s -> s.startsWith("GATE_TRAVEL:"))
                    && fired.stream().anyMatch(s -> s.startsWith("TREASURE_TAKEN:"))
                    && fired.stream().anyMatch(s -> s.startsWith("RAID_STARTED:"))
                    && fired.stream().anyMatch(s -> s.startsWith("GENE_ROLLED:"))
                    && fired.stream().anyMatch(s -> s.startsWith("DUNGEON_RUN_STARTED:"))
                    && fired.stream().anyMatch(s -> s.startsWith("GALAXY_RECORD_READ:"));
            failed |= check(lines, "v26_api_events", eventsOk,
                    "Documented API events fired for gate travel, treasure, raid, gene roll, dungeon run and record read: "
                            + fired.size() + "/6.");

            String withRecord = com.chevron.mod.world.GalaxyRecordData.get(level).summary(apiPlayer);
            boolean recordOk = withRecord.contains("Addon line: 42") && !withRecord.equals(baseline);
            failed |= check(lines, "v26_api_record", recordOk,
                    "Addon galaxy record line appears in the galaxy record summary=" + recordOk + ".");

            com.chevron.mod.api.ChevronApi.clearForTests();
            String afterClear = com.chevron.mod.world.GalaxyRecordData.get(level).summary(apiPlayer);
            boolean baselineOk = afterClear.equals(baseline)
                    && com.chevron.mod.gate.GateAddresses.byId("test_addon_world") == null
                    && com.chevron.mod.api.ChevronApiHooks.tradesFor("chevron:traveler").isEmpty()
                    && com.chevron.mod.api.ChevronApi.worlds().isEmpty();
            failed |= check(lines, "v26_api_no_addon_baseline", baselineOk,
                    "With nothing registered: galaxy record summary unchanged=" + afterClear.equals(baseline)
                            + ", no API gate=" + (com.chevron.mod.gate.GateAddresses.byId("test_addon_world") == null)
                            + ", no API trades=" + com.chevron.mod.api.ChevronApiHooks.tradesFor("chevron:traveler").isEmpty() + ".");
        } catch (Throwable error) {
            failed |= check(lines, "v26_checks_exception", false, error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        return failed;
    }

    private static StargateBlockEntity gateAtLevel(ServerLevel level) {
        if (level == null) {
            return null;
        }
        BlockPos pos = com.chevron.mod.gate.Abydos.ensureGate(level);
        return level.getBlockEntity(pos) instanceof StargateBlockEntity gate ? gate : null;
    }

    private static int runCmd(MinecraftServer server, net.minecraft.commands.CommandSourceStack source, String cmd) {
        try {
            return server.getCommands().getDispatcher().execute(cmd, source);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            return -1;
        }
    }

    private static void closeIfOpen(StargateBlockEntity gate) {
        if (gate.getState() != GateState.IDLE) {
            gate.close(false, false);
        }
    }

    /** FakePlayer for the v0.24 checks that can move between levels without a network connection. */
    private static final class TestTeleportPlayer extends FakePlayer {
        TestTeleportPlayer(ServerLevel level, com.mojang.authlib.GameProfile profile) {
            super(level, profile);
        }

        @Override
        public void teleportTo(ServerLevel target, double x, double y, double z, float yaw, float pitch) {
            teleportTo(target, x, y, z, java.util.Set.of(), yaw, pitch);
        }

        @Override
        public boolean teleportTo(ServerLevel target, double x, double y, double z,
                                  java.util.Set<net.minecraft.world.entity.RelativeMovement> relative,
                                  float yaw, float pitch) {
            if (target != level()) {
                setServerLevel(target);
            }
            setPos(x, y, z);
            setYRot(yaw);
            setXRot(pitch);
            setYHeadRot(yaw);
            setDeltaMovement(Vec3.ZERO);
            return true;
        }
    }

    private static FakePlayer fakePlayer(ServerLevel level, String uuid, String name) {
        return new FakePlayer(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString(uuid), name));
    }

    private static boolean check(List<String> lines, String name, boolean ok, String detail) {
        lines.add((ok ? "PASS " : "FAIL ") + name + " - " + detail);
        return !ok;
    }

    private static String resourceText(String path) {
        try (InputStream in = SelfTest.class.getResourceAsStream(path)) {
            if (in == null) {
                return "";
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    private static JsonObject loadLang() {
        try (InputStream in = SelfTest.class.getResourceAsStream("/assets/chevron/lang/en_us.json")) {
            if (in == null) {
                return null;
            }
            try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean messageMatches(JsonObject lang, Component component, String expectedKey, String... expectedParts) {
        if (lang == null || !(component.getContents() instanceof TranslatableContents contents)) {
            return false;
        }
        if (!expectedKey.equals(contents.getKey()) || !lang.has(expectedKey)) {
            return false;
        }
        Object[] args = contents.getArgs();
        String text;
        try {
            text = String.format(lang.get(expectedKey).getAsString(), args);
        } catch (RuntimeException e) {
            return false;
        }
        for (String part : expectedParts) {
            if (!text.contains(part)) {
                return false;
            }
        }
        return true;
    }

    private static void clear(ServerLevel level, BlockPos base) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -2; dz <= 26; dz++) {
                    level.setBlock(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void writeResult(List<String> lines) {
        String out = System.getProperty(OUT_PROPERTY, "");
        if (out.isEmpty()) {
            Chevron.LOGGER.warn("Chevron FE self-test: no {} property set; result only in the log", OUT_PROPERTY);
            return;
        }
        try {
            Path path = Paths.get(out).toAbsolutePath();
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.write(path, lines);
        } catch (IOException e) {
            Chevron.LOGGER.error("Chevron FE self-test could not write {}", out, e);
        }
    }

    private SelfTest() {
    }
}
