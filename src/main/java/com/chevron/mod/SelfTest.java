package com.chevron.mod;

import com.chevron.mod.block.CityShieldCoreBlock;
import com.chevron.mod.block.IrisControlBlock;
import com.chevron.mod.block.ReactorControllerBlock;
import com.chevron.mod.block.TransportRingsBlock;
import com.chevron.mod.block.entity.CityShieldBlockEntity;
import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.block.entity.ReactorControllerBlockEntity;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ZpmCharging;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModItems;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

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
    private static final int EXPECTED_CHECKS = 9;

    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean(ENABLE_PROPERTY)) {
            return;
        }
        MinecraftServer server = event.getServer();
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
            int irisPaid = irisConsole.getEnergyStorage().useEnergy(IrisControlBlockEntity.IRIS_FE_COST);
            int irisAfterCost = irisBufferAfterThree - irisPaid;
            boolean irisOk = irisAfterOne == 400 && irisSourceAfterOne == 1_100
                    && irisBufferAfterThree == 1_200 && irisSourceAfterThree == 300
                    && irisPaid == 1_000 && irisAfterCost == 200;
            failed |= check(lines, "iris_buffer_charges_and_pays_1000_fe_cost", irisOk,
                    "Iris console next to a 1500 FE source capped at 400 FE per extract call. "
                            + "After 1 tick: buffer=" + irisAfterOne + ", source=" + irisSourceAfterOne
                            + " (expected 400 and 1100). After 3 ticks: buffer=" + irisBufferAfterThree
                            + ", source=" + irisSourceAfterThree + " (expected 1200 and 300). "
                            + "After paying the " + IrisControlBlockEntity.IRIS_FE_COST + " FE iris cost: buffer="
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
            int shieldPaid = shield.getEnergyStorage().useEnergy(CityShieldBlockEntity.RAISE_FE_COST);
            int shieldAfterCost = shieldAfter25 - shieldPaid;
            for (int i = 0; i < 5; i++) {
                CityShieldBlockEntity.tick(level, shieldPos, level.getBlockState(shieldPos), shield);
            }
            int shieldAfter30 = shield.getEnergyStorage().getEnergyStored();
            int shieldSourceAfter30 = shieldSource.getEnergyStorage().getEnergyStored();
            boolean shieldOk = shieldAfter25 == 10_000 && shieldSourceAfter25 == 2_000
                    && shieldPaid == 10_000 && CityShieldBlockEntity.DRAIN_FE_PER_SECOND == 100
                    && shieldAfterCost == 0 && shieldAfter30 == 2_000 && shieldSourceAfter30 == 0;
            failed |= check(lines, "shield_buffer_charges_and_pays_10000_fe_raise_cost", shieldOk,
                    "Shield core next to a 12,000 FE source capped at 400 FE per extract call. "
                            + "After 25 ticks: buffer=" + shieldAfter25 + ", source=" + shieldSourceAfter25
                            + " (expected 10,000 and 2,000). After paying the "
                            + CityShieldBlockEntity.RAISE_FE_COST + " FE raise cost: buffer=" + shieldAfterCost
                            + " (expected 0). After 5 more ticks: buffer=" + shieldAfter30 + ", source="
                            + shieldSourceAfter30 + " (expected 2,000 and 0). Drain constant="
                            + CityShieldBlockEntity.DRAIN_FE_PER_SECOND + " FE/s (expected 100).");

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

            lines.add("SUMMARY " + (failed ? "FAIL" : "PASS") + " checks=" + EXPECTED_CHECKS);
        } catch (Throwable t) {
            lines.add("FAIL self_test_exception " + t.getClass().getSimpleName() + ": " + t.getMessage());
            lines.add("SUMMARY FAIL checks=" + EXPECTED_CHECKS);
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

    private static boolean check(List<String> lines, String name, boolean ok, String detail) {
        lines.add((ok ? "PASS " : "FAIL ") + name + " - " + detail);
        return !ok;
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
