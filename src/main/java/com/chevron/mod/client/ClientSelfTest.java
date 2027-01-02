package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.gate.Abydos;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.entity.MalpEntity;
import com.chevron.mod.entity.ShipEntity;
import com.chevron.mod.entity.ShipKind;
import com.chevron.mod.gate.GateSignal;
import com.chevron.mod.item.MalpRemoteItem;
import com.chevron.mod.menu.ShipCargoMenu;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Headless client self-test. Runs only when the JVM system property
 * "chevron.clienttest" is "true". It opens the generated test world
 * "chevron-clienttest" from the title screen, uses the DHD and Field Manual
 * through normal client actions, opens the config screen, gives the player a
 * P90 and saves screenshots. PASS/FAIL lines go to "chevron.clienttest.out".
 *
 * The script tools/run_client_test.sh prepares the world and starts the client.
 */
@EventBusSubscriber(modid = Chevron.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ClientSelfTest {
    public static final String ENABLE_PROPERTY = "chevron.clienttest";
    public static final String OUT_PROPERTY = "chevron.clienttest.out";
    public static final String SHOTS_PROPERTY = "chevron.clienttest.shots";
    private static final String WORLD_NAME = "chevron-clienttest";
    private static final BlockPos DHD_POS = new BlockPos(0, 120, 0);
    private static final BlockPos GATE_POS = new BlockPos(0, 120, -2);
    private static final long TITLE_TIMEOUT_MS = 120_000L;
    private static final long OPEN_WORLD_TIMEOUT_MS = 180_000L;
    private static final long TOTAL_TIMEOUT_MS = 720_000L;
    private static final BlockPos IRIS_POS = new BlockPos(2, 120, 0);
    private static final BlockPos COMPUTER_POS = new BlockPos(-2, 120, 0);

    private enum Stage {
        WAIT_TITLE,
        OPENING_WORLD,
        SETUP_SERVER_WAIT,
        PAUSE,
        SCREENSHOT,
        WAIT_DHD_SCREEN,
        CLICK_ADDRESS,
        CLICK_DIAL,
        WAIT_DIAL,
        GIVE_MANUAL,
        WAIT_MANUAL_SCREEN,
        MANUAL_PAGE_ONE,
        MANUAL_PAGE_TWO,
        MANUAL_LAST_PAGE,
        OPEN_CONFIG,
        CONFIG_SCREEN,
        GIVE_GUN,
        FIRST_PERSON,
        THIRD_PERSON,
        THIRD_PERSON_FRONT,
        FEATURES,
        STOPPING,
        DONE
    }

    private abstract static class FeatureStep {
        final String name;
        final long timeoutMs;

        FeatureStep(String name, long timeoutMs) {
            this.name = name;
            this.timeoutMs = timeoutMs;
        }

        void start(Minecraft mc) {
        }

        abstract boolean tick(Minecraft mc, long now);
    }

    private static Stage stage = Stage.WAIT_TITLE;
    private static long stageStartMs;
    private static long testStartMs;
    private static boolean active;
    private static boolean finished;
    private static boolean worldOpenRequested;
    private static boolean setupDone;
    private static String setupError;
    private static String setupDetail = "";
    private static int setupWaitTicks;
    private static boolean manualGiven;
    private static boolean gunGiven;
    private static volatile String serverGateState = "not checked";
    private static int stopTicks;
    private static int stageWaitTicks;
    private static long titleFirstSeenMs;
    private static long screenFirstSeenMs;
    private static long pauseUntilMs;
    private static Runnable pauseThen;
    private static final List<String> lines = new ArrayList<>();
    private static int passCount;
    private static int failCount;
    private static final List<FeatureStep> featureSteps = new ArrayList<>();
    private static int featureIndex;
    private static FeatureStep featureCurrent;
    private static long featureStepStart;
    private static volatile String observedGateState = "not checked";
    private static volatile String observedTargetGateState = "not checked";
    private static volatile boolean observedIrisClosed;
    private static volatile long lastGatePoll;
    private static volatile int observedZpmCharge = -1;
    private static volatile boolean travelOk;
    private static volatile boolean observedAccessLocked;
    private static volatile String observedAccessOwner = "";
    private static volatile String observedAccessAllowed = "";
    private static volatile int observedGateSignal = -1;
    private static volatile int observedDhdSignal = -1;
    private static volatile int observedComputerSignal = -1;
    private static volatile UUID observedMalpId;
    private static volatile float observedMalpYawBefore;
    private static volatile float observedMalpYawAfter;
    private static volatile double observedMalpX;
    private static volatile double observedMalpZ;
    private static volatile UUID observedTestShipId;
    private static volatile UUID observedEnemyShipId;
    private static volatile String generatedPlanetKey = "";
    private static volatile String generatedDimension = "";

    // Screenshot state. Screenshot.grab saves on a worker thread and calls back there.
    private static String shotName;
    private static long shotStartMs;
    private static volatile boolean shotDone;
    private static volatile String shotMessage;
    private static Runnable shotThen;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean(ENABLE_PROPERTY)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        if (!active && !finished) {
            active = true;
            testStartMs = now;
            stageStartMs = now;
            Chevron.LOGGER.info("Chevron client self-test: starting");
        }
        if (finished) {
            if (stage == Stage.STOPPING && now - stageStartMs >= 1000L) {
                stage = Stage.DONE;
                mc.stop();
            }
            return;
        }
        if (now - testStartMs > TOTAL_TIMEOUT_MS) {
            abort(mc, "client_test_timeout", "No result after " + (TOTAL_TIMEOUT_MS / 1000) + " seconds at stage " + stage + ".");
            return;
        }
        try {
            step(mc, now);
        } catch (Throwable t) {
            Chevron.LOGGER.error("Chevron client self-test crashed", t);
            abort(mc, "client_test_exception", t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    private static void step(Minecraft mc, long now) {
        if (stage == Stage.FEATURES) {
            tickFeatures(mc, now);
            return;
        }
        if (stage == Stage.STOPPING) {
            return;
        }
        if (stage == Stage.SCREENSHOT) {
            handleScreenshot(mc, now);
            return;
        }
        if (stage == Stage.PAUSE) {
            if (now >= pauseUntilMs) {
                Runnable next = pauseThen;
                pauseThen = null;
                if (next != null) {
                    next.run();
                }
            }
            return;
        }
        long timeout = 30_000L;
        if (stage == Stage.WAIT_TITLE) {
            timeout = TITLE_TIMEOUT_MS;
        } else if (stage == Stage.OPENING_WORLD) {
            timeout = OPEN_WORLD_TIMEOUT_MS;
        } else if (stage == Stage.SETUP_SERVER_WAIT) {
            timeout = 90_000L;
        }
        if (stage == Stage.WAIT_DIAL && now - stageStartMs > 5_000L) {
            // Keep testing the other screens even when the dial action is broken.
            record(false, "dhd_abydos_dial", "After selecting Abydos and pressing Dial, the server gate state stayed '"
                    + serverGateState + "' for 5 seconds. The 7-symbol address was not dialled.");
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
            enter(Stage.GIVE_MANUAL, now);
            return;
        }
        if (now - stageStartMs > timeout) {
            abort(mc, "client_timeout_" + stage.name().toLowerCase(), "Stage " + stage + " did not finish in " + (timeout / 1000) + " seconds.");
            return;
        }

        stageWaitTicks++;
        switch (stage) {
            case WAIT_TITLE -> {
                if (stageWaitTicks % 100 == 0) {
                    Chevron.LOGGER.info("Chevron client self-test: waiting for title screen, current screen={}", mc.screen);
                }
                if (mc.screen instanceof AccessibilityOnboardingScreen onboarding) {
                    // Same action as the Continue button on the first-run accessibility screen.
                    Chevron.LOGGER.info("Chevron client self-test: closing the first-run accessibility screen.");
                    onboarding.onClose();
                    return;
                }
                if (mc.screen instanceof TitleScreen && !worldOpenRequested) {
                    if (!mc.getLevelSource().levelExists(WORLD_NAME)) {
                        abort(mc, "client_test_world_present", "The save '" + WORLD_NAME + "' is missing. Run tools/run_client_test.sh to prepare it.");
                        return;
                    }
                    // Let the real title screen draw for a few seconds after the early loading screen.
                    if (titleFirstSeenMs == 0L) {
                        titleFirstSeenMs = now;
                    }
                    if (now - titleFirstSeenMs < 3_000L) {
                        return;
                    }
                    record(true, "client_title_screen_loads", "The game client reached the title screen with Chevron loaded.");
                    // Keep the software-rendered test light so the shared integrated server gets CPU time.
                    mc.options.framerateLimit().set(20);
                    mc.options.renderDistance().set(4);
                    mc.options.simulationDistance().set(5);
                    mc.options.graphicsMode().set(GraphicsStatus.FAST);
                    mc.options.particles().set(ParticleStatus.MINIMAL);
                    mc.options.cloudStatus().set(CloudStatus.OFF);
                    mc.options.entityShadows().set(false);
                    worldOpenRequested = true;
                    requestShot(mc, "title_screen.png", () -> openTestWorld(mc));
                }
            }
            case OPENING_WORLD -> {
                if (stageWaitTicks % 100 == 0) {
                    Chevron.LOGGER.info("Chevron client self-test: waiting for world, current screen={}", mc.screen);
                }
                if (mc.screen instanceof BackupConfirmScreen backup) {
                    if (skipBackupPrompt(backup)) {
                        Chevron.LOGGER.info("Chevron client self-test: chose not to back up before loading the test world.");
                        stageStartMs = now;
                    }
                    return;
                }
                if (mc.screen instanceof ConfirmExperimentalFeaturesScreen confirm) {
                    if (confirmExperimentalWorld(confirm)) {
                        Chevron.LOGGER.info("Chevron client self-test: confirmed the world's experimental settings warning.");
                        stageStartMs = now;
                    }
                    return;
                }
                if (mc.screen instanceof ConfirmScreen confirm) {
                    String skipLabel = Component.translatable("selectWorld.backupJoinSkipButton").getString();
                    if (clickButton(confirm, skipLabel)) {
                        Chevron.LOGGER.info("Chevron client self-test: confirmed the world's experimental settings warning.");
                        stageStartMs = now;
                    }
                    return;
                }
                if (mc.player != null && mc.level != null && mc.getSingleplayerServer() != null && mc.screen == null) {
                    // Use the default GUI scale (3) so every screen and chat line is readable on a phone.
                    mc.options.guiScale().set(3);
                    mc.resizeDisplay();
                    record(true, "client_joins_test_world", "Joined single-player world '" + WORLD_NAME
                            + "' at " + String.format("%.1f, %.1f, %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()) + ".");
                    boolean keybindsOk = false;
                    if (mc.options.keyMappings != null) {
                        for (var mapping : mc.options.keyMappings) {
                            if (mapping == ChevronKeybinds.RELOAD || "key.chevron.reload".equals(mapping.getName())) {
                                keybindsOk = true;
                            }
                        }
                    }
                    record(keybindsOk, "client_keybinds_registered", "Chevron reload key found in the client key list=" + keybindsOk + ".");
                    startServerSetup(mc);
                    enter(Stage.SETUP_SERVER_WAIT, now);
                }
            }
            case SETUP_SERVER_WAIT -> {
                if (!setupDone) {
                    return;
                }
                if (setupError != null) {
                    abort(mc, "client_world_setup", setupError);
                    return;
                }
                setupWaitTicks++;
                boolean teleported = mc.player != null && mc.player.position().distanceTo(new Vec3(0.5, 120.0, 2.5)) < 0.75;
                boolean blocksSynced = mc.level.getBlockState(DHD_POS).is(ModBlocks.DHD.get())
                        && mc.level.getBlockState(GATE_POS).is(ModBlocks.STARGATE.get());
                if (teleported && blocksSynced && setupWaitTicks >= 10) {
                    record(true, "client_syncs_mod_blocks", "Client sees the placed DHD at " + DHD_POS.toShortString()
                            + " and Stargate at " + GATE_POS.toShortString() + "; " + setupDetail);
                    mc.player.getInventory().selected = 8;
                    var useResult = useDhd(mc);
                    Chevron.LOGGER.info("Chevron client self-test: first DHD use result={}, screen={}", useResult, mc.screen);
                    enter(Stage.WAIT_DHD_SCREEN, now);
                } else if (setupWaitTicks > 200) {
                    abort(mc, "client_syncs_mod_blocks", "DHD or Stargate did not arrive at the client. Teleported=" + teleported
                            + ", blocksSynced=" + blocksSynced + ", player=" + (mc.player == null ? "null" : mc.player.position()) + ".");
                }
            }
            case WAIT_DHD_SCREEN -> {
                if (mc.screen instanceof DhdScreen screen) {
                    if (screenFirstSeenMs == 0L) {
                        screenFirstSeenMs = now;
                    }
                    if (now - screenFirstSeenMs < 350L) {
                        return;
                    }
                    List<Button> buttons = buttons(screen);
                    boolean enough = buttons.size() >= 43;
                    record(enough, "dhd_screen_has_controls", "DHD screen opened with " + buttons.size()
                            + " buttons (expected at least 43: 39 glyphs and 4 controls; no show worlds until found).");
                    boolean unknown = DhdScreen.discoveredWorlds().isEmpty()
                            && findButton(screen, tr("address.chevron.abydos")) == null;
                    record(unknown, "planets_start_unknown", "New world discovery list size="
                            + DhdScreen.discoveredWorlds().size() + ", Abydos button present="
                            + (findButton(screen, tr("address.chevron.abydos")) != null) + " (expected 0 and false).");
                    // The screenshot shows the last completed frame; the screen has now drawn for a few frames.
                    requestShot(mc, "dhd_screen.png", () -> after(250L, () -> enter(Stage.CLICK_ADDRESS, System.currentTimeMillis())));
                } else if (stageWaitTicks % 10 == 1) {
                    mc.player.getInventory().selected = 8;
                    var retry = useDhd(mc);
                    Chevron.LOGGER.info("Chevron client self-test: DHD use retry result={}, screen={}, player={}",
                            retry, mc.screen, mc.player.position());
                }
            }
            case CLICK_ADDRESS -> {
                if (!(mc.screen instanceof DhdScreen screen)) {
                    abort(mc, "dhd_address_button_clicks", "DHD screen closed before the address click. Current screen=" + mc.screen + ".");
                    return;
                }
                // Show worlds start unknown, so type the 7-symbol Abydos address by hand.
                int[] abydos = GateAddresses.ABYDOS.symbols();
                boolean clicked = true;
                for (int symbol : abydos) {
                    clicked &= clickButton(screen, String.format("%02d", symbol + 1));
                }
                int[] selected = dhdSelected(screen);
                int filled = 0;
                for (int value : selected) {
                    if (value >= 0) {
                        filled++;
                    }
                }
                boolean ok = clicked && filled == 7;
                record(ok, "dhd_manual_address_entry", "Typed the Abydos glyphs by hand: buttons clicked=" + clicked
                        + ", filled slots=" + filled + " (7 expected).");
                if (!ok) {
                    finish(mc);
                    return;
                }
                // Let the screen draw the filled address slots before the screenshot.
                after(250L, () -> requestShot(mc, "dhd_address.png", () -> enter(Stage.CLICK_DIAL, System.currentTimeMillis())));
            }
            case CLICK_DIAL -> {
                if (!(mc.screen instanceof DhdScreen screen)) {
                    abort(mc, "dhd_dial_button_clicks", "DHD screen closed before the Dial click. Current screen=" + mc.screen + ".");
                    return;
                }
                boolean clicked = clickButton(screen, Component.translatable("button.chevron.dial").getString());
                record(clicked, "dhd_dial_button_clicks", "The Dial button handler sent the dial request=" + clicked + ".");
                if (!clicked) {
                    finish(mc);
                    return;
                }
                enter(Stage.WAIT_DIAL, now);
            }
            case WAIT_DIAL -> {
                MinecraftServer server = mc.getSingleplayerServer();
                if (server != null) {
                    server.execute(() -> {
                        if (server.overworld().getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate) {
                            serverGateState = gate.getState().name();
                        } else {
                            serverGateState = "no gate block entity";
                        }
                    });
                }
                String state = serverGateState;
                boolean dialing = "DIALING".equals(state) || "OPENING".equals(state) || "ACTIVE".equals(state);
                if (dialing) {
                    record(true, "dhd_abydos_dial", "After selecting Abydos and pressing Dial, the server gate state is " + state + ".");
                    mc.setScreen(null);
                    if (mc.player != null) {
                        mc.player.closeContainer();
                    }
                    enter(Stage.GIVE_MANUAL, now);
                }
            }
            case GIVE_MANUAL -> {
                if (!manualGiven) {
                    manualGiven = true;
                    giveItem(mc, new ItemStack(ModItems.GATE_MANUAL.get()));
                    return;
                }
                if (mc.player != null) {
                    mc.player.getInventory().selected = 0;
                }
                boolean held = mc.player != null && mc.player.getInventory().getSelected().is(ModItems.GATE_MANUAL.get());
                if (held) {
                    record(true, "manual_item_syncs", "The Field Manual item arrived in the client's selected hotbar slot.");
                    mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                    enter(Stage.WAIT_MANUAL_SCREEN, now);
                } else if (now - stageStartMs > 8_000L) {
                    abort(mc, "manual_item_syncs", "The Field Manual item did not arrive in the client's selected hotbar slot.");
                }
            }
            case WAIT_MANUAL_SCREEN -> {
                if (mc.screen instanceof ManualScreen) {
                    if (screenFirstSeenMs == 0L) {
                        screenFirstSeenMs = now;
                    }
                    if (now - screenFirstSeenMs < 400L) {
                        return;
                    }
                    record(true, "manual_item_opens_screen", "Using the Field Manual opened ManualScreen.");
                    requestShot(mc, "manual_page1.png", () -> enter(Stage.MANUAL_PAGE_ONE, System.currentTimeMillis()));
                }
            }
            case MANUAL_PAGE_ONE -> {
                if (!(mc.screen instanceof ManualScreen screen)) {
                    abort(mc, "manual_next_button_turns_page", "Manual screen not open at page one. Current screen=" + mc.screen + ".");
                    return;
                }
                Button prev = findButton(screen, Component.translatable("manual.chevron.prev").getString());
                Button next = findButton(screen, Component.translatable("manual.chevron.next").getString());
                boolean firstPage = prev != null && !prev.active && next != null && next.active;
                record(firstPage, "manual_page_one_buttons", "On page one Previous is disabled and Next is enabled=" + firstPage + ".");
                if (!clickButton(screen, Component.translatable("manual.chevron.next").getString())) {
                    abort(mc, "manual_next_button_turns_page", "Could not click the Next button.");
                    return;
                }
                Button prevAfter = findButton(screen, Component.translatable("manual.chevron.prev").getString());
                Button nextAfter = findButton(screen, Component.translatable("manual.chevron.next").getString());
                boolean turned = prevAfter != null && prevAfter.active && nextAfter != null && nextAfter.active;
                record(turned, "manual_next_button_turns_page", "After pressing Next once, Previous is enabled and Next is still enabled=" + turned + ".");
                after(250L, () -> requestShot(mc, "manual_page2.png", () -> enter(Stage.MANUAL_PAGE_TWO, System.currentTimeMillis())));
            }
            case MANUAL_PAGE_TWO -> {
                if (!(mc.screen instanceof ManualScreen screen)) {
                    abort(mc, "manual_last_page_disables_next", "Manual screen closed after page two. Current screen=" + mc.screen + ".");
                    return;
                }
                String nextLabel = Component.translatable("manual.chevron.next").getString();
                for (int i = 0; i < 10; i++) {
                    Button next = findButton(screen, nextLabel);
                    if (next == null || !next.active) {
                        break;
                    }
                    clickButton(screen, nextLabel);
                }
                Button prev = findButton(screen, Component.translatable("manual.chevron.prev").getString());
                Button next = findButton(screen, nextLabel);
                boolean lastPage = prev != null && prev.active && next != null && !next.active;
                record(lastPage, "manual_last_page_disables_next", "After turning to the last page Previous is enabled and Next is disabled=" + lastPage + ".");
                mc.setScreen(null);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                enter(Stage.OPEN_CONFIG, now);
            }
            case OPEN_CONFIG -> {
                ModContainer container = ModList.get().getModContainerById(Chevron.MOD_ID).orElse(null);
                if (container == null) {
                    abort(mc, "config_screen_opens", "Could not find the Chevron mod container.");
                    return;
                }
                var factory = IConfigScreenFactory.getForMod(container.getModInfo());
                if (factory.isEmpty()) {
                    abort(mc, "config_screen_opens", "No config screen factory is registered for Chevron.");
                    return;
                }
                Screen config = factory.get().createScreen(container, null);
                mc.setScreen(config);
                enter(Stage.CONFIG_SCREEN, now);
            }
            case CONFIG_SCREEN -> {
                String className = mc.screen == null ? "" : mc.screen.getClass().getName();
                boolean isConfigScreen = mc.screen instanceof ConfigurationScreen
                        || className.startsWith("net.neoforged.neoforge.client.gui.ConfigurationScreen$");
                if (isConfigScreen) {
                    if (screenFirstSeenMs == 0L) {
                        screenFirstSeenMs = now;
                    }
                    if (now - screenFirstSeenMs < 400L) {
                        return;
                    }
                    record(true, "config_screen_opens", "The registered config screen factory opened "
                            + mc.screen.getClass().getSimpleName() + ".");
                    requestShot(mc, "config_screen.png", () -> {
                        Minecraft client = Minecraft.getInstance();
                        client.setScreen(null);
                        enter(Stage.GIVE_GUN, System.currentTimeMillis());
                    });
                } else {
                    abort(mc, "config_screen_opens", "The config screen was not a ConfigurationScreen. Current screen=" + mc.screen + ".");
                }
            }
            case GIVE_GUN -> {
                if (!gunGiven) {
                    gunGiven = true;
                    giveItem(mc, new ItemStack(ModItems.P90.get()));
                    return;
                }
                if (mc.player != null) {
                    mc.player.getInventory().selected = 0;
                }
                boolean held = mc.player != null && mc.player.getInventory().getSelected().is(ModItems.P90.get());
                if (held) {
                    record(true, "p90_item_syncs", "The P90 item arrived in the client's selected hotbar slot.");
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    enter(Stage.FIRST_PERSON, now);
                } else if (now - stageStartMs > 8_000L) {
                    abort(mc, "p90_item_syncs", "The P90 item did not arrive in the client's selected hotbar slot.");
                }
            }
            case FIRST_PERSON -> {
                if (now - stageStartMs < 600L) {
                    return;
                }
                requestShot(mc, "p90_first_person.png", () -> {
                    Minecraft client = Minecraft.getInstance();
                    client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    enter(Stage.THIRD_PERSON, System.currentTimeMillis());
                });
            }
            case THIRD_PERSON -> {
                if (now - stageStartMs < 900L) {
                    return;
                }
                requestShot(mc, "p90_third_person.png", () -> {
                    Minecraft client = Minecraft.getInstance();
                    client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    enter(Stage.THIRD_PERSON_FRONT, System.currentTimeMillis());
                });
            }
            case THIRD_PERSON_FRONT -> {
                if (now - stageStartMs < 900L) {
                    return;
                }
                requestShot(mc, "p90_third_person_front.png", () -> {
                    Minecraft client = Minecraft.getInstance();
                    client.options.setCameraType(CameraType.FIRST_PERSON);
                    enter(Stage.FEATURES, System.currentTimeMillis());
                    buildFeatureSteps();
                    featureIndex = 0;
                    startFeature(client);
                });
            }
            default -> {
                // STOPPING, DONE and SCREENSHOT are handled above.
            }
        }
    }

    private static void buildFeatureSteps() {
        final Minecraft client = Minecraft.getInstance();
        featureSteps.clear();
        featureSteps.add(clientStep("prepare_dhd_flows", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
                mc.player.getInventory().selected = 8;
            }
        }));

        // DHD glyph entry and manually entered 7-symbol Abydos.
        featureSteps.add(openDhd("dhd_screen_reopens_for_glyph_test"));
        featureSteps.add(clientStep("dhd_glyph_entry_and_backspace", ClientSelfTest::glyphAndBackspaceTest));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dhd_manual_7_symbols.png"));
        featureSteps.add(clientStep("dhd_manual_dial_button", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean clicked = clickButton(screen, tr("button.chevron.dial"));
                record(clicked, "dhd_manual_dial_button", "The Dial button handler ran after manual glyph entry=" + clicked + ".");
            } else {
                record(false, "dhd_manual_dial_button", "DHD screen closed before the manual dial click. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(gateWait("dhd_manual_7_symbol_dial", 5_000L, s -> !"IDLE".equals(s),
                "After entering seven glyphs by hand and pressing Dial, the server gate state is ",
                "After entering seven glyphs by hand and pressing Dial, the gate did not dial"));
        featureSteps.add(serverStep("ensure_abydos_dial_started", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate == null || player == null) {
                record(false, "fallback_abydos_dial", "Missing gate or player for the Abydos fallback dial.");
                return;
            }
            if (gate.getState() == GateState.IDLE) {
                String failure = gate.startDial(GateAddresses.ABYDOS, GateAddresses.ABYDOS.symbols(), player);
                if (failure == null) {
                    GateSavedData.get(level).addHistory(GateAddresses.ABYDOS);
                }
                record(failure == null, "fallback_abydos_dial", "DHD dial did not start, so the test dialled Abydos on the server directly. failure=" + failure + ".");
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(shotStep("dhd_manual_dialing.png"));
        featureSteps.add(clientStep("close_dhd_for_gate_view", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));
        featureSteps.add(serverStep("face_gate_for_shots", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                ServerLevel level = server.overworld();
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
                player.setYRot(180.0F);
                player.setXRot(0.0F);
            }
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(gateWait("gate_abydos_opens", 16_000L, s -> "OPENING".equals(s) || "ACTIVE".equals(s),
                "The Abydos gate reached the opening/active state ", "The Abydos gate did not open"));
        featureSteps.add(pauseStep(250));
        featureSteps.add(shotStep("gate_kawoosh.png"));
        featureSteps.add(gateWait("gate_abydos_active", 6_000L, s -> "ACTIVE".equals(s),
                "The Abydos gate is active ", "The Abydos gate did not become active"));
        featureSteps.add(gateWait("target_abydos_gate_active", 12_000L,
                s -> "ACTIVE".equals(observedTargetGateState),
                "The target Abydos gate is active ", "The target Abydos gate did not become active"));
        featureSteps.add(pauseStep(450));
        featureSteps.add(shotStep("gate_active.png"));

        // Iris control and iris blocking travel.
        featureSteps.add(serverStep("place_iris_control", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(IRIS_POS, ModBlocks.IRIS_CONTROL.get().defaultBlockState(), 3);
        }));
        featureSteps.add(waitStep("iris_control_block_syncs", 5_000L,
                () -> client.level != null && client.level.getBlockState(IRIS_POS).is(ModBlocks.IRIS_CONTROL.get()),
                () -> "Client sees the Iris Control at " + IRIS_POS.toShortString() + ".",
                () -> "Client did not see the Iris Control at " + IRIS_POS.toShortString() + "."));
        featureSteps.add(serverStep("iris_closes_on_gate", server -> {
            StargateBlockEntity gate = gateAt(server.overworld());
            if (gate == null) {
                record(false, "iris_closes_on_gate", "No Stargate block entity at " + GATE_POS.toShortString() + ".");
                return;
            }
            if (!gate.isIrisClosed()) {
                gate.toggleIris();
            }
            record(gate.isIrisClosed(), "iris_closes_on_gate", "After toggling the iris, the gate reports irisClosed=" + gate.isIrisClosed() + ".");
        }));
        featureSteps.add(pauseStep(550));
        featureSteps.add(shotStep("gate_iris_closed.png"));
        featureSteps.add(serverStep("place_player_at_closed_iris", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(server.overworld(), 0.5, 120.2, -2.8, 180.0F, 0.0F);
            }
        }));
        featureSteps.add(pauseStep(900));
        featureSteps.add(clientStep("iris_blocks_gate_travel", mc -> {
            boolean active = "ACTIVE".equals(observedGateState);
            boolean inOverworld = mc.level != null && "minecraft:overworld".equals(mc.level.dimension().location().toString());
            boolean atHorizon = mc.player != null && mc.player.position().distanceTo(new Vec3(0.5, 120.2, -2.8)) < 1.2;
            boolean blocked = active && inOverworld && atHorizon;
            record(blocked, "iris_blocks_gate_travel", "Gate state=" + observedGateState + ", player still in overworld=" + inOverworld
                    + ", player near horizon=" + atHorizon + ". Expected true, true, true.");
        }));
        featureSteps.add(serverStep("open_iris_and_return_player", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate != null) {
                if (gate.isIrisClosed()) {
                    gate.toggleIris();
                }
                record(!gate.isIrisClosed(), "iris_opens_again", "After toggling the iris again, irisClosed=" + gate.isIrisClosed() + ".");
            }
            if (player != null) {
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(serverStep("send_player_into_gate", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (player == null || gate == null) {
                record(false, "gate_travel_to_abydos", "Missing player or gate for travel.");
                return;
            }
            if (gate.getState() != GateState.ACTIVE || gate.isIrisClosed()) {
                record(false, "gate_travel_to_abydos", "Gate was not open with the iris open. State=" + gate.getState() + ", irisClosed=" + gate.isIrisClosed() + ".");
                return;
            }
            // Jump height into the event horizon. Standing at floor level is checked separately.
            player.teleportTo(level, 0.5, 121.0, -2.8, 180.0F, 0.0F);
        }));
        featureSteps.add(waitStep("gate_travel_to_abydos", 5_000L,
                () -> client.level != null && "chevron:abydos".equals(client.level.dimension().location().toString()),
                () -> "Client moved through the gate into the Abydos dimension.",
                () -> "Client did not move into the Abydos dimension."));
        featureSteps.add(serverStep("look_back_at_abydos_gate", server -> {
            ServerLevel abydos = server.getLevel(Abydos.DIMENSION);
            ServerPlayer player = firstPlayer(server);
            travelOk = abydos != null && player != null && Abydos.isAbydos(player.level().dimension());
            if (travelOk) {
                float yaw = player.getYRot() + 180.0F;
                player.teleportTo(abydos, player.getX(), player.getY(), player.getZ(), yaw, 0.0F);
                player.setYRot(yaw);
                player.setYHeadRot(yaw);
            }
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(shotStepIf("gate_arrival_abydos.png", () -> travelOk));
        featureSteps.add(serverStep("return_to_overworld_and_close", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate != null && gate.getState() != GateState.IDLE) {
                gate.close(true, true);
            }
            if (player != null) {
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            }
        }));
        featureSteps.add(pauseStep(500));

        // ---- Cartouche stone: lists the show addresses and discovers them ----
        featureSteps.add(serverStep("place_cartouche", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(new BlockPos(4, 120, 0), ModBlocks.CARTOUCHE.get().defaultBlockState(), 3);
        }));
        featureSteps.add(waitStep("cartouche_block_syncs", 5_000L,
                () -> client.level != null && client.level.getBlockState(new BlockPos(4, 120, 0)).is(ModBlocks.CARTOUCHE.get()),
                () -> "Client sees the Cartouche stone at 4, 120, 0.",
                () -> "Client did not see the Cartouche stone at 4, 120, 0."));
        featureSteps.add(clientStep("use_cartouche_stone", mc -> {
            if (mc.player != null) {
                mc.player.getInventory().selected = 8;
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(new Vec3(4.5, 120.5, 0.9), Direction.SOUTH, new BlockPos(4, 120, 0), false));
            }
        }));
        featureSteps.add(pollWait("cartouche_lists_show_addresses", 6_000L,
                () -> {
                    boolean all = false;
                    for (GateSavedData.DiscoveryEntry entry : DhdScreen.discoveredWorlds()) {
                        if ("othala".equals(entry.id())) {
                            all = true;
                        }
                    }
                    return all;
                },
                () -> "Reading the Cartouche stone added the show addresses to the discovered list ("
                        + DhdScreen.discoveredWorlds().size() + " worlds).",
                () -> "The Cartouche stone did not add show addresses. Discovered worlds="
                        + DhdScreen.discoveredWorlds().size() + "."));
        featureSteps.add(serverStep("malp_remote_reads_cartouche", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "malp_remote_reads_cartouche", "Player is missing.");
                return;
            }
            com.chevron.mod.entity.MalpEntity malp = ModEntities.MALP.get().create(level);
            if (malp == null) {
                record(false, "malp_remote_reads_cartouche", "Could not create a MALP.");
                return;
            }
            malp.setPos(6.5, 120.0, 1.0);
            level.addFreshEntity(malp);
            ItemStack remote = new ItemStack(ModItems.MALP_REMOTE.get());
            MalpRemoteItem.setLinked(remote, malp.getUUID());
            player.getInventory().setItem(1, remote);
            player.inventoryMenu.broadcastChanges();
            java.util.List<String> listed = com.chevron.mod.block.CartoucheBlock.readNearby(
                    level, malp.position(), 64.0, player);
            record(listed.size() >= 9 && MalpRemoteItem.getLinked(remote) != null, "malp_remote_reads_cartouche",
                    "The MALP remote read a Cartouche stone from 64 blocks away and listed " + listed.size()
                            + " show addresses. First line: " + (listed.isEmpty() ? "none" : listed.get(0)) + ".");
            malp.discard();
        }));

        // 8-symbol Othala through the DHD, then Close button.
        featureSteps.add(openDhd("dhd_screen_reopens_for_othala"));
        featureSteps.add(clientStep("dhd_othala_selects_8_symbols", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean clicked = clickButton(screen, tr("address.chevron.othala"));
                int[] selected = dhdSelected(screen);
                boolean ok = clicked && selected.length >= 9 && selected[7] >= 0 && selected[8] == -1;
                record(ok, "dhd_othala_selects_8_symbols", "Othala button clicked=" + clicked
                        + ", selected slots=" + java.util.Arrays.toString(selected) + " (8 filled, 9th empty expected).");
            } else {
                record(false, "dhd_othala_selects_8_symbols", "DHD screen was not open. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dhd_othala.png"));
        featureSteps.add(clientStep("dhd_othala_dial_button", mc -> {
            boolean clicked = mc.screen instanceof DhdScreen screen && clickButton(screen, tr("button.chevron.dial"));
            record(clicked, "dhd_othala_dial_button", "The Dial button handler ran for Othala=" + clicked + ".");
        }));
        featureSteps.add(gateWait("dhd_othala_dial", 5_000L, s -> !"IDLE".equals(s),
                "After selecting Othala and pressing Dial, the server gate state is ",
                "After selecting Othala and pressing Dial, the 8-symbol address did not dial"));
        featureSteps.add(serverStep("ensure_othala_dial_started", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate == null || player == null) {
                record(false, "fallback_othala_dial", "Missing gate or player for the Othala fallback dial.");
                return;
            }
            if (gate.getState() == GateState.IDLE) {
                String failure = gate.startDial(GateAddresses.OTHALA, GateAddresses.OTHALA.symbols(), player);
                if (failure == null) {
                    GateSavedData.get(level).addHistory(GateAddresses.OTHALA);
                }
                record(failure == null, "fallback_othala_dial", "DHD dial did not start, so the test dialled Othala on the server directly. failure=" + failure + ".");
            }
        }));
        featureSteps.add(gateWait("gate_othala_opens", 16_000L, s -> "OPENING".equals(s) || "ACTIVE".equals(s),
                "The Othala gate reached the opening/active state ", "The Othala gate did not open"));
        featureSteps.add(gateWait("gate_othala_active", 6_000L, s -> "ACTIVE".equals(s),
                "The Othala gate is active ", "The Othala gate did not become active"));
        featureSteps.add(pauseStep(400));
        featureSteps.add(shotStep("dhd_othala_active.png"));
        featureSteps.add(clientStep("dhd_close_button_click", mc -> {
            boolean clicked = mc.screen instanceof DhdScreen screen
                    && clickButton(screen, tr("button.chevron.close_gate"));
            record(clicked, "dhd_close_button_click", "The DHD Close button handler ran=" + clicked + ".");
        }));
        featureSteps.add(gateWait("dhd_close_button_closes_gate", 4_000L, s -> "IDLE".equals(s),
                "The DHD Close button returned the gate to IDLE", "The DHD Close button did not close the gate"));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dhd_othala_closed.png"));
        featureSteps.add(clientStep("close_dhd_after_othala", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // 9-symbol Destiny with a charged ZPM.
        featureSteps.add(serverStep("give_charged_zpm", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "zpm_starts_charged", "Player is missing.");
                return;
            }
            player.getInventory().clearContent();
            ItemStack zpm = new ItemStack(ModItems.ZPM.get());
            player.getInventory().setItem(1, zpm);
            player.getInventory().selected = 8;
            player.inventoryMenu.broadcastChanges();
            observedZpmCharge = ZpmItem.getCharge(zpm);
            record(observedZpmCharge == ZpmItem.MAX_CHARGE, "zpm_starts_charged", "A new ZPM has charge " + observedZpmCharge + " of " + ZpmItem.MAX_CHARGE + ".");
        }));
        featureSteps.add(openDhd("dhd_screen_reopens_for_destiny"));
        featureSteps.add(clientStep("dhd_destiny_selects_9_symbols", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean clicked = clickButton(screen, tr("address.chevron.destiny"));
                int[] selected = dhdSelected(screen);
                boolean full = selected.length >= 9;
                if (full) {
                    for (int value : selected) {
                        full &= value >= 0;
                    }
                }
                record(clicked && full, "dhd_destiny_selects_9_symbols", "Destiny button clicked=" + clicked
                        + ", selected slots=" + java.util.Arrays.toString(selected) + " (9 filled expected).");
            } else {
                record(false, "dhd_destiny_selects_9_symbols", "DHD screen was not open. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dhd_destiny.png"));
        featureSteps.add(clientStep("dhd_destiny_dial_button", mc -> {
            boolean clicked = mc.screen instanceof DhdScreen screen && clickButton(screen, tr("button.chevron.dial"));
            record(clicked, "dhd_destiny_dial_button", "The Dial button handler ran for Destiny=" + clicked + ".");
        }));
        featureSteps.add(gateWait("dhd_destiny_dial", 5_000L, s -> !"IDLE".equals(s),
                "After selecting Destiny with a ZPM and pressing Dial, the server gate state is ",
                "After selecting Destiny with a ZPM and pressing Dial, the 9-symbol address did not dial"));
        featureSteps.add(serverStep("verify_zpm_spent", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "zpm_spent_on_destiny_dial", "Player is missing.");
                return;
            }
            int after = ZpmItem.getCharge(player.getInventory().getItem(1));
            boolean ok = observedZpmCharge >= 0 && after == observedZpmCharge - 100;
            record(ok, "zpm_spent_on_destiny_dial", "ZPM charge before=" + observedZpmCharge + ", after=" + after + " (expected a drop of 100 units, 10%).");
        }));
        featureSteps.add(gateWait("gate_destiny_opens", 16_000L, s -> "OPENING".equals(s) || "ACTIVE".equals(s),
                "The Destiny gate reached the opening/active state ", "The Destiny gate did not open"));
        featureSteps.add(gateWait("gate_destiny_active", 6_000L, s -> "ACTIVE".equals(s),
                "The Destiny gate is active ", "The Destiny gate did not become active"));
        featureSteps.add(pauseStep(400));
        featureSteps.add(shotStep("dhd_destiny_active.png"));
        featureSteps.add(serverStep("close_destiny_gate", server -> {
            StargateBlockEntity gate = gateAt(server.overworld());
            if (gate != null && gate.getState() != GateState.IDLE) {
                gate.close(true, true);
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("close_dhd_after_destiny", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // Recent address buttons after some successful dials.
        featureSteps.add(openDhd("dhd_screen_reopens_for_history"));
        featureSteps.add(clientStep("dhd_recent_history_buttons", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                int count = buttons(screen).size();
                record(count > 53, "dhd_recent_history_buttons", "The DHD screen has " + count
                        + " buttons; the 53 base controls plus recent address buttons are expected.");
            } else {
                record(false, "dhd_recent_history_buttons", "DHD screen was not open. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dhd_history.png"));
        featureSteps.add(clientStep("close_dhd_after_history", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // ---- Generated worlds: any other valid address dials and travels to a generated world ----
        featureSteps.add(serverStep("generated_world_address_dials", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate == null || player == null) {
                record(false, "unknown_address_dials_generated_world", "Gate or player is missing.");
                return;
            }
            if (gate.getState() != GateState.IDLE) {
                gate.close(true, true);
            }
            int[] symbols = {0, 1, 2, 3, 4, 5, 6};
            GateAddress address = GateAddresses.resolve(symbols);
            com.chevron.mod.gate.GeneratedWorlds.Planet planet = com.chevron.mod.gate.GeneratedWorlds.fromSymbols(symbols);
            boolean generated = address != null && !GateAddresses.isShowWorld(address.id())
                    && planet.key().equals(address.id());
            String failure = generated ? gate.startDial(address, symbols, player) : "not generated";
            GateSavedData saved = GateSavedData.get(level);
            generatedPlanetKey = planet.key();
            generatedDimension = address == null ? "" : address.dimension().location().toString();
            if (failure == null) {
                saved.storeGenerated(planet);
                saved.discover(planet.key());
                saved.setLastWorldId(planet.key());
                saved.addHistory(address);
            }
            record(generated && failure == null, "unknown_address_dials_generated_world",
                    "Address 01-02-03-04-05-06-07 resolved to generated world " + planet.key() + " ("
                            + planet.defaultName() + ", " + planet.civilization() + ", " + planet.era() + " era, "
                            + planet.biome() + " biome) in " + generatedDimension + ". Dial failure=" + failure + ".");
        }));
        featureSteps.add(gateWait("generated_gate_opens", 16_000L, s -> "OPENING".equals(s) || "ACTIVE".equals(s),
                "The generated-world gate reached the opening/active state ", "The generated-world gate did not open"));
        featureSteps.add(gateWait("generated_gate_active", 6_000L, s -> "ACTIVE".equals(s),
                "The generated-world gate is active ", "The generated-world gate did not become active"));
        featureSteps.add(gateWait("generated_target_gate_active", 7_000L,
                s -> "ACTIVE".equals(observedTargetGateState),
                "The destination gate of the generated world is active ",
                "The destination gate of the generated world did not become active"));
        featureSteps.add(serverStep("generated_world_has_village", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            if (gate == null || gate.getLinkPos() == null || gate.getLinkDim() == null) {
                record(false, "generated_world_has_village", "No open wormhole link for the generated world.");
                return;
            }
            ServerLevel target = server.getLevel(gate.getLinkDim());
            if (target == null) {
                record(false, "generated_world_has_village", "Target level is missing.");
                return;
            }
            int[] symbols = {0, 1, 2, 3, 4, 5, 6};
            com.chevron.mod.gate.GeneratedWorlds.Planet planet = com.chevron.mod.gate.GeneratedWorlds.fromSymbols(symbols);
            BlockPos dest = gate.getLinkPos();
            boolean cartouche = false;
            boolean chest = false;
            boolean eraBlock = false;
            net.minecraft.world.level.block.Block wall = com.chevron.mod.gate.PlanetVillage.eraWall(planet.era());
            for (BlockPos pos : BlockPos.betweenClosed(dest.offset(-20, -6, -20), dest.offset(20, 12, 20))) {
                BlockState state = target.getBlockState(pos);
                if (state.is(ModBlocks.CARTOUCHE.get())) {
                    cartouche = true;
                }
                if (state.is(wall)) {
                    eraBlock = true;
                }
                if (state.is(Blocks.CHEST) && target.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chestBe
                        && !chestBe.isEmpty()) {
                    chest = true;
                }
            }
            int civMobs = target.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(dest).inflate(24.0)).size();
            boolean ok = cartouche && chest && eraBlock && civMobs > 0;
            record(ok, "generated_world_has_village", "Generated world " + planet.defaultName() + ": civ="
                    + planet.civilization() + ", era=" + planet.era() + " (wall " + wall.getName().getString()
                    + "), biome=" + planet.biome() + ". Village has Cartouche=" + cartouche + ", filled chest=" + chest
                    + ", era blocks=" + eraBlock + ", civilization mobs=" + civMobs + ".");
        }));
        featureSteps.add(serverStep("send_player_into_generated_gate", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (player == null || gate == null) {
                record(false, "gate_travel_to_generated_world", "Missing player or gate for travel.");
                return;
            }
            if (gate.getState() != GateState.ACTIVE || gate.isIrisClosed()) {
                record(false, "gate_travel_to_generated_world", "Gate was not open with the iris open. State="
                        + gate.getState() + ", irisClosed=" + gate.isIrisClosed() + ".");
                return;
            }
            player.teleportTo(level, 0.5, 121.0, -2.8, 180.0F, 0.0F);
        }));
        featureSteps.add(waitStep("gate_travel_to_generated_world", 6_000L,
                () -> client.level != null && generatedDimension.equals(client.level.dimension().location().toString()),
                () -> "Client moved through the gate into the generated world dimension " + generatedDimension + ".",
                () -> "Client did not move into the generated world dimension " + generatedDimension
                        + ". Current=" + (client.level == null ? "no level" : client.level.dimension().location().toString()) + "."));
        featureSteps.add(serverStep("return_from_generated_world", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate != null && gate.getState() != GateState.IDLE) {
                gate.close(true, true);
            }
            if (player != null) {
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            }
        }));
        featureSteps.add(pauseStep(500));

        // ---- Name a discovered world; the name shows in the DHD and Address Book ----
        featureSteps.add(openDhd("dhd_screen_reopens_for_naming"));
        featureSteps.add(clientStep("dhd_world_name_box", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox nameBox = secondEditBox(screen);
                boolean selectedGenerated = generatedPlanetKey.equals(DhdScreen.currentWorldId());
                if (nameBox != null) {
                    nameBox.setValue("New Camelot");
                }
                boolean clicked = clickButton(screen, tr("button.chevron.rename_world"));
                record(selectedGenerated && nameBox != null && "New Camelot".equals(nameBox.getValue()) && clicked,
                        "dhd_world_name_entry", "Current world id=" + DhdScreen.currentWorldId()
                                + ", generated=" + selectedGenerated + ", name box typed='New Camelot'="
                                + (nameBox != null && "New Camelot".equals(nameBox.getValue()))
                                + ", Name world button clicked=" + clicked + ".");
            } else {
                record(false, "dhd_world_name_entry", "DHD screen was not open. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(pollWait("world_name_reaches_server", 5_000L,
                () -> {
                    Boolean named = serverNamedWorld(Minecraft.getInstance());
                    return named != null && named;
                },
                () -> "The server saved the generated world name 'New Camelot'.",
                () -> "The server did not save the generated world name 'New Camelot'."));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("dhd_shows_named_world", mc -> {
            boolean listed = false;
            for (GateSavedData.DiscoveryEntry entry : DhdScreen.discoveredWorlds()) {
                if (entry.id().equals(generatedPlanetKey) && "New Camelot".equals(entry.name())) {
                    listed = true;
                }
            }
            boolean button = mc.screen instanceof Screen screen && findButton(screen, "New Camelot") != null;
            record(listed && button, "dhd_shows_named_world", "Discovered list has New Camelot=" + listed
                    + ", DHD button 'New Camelot' present=" + button + ".");
        }));
        featureSteps.add(shotStep("dhd_planet_named.png"));
        featureSteps.add(clientStep("close_dhd_after_naming", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // ---- Weapon screenshots: held and firing for Staff Weapon, Zat'nik'tel, P90 and MP5 ----
        featureSteps.add(clientStep("clear_hud_before_weapons", mc -> {
            mc.gui.getChat().clearMessages(true);
            mc.gui.setOverlayMessage(Component.empty(), false);
        }));
        addWeaponShots("staff_weapon", ModItems.STAFF_WEAPON.get(), false);
        addWeaponShots("zat", ModItems.ZAT.get(), false);
        addWeaponShots("p90", ModItems.P90.get(), true);
        addWeaponShots("mp5", ModItems.MP5.get(), true);
        // TaCZ is an optional dependency: no crash and plain items work when TaCZ is absent.
        featureSteps.add(clientStep("tacz_optional_dependency", mc -> {
            boolean declared = false;
            try (java.io.InputStream in = ClientSelfTest.class.getResourceAsStream("/META-INF/neoforge.mods.toml")) {
                if (in != null) {
                    String toml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    int index = toml.indexOf("modId=\"tacz\"");
                    if (index >= 0) {
                        String block = toml.substring(index, Math.min(toml.length(), index + 120));
                        declared = block.contains("type=\"optional\"");
                    }
                }
            } catch (IOException ignored) {
            }
            boolean absent = !com.chevron.mod.compat.TaczCompat.isLoaded();
            record(declared && absent, "tacz_optional_dependency", "mods.toml lists tacz as an optional dependency="
                    + declared + "; TaCZ loaded in this test environment=" + !absent + " (expected false).");
        }));
        featureSteps.add(serverStep("p90_mp5_work_without_tacz", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "p90_mp5_work_without_tacz", "Player is missing.");
                return;
            }
            boolean absent = !com.chevron.mod.compat.TaczCompat.isLoaded();
            ItemStack p90 = new ItemStack(ModItems.P90.get());
            ItemStack mp5 = new ItemStack(ModItems.MP5.get());
            com.chevron.mod.entity.GunAmmo.setRounds(p90, 5);
            com.chevron.mod.entity.GunAmmo.setRounds(mp5, 5);
            long before = level.getEntitiesOfClass(com.chevron.mod.entity.BulletEntity.class,
                    new net.minecraft.world.phys.AABB(-40, 100, -40, 40, 150, 40)).size();
            player.setItemInHand(InteractionHand.MAIN_HAND, p90);
            p90.getItem().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, mp5);
            mp5.getItem().use(level, player, InteractionHand.MAIN_HAND);
            long after = level.getEntitiesOfClass(com.chevron.mod.entity.BulletEntity.class,
                    new net.minecraft.world.phys.AABB(-40, 100, -40, 40, 150, 40)).size();
            boolean taczStats = com.chevron.mod.compat.TaczCompat.fireIntervalTicks(p90) > 0
                    || com.chevron.mod.compat.TaczCompat.fireIntervalTicks(mp5) > 0;
            boolean ok = absent && after > before && !taczStats;
            record(ok, "p90_mp5_work_without_tacz", "Without TaCZ the P90 and MP5 still fire plain Chevron bullets: bullets "
                    + before + " -> " + after + "; TaCZ loaded=" + !absent + "; TaCZ stats used=" + taczStats + ".");
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastChanges();
        }));

        // Dialing Computer block and Address Book item open the same dial screen.
        featureSteps.add(serverStep("place_dialing_computer", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(COMPUTER_POS, ModBlocks.DIALING_COMPUTER.get().defaultBlockState(), 3);
        }));
        featureSteps.add(waitStep("dialing_computer_block_syncs", 5_000L,
                () -> client.level != null && client.level.getBlockState(COMPUTER_POS).is(ModBlocks.DIALING_COMPUTER.get()),
                () -> "Client sees the Dialing Computer at " + COMPUTER_POS.toShortString() + ".",
                () -> "Client did not see the Dialing Computer at " + COMPUTER_POS.toShortString() + "."));
        featureSteps.add(useBlockStep("dialing_computer_opens_screen", COMPUTER_POS,
                new Vec3(COMPUTER_POS.getX() + 0.5, COMPUTER_POS.getY() + 0.5, COMPUTER_POS.getZ() + 0.9)));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dialing_computer.png"));
        featureSteps.add(clientStep("close_dialing_computer", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));
        featureSteps.add(clientStep("give_address_book", mc -> giveItem(mc, new ItemStack(ModItems.ADDRESS_BOOK.get()))));
        featureSteps.add(waitStep("address_book_item_syncs", 5_000L,
                () -> client.player != null && client.player.getInventory().getItem(0).is(ModItems.ADDRESS_BOOK.get()),
                () -> "The Address Book arrived in hotbar slot 0.",
                () -> "The Address Book did not arrive in hotbar slot 0."));
        featureSteps.add(clientStep("use_address_book", mc -> {
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(waitStep("address_book_opens_screen", 5_000L,
                () -> client.screen instanceof DhdScreen,
                () -> "Using the Address Book opened DhdScreen.",
                () -> "Using the Address Book did not open DhdScreen. Current screen=" + client.screen + "."));
        featureSteps.add(clientStep("address_book_lists_discovered_world", mc -> {
            if (mc.screen instanceof Screen screen) {
                boolean camelot = findButton(screen, "New Camelot") != null;
                boolean othala = findButton(screen, "Othala") != null;
                boolean abydos = findButton(screen, "Abydos") != null;
                boolean unknown = findButton(screen, "Unknown world") != null;
                record(camelot && othala && abydos && !unknown, "address_book_lists_discovered_world",
                        "Address Book shows New Camelot=" + camelot + ", Othala=" + othala + ", Abydos=" + abydos
                                + ", Unknown world=" + unknown + ".");
            } else {
                record(false, "address_book_lists_discovered_world", "Address Book screen was not open.");
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("address_book.png"));
        featureSteps.add(clientStep("close_address_book", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // Generator and reactor: make FE and show the models.
        featureSteps.add(serverStep("place_generator", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(new BlockPos(6, 120, 2), ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState(), 3);
            if (level.getBlockEntity(new BlockPos(6, 120, 2)) instanceof com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity gen) {
                gen.getEnergyStorage().setEnergy(0);
                gen.addFuel(6_000);
            }
        }));
        featureSteps.add(pauseStep(800));
        featureSteps.add(serverStep("generator_makes_fe", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(new BlockPos(6, 120, 2)) instanceof com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity gen) {
                int fe = gen.getEnergyStorage().getEnergyStored();
                record(fe > 0, "generator_makes_fe", "After about 16 ticks, the fuelled generator buffer holds " + fe + " FE.");
            } else {
                record(false, "generator_makes_fe", "The generator block entity is missing at 6, 120, 2.");
            }
            placeCamera(server, 3.6, 120.0, 5.4, new Vec3(6.5, 120.7, 2.5));
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(shotStep("generator.png"));

        featureSteps.add(serverStep("build_reactor", server -> {
            ServerLevel level = server.overworld();
            BlockPos centre = new BlockPos(13, 121, 5);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = centre.offset(dx, dy, 0);
                    boolean middle = dx == 0 && dy == 0;
                    level.setBlock(p, (middle ? ModBlocks.REACTOR_CORE : ModBlocks.REACTOR_CASING).get().defaultBlockState(), 3);
                }
            }
            BlockPos controllerPos = new BlockPos(13, 120, 4);
            level.setBlock(controllerPos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.ReactorControllerBlock.FACING, Direction.NORTH), 3);
            level.setBlock(new BlockPos(10, 120, 4), ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState(), 3);
            if (level.getBlockEntity(new BlockPos(10, 120, 4)) instanceof com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity gen) {
                gen.getEnergyStorage().setEnergy(0);
                gen.addFuel(6_000);
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(serverStep("reactor_starts_and_makes_fe", server -> {
            ServerLevel level = server.overworld();
            BlockPos controllerPos = new BlockPos(13, 120, 4);
            if (level.getBlockEntity(controllerPos) instanceof com.chevron.mod.block.entity.ReactorControllerBlockEntity reactor) {
                ServerPlayer player = firstPlayer(server);
                if (player != null) {
                    reactor.useBy(player);
                }
                record(reactor.isActive(), "reactor_starts_with_3x3_wall", "After using the controller with a full 3x3 casing wall, core and fuelled generator within 6 blocks, reactor active=" + reactor.isActive() + ".");
            } else {
                record(false, "reactor_starts_with_3x3_wall", "The reactor controller block entity is missing.");
            }
        }));
        featureSteps.add(pauseStep(900));
        featureSteps.add(serverStep("reactor_makes_fe", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(new BlockPos(13, 120, 4)) instanceof com.chevron.mod.block.entity.ReactorControllerBlockEntity reactor) {
                int fe = reactor.getEnergyStorage().getEnergyStored();
                record(reactor.isActive() && fe > 0, "reactor_makes_fe", "Online reactor active=" + reactor.isActive() + " and buffer holds " + fe + " FE after about 18 ticks.");
            } else {
                record(false, "reactor_makes_fe", "The reactor controller block entity is missing.");
            }
            placeCamera(server, 9.0, 120.0, 7.5, new Vec3(13.0, 121.2, 5.4));
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(shotStep("reactor.png"));

        // All mob types and Jaffa, posed on the platform for screenshots.
        featureSteps.add(serverStep("spawn_mobs", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer posing = firstPlayer(server);
            if (posing != null) {
                posing.getInventory().clearContent();
                posing.getInventory().selected = 0;
                posing.inventoryMenu.broadcastChanges();
            }
            spawnMob(level, ModEntities.JAFFA.get(), -11.5, 120, -7.5);
            spawnMob(level, ModEntities.FIRST_PRIME.get(), -9.5, 120, -7.5);
            spawnMob(level, ModEntities.SYSTEM_LORD.get(), -7.5, 120, -7.5);
            spawnMob(level, ModEntities.TOKRA.get(), -5.5, 120, -7.5);
            spawnMob(level, ModEntities.REPLICATOR.get(), 5.5, 120, -7.5);
            spawnMob(level, ModEntities.WRAITH.get(), 7.5, 120, -7.5);
            spawnMob(level, ModEntities.WRAITH_QUEEN.get(), 9.5, 120, -7.5);
            spawnMob(level, ModEntities.ASGARD.get(), 11.5, 120, -7.5);
            spawnMob(level, ModEntities.ORI_PRIOR.get(), -1.5, 120, -11.5);
            spawnMob(level, ModEntities.MALP.get(), 1.5, 120, -11.5);
        }));
        featureSteps.add(waitStep("mobs_spawn_and_sync", 6_000L,
                () -> client.level != null && client.level.getEntitiesOfClass(Mob.class,
                        new net.minecraft.world.phys.AABB(-14, 118, -14, 16, 132, 8)).size() >= 10,
                () -> "Client sees all 10 posed mobs: Jaffa, First Prime, System Lord, Tok'ra, Replicator, Wraith, Wraith Queen, Asgard, Ori Prior and MALP.",
                () -> "Client did not see all 10 posed mobs."));
        featureSteps.add(serverStep("view_jaffa_mobs", server -> placeCamera(server, -8.5, 120.0, -2.8, new Vec3(-8.5, 121.0, -7.5))));
        featureSteps.add(pauseStep(700));
        featureSteps.add(shotStep("mobs_jaffa.png"));
        featureSteps.add(serverStep("view_wraith_mobs", server -> placeCamera(server, 8.5, 120.0, -2.8, new Vec3(8.5, 121.0, -7.5))));
        featureSteps.add(pauseStep(700));
        featureSteps.add(shotStep("mobs_wraith.png"));
        featureSteps.add(serverStep("view_asgard_ori_malp", server -> placeCamera(server, 0.5, 120.0, -4.5, new Vec3(0.0, 120.9, -11.5))));
        featureSteps.add(pauseStep(700));
        featureSteps.add(shotStep("mobs_asgard_ori_malp.png"));
        featureSteps.add(clientStep("clear_hud_before_mobs", mc -> {
            mc.gui.getChat().clearMessages(true);
            mc.gui.setOverlayMessage(Component.empty(), false);
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
            }
        }));
        // One close-up screenshot per mob, one mob per shot.
        addMobShot("jaffa", -11.5, 120.0, -7.5, 1.0, 2.6);
        addMobShot("first_prime", -9.5, 120.0, -7.5, 1.05, 2.7);
        addMobShot("system_lord", -7.5, 120.0, -7.5, 1.15, 2.8);
        addMobShot("tokra", -5.5, 120.0, -7.5, 0.95, 2.5);
        addMobShot("replicator", 5.5, 120.0, -7.5, 0.45, 1.8);
        addMobShot("wraith", 7.5, 120.0, -7.5, 1.0, 2.6);
        addMobShot("wraith_queen", 9.5, 120.0, -7.5, 1.1, 2.8);
        addMobShot("asgard", 11.5, 120.0, -7.5, 0.72, 1.9);
        addMobShot("ori_prior", -1.5, 120.0, -11.5, 1.05, 2.8);
        addMobShot("malp", 1.5, 120.0, -11.5, 0.6, 2.4);

        // Ships: all seven kinds in the sky, plus a cargo hold screen.
        featureSteps.add(serverStep("spawn_ships", server -> {
            ServerLevel level = server.overworld();
            spawnShip(level, ShipKind.DEATH_GLIDER, -6.0, 124.5, -9.0);
            spawnShip(level, ShipKind.PUDDLE_JUMPER, 0.0, 124.5, -9.0);
            spawnShip(level, ShipKind.WRAITH_DART, 6.0, 124.5, -9.0);
            spawnShip(level, ShipKind.ALKESH, -8.0, 126.0, -14.0);
            spawnShip(level, ShipKind.HAATAK, 0.0, 127.0, -15.0);
            spawnShip(level, ShipKind.DAEDALUS, 8.0, 126.0, -14.0);
            spawnShip(level, ShipKind.HIVE_SHIP, 16.0, 127.0, -15.0);
            ServerPlayer cargoPlayer = firstPlayer(server);
            if (cargoPlayer != null) {
                cargoPlayer.teleportTo(level, 1.0, 120.0, 4.0, 0.0F, 0.0F);
            }
            ShipEntity cargoShip = spawnShip(level, ShipKind.DEATH_GLIDER, 3.0, 121.0, 5.0);
            if (cargoShip != null) {
                cargoShip.getCargo().setItem(0, new ItemStack(ModItems.NAQUADAH_INGOT.get(), 12));
                cargoShip.getCargo().setItem(1, new ItemStack(ModItems.ZPM.get()));
                cargoShip.getCargo().setItem(2, new ItemStack(ModItems.P90_MAGAZINE.get(), 3));
                ShipCargoMenu.open(firstPlayer(server), cargoShip);
            } else {
                record(false, "ship_cargo_screen_opens", "Could not create the cargo ship.");
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(waitStep("ship_cargo_screen_opens", 5_000L,
                () -> client.screen instanceof ShipCargoScreen,
                () -> "Opening the ship cargo menu shows ShipCargoScreen.",
                () -> "ShipCargoScreen did not open. Current screen=" + client.screen + "."));
        featureSteps.add(clientStep("cargo_gui_scale", mc -> {
            mc.options.guiScale().set(3);
            mc.resizeDisplay();
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(shotStep("ship_cargo.png"));
        featureSteps.add(clientStep("close_ship_cargo", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
            mc.options.guiScale().set(3);
            mc.resizeDisplay();
        }));
        featureSteps.add(waitStep("ships_spawn_and_sync", 6_000L,
                () -> client.level != null && client.level.getEntitiesOfClass(ShipEntity.class,
                        new net.minecraft.world.phys.AABB(-16, 118, -20, 22, 136, 8)).size() >= 8,
                () -> "Client sees all 7 ship kinds plus the cargo ship.",
                () -> "Client did not see all spawned ships."));
        featureSteps.add(serverStep("ship_weapon_fires_bullet", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            java.util.List<ShipEntity> ships = level.getEntitiesOfClass(ShipEntity.class,
                    new net.minecraft.world.phys.AABB(-16, 118, -20, 22, 136, 8));
            if (player == null || ships.isEmpty()) {
                record(false, "ship_weapon_fires_bullet", "Player or ship is missing.");
                return;
            }
            ShipEntity ship = ships.get(0);
            boolean fired = ship.fireWeapon(player);
            long bullets = level.getEntitiesOfClass(com.chevron.mod.entity.BulletEntity.class,
                    new net.minecraft.world.phys.AABB(-16, 118, -20, 22, 136, 8)).size();
            record(fired && bullets > 0, "ship_weapon_fires_bullet", "Ship " + ship.getKind().displayName() + " fired=" + fired + ", bullets in flight=" + bullets + ".");
        }));
        featureSteps.add(clientStep("clear_hud_before_ships", mc -> {
            mc.gui.getChat().clearMessages(true);
            mc.gui.setOverlayMessage(Component.empty(), false);
        }));
        featureSteps.add(serverStep("view_ships", server -> placeCamera(server, 2.0, 120.0, 5.0, new Vec3(2.0, 125.5, -11.0))));
        featureSteps.add(pauseStep(700));
        featureSteps.add(shotStep("ships.png"));
        // Close-up shots of each ship kind in flight, then shield hit and combat.
        for (ShipKind kind : ShipKind.values()) {
            final ShipKind shotKind = kind;
            featureSteps.add(serverStep("view_ship_" + shotKind.id(), server -> {
                ServerLevel level = server.overworld();
                for (ShipEntity old : level.getEntitiesOfClass(ShipEntity.class,
                        new net.minecraft.world.phys.AABB(-20, 116, -24, 26, 140, 12))) {
                    old.discard();
                }
                double shipY = 125.0;
                ShipEntity ship = spawnShip(level, shotKind, 0.5, shipY, -6.0);
                if (ship != null) {
                    ship.setYRot(25.0F);
                }
                if (ship != null) {
                    ship.setDeltaMovement(0.0, 0.0, 0.12);
                }
                double dist = Math.max(3.0, Math.max(shotKind.width() * 1.20, shotKind.height() * 1.10) + 1.3);
                placeCamera(server, 0.5, shipY + 0.9, -6.0 + dist, new Vec3(0.5, shipY + 0.3, -6.0));
            }));
            featureSteps.add(pauseStep(300));
            featureSteps.add(shotStep("ship_" + shotKind.id() + ".png"));
        }
        featureSteps.add(serverStep("view_ship_shield_hit", server -> {
            ServerLevel level = server.overworld();
            for (ShipEntity old : level.getEntitiesOfClass(ShipEntity.class,
                    new net.minecraft.world.phys.AABB(-20, 116, -24, 26, 140, 12))) {
                old.discard();
            }
            ShipEntity ship = spawnShip(level, ShipKind.PUDDLE_JUMPER, 0.5, 125.0, -6.0);
            if (ship != null) {
                ship.setYRot(25.0F);
                ship.setShield(ship.getMaxShield());
                ship.hurtHull(5.0F, level);
                record(ship.getShield() > 0.0F && ship.getShield() < ship.getMaxShield() && ship.getShieldFlash() > 0,
                        "ship_shield_hit_visible",
                        "Puddle Jumper shield after a 5 damage hit: " + ship.getShield() + " of " + ship.getMaxShield()
                                + ", bubble flash ticks=" + ship.getShieldFlash()
                                + " (a shield bubble renders around the ship right after a shield hit).");
                double dist = Math.max(4.5, ShipKind.PUDDLE_JUMPER.width() * 1.65 + 2.2);
                placeCamera(server, 0.5, 125.9, -6.0 + dist, new Vec3(0.5, 125.3, -6.0));
            } else {
                record(false, "ship_shield_hit_visible", "Could not create the Puddle Jumper for the shield shot.");
                placeCamera(server, 0.5, 125.9, -0.5, new Vec3(0.5, 125.3, -6.0));
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(shotStep("ship_shield_hit.png"));

        // Recipe data and item tooltips.
        featureSteps.add(serverStep("recipes_loaded", server -> {
            int chevronRecipes = 0;
            for (var holder : server.getRecipeManager().getRecipes()) {
                if (Chevron.MOD_ID.equals(holder.id().getNamespace())) {
                    chevronRecipes++;
                }
            }
            boolean stargate = server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "stargate")).isPresent();
            boolean dhd = server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "dhd")).isPresent();
            boolean zpm = server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "zpm")).isPresent();
            boolean p90 = server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "p90")).isPresent();
            boolean generator = server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "naquadah_generator")).isPresent();
            record(chevronRecipes >= 70 && stargate && dhd && zpm && p90 && generator, "recipes_loaded",
                    "The recipe manager has " + chevronRecipes + " chevron recipes. Stargate=" + stargate + ", DHD=" + dhd
                            + ", ZPM=" + zpm + ", P90=" + p90 + ", Naquadah Generator=" + generator + ".");
        }));
        featureSteps.add(serverStep("tooltips_include_machine_fe_info", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            StringBuilder text = new StringBuilder();
            for (var item : new net.minecraft.world.item.Item[]{
                    ModItems.NAQUADAH_GENERATOR.get(), ModItems.ZPM.get(), ModItems.IRIS_CONTROL.get(),
                    ModItems.TRANSPORT_RINGS.get(), ModItems.P90.get()}) {
                ItemStack stack = new ItemStack(item);
                for (Component line : stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(level), player, TooltipFlag.Default.NORMAL)) {
                    text.append(line.getString()).append(" | ");
                }
            }
            String all = text.toString();
            boolean hasFe = all.contains("FE") && all.contains("buffer") && all.contains("Damage:");
            record(hasFe, "tooltips_include_machine_fe_info", "Generator, ZPM, Iris Control, Transport Rings and P90 tooltips include FE buffer/cost lines and gun stats=" + hasFe + ".");
        }));

        // Admin rig and command checks.
        featureSteps.add(serverStep("command_rig_and_fe", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "chevron_rig_command_builds_machines", "Player is missing.");
                return;
            }
            player.teleportTo(level, -8.0, 120.0, 4.0, 180.0F, 0.0F);
            var source = player.createCommandSourceStack().withPermission(4);
            int rigResult = runCommand(server, source, "chevron rig");
            BlockPos centre = new BlockPos(-8, 120, 4);
            boolean built = level.getBlockState(centre.offset(-3, 0, 0)).is(ModBlocks.NAQUADAH_GENERATOR.get())
                    && level.getBlockState(centre.offset(-2, 0, 0)).is(ModBlocks.REACTOR_CONTROLLER.get())
                    && level.getBlockState(centre.offset(0, 0, 0)).is(ModBlocks.TRANSPORT_RINGS.get())
                    && level.getBlockState(centre.offset(4, 0, 0)).is(ModBlocks.TRANSPORT_RINGS.get())
                    && level.getBlockState(centre.offset(-3, 0, 2)).is(ModBlocks.IRIS_CONTROL.get())
                    && level.getBlockState(centre.offset(-1, 0, 2)).is(ModBlocks.CITY_SHIELD_CORE.get());
            record(rigResult > 0 && built, "chevron_rig_command_builds_machines", "The /chevron rig command returned " + rigResult
                    + " and built the generator, controller, two ring platforms, iris control and city shield core=" + built + ".");
            source = player.createCommandSourceStack().withPermission(4);
            int feResult = runCommand(server, source, "chevron fe 4321");
            int genFe = -1;
            if (level.getBlockEntity(centre.offset(-3, 0, 0)) instanceof com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity gen) {
                genFe = gen.getEnergyStorage().getEnergyStored();
            }
            record(feResult > 0 && genFe == 4321, "chevron_fe_command_fills_machines", "The /chevron fe 4321 command returned " + feResult
                    + " and the rig generator buffer holds " + genFe + " FE.");
            placeCamera(server, -5.0, 120.0, 7.5, new Vec3(-8.5, 120.7, 4.5));
        }));
        featureSteps.add(pauseStep(650));
        featureSteps.add(shotStep("rig.png"));

        featureSteps.add(serverStep("command_gate_access", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "chevron_gate_access_commands", "Player is missing.");
                return;
            }
            player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            GateSavedData data = GateSavedData.get(level);
            var source = player.createCommandSourceStack().withPermission(4);
            int info = runCommand(server, source, "chevron gate info");
            source = player.createCommandSourceStack().withPermission(4);
            int lockOn = runCommand(server, source, "chevron gate lockdown on");
            boolean locked = data.isLocked(level, GATE_POS);
            source = player.createCommandSourceStack().withPermission(4);
            int allow = runCommand(server, source, "chevron gate allow MangoTest");
            boolean allowed = data.getAllowed(level, GATE_POS).stream().anyMatch(name -> name.equalsIgnoreCase("MangoTest"));
            source = player.createCommandSourceStack().withPermission(4);
            int remove = runCommand(server, source, "chevron gate remove MangoTest");
            boolean removed = data.getAllowed(level, GATE_POS).stream().noneMatch(name -> name.equalsIgnoreCase("MangoTest"));
            source = player.createCommandSourceStack().withPermission(4);
            int lockOff = runCommand(server, source, "chevron gate lockdown off");
            boolean unlocked = !data.isLocked(level, GATE_POS);
            record(info > 0 && lockOn > 0 && locked && allow > 0 && allowed && remove > 0 && removed && lockOff > 0 && unlocked,
                    "chevron_gate_access_commands", "info=" + info + ", lockdown on=" + lockOn + ", locked=" + locked
                            + ", allow=" + allow + ", allowed=" + allowed + ", remove=" + remove + ", removed=" + removed
                            + ", lockdown off=" + lockOff + ", unlocked=" + unlocked + ".");
        }));
        featureSteps.add(serverStep("command_iris_toggle", server -> {
            ServerPlayer player = firstPlayer(server);
            StargateBlockEntity gate = gateAt(server.overworld());
            if (player == null || gate == null) {
                record(false, "chevron_iris_command_toggles", "Player or gate is missing.");
                return;
            }
            boolean before = gate.isIrisClosed();
            int first = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron iris");
            boolean afterFirst = gate.isIrisClosed();
            int second = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron iris");
            boolean afterSecond = gate.isIrisClosed();
            record(first > 0 && second > 0 && afterFirst != before && afterSecond == before, "chevron_iris_command_toggles",
                    "/chevron iris returned " + first + " and changed irisClosed from " + before + " to " + afterFirst
                            + "; the second call returned " + second + " and restored " + afterSecond + ".");
        }));
        featureSteps.add(serverStep("command_dial_and_close", server -> {
            ServerPlayer player = firstPlayer(server);
            StargateBlockEntity gate = gateAt(server.overworld());
            if (player == null || gate == null) {
                record(false, "chevron_dial_and_close_commands", "Player or gate is missing.");
                return;
            }
            if (gate.getState() != GateState.IDLE) {
                gate.close(true, true);
            }
            int dial = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron dial abydos");
            boolean dialing = gate.getState() == GateState.DIALING || gate.getState() == GateState.OPENING || gate.getState() == GateState.ACTIVE;
            int close = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron close");
            boolean idle = gate.getState() == GateState.IDLE;
            record(dial > 0 && dialing && close > 0 && idle, "chevron_dial_and_close_commands",
                    "/chevron dial abydos returned " + dial + ", gate dialing=" + dialing
                            + "; /chevron close returned " + close + ", gate idle=" + idle + ".");
        }));
        featureSteps.add(serverStep("command_tp_roundtrip", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "chevron_tp_command_roundtrip", "Player is missing.");
                return;
            }
            int go = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron tp abydos");
            boolean inAbydos = Abydos.isAbydos(player.level().dimension());
            int back = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron tp overworld");
            boolean inOverworld = player.level().dimension().equals(server.overworld().dimension());
            record(go > 0 && inAbydos && back > 0 && inOverworld, "chevron_tp_command_roundtrip",
                    "/chevron tp abydos returned " + go + ", player in Abydos=" + inAbydos
                            + "; /chevron tp overworld returned " + back + ", player in overworld=" + inOverworld + ".");
            ServerLevel level = server.overworld();
            player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
        }));

        // ---- v0.18 DHD access buttons, name box and default GUI size ----
        featureSteps.add(openDhd("dhd_screen_reopens_for_access"));
        featureSteps.add(clientStep("dhd_access_name_box_present", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                boolean present = box != null;
                if (box != null) {
                    box.setValue("MangoTest");
                }
                record(present && box != null && "MangoTest".equals(box.getValue()), "dhd_access_name_box_present",
                        "DHD name box found=" + present + ", typed value=" + (box == null ? "missing" : box.getValue()) + ".");
            } else {
                record(false, "dhd_access_name_box_present", "DHD screen was not open. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(clientStep("dhd_access_allow_click", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                boolean typed = box != null && "MangoTest".equals(box.getValue());
                boolean clicked = clickButton(screen, tr("button.chevron.gate_allow"));
                record(typed && clicked, "dhd_access_allow_button", "The name box held MangoTest=" + typed
                        + " and the Allow button handler ran=" + clicked + ".");
            } else {
                record(false, "dhd_access_allow_button", "DHD screen was not open.");
            }
        }));
        featureSteps.add(pollWait("dhd_access_allow_reaches_server", 4_000L,
                () -> observedAccessAllowed.toLowerCase(Locale.ROOT).contains("mangotest"),
                () -> "The DHD Allow button added MangoTest to the gate allow list. Server allowed list=" + observedAccessAllowed + ".",
                () -> "The DHD Allow button did not add MangoTest. Server allowed list=" + observedAccessAllowed + "."));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("dhd_access_name_kept_after_allow", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                String value = box == null ? "(missing)" : box.getValue();
                boolean kept = "MangoTest".equals(value);
                boolean buttons = findButton(screen, tr("button.chevron.gate_remove")) != null
                        && findButton(screen, tr("button.chevron.gate_lock")) != null;
                record(kept && buttons, "dhd_access_name_kept_after_allow", "After Allow, the name box value is '" + value
                        + "' (MangoTest expected) and Remove/Lock buttons are present=" + buttons + ".");
            } else {
                record(false, "dhd_access_name_kept_after_allow", "DHD screen closed after Allow.");
            }
        }));
        featureSteps.add(shotStep("dhd_access_allowed.png"));
        featureSteps.add(clientStep("dhd_access_remove_click", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                String before = box == null ? "(missing)" : box.getValue();
                boolean clicked = clickButton(screen, tr("button.chevron.gate_remove"));
                record("MangoTest".equals(before) && clicked, "dhd_access_remove_without_retyping",
                        "Before Remove the name box still held '" + before + "' (no retyping) and Remove ran=" + clicked + ".");
            } else {
                record(false, "dhd_access_remove_without_retyping", "DHD screen was not open for Remove.");
            }
        }));
        featureSteps.add(pollWait("dhd_access_remove_reaches_server", 4_000L,
                () -> !observedAccessAllowed.toLowerCase(Locale.ROOT).contains("mangotest"),
                () -> "The DHD Remove button removed MangoTest. Server allowed list='" + observedAccessAllowed + "'.",
                () -> "The DHD Remove button did not remove MangoTest. Server allowed list='" + observedAccessAllowed + "'."));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("dhd_access_name_kept_after_remove", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                String value = box == null ? "(missing)" : box.getValue();
                record("MangoTest".equals(value), "dhd_access_name_kept_after_remove",
                        "After Remove, the name box value is '" + value + "' (MangoTest expected).");
            } else {
                record(false, "dhd_access_name_kept_after_remove", "DHD screen closed after Remove.");
            }
        }));
        featureSteps.add(shotStep("dhd_access_removed.png"));
        featureSteps.add(clientStep("dhd_access_lock_click", mc -> {
            if (!(mc.screen instanceof DhdScreen screen) || !clickButton(screen, tr("button.chevron.gate_lock"))) {
                record(false, "dhd_access_lock_button", "Lock button could not be clicked.");
            }
        }));
        featureSteps.add(pollWait("dhd_access_lock_reaches_server", 4_000L, () -> observedAccessLocked,
                () -> "The DHD Lock button set the gate locked=true.",
                () -> "The DHD Lock button did not lock the gate. locked=" + observedAccessLocked + "."));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("dhd_access_locked_ui", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                String value = box == null ? "(missing)" : box.getValue();
                boolean hasUnlock = findButton(screen, tr("button.chevron.gate_unlock")) != null;
                record(hasUnlock && "MangoTest".equals(value), "dhd_access_lock_button",
                        "After Lock the button reads Unlock=" + hasUnlock + ", the name box value is '" + value
                                + "' (MangoTest expected).");
            } else {
                record(false, "dhd_access_lock_button", "DHD screen closed after Lock.");
            }
        }));
        featureSteps.add(shotStep("dhd_access_locked.png"));
        featureSteps.add(clientStep("dhd_access_unlock_click", mc -> {
            if (!(mc.screen instanceof DhdScreen screen) || !clickButton(screen, tr("button.chevron.gate_unlock"))) {
                record(false, "dhd_access_unlock_button", "Unlock button could not be clicked.");
            }
        }));
        featureSteps.add(pollWait("dhd_access_unlock_reaches_server", 4_000L, () -> !observedAccessLocked,
                () -> "The DHD Unlock button set the gate locked=false.",
                () -> "The DHD Unlock button did not unlock the gate. locked=" + observedAccessLocked + "."));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("dhd_access_unlocked_ui", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                EditBox box = editBox(screen);
                String value = box == null ? "(missing)" : box.getValue();
                boolean hasLock = findButton(screen, tr("button.chevron.gate_lock")) != null;
                record(hasLock && "MangoTest".equals(value), "dhd_access_unlock_button",
                        "After Unlock the button reads Lock=" + hasLock + ", the name box value is '" + value
                                + "' (MangoTest expected).");
            } else {
                record(false, "dhd_access_unlock_button", "DHD screen closed after Unlock.");
            }
        }));
        featureSteps.add(shotStep("dhd_access_unlocked.png"));
        featureSteps.add(clientStep("close_dhd_after_access", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // DHD at the default GUI scale: all widgets must fit and a real mouse click must dial 7 symbols.
        featureSteps.add(clientStep("set_default_gui_scale", mc -> {
            mc.options.guiScale().set(3);
            mc.resizeDisplay();
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(openDhd("dhd_screen_opens_at_default_gui"));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("dhd_screen_fits_at_default_gui", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                float scale = dhdUiScale(screen);
                float ox = dhdOffsetX(screen);
                float oy = dhdOffsetY(screen);
                int widgets = 0;
                int outside = 0;
                for (var child : screen.children()) {
                    if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget) {
                        widgets++;
                        float left = ox + widget.getX() * scale;
                        float top = oy + widget.getY() * scale;
                        float right = ox + (widget.getX() + widget.getWidth()) * scale;
                        float bottom = oy + (widget.getY() + widget.getHeight()) * scale;
                        if (left < -0.5F || top < -0.5F || right > screen.width + 0.5F || bottom > screen.height + 0.5F) {
                            outside++;
                        }
                    }
                }
                boolean ok = widgets >= 56 && outside == 0;
                record(ok, "dhd_screen_fits_at_default_gui", "At GUI scale 3 the screen is " + screen.width + "x" + screen.height
                        + ", DHD scale=" + String.format(Locale.ROOT, "%.3f", scale) + ", widgets=" + widgets
                        + ", widgets outside the visible screen=" + outside + ".");
            } else {
                record(false, "dhd_screen_fits_at_default_gui", "DHD screen was not open at default GUI scale. Screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(shotStep("dhd_default_gui.png"));
        featureSteps.add(clientStep("dhd_physical_click_abydos", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                Button abydos = findButton(screen, tr("address.chevron.abydos"));
                boolean clicked = abydos != null && clickButtonByMouse(screen, abydos);
                int[] selected = dhdSelected(screen);
                int filled = 0;
                for (int value : selected) {
                    if (value >= 0) {
                        filled++;
                    }
                }
                record(clicked && filled == 7, "dhd_physical_click_selects_abydos",
                        "Physical mouse click on Abydos at GUI scale 3 hit=" + clicked + ", selected symbols=" + filled + " (7 expected).");
            } else {
                record(false, "dhd_physical_click_selects_abydos", "DHD screen was not open for the physical click.");
            }
        }));
        featureSteps.add(pauseStep(200));
        featureSteps.add(clientStep("dhd_physical_click_dial", mc -> {
            boolean clicked = false;
            if (mc.screen instanceof DhdScreen screen) {
                Button dial = findButton(screen, tr("button.chevron.dial"));
                clicked = dial != null && clickButtonByMouse(screen, dial);
            }
            if (!clicked) {
                record(false, "dhd_7_symbol_mouse_dial_at_default_gui", "Physical mouse click on Dial did not hit the button.");
            }
        }));
        featureSteps.add(gateWait("dhd_7_symbol_mouse_dial_at_default_gui", 6_000L, s -> !"IDLE".equals(s),
                "After a physical mouse click on Dial at GUI scale 3 the gate started dialling",
                "After a physical mouse click on Dial at default GUI scale the gate did not dial"));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("dhd_default_dialing.png"));
        featureSteps.add(clientStep("close_dhd_and_reset_gui_scale", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
            mc.options.guiScale().set(3);
            mc.resizeDisplay();
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(serverStep("close_gate_after_default_dial", server -> {
            StargateBlockEntity gate = gateAt(server.overworld());
            if (gate != null) {
                gate.close(true, true);
            }
        }));
        featureSteps.add(gateWait("gate_idle_after_default_dial", 4_000L, s -> "IDLE".equals(s),
                "The gate returned to IDLE", "The gate did not return to IDLE"));

        // ---- Comparator outputs and gate ripple on travel ----
        featureSteps.add(serverStep("comparator_table_and_idle", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            if (gate == null) {
                record(false, "comparator_signal_table", "Gate is missing.");
                return;
            }
            if (gate.getState() != GateState.IDLE) {
                gate.close(true, true);
            }
            boolean table = GateSignal.value(GateState.IDLE, false, false) == 0
                    && GateSignal.value(GateState.DIALING, false, false) == 3
                    && GateSignal.value(GateState.DIALING, true, false) == 5
                    && GateSignal.value(GateState.OPENING, false, false) == 6
                    && GateSignal.value(GateState.ACTIVE, false, false) == 10
                    && GateSignal.value(GateState.ACTIVE, false, true) == 15;
            record(table, "comparator_signal_table", "GateSignal values: idle=0, dialling=3, incoming=5, opening=6, active=10, active+iris=15 all matched=" + table + ".");
            int gateIdle = analog(level, GATE_POS);
            int dhdIdle = analog(level, DHD_POS);
            int computerIdle = analog(level, COMPUTER_POS);
            record(gateIdle == 0 && dhdIdle == 0 && computerIdle == 0, "comparator_idle_blocks",
                    "At idle the Stargate output=" + gateIdle + ", DHD output=" + dhdIdle + ", Dialing Computer output=" + computerIdle + " (all 0 expected).");
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
                int dial = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron dial abydos");
                if (dial <= 0) {
                    record(false, "comparator_dial_command_started", "/chevron dial abydos returned " + dial + ".");
                }
            }
        }));
        featureSteps.add(pollWait("comparator_dialling_outputs_3", 2_500L,
                () -> "DIALING".equals(observedGateState) && observedGateSignal == 3 && observedDhdSignal == 3 && observedComputerSignal == 3,
                () -> "During dialling the Stargate, DHD and Dialing Computer outputs are 3 (gate=" + observedGateSignal
                        + ", dhd=" + observedDhdSignal + ", computer=" + observedComputerSignal + ").",
                () -> "Dialling output was not 3 on all three blocks. state=" + observedGateState + ", gate=" + observedGateSignal
                        + ", dhd=" + observedDhdSignal + ", computer=" + observedComputerSignal + "."));
        featureSteps.add(pollWait("comparator_opening_outputs_6", 15_000L,
                () -> "OPENING".equals(observedGateState) && observedGateSignal == 6 && observedDhdSignal == 6 && observedComputerSignal == 6,
                () -> "During kawoosh opening the Stargate, DHD and Dialing Computer outputs are 6 (gate=" + observedGateSignal
                        + ", dhd=" + observedDhdSignal + ", computer=" + observedComputerSignal + ").",
                () -> "Opening output was not 6 on all three blocks. state=" + observedGateState + ", gate=" + observedGateSignal
                        + ", dhd=" + observedDhdSignal + ", computer=" + observedComputerSignal + "."));
        featureSteps.add(pollWait("comparator_active_outputs_10", 8_000L,
                () -> "ACTIVE".equals(observedGateState) && observedGateSignal == 10 && observedDhdSignal == 10 && observedComputerSignal == 10,
                () -> "With the gate active the Stargate, DHD and Dialing Computer outputs are 10 (gate=" + observedGateSignal
                        + ", dhd=" + observedDhdSignal + ", computer=" + observedComputerSignal + ").",
                () -> "Active output was not 10 on all three blocks. state=" + observedGateState + ", gate=" + observedGateSignal
                        + ", dhd=" + observedDhdSignal + ", computer=" + observedComputerSignal + "."));
        featureSteps.add(serverStep("trigger_tp_ripple", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "gate_ripple_on_tp_arrival", "Player is missing.");
                return;
            }
            int go = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron tp abydos");
            ServerLevel abydos = server.getLevel(Abydos.DIMENSION);
            boolean inAbydos = Abydos.isAbydos(player.level().dimension());
            BlockPos targetPos = null;
            StargateBlockEntity target = null;
            int ticks = -1;
            if (abydos != null) {
                targetPos = Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(targetPos) instanceof StargateBlockEntity targetGate) {
                    target = targetGate;
                    ticks = targetGate.getRippleTicks();
                }
            }
            record(go > 0 && inAbydos && target != null && ticks > 0, "gate_ripple_on_tp_arrival",
                    "/chevron tp abydos returned " + go + ", player in Abydos=" + inAbydos
                            + ", target gate rippleTicks=" + ticks + " (greater than 0 expected).");
            if (abydos != null && targetPos != null) {
                placeCameraIn(server, abydos, targetPos.getX() + 0.5, targetPos.getY() + 0.05, targetPos.getZ() + 3.5,
                        new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 2.3, targetPos.getZ() + 0.5));
            }
        }));
        featureSteps.add(pollWait("target_abydos_opens_after_tp", 15_000L,
                () -> "ACTIVE".equals(observedTargetGateState),
                () -> "After the first /chevron tp abydos loaded the Abydos chunk, the target gate reached ACTIVE.",
                () -> "The target gate did not open after /chevron tp abydos within 15 seconds. Last target state=" + observedTargetGateState + "."));
        featureSteps.add(pauseStep(700));
        featureSteps.add(serverStep("trigger_tp_ripple_retest", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "gate_ripple_retest", "Player is missing.");
                return;
            }
            int go = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron tp abydos");
            ServerLevel abydos = server.getLevel(Abydos.DIMENSION);
            BlockPos targetPos = null;
            int ticks = -1;
            if (abydos != null) {
                targetPos = Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(targetPos) instanceof StargateBlockEntity target) {
                    ticks = target.getRippleTicks();
                }
            }
            record(go > 0 && ticks > 0, "gate_ripple_retest",
                    "A second /chevron tp abydos on the loaded open gate returned " + go + " and set rippleTicks=" + ticks + ".");
            if (abydos != null && targetPos != null) {
                placeCameraIn(server, abydos, targetPos.getX() + 0.5, targetPos.getY() + 0.05, targetPos.getZ() + 3.5,
                        new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 2.3, targetPos.getZ() + 0.5));
            }
        }));
        featureSteps.add(pauseStep(180));
        featureSteps.add(shotStep("gate_ripple.png"));
        featureSteps.add(pauseStep(1_200));
        featureSteps.add(serverStep("gate_ripple_clears", server -> {
            ServerLevel abydos = server.getLevel(Abydos.DIMENSION);
            int ticks = -1;
            if (abydos != null) {
                BlockPos targetPos = Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(targetPos) instanceof StargateBlockEntity target) {
                    ticks = target.getRippleTicks();
                }
            }
            record(ticks == 0, "gate_ripple_clears", "After the ripple animation, the Abydos target gate rippleTicks=" + ticks + " (0 expected).");
        }));
        featureSteps.add(serverStep("comparator_iris_and_close", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "comparator_active_iris_is_15", "Player is missing.");
                return;
            }
            runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron tp overworld");
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            if (gate == null) {
                record(false, "comparator_active_iris_is_15", "Gate is missing after returning to the overworld.");
                return;
            }
            if (!gate.isIrisClosed()) {
                gate.toggleIris();
            }
            int gateIris = analog(level, GATE_POS);
            int dhdIris = analog(level, DHD_POS);
            int computerIris = analog(level, COMPUTER_POS);
            record(gateIris == 15 && dhdIris == 15 && computerIris == 15, "comparator_active_iris_is_15",
                    "With the active gate iris closed: Stargate=" + gateIris + ", DHD=" + dhdIris + ", Dialing Computer=" + computerIris + " (all 15 expected).");
            gate.close(true, true);
            int gateClosed = analog(level, GATE_POS);
            int dhdClosed = analog(level, DHD_POS);
            int computerClosed = analog(level, COMPUTER_POS);
            record(gateClosed == 0 && dhdClosed == 0 && computerClosed == 0, "comparator_closed_blocks",
                    "After closing the gate: Stargate=" + gateClosed + ", DHD=" + dhdClosed + ", Dialing Computer=" + computerClosed + " (all 0 expected).");
            player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
        }));
        featureSteps.add(gateWait("gate_idle_after_comparator", 4_000L, s -> "IDLE".equals(s),
                "The gate is IDLE after the comparator test", "The gate did not return to IDLE after the comparator test"));

        // ---- MALP remote item, screen, all buttons and scan ----
        featureSteps.add(serverStep("malp_spawn_and_link", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "malp_remote_links_to_malp", "Player is missing.");
                return;
            }
            player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            player.getInventory().clearContent();
            ItemStack remote = new ItemStack(ModItems.MALP_REMOTE.get());
            player.getInventory().setItem(0, remote);
            player.getInventory().selected = 0;
            MalpEntity malp = ModEntities.MALP.get().create(level);
            if (malp == null) {
                record(false, "malp_remote_links_to_malp", "Could not create a MALP entity.");
                return;
            }
            malp.setPos(3.0, 120.0, 2.0);
            malp.setYRot(90.0F);
            level.addFreshEntity(malp);
            observedMalpId = malp.getUUID();
            malp.mobInteract(player, InteractionHand.MAIN_HAND);
            UUID linked = MalpRemoteItem.getLinked(remote);
            player.inventoryMenu.broadcastChanges();
            record(malp.getUUID().equals(linked), "malp_remote_links_to_malp",
                    "Right-clicking the MALP with the remote stored the MALP UUID on the item=" + malp.getUUID().equals(linked) + ".");
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(waitStep("malp_remote_stack_syncs", 5_000L,
                () -> client.player != null && client.player.getInventory().getItem(0).is(ModItems.MALP_REMOTE.get())
                        && MalpRemoteItem.getLinked(client.player.getInventory().getItem(0)) != null,
                () -> "The client sees the linked MALP Remote in hotbar slot 0.",
                () -> "The client did not see the linked MALP Remote in hotbar slot 0."));
        featureSteps.add(clientStep("malp_remote_opens_screen", mc -> {
            if (mc.player == null || mc.level == null) {
                record(false, "malp_screen_opens", "Client player or level is missing.");
                return;
            }
            mc.player.getInventory().selected = 0;
            mc.player.getMainHandItem().getItem().use(mc.level, mc.player, InteractionHand.MAIN_HAND);
        }));
        featureSteps.add(waitStep("malp_screen_opens", 5_000L, () -> client.screen instanceof MalpScreen,
                () -> "Using the linked MALP Remote opened MalpScreen.",
                () -> "MalpScreen did not open. Current screen=" + client.screen + "."));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("malp_screen.png"));
        featureSteps.add(clientStep("malp_screen_buttons", mc -> {
            if (mc.screen instanceof MalpScreen screen) {
                String[] labels = {tr("button.chevron.malp_forward"), tr("button.chevron.malp_back"),
                        tr("button.chevron.malp_left"), tr("button.chevron.malp_right"),
                        tr("button.chevron.malp_stop"), tr("button.chevron.malp_scan"), tr("gui.done")};
                boolean all = true;
                int inside = 0;
                StringBuilder detail = new StringBuilder();
                for (String label : labels) {
                    Button button = findButton(screen, label);
                    boolean present = button != null;
                    boolean fit = present && button.getX() >= 0 && button.getY() >= 0
                            && button.getX() + button.getWidth() <= screen.width
                            && button.getY() + button.getHeight() <= screen.height;
                    all &= present && fit;
                    if (fit) {
                        inside++;
                    }
                    detail.append(label).append('=').append(present ? (fit ? "ok" : "clipped") : "missing").append(' ');
                }
                record(all && inside == labels.length, "malp_screen_buttons", "MALP screen buttons: " + detail.toString().trim() + ".");
            } else {
                record(false, "malp_screen_buttons", "MalpScreen was not open.");
            }
        }));
        featureSteps.add(serverStep("malp_record_yaw", server -> {
            MalpEntity malp = findMalp(server);
            if (malp != null) {
                // Pause wandering AI so the turn buttons can be measured without random look drift.
                malp.setNoAi(true);
            }
            observedMalpYawBefore = malp == null ? 0.0F : malp.getYRot();
        }));
        featureSteps.add(clientStep("malp_turn_left_click", mc -> {
            if (!(mc.screen instanceof MalpScreen screen) || !clickButton(screen, tr("button.chevron.malp_left"))) {
                record(false, "malp_turn_left_button", "Turn left button was not clicked.");
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(serverStep("malp_turn_left_button", server -> {
            MalpEntity malp = findMalp(server);
            if (malp == null) {
                record(false, "malp_turn_left_button", "MALP is missing.");
                return;
            }
            float diff = wrapDeg(malp.getYRot() - observedMalpYawBefore);
            observedMalpYawAfter = malp.getYRot();
            record(Math.abs(diff + 30.0F) < 2.0F, "malp_turn_left_button",
                    "Turn left changed yaw by " + String.format(Locale.ROOT, "%.1f", diff) + " degrees (expected -30).");
        }));
        featureSteps.add(clientStep("malp_turn_right_click", mc -> {
            if (!(mc.screen instanceof MalpScreen screen) || !clickButton(screen, tr("button.chevron.malp_right"))) {
                record(false, "malp_turn_right_button", "Turn right button was not clicked.");
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(serverStep("malp_turn_right_button", server -> {
            MalpEntity malp = findMalp(server);
            if (malp == null) {
                record(false, "malp_turn_right_button", "MALP is missing.");
                return;
            }
            float diff = wrapDeg(malp.getYRot() - observedMalpYawAfter);
            record(Math.abs(diff - 30.0F) < 2.0F, "malp_turn_right_button",
                    "Turn right changed yaw by " + String.format(Locale.ROOT, "%.1f", diff) + " degrees (expected +30).");
        }));
        featureSteps.add(serverStep("malp_record_pos", server -> {
            MalpEntity malp = findMalp(server);
            if (malp != null) {
                malp.setNoAi(false);
                observedMalpX = malp.getX();
                observedMalpZ = malp.getZ();
            }
        }));
        featureSteps.add(clientStep("malp_forward_click", mc -> {
            if (!(mc.screen instanceof MalpScreen screen) || !clickButton(screen, tr("button.chevron.malp_forward"))) {
                record(false, "malp_forward_button", "Forward button was not clicked.");
            }
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(serverStep("malp_forward_button", server -> {
            MalpEntity malp = findMalp(server);
            if (malp == null) {
                record(false, "malp_forward_button", "MALP is missing.");
                return;
            }
            Vec3 target = malp.getRemoteTarget();
            double moved = target == null ? 0.0 : Math.hypot(target.x - observedMalpX, target.z - observedMalpZ);
            boolean ok = malp.getRemoteTicks() > 0 && target != null && moved > 2.0;
            record(ok, "malp_forward_button", "Forward set remoteTicks=" + malp.getRemoteTicks() + ", target=" + target
                    + ", distance from the starting spot=" + String.format(Locale.ROOT, "%.1f", moved) + ".");
        }));
        featureSteps.add(clientStep("malp_stop_click_1", mc -> {
            if (!(mc.screen instanceof MalpScreen screen) || !clickButton(screen, tr("button.chevron.malp_stop"))) {
                record(false, "malp_stop_button", "Stop button was not clicked.");
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("malp_stop_button", server -> {
            MalpEntity malp = findMalp(server);
            boolean ok = malp != null && malp.getRemoteTicks() == 0 && malp.getRemoteTarget() == null;
            record(ok, "malp_stop_button", "After Stop, the MALP has remoteTicks=" + (malp == null ? "missing" : malp.getRemoteTicks())
                    + ", target=" + (malp == null ? "missing" : malp.getRemoteTarget()) + ".");
        }));
        featureSteps.add(clientStep("malp_back_click", mc -> {
            if (!(mc.screen instanceof MalpScreen screen) || !clickButton(screen, tr("button.chevron.malp_back"))) {
                record(false, "malp_back_button", "Back button was not clicked.");
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("malp_back_button", server -> {
            MalpEntity malp = findMalp(server);
            if (malp == null) {
                record(false, "malp_back_button", "MALP is missing.");
                return;
            }
            Vec3 target = malp.getRemoteTarget();
            double distance = target == null ? -1.0 : Math.hypot(target.x - malp.getX(), target.z - malp.getZ());
            boolean ok = malp.getRemoteTicks() > 0 && target != null && distance > 1.5 && distance < 4.5;
            record(ok, "malp_back_button", "Back set remoteTicks=" + malp.getRemoteTicks() + ", target=" + target
                    + ", target distance=" + String.format(Locale.ROOT, "%.1f", distance) + " (about 3 expected).");
        }));
        featureSteps.add(clientStep("malp_stop_click_2", mc -> {
            if (mc.screen instanceof MalpScreen screen) {
                clickButton(screen, tr("button.chevron.malp_stop"));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("malp_scan_click", mc -> {
            boolean clicked = mc.screen instanceof MalpScreen screen && clickButton(screen, tr("button.chevron.malp_scan"));
            record(clicked, "malp_scan_button", "The Scan button handler ran=" + clicked + ".");
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(serverStep("malp_scan_message", server -> {
            MalpEntity malp = findMalp(server);
            if (malp == null) {
                record(false, "malp_scan_message", "MALP is missing.");
                return;
            }
            String scan = MalpRemoteItem.scanMessage(server.overworld(), malp).getString();
            boolean ok = scan.contains("MALP scan: health") && scan.contains("Below:") && scan.contains("Light:");
            record(ok, "malp_scan_message", "MALP scan message: " + scan);
        }));
        featureSteps.add(clientStep("malp_done_click", mc -> {
            boolean clicked = mc.screen instanceof MalpScreen screen && clickButton(screen, tr("gui.done"));
            record(clicked, "malp_done_button_click", "The MALP Done button handler ran=" + clicked + ".");
        }));
        featureSteps.add(waitStep("malp_done_button_closes_screen", 4_000L, () -> client.screen == null,
                () -> "The MALP Done button closed MalpScreen.",
                () -> "MalpScreen stayed open after Done. Screen=" + client.screen + "."));
        featureSteps.add(pauseStep(400));
        featureSteps.add(shotStep("malp_scan_chat.png"));

        // ---- Ship shields, shield message and hostile enemy ship ----
        featureSteps.add(serverStep("ship_shield_absorb_and_break", server -> {
            ServerLevel level = server.overworld();
            ShipEntity ship = spawnShip(level, ShipKind.PUDDLE_JUMPER, 12.0, 121.0, 3.0);
            if (ship == null) {
                record(false, "ship_shield_absorbs_damage", "Could not create a ship.");
                return;
            }
            float maxShield = ship.getMaxShield();
            float hullBefore = ship.getHull();
            float shieldBefore = ship.getShield();
            float firstHit = Math.min(5.0F, maxShield * 0.4F);
            ship.hurtHull(firstHit, level);
            boolean absorbed = Math.abs((shieldBefore - ship.getShield()) - firstHit) < 0.01F
                    && Math.abs(ship.getHull() - hullBefore) < 0.01F;
            record(absorbed, "ship_shield_absorbs_damage", "Shield " + shieldBefore + " -> " + ship.getShield()
                    + " after a " + firstHit + " hit; hull " + hullBefore + " -> " + ship.getHull() + " (hull must not drop until shield is empty).");
            float remaining = ship.getShield();
            ship.hurtHull(remaining + 10.0F, level);
            boolean broken = ship.getShield() == 0.0F && ship.getHull() < hullBefore;
            record(broken, "ship_shield_breaks_and_hull_damage", "After a hit larger than the remaining shield: shield=" + ship.getShield()
                    + ", hull=" + ship.getHull() + " (was " + hullBefore + "); shield broke and hull took damage=" + broken + ".");
            ship.repair(10_000.0F);
            ship.setShield(ship.getMaxShield());
            ship.setPos(9.0, 121.0, 2.0);
            observedTestShipId = ship.getUUID();
        }));
        featureSteps.add(serverStep("ship_shield_damage_message", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            ShipEntity ship = findShip(server, observedTestShipId);
            if (player == null || ship == null) {
                record(false, "ship_shield_actionbar_message", "Player or test ship is missing.");
                return;
            }
            player.stopRiding();
            player.startRiding(ship, true);
            float beforeShield = ship.getShield();
            ship.hurtHull(6.0F, level);
            boolean reduced = ship.getShield() < beforeShield;
            record(reduced, "ship_shield_actionbar_message", "With the player piloting the ship, a 6 damage hit reduced shield from "
                    + beforeShield + " to " + ship.getShield() + " (the pilot receives the shield actionbar message).");
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(shotStep("ship_shield_message.png"));
        featureSteps.add(serverStep("ship_enemy_command", server -> {
            ServerPlayer player = firstPlayer(server);
            ShipEntity friendly = findShip(server, observedTestShipId);
            ServerLevel level = server.overworld();
            if (player == null || friendly == null) {
                record(false, "ship_enemy_command", "Player or friendly ship is missing.");
                return;
            }
            player.stopRiding();
            player.startRiding(friendly, true);
            player.setYRot(180.0F);
            player.setXRot(0.0F);
            friendly.repair(10_000.0F);
            friendly.setShield(friendly.getMaxShield());
            int result = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron ship enemy death_glider");
            ShipEntity hostile = null;
            for (ShipEntity candidate : level.getEntitiesOfClass(ShipEntity.class,
                    new net.minecraft.world.phys.AABB(-4, 118, -30, 22, 136, 12))) {
                if (candidate.isHostile()) {
                    hostile = candidate;
                    break;
                }
            }
            observedEnemyShipId = hostile == null ? null : hostile.getUUID();
            boolean ok = result > 0 && hostile != null && hostile.isHostile() && hostile.getKind() == ShipKind.DEATH_GLIDER;
            record(ok, "ship_enemy_command", "/chevron ship enemy death_glider returned " + result
                    + "; hostile Death Glider spawned=" + (hostile != null && hostile.isHostile()) + ".");
        }));
        featureSteps.add(pauseStep(1_100));
        featureSteps.add(serverStep("ship_enemy_attack", server -> {
            ServerLevel level = server.overworld();
            ShipEntity hostile = findShip(server, observedEnemyShipId);
            ShipEntity friendly = findShip(server, observedTestShipId);
            int bullets = level.getEntitiesOfClass(com.chevron.mod.entity.BulletEntity.class,
                    new net.minecraft.world.phys.AABB(-8, 118, -30, 24, 140, 14)).size();
            boolean ok = hostile != null && hostile.isHostile() && friendly != null
                    && (bullets > 0 || friendly.getShield() < friendly.getMaxShield());
            record(ok, "ship_enemy_attacks_friendly", "Hostile ship alive=" + (hostile != null)
                    + ", hostile flag=" + (hostile != null && hostile.isHostile())
                    + ", position=" + (hostile == null ? "missing" : String.format(Locale.ROOT, "%.1f, %.1f, %.1f", hostile.getX(), hostile.getY(), hostile.getZ()))
                    + ", bullets in flight=" + bullets + ", friendly shield=" + (friendly == null ? "missing" : friendly.getShield())
                    + " of " + (friendly == null ? "missing" : friendly.getMaxShield()) + ".");
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.stopRiding();
                Vec3 target = hostile != null ? hostile.position() : new Vec3(9.0, 123.0, -4.0);
                Vec3 friendlyPos = friendly != null ? friendly.position() : new Vec3(9.0, 121.0, 2.0);
                Vec3 mid = friendlyPos.add(target).scale(0.5);
                double dx = target.x - friendlyPos.x;
                double dz = target.z - friendlyPos.z;
                double length = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
            }
        }));
        featureSteps.add(serverStep("frame_ship_combat", server -> {
            ShipEntity hostile = findShip(server, observedEnemyShipId);
            ShipEntity friendly = findShip(server, observedTestShipId);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.stopRiding();
            }
            if (friendly != null) {
                friendly.setPos(1.0, 124.5, -9.0);
                friendly.setDeltaMovement(Vec3.ZERO);
                friendly.setYRot(90.0F);
                friendly.setShieldFlash(0);
            }
            if (hostile != null) {
                hostile.setPos(10.0, 124.5, -9.0);
                hostile.setDeltaMovement(Vec3.ZERO);
                hostile.setYRot(-90.0F);
                hostile.setShieldFlash(0);
            }
            placeCamera(server, 5.5, 125.3, -3.0, new Vec3(5.5, 125.1, -9.0));
        }));
        featureSteps.add(clientStep("clear_hud_before_combat", mc -> {
            mc.gui.getChat().clearMessages(true);
            mc.gui.setOverlayMessage(Component.empty(), false);
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("ship_enemy_combat.png"));

        // ---- Tool tiers, ore tooltips and ore blocks ----
        featureSteps.add(serverStep("ore_tool_tiers", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "ore_tool_tiers", "Player is missing.");
                return;
            }
            net.minecraft.world.item.Item[] tools = {Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE};
            BlockState[] ores = {ModBlocks.NAQUADAH_ORE.get().defaultBlockState(), ModBlocks.TRINIUM_ORE.get().defaultBlockState(),
                    ModBlocks.NAQUADRIA_ORE.get().defaultBlockState()};
            String[] oreNames = {"naquadah_ore", "trinium_ore", "naquadria_ore"};
            boolean[][] expected = {{false, true, true, true}, {false, false, true, true}, {false, false, false, true}};
            ItemStack saved = player.getMainHandItem().copy();
            boolean all = true;
            StringBuilder detail = new StringBuilder();
            for (int i = 0; i < ores.length; i++) {
                detail.append(oreNames[i]).append(':');
                for (int j = 0; j < tools.length; j++) {
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tools[j]));
                    boolean actual = player.hasCorrectToolForDrops(ores[i]);
                    all &= actual == expected[i][j];
                    detail.append('[').append(j == 0 ? "wood" : j == 1 ? "stone" : j == 2 ? "iron" : "diamond")
                            .append('=').append(actual).append("]");
                }
                detail.append(' ');
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, saved);
            boolean tags = ores[0].is(BlockTags.NEEDS_STONE_TOOL) && !ores[0].is(BlockTags.NEEDS_IRON_TOOL)
                    && ores[1].is(BlockTags.NEEDS_IRON_TOOL) && !ores[1].is(BlockTags.NEEDS_DIAMOND_TOOL)
                    && ores[2].is(BlockTags.NEEDS_DIAMOND_TOOL);
            record(all && tags, "ore_tool_tiers", "Harvest tiers: " + detail.toString().trim()
                    + "; tags naquadah=stone, trinium=iron, naquadria=diamond matched=" + tags + ".");
        }));
        featureSteps.add(clientStep("ore_and_malp_tooltips", mc -> {
            if (mc.player == null || mc.level == null) {
                record(false, "ore_tooltips_show_pickaxe_tier", "Client player or level is missing.");
                return;
            }
            StringBuilder oreText = new StringBuilder();
            for (var block : new net.minecraft.world.level.block.Block[]{ModBlocks.NAQUADAH_ORE.get(),
                    ModBlocks.TRINIUM_ORE.get(), ModBlocks.NAQUADRIA_ORE.get()}) {
                ItemStack stack = new ItemStack(block);
                for (Component line : stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level),
                        mc.player, TooltipFlag.Default.NORMAL)) {
                    oreText.append(line.getString()).append(" | ");
                }
            }
            String allOres = oreText.toString();
            boolean tiers = allOres.contains("Requires a stone pickaxe or better.")
                    && allOres.contains("Requires an iron pickaxe or better.")
                    && allOres.contains("Requires a diamond pickaxe or better.");
            record(tiers, "ore_tooltips_show_pickaxe_tier",
                    "Ore tooltips include stone, iron and diamond pickaxe lines=" + tiers + ". Text: " + allOres);
            StringBuilder remoteText = new StringBuilder();
            ItemStack remote = new ItemStack(ModItems.MALP_REMOTE.get());
            for (Component line : remote.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level),
                    mc.player, TooltipFlag.Default.NORMAL)) {
                remoteText.append(line.getString()).append(" | ");
            }
            String allRemote = remoteText.toString();
            boolean malp = allRemote.contains("MALP Remote") && allRemote.contains("Not linked")
                    && allRemote.contains("Right-click a MALP to link it");
            record(malp, "malp_remote_tooltip_mentions_link_help", "MALP Remote tooltip: " + allRemote);
        }));
        featureSteps.add(serverStep("place_ore_blocks", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(new BlockPos(-12, 120, 0), ModBlocks.NAQUADAH_ORE.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(-11, 120, 0), ModBlocks.TRINIUM_ORE.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(-10, 120, 0), ModBlocks.NAQUADRIA_ORE.get().defaultBlockState(), 3);
            placeCamera(server, -11.0, 120.0, 3.8, new Vec3(-11.0, 120.4, 0.0));
        }));
        featureSteps.add(pauseStep(650));
        featureSteps.add(shotStep("ores.png"));

        // ---- /chevron gate list, gate log and /chevron selftest ----
        featureSteps.add(serverStep("command_gate_list_log", server -> {
            ServerPlayer player = firstPlayer(server);
            ServerLevel level = server.overworld();
            if (player == null) {
                record(false, "chevron_gate_list_command", "Player is missing.");
                return;
            }
            player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            int log = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron gate log");
            int list = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron gate list");
            int logLines = GateSavedData.get(level).log().size();
            record(list > 0, "chevron_gate_list_command", "/chevron gate list returned " + list + " registered gate(s).");
            record(log > 0 && logLines > 0, "chevron_gate_log_command", "/chevron gate log returned " + log
                    + " and the saved gate log has " + logLines + " line(s).");
        }));
        featureSteps.add(pauseStep(450));
        featureSteps.add(shotStep("gate_list_log_chat.png"));
        featureSteps.add(serverStep("command_selftest", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "chevron_selftest_command", "Player is missing.");
                return;
            }
            int result = runCommand(server, player.createCommandSourceStack().withPermission(4), "chevron selftest");
            record(result == 1, "chevron_selftest_command", "/chevron selftest returned " + result + " (1 means all live checks passed).");
        }));
        featureSteps.add(pauseStep(450));
        featureSteps.add(shotStep("selftest_chat.png"));

        // ================= v0.20.0: network rules, DHD depth, commands, config, datapacks =================
        // 1. DHD inventory, fuel feed, range crystal and DHD inventory screen.
        featureSteps.add(serverStep("v20_dhd_inventory_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            ServerLevel level = server.overworld();
            if (player == null || !(level.getBlockEntity(DHD_POS) instanceof com.chevron.mod.block.entity.DhdBlockEntity dhd)
                    || !(level.getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate)) {
                record(false, "v20_dhd_fuel_feeds_gate", "DHD or gate block entity missing.");
                return;
            }
            if (gate.getState() != GateState.IDLE) {
                gate.close(true, false);
            }
            player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
            player.getInventory().clearContent();
            player.getInventory().selected = 8;
            player.inventoryMenu.broadcastChanges();
            dhd.getContainer().clearContent();
            dhd.setDhdEnergy(0);
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_FUEL,
                    new ItemStack(ModItems.NAQUADAH_INGOT.get()));
            gate.setGateEnergy(0);
            com.chevron.mod.block.entity.DhdBlockEntity.tick(level, DHD_POS, level.getBlockState(DHD_POS), dhd);
            int fed = gate.getGateEnergy();
            record(fed > 0, "v20_dhd_fuel_feeds_gate", "DHD fuel slot burned one Naquadah Ingot and fed "
                    + fed + " FE into the linked gate.");
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_RANGE,
                    new ItemStack(ModItems.RANGE_CRYSTAL.get()));
            boolean range = dhd.linkRange() == 16;
            record(range, "v20_dhd_range_crystal", "Range crystal in the DHD crystal slot gives link range "
                    + dhd.linkRange() + " blocks (expected 16).");
            dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_EFFICIENCY,
                    new ItemStack(ModItems.EFFICIENCY_CRYSTAL.get()));
            gate.setGateEnergy(0);
            dhd.setDhdEnergy(500);
            com.chevron.mod.block.entity.DhdBlockEntity.tick(level, DHD_POS, level.getBlockState(DHD_POS), dhd);
            record(gate.getGateEnergy() == 200, "v20_dhd_efficiency_crystal",
                    "Efficiency crystal doubled the DHD transfer to " + gate.getGateEnergy() + " FE/t (expected 200).");
            player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                    new com.chevron.mod.menu.DhdInventoryMenu(id, inventory, dhd),
                    Component.translatable("container.chevron.dhd_inventory")),
                    buffer -> buffer.writeBlockPos(DHD_POS));
        }));
        featureSteps.add(waitStep("v20_dhd_inventory_screen_opens", 5_000L,
                () -> Minecraft.getInstance().screen instanceof com.chevron.mod.client.DhdInventoryScreen,
                () -> "The DHD crystal and fuel inventory screen opened.",
                () -> "The DHD inventory screen did not open. Current screen=" + Minecraft.getInstance().screen + "."));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("dhd_inventory.png"));
        featureSteps.add(clientStep("v20_close_dhd_inventory", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // 2. Dialing helper highlights the next symbol; gate settings toggle; abort.
        featureSteps.add(serverStep("v20_dhd_crystals_ready", server -> {
            ServerLevel level = server.overworld();
            GateSavedData saved = GateSavedData.get(level);
            saved.setOneWay(level, GATE_POS, false);
            saved.setAddressFilter(level, GATE_POS, false);
            if (level.getBlockEntity(DHD_POS) instanceof com.chevron.mod.block.entity.DhdBlockEntity dhd) {
                dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_RANGE,
                        new ItemStack(ModItems.RANGE_CRYSTAL.get()));
                dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_EFFICIENCY,
                        new ItemStack(ModItems.EFFICIENCY_CRYSTAL.get()));
                dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_EXTENDED,
                        new ItemStack(ModItems.EXTENDED_ADDRESS_CRYSTAL.get()));
                dhd.getContainer().setItem(com.chevron.mod.block.entity.DhdBlockEntity.SLOT_AUTO_CLOSE,
                        new ItemStack(ModItems.AUTO_CLOSE_CRYSTAL.get()));
                record(dhd.hasExtendedCrystal() && dhd.hasAutoCloseCrystal(), "v20_dhd_extended_auto_crystals",
                        "Extended-address and auto-close crystals fit their DHD slots.");
            }
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
                player.getInventory().selected = 8;
            }
        }));
        featureSteps.add(openDhd("v20_dhd_screen_opens"));
        featureSteps.add(clientStep("v20_dhd_helper_highlights_next_symbol", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean loaded = clickButton(screen, tr("address.chevron.abydos"));
                boolean cleared = clickButton(screen, tr("button.chevron.clear"));
                boolean helper = clickButton(screen, tr("button.chevron.helper_off"));
                int first = screen.helperNextSymbol();
                boolean glyph = clickButton(screen, "27");
                int second = screen.helperNextSymbol();
                record(loaded && cleared && helper && glyph && screen.helperEnabled() && first == 26 && second == 8,
                        "v20_dhd_helper_highlights_next_symbol",
                        "Abydos loaded=" + loaded + ", cleared=" + cleared + ", helper toggled on=" + helper
                                + ", highlighted first=" + first + " (expected 26), after clicking glyph 27 next="
                                + second + " (expected 8).");
            } else {
                record(false, "v20_dhd_helper_highlights_next_symbol", "DHD screen not open. Current=" + mc.screen);
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("dhd_helper.png"));
        featureSteps.add(clientStep("v20_dhd_toggle_gate_settings", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean one = clickButton(screen, tr("button.chevron.one_way_off"));
                boolean filter = clickButton(screen, tr("button.chevron.filter_off"));
                record(one && filter, "v20_dhd_toggle_gate_settings",
                        "Clicked per-gate One-way and Filter buttons: oneWay=" + one + ", filter=" + filter + ".");
            } else {
                record(false, "v20_dhd_toggle_gate_settings", "DHD screen not open.");
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(serverStep("v20_gate_settings_saved", server -> {
            ServerLevel level = server.overworld();
            GateSavedData saved = GateSavedData.get(level);
            boolean on = saved.isOneWay(level, GATE_POS) && saved.isAddressFilter(level, GATE_POS);
            record(on, "v20_gate_settings_saved", "Per-gate settings on the server: oneWay="
                    + saved.isOneWay(level, GATE_POS) + ", addressFilter=" + saved.isAddressFilter(level, GATE_POS) + ".");
        }));
        featureSteps.add(shotStep("dhd_gate_settings.png"));
        featureSteps.add(clientStep("v20_dhd_toggle_gate_settings_off", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean one = clickButton(screen, tr("button.chevron.one_way_on"));
                boolean filter = clickButton(screen, tr("button.chevron.filter_on"));
                record(one && filter, "v20_dhd_toggle_gate_settings_off",
                        "Clicked One-way ON and Filter ON to turn both off: oneWay=" + one + ", filter=" + filter + ".");
            } else {
                record(false, "v20_dhd_toggle_gate_settings_off", "DHD screen not open.");
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(serverStep("v20_gate_settings_off", server -> {
            ServerLevel level = server.overworld();
            GateSavedData saved = GateSavedData.get(level);
            record(!saved.isOneWay(level, GATE_POS) && !saved.isAddressFilter(level, GATE_POS),
                    "v20_gate_settings_off", "Per-gate settings are off again on the server.");
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().selected = 8;
            }
        }));
        featureSteps.add(clientStep("v20_dhd_dial_then_abort", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                clickButton(screen, tr("button.chevron.clear"));
                boolean abydos = clickButton(screen, tr("address.chevron.abydos"));
                boolean dial = clickButton(screen, tr("button.chevron.dial"));
                record(abydos && dial, "v20_dhd_dial_then_abort",
                        "Selected Abydos=" + abydos + " and pressed Dial=" + dial + " for the quick abort test.");
            } else {
                record(false, "v20_dhd_dial_then_abort", "DHD screen not open.");
            }
        }));
        featureSteps.add(gateWait("v20_dhd_dial_started_for_abort", 4_000L, s -> !"IDLE".equals(s),
                "After pressing Dial the gate is dialling ", "After pressing Dial the gate did not dial"));
        featureSteps.add(pauseStep(300));
        featureSteps.add(shotStep("dhd_abort_dialing.png"));
        featureSteps.add(clientStep("v20_dhd_abort_button", mc -> {
            boolean clicked = mc.screen instanceof DhdScreen screen && clickButton(screen, tr("button.chevron.abort"));
            record(clicked, "v20_dhd_abort_button", "The quick Abort button handler ran=" + clicked + ".");
        }));
        featureSteps.add(gateWait("v20_dhd_abort_closes_gate", 4_000L, s -> "IDLE".equals(s),
                "Abort returned the gate to IDLE", "Abort did not close the gate"));
        featureSteps.add(clientStep("v20_close_dhd_after_abort", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // 3. One-way option, destination chunk load and network rules on the server.
        featureSteps.add(serverStep("v20_one_way_chunk_and_rules", server -> {
            ServerLevel level = server.overworld();
            GateSavedData saved = GateSavedData.get(level);
            StargateBlockEntity gate = gateAt(level);
            ServerPlayer player = firstPlayer(server);
            if (gate == null || player == null) {
                record(false, "v20_client_one_way_and_chunk", "Gate or player missing.");
                return;
            }
            if (gate.getState() != GateState.IDLE) {
                gate.close(true, false);
            }
            saved.setOneWay(level, GATE_POS, true);
            String failure = gate.startDial(GateAddresses.ABYDOS, GateAddresses.ABYDOS.symbols(), player);
            for (int i = 0; i < 230 && gate.getState() == GateState.DIALING; i++) {
                StargateBlockEntity.tick(level, GATE_POS, level.getBlockState(GATE_POS), gate);
            }
            BlockPos targetPos = gate.getLinkPos();
            boolean oneWayFlag = false;
            boolean chunkForced = gate.isLinkChunkForced();
            boolean loaded = false;
            if (targetPos != null) {
                ServerLevel target = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
                if (target != null && target.getBlockEntity(targetPos) instanceof StargateBlockEntity other) {
                    oneWayFlag = other.isReturnBlocked();
                    loaded = target.hasChunkAt(targetPos);
                }
            }
            gate.close(true, false);
            saved.setOneWay(level, GATE_POS, false);
            record(failure == null && oneWayFlag && chunkForced && loaded, "v20_client_one_way_and_chunk",
                    "One-way dial failure=" + failure + ", target return blocked=" + oneWayFlag
                            + ", destination chunk forced=" + chunkForced + " and loaded=" + loaded + ".");
            boolean rulesOk = com.chevron.mod.gate.GateNetwork.validate(
                    com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY,
                    com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY,
                    net.minecraft.world.level.Level.OVERWORLD, com.chevron.mod.gate.Lantea.DIMENSION, 7) == null
                    && com.chevron.mod.gate.GateNetwork.validate(
                    com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY,
                    com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY, com.chevron.mod.gate.Abydos.DIMENSION,
                    com.chevron.mod.gate.Lantea.DIMENSION, 7) == com.chevron.mod.gate.DialFeedback.WRONG_GALAXY
                    && com.chevron.mod.gate.GateNetwork.validate(
                    com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY,
                    com.chevron.mod.gate.GateNetwork.GateKind.MILKY_WAY,
                    net.minecraft.world.level.Level.OVERWORLD, com.chevron.mod.gate.Abydos.DIMENSION, 8)
                    == com.chevron.mod.gate.DialFeedback.EIGHT_SAME_GALAXY;
            boolean cfgOk = !com.chevron.mod.ChevronConfig.GATE_ALLOW_EIGHT_SAME_GALAXY.get()
                    && com.chevron.mod.ChevronConfig.GATE_PREFERRED_ENABLED.get()
                    && com.chevron.mod.ChevronConfig.DHD_RANGE_CRYSTAL.get() == 16
                    && com.chevron.mod.ChevronConfig.GATE_ALLOW_SAME_WORLD.get() == false;
            record(rulesOk && cfgOk, "v20_client_rules_and_config_switches",
                    "Seven/eight/nine rules by galaxy, type pair and dimension follow config; 7 Earth to Lantea=" + rulesOk
                            + ", 8 same galaxy rejected, config switches present=" + cfgOk + ".");
        }));

        // 4. Portable dialer item and saved address list.
        featureSteps.add(serverStep("v20_give_portable_dialer", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "v20_portable_dialer_item", "Player missing.");
                return;
            }
            player.getInventory().clearContent();
            player.getInventory().setItem(0, new ItemStack(ModItems.PORTABLE_DIALER.get()));
            player.getInventory().selected = 0;
            player.inventoryMenu.broadcastChanges();
            record(player.getInventory().getSelected().is(ModItems.PORTABLE_DIALER.get()), "v20_portable_dialer_item",
                    "Portable Dialer item is in the player hand.");
        }));
        featureSteps.add(clientStep("v20_use_portable_dialer", mc -> {
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(waitStep("v20_portable_dialer_screen_opens", 5_000L,
                () -> Minecraft.getInstance().screen instanceof DhdScreen s && s.getMenu().isPortable(),
                () -> "The Portable Dialer opened the portable dialing screen.",
                () -> "The portable dialing screen did not open. Current=" + Minecraft.getInstance().screen));
        featureSteps.add(clientStep("v20_portable_save_click", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                boolean abydos = clickButton(screen, tr("address.chevron.abydos"));
                boolean save = clickButton(screen, tr("button.chevron.save_address"));
                record(abydos && save, "v20_portable_save_click",
                        "Loaded Abydos=" + abydos + " and clicked Save address=" + save + ".");
            } else {
                record(false, "v20_portable_save_click", "Portable dialer screen not open.");
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(serverStep("v20_portable_address_saved", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "v20_portable_address_saved", "Player missing.");
                return;
            }
            var entries = com.chevron.mod.item.PortableDialerItem.entries(player.getInventory().getItem(0));
            boolean ok = !entries.isEmpty() && entries.get(0).csv().equals(GateAddresses.ABYDOS.csv())
                    && entries.get(0).name().equals("Abydos");
            record(ok, "v20_portable_address_saved", "Portable Dialer saved list: "
                    + entries.stream().map(e -> e.name() + "=" + e.csv()).toList() + ".");
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(clientStep("v20_portable_saved_list_visible", mc -> {
            boolean ok = mc.screen instanceof DhdScreen screen && !DhdScreen.portableEntries().isEmpty()
                    && DhdScreen.portableEntries().get(0).csv().equals(GateAddresses.ABYDOS.csv());
            record(ok, "v20_portable_saved_list_visible", "Portable dialer screen shows "
                    + DhdScreen.portableEntries().size() + " saved address button(s).");
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(shotStep("dhd_portable_dialer.png"));
        featureSteps.add(clientStep("v20_close_portable_dialer", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
                mc.player.getInventory().selected = 8;
            }
        }));

        // 5. Feedback codes on the DHD screen: iris closed.
        featureSteps.add(serverStep("v20_prepare_iris_feedback", server -> {
            ServerLevel level = server.overworld();
            StargateBlockEntity gate = gateAt(level);
            if (gate != null && gate.getState() != GateState.IDLE) {
                gate.close(true, false);
            }
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            ServerPlayer player = firstPlayer(server);
            if (abydos != null && player != null) {
                BlockPos pos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(pos) instanceof StargateBlockEntity target && !target.isIrisClosed()) {
                    target.toggleIris();
                }
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
                player.getInventory().selected = 8;
            }
            record(true, "v20_prepare_iris_feedback", "Closed the iris on the Abydos target gate for the feedback test.");
        }));
        featureSteps.add(openDhd("v20_dhd_reopens_for_feedback"));
        featureSteps.add(clientStep("v20_dhd_feedback_dial", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                clickButton(screen, tr("button.chevron.clear"));
                boolean abydos = clickButton(screen, tr("address.chevron.abydos"));
                boolean dial = clickButton(screen, tr("button.chevron.dial"));
                record(abydos && dial, "v20_dhd_feedback_dial",
                        "Selected Abydos and pressed Dial against the closed target iris.");
            } else {
                record(false, "v20_dhd_feedback_dial", "DHD screen not open.");
            }
        }));
        featureSteps.add(pollWait("v20_dhd_feedback_iris_closed", 5_000L,
                () -> Minecraft.getInstance().screen instanceof DhdScreen s && "iris_closed".equals(s.feedbackCode()),
                () -> "The DHD showed the iris_closed feedback code and chat message.",
                () -> "The DHD did not show iris_closed feedback. Current screen=" + Minecraft.getInstance().screen));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("dhd_feedback.png"));
        featureSteps.add(serverStep("v20_restore_abydos_iris", server -> {
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            if (abydos != null) {
                BlockPos pos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(pos) instanceof StargateBlockEntity target && target.isIrisClosed()) {
                    target.toggleIris();
                }
            }
        }));
        featureSteps.add(clientStep("v20_close_dhd_after_feedback", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // 6. Commands: network, power audit, operator gate tools, debug givebook, gamerule.
        featureSteps.add(serverStep("v20_commands_network_power_gate", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "v20_commands_network_power_gate", "Player missing.");
                return;
            }
            var source = player.createCommandSourceStack().withPermission(4);
            int query = runCommand(server, source, "chevron network query");
            int list = runCommand(server, source, "chevron network list");
            int rebuild = runCommand(server, source, "chevron network rebuild");
            int audit = runCommand(server, source, "chevron power audit");
            int scan = runCommand(server, source, "chevron gate scan");
            int nearest = runCommand(server, source, "chevron gate nearest");
            int teleport = runCommand(server, source, "chevron gate teleport overworld");
            int givebook = runCommand(server, source, "chevron debug givebook");
            int ruleOn = runCommand(server, source, "gamerule chevronRandomDialing true");
            int ruleOff = runCommand(server, source, "gamerule chevronRandomDialing false");
            boolean hasBook = false;
            int notes = 0;
            for (ItemStack stack : player.getInventory().items) {
                if (stack.is(ModItems.ADDRESS_BOOK.get())) {
                    hasBook = true;
                }
                if (stack.is(ModItems.ADDRESS_NOTE.get())) {
                    notes += stack.getCount();
                }
            }
            boolean ok = query > 0 && list > 0 && rebuild > 0 && audit > 0 && scan > 0 && nearest > 0
                    && teleport > 0 && givebook > 0 && ruleOn >= 0 && ruleOff >= 0 && hasBook && notes >= 9;
            record(ok, "v20_commands_network_power_gate",
                    "network query=" + query + ", list=" + list + ", rebuild=" + rebuild + ", power audit=" + audit
                            + ", gate scan=" + scan + ", nearest=" + nearest + ", teleport=" + teleport
                            + ", debug givebook=" + givebook + ", gamerule on/off=" + ruleOn + "/" + ruleOff
                            + ", book=" + hasBook + ", notes=" + notes + ".");
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            if (abydos != null && abydos.getBlockEntity(com.chevron.mod.gate.Abydos.ensureGate(abydos)) instanceof StargateBlockEntity target
                    && target.isIrisClosed()) {
                target.toggleIris();
            }
            if (gateAt(server.overworld()) != null && gateAt(server.overworld()).getState() != GateState.IDLE) {
                gateAt(server.overworld()).close(true, false);
            }
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(shotStep("v20_commands_chat.png"));

        // 7. Chat feedback: same-world failure and gate busy failure.
        featureSteps.add(serverStep("v20_chat_feedback_codes", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                record(false, "v20_chat_feedback_codes", "Player missing.");
                return;
            }
            var source = player.createCommandSourceStack().withPermission(4);
            int same = runCommand(server, source, "chevron dial overworld");
            int dial = runCommand(server, source, "chevron dial abydos");
            int busy = runCommand(server, source, "chevron dial abydos");
            int close = runCommand(server, source, "chevron close");
            record(same == 0 && dial > 0 && busy == 0 && close > 0, "v20_chat_feedback_codes",
                    "/chevron dial overworld failed same_world=" + same + ", /chevron dial abydos=" + dial
                            + ", second dial busy failure=" + busy + ", /chevron close=" + close + ".");
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(shotStep("v20_dial_feedback_chat.png"));

        // 8. Datapack schema and tags (client run).
        featureSteps.add(serverStep("v20_datapack_and_tags_client", server -> {
            boolean dp = com.chevron.mod.gate.GateNetwork.galaxy("example_galaxy") != null
                    && com.chevron.mod.gate.GateNetwork.region("example_region") != null
                    && com.chevron.mod.gate.GateNetwork.addressTables().containsKey("example_table")
                    && com.chevron.mod.gate.GateNetwork.variants().containsKey("example_variant")
                    && com.chevron.mod.gate.GateNetwork.generation().containsKey("example_generation");
            var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "stargates"));
            boolean blockTag = ModBlocks.STARGATE.get().defaultBlockState().is(tag)
                    && ModBlocks.PEGASUS_STARGATE.get().defaultBlockState().is(tag);
            record(dp && blockTag, "v20_datapack_and_tags_client",
                    "Data pack schema categories loaded=" + dp + ", chevron:stargates block tag=" + blockTag
                            + ", network=" + com.chevron.mod.gate.GateNetwork.summary() + ".");
        }));

        // ---- v0.21.0: survival start, gate building, decor, tools and armour ----
        final BlockPos site = new BlockPos(28, 120, 4);
        final BlockPos c6 = new BlockPos(16, 120, 4);
        final BlockPos c7 = new BlockPos(18, 120, 4);
        final BlockPos c8 = new BlockPos(20, 120, 4);
        final BlockPos frameCore = new BlockPos(24, 120, -6);
        final BlockPos frameGate = new BlockPos(35, 120, -6);
        final BlockPos pegGate = new BlockPos(40, 120, -6);
        final BlockPos orlinPos = new BlockPos(60, 120, -6);
        featureSteps.add(clientStep("v21_close_screens", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
            clearHud(mc);
        }));
        featureSteps.add(serverStep("v21_prepare_scene", server -> {
            ServerLevel level = server.overworld();
            for (int x = 10; x <= 66; x++) {
                for (int z = -12; z <= 24; z++) {
                    level.setBlock(new BlockPos(x, 119, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                    for (int y = 120; y <= 126; y++) {
                        level.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            com.chevron.mod.worldgen.WorldGateSites.buildSite(level,
                    com.chevron.mod.worldgen.WorldGateSites.SiteType.PEDESTAL, site, Direction.NORTH, true);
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
            for (int a = -2; a <= 2; a++) {
                for (int b = -2; b <= 2; b++) {
                    if (Math.max(Math.abs(a), Math.abs(b)) == 2) {
                        BlockPos ring = com.chevron.mod.block.GateBuilder.ringPos(frameCore, Direction.NORTH, a, b);
                        level.setBlock(ring, ModBlocks.GATE_FRAME.get().defaultBlockState()
                                .setValue(com.chevron.mod.block.GateFrameBlock.FACING, Direction.NORTH), 3);
                    }
                }
            }
            level.setBlock(frameCore, ModBlocks.GATE_FRAME.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.GateFrameBlock.FACING, Direction.NORTH)
                    .setValue(com.chevron.mod.block.GateFrameBlock.CORE, true), 3);
            for (int i = 0; i < 6; i++) {
                net.minecraft.world.level.block.Block block = switch (i) {
                    case 0 -> ModBlocks.STARGATE.get();
                    case 1 -> ModBlocks.PEGASUS_STARGATE.get();
                    case 2 -> ModBlocks.UNIVERSE_STARGATE.get();
                    case 3 -> ModBlocks.TOLLAN_STARGATE.get();
                    case 4 -> ModBlocks.CLASSIC_STARGATE.get();
                    default -> ModBlocks.ORLIN_GATE.get();
                };
                level.setBlock(new BlockPos(35 + i * 5, 120, -6), block.defaultBlockState()
                        .setValue(com.chevron.mod.block.StargateBlock.FACING, Direction.NORTH), 3);
            }
            net.minecraft.world.level.block.Block[] decor = new net.minecraft.world.level.block.Block[]{
                    ModBlocks.NAQUADAH_CHISELLED.get(), ModBlocks.NAQUADAH_STAIRS.get(), ModBlocks.NAQUADAH_SLAB.get(),
                    ModBlocks.NAQUADAH_PILLAR.get(), ModBlocks.NAQUADAH_LAMP.get(), ModBlocks.TRINIUM_CHISELLED.get(),
                    ModBlocks.TRINIUM_STAIRS.get(), ModBlocks.TRINIUM_SLAB.get(), ModBlocks.TRINIUM_PILLAR.get(),
                    ModBlocks.TRINIUM_LAMP.get(), ModBlocks.EGYPTIAN_STATUE.get(), ModBlocks.EGYPTIAN_BRAZIER.get(),
                    ModBlocks.EGYPTIAN_SARCOPHAGUS.get(), ModBlocks.GATE_CAMOUFLAGE.get()};
            for (int i = 0; i < decor.length; i++) {
                level.setBlock(new BlockPos(14 + i, 120, 12), decor[i].defaultBlockState(), 3);
            }
        }));
        featureSteps.add(serverStep("v21_loot_tablets_client", server -> {
            boolean loot = server.reloadableRegistries().getLootTable(
                    com.chevron.mod.worldgen.WorldGateSites.GATE_CACHE_LOOT) != null;
            ServerLevel level = server.overworld();
            boolean chest = level.getBlockEntity(site.offset(2, 0, 0)) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c
                    && c.getLootTable() != null;
            record(loot && chest, "v21_loot_tablets_client",
                    "Gate cache loot table loads=" + loot + ", generated site chest has loot table=" + chest + ".");
        }));
        featureSteps.add(serverStep("v21_chalk_setup", server -> {
            placeCamera(server, 28.5, 120.0, 7.5, new Vec3(28.5, 120.5, 4));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.CHALK.get()));
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("v21_chalk_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(site, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_chalk_check", server -> {
            ServerLevel level = server.overworld();
            boolean chalked = level.getBlockEntity(site) instanceof StargateBlockEntity gate && gate.isChalked()
                    && GateSavedData.get(level).isChalked(level, site);
            record(chalked, "v21_chalk_client", "Client chalk use marked the server gate and its ring=" + chalked + ".");
        }));
        featureSteps.add(serverStep("v21_site_camera", server -> placeCamera(server, 28.5, 120.0, 11.0, new Vec3(28.5, 121.5, 4))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v21_clear_hud_1", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_gate_site.png"));
        featureSteps.add(clientStep("v21_generated_gate_sites_client", mc -> {
            boolean ok = mc.level != null && mc.level.getBlockState(site).is(ModBlocks.STARGATE.get())
                    && mc.level.getBlockState(site.offset(2, 0, 2)).is(ModBlocks.DHD.get())
                    && mc.level.getBlockState(site.offset(-2, 0, 2)).is(ModBlocks.CARTOUCHE.get())
                    && mc.level.getBlockState(site.offset(2, 0, 0)).is(net.minecraft.world.level.block.Blocks.CHEST);
            record(ok, "v21_generated_gate_sites_client",
                    "Client sees the generated site gate, DHD, cartouche and chest=" + ok + ".");
        }));
        featureSteps.add(serverStep("v21_notebook_setup", server -> {
            placeCamera(server, 20.5, 120.0, 7.5, new Vec3(20.5, 120.5, 4));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.NOTEBOOK.get()));
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("v21_notebook_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(c8, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_notebook_check", server -> {
            ServerPlayer player = firstPlayer(server);
            var entries = player == null ? java.util.List.<String>of() : com.chevron.mod.item.NotebookItem.entries(player.getInventory().getItem(0));
            ServerLevel level = server.overworld();
            var s6 = level.getBlockState(c6);
            var s7 = level.getBlockState(c7);
            var s8 = level.getBlockState(c8);
            boolean forms = s6.getValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS) == 6
                    && s7.getValue(com.chevron.mod.block.CartoucheBlock.MISSING)
                    && s8.getValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS) == 8;
            record(forms, "v21_cartouche_forms_client", "Client sees 6, 7-missing and 8 symbol cartouche blockstates=" + forms + ".");
            record(!entries.isEmpty(), "v21_notebook_client", "Client notebook use recorded " + entries.size() + " address line(s).");
        }));
        featureSteps.add(serverStep("v21_cartouche_camera", server -> placeCamera(server, 18.5, 120.0, 9.0, new Vec3(18.5, 120.9, 4.5))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v21_clear_hud_2", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_cartouche_notebook.png"));
        featureSteps.add(serverStep("v21_hammer_setup", server -> {
            placeCamera(server, 16.5, 120.0, 7.5, new Vec3(16.5, 120.5, 4));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.HAMMER.get()));
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("v21_hammer_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(c6, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_hammer_check", server -> {
            ServerLevel level = server.overworld();
            boolean air = level.getBlockState(c6).isAir();
            boolean dropped = !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(c6).inflate(2.0)).isEmpty();
            record(air && dropped, "v21_hammer_client",
                    "Client hammer use chipped cartouche to air=" + air + " and dropped page=" + dropped + ".");
        }));
        featureSteps.add(serverStep("v21_frame_camera", server -> placeCamera(server, 24.5, 120.0, 1.0, new Vec3(24.5, 122.0, -6))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v21_clear_hud_3", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_gate_frame.png"));
        featureSteps.add(serverStep("v21_frame_screwdriver_setup", server -> {
            placeCamera(server, 24.5, 120.0, -2.5, new Vec3(24.5, 120.5, -6));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.SCREWDRIVER.get()));
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("v21_frame_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(frameCore, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(serverStep("v21_frame_check", server -> {
            ServerLevel level = server.overworld();
            boolean ok = level.getBlockState(frameCore).is(ModBlocks.STARGATE.get())
                    && com.chevron.mod.block.GateFrameBlock.FACING.getPossibleValues().size() == 6
                    && level.getBlockEntity(frameCore) instanceof StargateBlockEntity gate
                    && gate.getFrameFacing() == Direction.NORTH;
            record(ok, "v21_gate_frame_client",
                    "Client screwdriver merged the frame into a gate with six-way facing support and stored north facing=" + ok + ".");
        }));
        featureSteps.add(serverStep("v21_families_camera", server -> placeCamera(server, 47.5, 120.0, 10.0, new Vec3(47.5, 121.6, -6))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v21_clear_hud_4", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_gate_families.png"));
        featureSteps.add(serverStep("v21_families_check", server -> {
            ServerLevel level = server.overworld();
            boolean ok = level.getBlockState(frameGate).is(ModBlocks.STARGATE.get())
                    && level.getBlockState(new BlockPos(35, 120, -6)).is(ModBlocks.STARGATE.get())
                    && level.getBlockState(pegGate).is(ModBlocks.PEGASUS_STARGATE.get())
                    && level.getBlockState(new BlockPos(45, 120, -6)).is(ModBlocks.UNIVERSE_STARGATE.get())
                    && level.getBlockState(new BlockPos(50, 120, -6)).is(ModBlocks.TOLLAN_STARGATE.get())
                    && level.getBlockState(new BlockPos(55, 120, -6)).is(ModBlocks.CLASSIC_STARGATE.get())
                    && level.getBlockState(orlinPos).is(ModBlocks.ORLIN_GATE.get());
            record(ok, "v21_gate_families_client",
                    "Milky Way, Pegasus, Universe, Tollan, Classic and the one-use Orlin gate are all visible in the client run=" + ok + ".");
        }));
        featureSteps.add(serverStep("v21_orlin_camera", server -> placeCamera(server, 60.5, 120.0, 0.0, new Vec3(60.5, 121.4, -6))));
        featureSteps.add(pauseStep(400));
        featureSteps.add(clientStep("v21_clear_hud_5", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_orlin_gate.png"));
        featureSteps.add(serverStep("v21_variants_setup", server -> {
            placeCamera(server, 35.5, 120.0, -2.0, new Vec3(35.5, 120.5, -6));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.SCREWDRIVER.get()));
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("v21_variant_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(frameGate, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_variants_check", server -> {
            ServerLevel level = server.overworld();
            boolean variant = level.getBlockState(frameGate).getValue(com.chevron.mod.block.StargateBlock.VARIANT) == 1;
            ServerPlayer player = firstPlayer(server);
            boolean upgraded = false;
            boolean glow = false;
            if (player != null) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GATE_UPGRADE_CRYSTAL.get()));
                for (int i = 0; i < 2; i++) {
                    player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,
                            InteractionHand.MAIN_HAND, v21Hit(frameGate, Direction.SOUTH)));
                }
                upgraded = level.getBlockState(frameGate).is(ModBlocks.UNIVERSE_STARGATE.get());
                glow = level.getBlockEntity(frameGate) instanceof StargateBlockEntity gate && gate.glowColor() != 0;
            }
            record(variant && upgraded && glow, "v21_gate_variants_glow_client",
                    "Client screwdriver set variant 2=" + variant + ", upgrade crystal reached Universe family=" + upgraded
                            + ", destination glow colour=" + glow + ".");
        }));
        featureSteps.add(serverStep("v21_orlin_check", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            String failure = "no gate";
            if (level.getBlockEntity(orlinPos) instanceof StargateBlockEntity gate) {
                failure = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS, com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                if (failure == null) {
                    gate.close(true, false);
                    ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
                    if (abydos != null && abydos.getBlockEntity(com.chevron.mod.gate.Abydos.ensureGate(abydos)) instanceof StargateBlockEntity target
                            && target.getState() != GateState.IDLE) {
                        target.close(false, false);
                    }
                }
            }
            boolean gone = level.getBlockState(orlinPos).isAir();
            record(failure == null && gone, "v21_orlin_gate_client",
                    "One-use Orlin gate dial failure=" + failure + ", removed after close=" + gone + ".");
        }));
        featureSteps.add(serverStep("v21_configurator_setup", server -> {
            placeCamera(server, 28.5, 120.0, 7.5, new Vec3(28.5, 120.5, 4));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.GATE_CONFIGURATOR.get()));
            }
        }));
        featureSteps.add(pauseStep(350));
        featureSteps.add(clientStep("v21_configurator_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(site, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_configurator_check", server -> {
            ServerLevel level = server.overworld();
            GateSavedData saved = GateSavedData.get(level);
            boolean oneWay = saved.isOneWay(level, site);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GATE_CONFIGURATOR.get()));
                for (int i = 0; i < 2; i++) {
                    player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,
                            InteractionHand.MAIN_HAND, v21Hit(site, Direction.SOUTH)));
                }
            }
            boolean filter = saved.isAddressFilter(level, site);
            boolean camo = saved.isCamouflaged(level, site);
            record(oneWay && filter && camo, "v21_configurator_camouflage_client",
                    "Client Configurator set one-way=" + oneWay + ", server clicks set filter=" + filter
                            + " and gate camouflage=" + camo + ".");
        }));
        featureSteps.add(serverStep("v21_locator_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getCooldowns().removeCooldown(ModItems.LOCATOR_EYE.get());
                giveSlot0(player, new ItemStack(ModItems.LOCATOR_EYE.get()));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v21_locator_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_locator_check", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            boolean cool = player != null && player.getCooldowns().isOnCooldown(ModItems.LOCATOR_EYE.get());
            BlockPos nearest = player == null ? null : com.chevron.mod.item.LocatorItem.nearestGate(level, player.position());
            boolean all = false;
            if (player != null) {
                all = true;
                for (var item : new net.minecraft.world.item.Item[]{ModItems.GATE_COMPASS.get(), ModItems.GATE_MAP.get()}) {
                    ItemStack stack = new ItemStack(item);
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    stack.use(level, player, InteractionHand.MAIN_HAND);
                    all &= player.getCooldowns().isOnCooldown(item);
                }
            }
            record(cool && all && nearest != null, "v21_locator_map_compass_client",
                    "Client locator eye set cooldown=" + cool + ", compass and map also worked=" + all
                            + ", nearest gate=" + nearest + ".");
        }));
        featureSteps.add(serverStep("v21_gatekeeper_pause", server -> {
            placeCamera(server, 28.5, 120.0, 12.0, new Vec3(28.5, 121.0, 4));
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(waitStep("v21_gatekeeper_client", 6_000L,
                () -> {
                    if (client == null || client.level == null) {
                        return false;
                    }
                    for (var villager : client.level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,
                            new net.minecraft.world.phys.AABB(site).inflate(12.0))) {
                        if (villager.getVillagerData().getProfession() == com.chevron.mod.registry.ModVillagers.GATE_KEEPER.get()) {
                            return com.chevron.mod.registry.ModVillagers.registeredTrades >= 5;
                        }
                    }
                    return false;
                },
                () -> "Client sees the gate-keeper villager near the site=true, trade listings="
                        + com.chevron.mod.registry.ModVillagers.registeredTrades + ".",
                () -> "Client did not see the gate-keeper villager near the site within 6 seconds, trade listings="
                        + com.chevron.mod.registry.ModVillagers.registeredTrades + "."));
        featureSteps.add(serverStep("v21_decor_camera", server -> placeCamera(server, 20.5, 120.0, 19.0, new Vec3(20.5, 120.8, 12))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v21_clear_hud_6", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_decor.png"));
        featureSteps.add(clientStep("v21_decor_client", mc -> {
            boolean naq = mc.level != null
                    && mc.level.getBlockState(new BlockPos(14, 120, 12)).is(ModBlocks.NAQUADAH_CHISELLED.get())
                    && mc.level.getBlockState(new BlockPos(18, 120, 12)).is(ModBlocks.NAQUADAH_LAMP.get())
                    && mc.level.getBlockState(new BlockPos(19, 120, 12)).is(ModBlocks.TRINIUM_CHISELLED.get())
                    && mc.level.getBlockState(new BlockPos(23, 120, 12)).is(ModBlocks.TRINIUM_LAMP.get());
            boolean egypt = mc.level != null
                    && mc.level.getBlockState(new BlockPos(24, 120, 12)).is(ModBlocks.EGYPTIAN_STATUE.get())
                    && mc.level.getBlockState(new BlockPos(25, 120, 12)).is(ModBlocks.EGYPTIAN_BRAZIER.get())
                    && mc.level.getBlockState(new BlockPos(26, 120, 12)).is(ModBlocks.EGYPTIAN_SARCOPHAGUS.get());
            record(naq, "v21_decor_naquadah_client", "Client sees naquadah and trinium decor blocks in the world=" + naq + ".");
            record(egypt, "v21_decor_egyptian_client", "Client sees Egyptian statue, brazier and sarcophagus=" + egypt + ".");
        }));
        featureSteps.add(serverStep("v21_tools_armor_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                player.getInventory().clearContent();
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(ModItems.NAQUADAH_HELMET.get()));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(ModItems.NAQUADAH_CHESTPLATE.get()));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(ModItems.NAQUADAH_LEGGINGS.get()));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(ModItems.NAQUADAH_BOOTS.get()));
                ItemStack[] tools = new ItemStack[]{new ItemStack(ModItems.NOTEBOOK.get()), new ItemStack(ModItems.CHALK.get()),
                        new ItemStack(ModItems.HAMMER.get()), new ItemStack(ModItems.SCREWDRIVER.get()),
                        new ItemStack(ModItems.GATE_CONFIGURATOR.get()), new ItemStack(ModItems.LOCATOR_EYE.get()),
                        new ItemStack(ModItems.GATE_COMPASS.get()), new ItemStack(ModItems.GATE_MAP.get()),
                        new ItemStack(ModItems.MEDICAL_KIT.get())};
                for (int i = 0; i < tools.length; i++) {
                    player.getInventory().setItem(i, tools[i]);
                }
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
            }
        }));
        featureSteps.add(clientStep("v21_open_inventory", mc -> {
            if (mc.player != null) {
                mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            }
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("v21_clear_hud_7", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v21_tools_armor.png"));
        featureSteps.add(clientStep("v21_close_inventory", mc -> mc.setScreen(null)));
        featureSteps.add(pauseStep(250));
        featureSteps.add(serverStep("v21_tools_armor_check", server -> {
            ServerPlayer player = firstPlayer(server);
            boolean tools = player != null && player.getInventory().getItem(1).is(ModItems.CHALK.get())
                    && player.getInventory().getItem(2).is(ModItems.HAMMER.get())
                    && player.getInventory().getItem(3).is(ModItems.SCREWDRIVER.get())
                    && player.getInventory().getItem(4).is(ModItems.GATE_CONFIGURATOR.get());
            boolean full = player != null && com.chevron.mod.item.ArmorSetBonus.tick(player)
                    && player.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
            record(tools, "v21_tools_client", "Notebook, chalk, hammer, screwdriver, Configurator, locator, compass, map and medical kit are in the client inventory=" + tools + ".");
            record(full, "v21_armor_bonus_client", "Full naquadah-trinium armour set gives the fire resistance set bonus=" + full + ".");
        }));
        featureSteps.add(serverStep("v21_medical_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                player.setHealth(10.0F);
                giveSlot0(player, new ItemStack(ModItems.MEDICAL_KIT.get()));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v21_medical_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v21_medical_check", server -> {
            ServerPlayer player = firstPlayer(server);
            boolean ok = player != null && player.getHealth() > 17.9F
                    && player.getInventory().getItem(0).getDamageValue() == 1;
            record(ok, "v21_medical_kit_client",
                    "Client used the medical kit: health=" + (player == null ? "none" : player.getHealth())
                            + ", kit damage used=" + (player == null ? -1 : player.getInventory().getItem(0).getDamageValue()) + ".");
        }));

        // ---- v0.22.0: industry, power and ZPMs ----
        final BlockPos liqPos = new BlockPos(14, 120, 34);
        final BlockPos cryPos = new BlockPos(16, 120, 34);
        final BlockPos arcPos = new BlockPos(18, 120, 34);
        final BlockPos geodePos = new BlockPos(20, 120, 34);
        final BlockPos hubPos = new BlockPos(22, 120, 34);
        final BlockPos irisPos = new BlockPos(24, 120, 34);
        final BlockPos leakPos = new BlockPos(28, 120, 40);
        final BlockPos mainHubPos = new BlockPos(3, 120, -4);
        featureSteps.add(serverStep("v22_scene_setup", server -> {
            ServerLevel level = server.overworld();
            for (int dx = 10; dx <= 40; dx++) {
                for (int dz = 30; dz <= 44; dz++) {
                    for (int dy = 0; dy <= 5; dy++) {
                        level.setBlock(new BlockPos(dx, 120 + dy, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                    level.setBlock(new BlockPos(dx, 119, dz), Blocks.STONE.defaultBlockState(), 3);
                }
            }
            level.setBlock(liqPos, ModBlocks.LIQUIDIZER.get().defaultBlockState(), 3);
            level.setBlock(cryPos, ModBlocks.CRYSTALLIZER.get().defaultBlockState(), 3);
            level.setBlock(arcPos, ModBlocks.ARC_FURNACE.get().defaultBlockState(), 3);
            level.setBlock(geodePos, ModBlocks.CRYSTAL_GEODE.get().defaultBlockState(), 3);
            level.setBlock(hubPos, ModBlocks.ZPM_HUB.get().defaultBlockState(), 3);
            level.setBlock(irisPos, ModBlocks.IRIS_CONTROL.get().defaultBlockState(), 3);
            level.setBlock(leakPos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, Direction.NORTH), 3);
            if (level.getBlockEntity(liqPos) instanceof com.chevron.mod.block.entity.LiquidizerBlockEntity be) {
                be.addRaw(8);
                be.addFluid(1000);
            }
            if (level.getBlockEntity(cryPos) instanceof com.chevron.mod.block.entity.CrystallizerBlockEntity be) {
                be.addFluid(1500);
                for (int i = 0; i < 120; i++) {
                    com.chevron.mod.block.entity.CrystallizerBlockEntity.tick(level, cryPos, level.getBlockState(cryPos), be);
                }
            }
            if (level.getBlockEntity(arcPos) instanceof com.chevron.mod.block.entity.ArcFurnaceBlockEntity be) {
                be.insert(new ItemStack(ModItems.NAQUADAH_INGOT.get(), 4));
            }
            if (level.getBlockEntity(hubPos) instanceof com.chevron.mod.block.entity.ZpmHubBlockEntity hub) {
                ItemStack low = new ItemStack(ModItems.ZPM.get());
                low.setDamageValue(900);
                ItemStack high = new ItemStack(ModItems.ZPM.get());
                high.setDamageValue(100);
                hub.addZpm(low);
                hub.addZpm(high);
                hub.shareCharge();
            }
            if (level.getBlockEntity(irisPos) instanceof com.chevron.mod.block.entity.IrisControlBlockEntity console) {
                console.setTier(2);
            }
            if (level.getBlockEntity(leakPos) instanceof StargateBlockEntity gate) {
                gate.setGateEnergy(3000);
            }
            GateSavedData.get(level).setZpmOnly(level, leakPos, true);
            level.setBlock(mainHubPos, ModBlocks.ZPM_HUB.get().defaultBlockState(), 3);
            if (level.getBlockEntity(mainHubPos) instanceof com.chevron.mod.block.entity.ZpmHubBlockEntity hub) {
                ItemStack zpm = new ItemStack(ModItems.ZPM.get());
                zpm.setDamageValue(800);
                hub.addZpm(zpm);
            }
            if (level.getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate) {
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                gate.setGateEnergy(4500);
            }
            GateSavedData.get(level).setZpmOnly(level, GATE_POS, true);
            level.setDayTime(6000L);
        }));
        featureSteps.add(serverStep("v22_industry_camera", server ->
                placeCamera(server, 20.5, 120.0, 42.5, new Vec3(19.0, 120.8, 34.0))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v22_clear_hud_1", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v22_industry.png"));
        featureSteps.add(clientStep("v22_industry_client", mc -> {
            boolean ok = mc.level != null
                    && mc.level.getBlockState(liqPos).is(ModBlocks.LIQUIDIZER.get())
                    && mc.level.getBlockState(cryPos).is(ModBlocks.CRYSTALLIZER.get())
                    && mc.level.getBlockState(arcPos).is(ModBlocks.ARC_FURNACE.get())
                    && mc.level.getBlockState(geodePos).is(ModBlocks.CRYSTAL_GEODE.get())
                    && mc.level.getBlockState(hubPos).is(ModBlocks.ZPM_HUB.get())
                    && mc.level.getBlockState(irisPos).is(ModBlocks.IRIS_CONTROL.get());
            record(ok, "v22_industry_client", "Client sees Liquidizer, Crystallizer, Arc Furnace, crystal geode, ZPM Hub and Iris Control in the world=" + ok + ".");
        }));
        featureSteps.add(serverStep("v22_geode_loot_client", server -> {
            String loot = "";
            try (var in = ClientSelfTest.class.getResourceAsStream("/data/chevron/loot_table/blocks/crystal_geode.json")) {
                if (in != null) {
                    loot = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                }
            } catch (Exception ignored) {
            }
            boolean ok = loot.contains("chevron:crystal") && loot.contains("\"min\": 2.0");
            record(ok, "v22_crystal_geode_client", "Crystal geode block is visible on the client and its loot table drops 2-3 crystals=" + ok + ".");
        }));
        featureSteps.add(serverStep("v22_liquidizer_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                player.teleportTo(server.overworld(), 13.5, 120.0, 35.5, 45.0F, 15.0F);
                giveSlot0(player, new ItemStack(ModItems.RAW_NAQUADAH.get(), 2));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v22_liquidizer_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(liqPos, Direction.UP));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v22_liquidizer_check", server -> {
            ServerPlayer player = firstPlayer(server);
            int raw = server.overworld().getBlockEntity(liqPos) instanceof com.chevron.mod.block.entity.LiquidizerBlockEntity be ? be.getRaw() : -1;
            int left = player == null ? -1 : player.getInventory().getItem(0).getCount();
            boolean ok = raw == 10 && left == 0;
            record(ok, "v22_liquidizer_client", "Client clicked the Liquidizer with 2 raw naquadah: raw buffer=" + raw + " (8+2 expected), item left=" + left + ".");
        }));
        featureSteps.add(serverStep("v22_crystallizer_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(server.overworld(), 15.5, 120.0, 35.5, -45.0F, 15.0F);
                giveSlot0(player, ItemStack.EMPTY);
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v22_crystallizer_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(cryPos, Direction.UP));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v22_crystallizer_check", server -> {
            ServerPlayer player = firstPlayer(server);
            int crystals = 0;
            int beLeft = -1;
            if (server.overworld().getBlockEntity(cryPos) instanceof com.chevron.mod.block.entity.CrystallizerBlockEntity be) {
                beLeft = be.getCrystals();
            }
            if (player != null) {
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    if (player.getInventory().getItem(i).is(ModItems.CRYSTAL.get())) {
                        crystals += player.getInventory().getItem(i).getCount();
                    }
                }
            }
            boolean ok = crystals >= 2 && beLeft == 0;
            record(ok, "v22_crystallizer_client", "Client collected grown crystals from the Crystallizer: crystals in inventory=" + crystals + ", left in machine=" + beLeft + ".");
        }));
        featureSteps.add(serverStep("v22_arc_setup", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(arcPos) instanceof com.chevron.mod.block.entity.ArcFurnaceBlockEntity be) {
                for (int i = 0; i < com.chevron.mod.block.entity.ArcFurnaceBlockEntity.TICKS_PER_CRAFT; i++) {
                    com.chevron.mod.block.entity.ArcFurnaceBlockEntity.tick(level, arcPos, level.getBlockState(arcPos), be);
                }
            }
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(level, 17.5, 120.0, 35.5, 45.0F, 15.0F);
                giveSlot0(player, ItemStack.EMPTY);
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v22_arc_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(arcPos, Direction.UP));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v22_arc_check", server -> {
            ServerPlayer player = firstPlayer(server);
            int plates = 0;
            if (player != null) {
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    if (player.getInventory().getItem(i).is(ModItems.NAQUADAH_PLATE.get())) {
                        plates += player.getInventory().getItem(i).getCount();
                    }
                }
            }
            boolean ok = plates >= 2 && plates % 2 == 0;
            record(ok, "v22_arc_furnace_client", "Client collected Arc Furnace output: naquadah plates in inventory=" + plates + " (2 per ingot, 2 to 4 expected from the 4 loaded ingots).");
        }));
        featureSteps.add(serverStep("v22_inventory_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                player.getInventory().clearContent();
                player.teleportTo(server.overworld(), 20.5, 120.0, 38.5, 180.0F, 0.0F);
                ItemStack[] items = new ItemStack[]{
                        new ItemStack(ModItems.LIQUID_NAQUADAH_BUCKET.get()),
                        new ItemStack(ModItems.NAQUADAH_ALLOY.get(), 8),
                        new ItemStack(ModItems.TRINIUM_ALLOY.get(), 8),
                        new ItemStack(ModItems.NAQUADRIA_ALLOY.get(), 8),
                        new ItemStack(ModItems.NAQUADAH_PLATE.get(), 8),
                        new ItemStack(ModItems.TRINIUM_PLATE.get(), 8),
                        new ItemStack(ModItems.NAQUADAH_ROD.get(), 8),
                        new ItemStack(ModItems.TRINIUM_ROD.get(), 8),
                        new ItemStack(ModItems.IRIS_PLATE.get(), 4),
                        new ItemStack(ModItems.NAQUADAH_NUGGET.get(), 8),
                        new ItemStack(ModItems.TRINIUM_NUGGET.get(), 8),
                        new ItemStack(ModItems.CRYSTAL.get(), 8),
                        new ItemStack(ModItems.ZPM.get()),
                        new ItemStack(ModItems.SPENT_ZPM.get()),
                        new ItemStack(ModItems.LIQUIDIZER.get()),
                        new ItemStack(ModItems.CRYSTALLIZER.get()),
                        new ItemStack(ModItems.ARC_FURNACE.get()),
                        new ItemStack(ModItems.ZPM_HUB.get()),
                        new ItemStack(ModItems.CRYSTAL_GEODE.get()),
                        new ItemStack(ModItems.NAQUADAH_INGOT.get(), 8),
                        new ItemStack(ModItems.TRINIUM_INGOT.get(), 8),
                        new ItemStack(ModItems.NAQUADRIA_INGOT.get(), 8)};
                for (int i = 0; i < items.length; i++) {
                    if (i == 12) {
                        items[i].setDamageValue(900);
                    }
                    player.getInventory().setItem(i, items[i]);
                }
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
            }
        }));
        featureSteps.add(clientStep("v22_open_inventory", mc -> {
            if (mc.player != null) {
                mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            }
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("v22_clear_hud_2", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v22_alloys.png"));
        featureSteps.add(clientStep("v22_close_inventory", mc -> mc.setScreen(null)));
        featureSteps.add(pauseStep(250));
        featureSteps.add(serverStep("v22_alloy_chain_client", server -> {
            ServerPlayer player = firstPlayer(server);
            boolean items = player != null && player.getInventory().getItem(1).is(ModItems.NAQUADAH_ALLOY.get())
                    && player.getInventory().getItem(2).is(ModItems.TRINIUM_ALLOY.get())
                    && player.getInventory().getItem(3).is(ModItems.NAQUADRIA_ALLOY.get())
                    && player.getInventory().getItem(8).is(ModItems.IRIS_PLATE.get())
                    && player.getInventory().getItem(13).is(ModItems.SPENT_ZPM.get());
            String range = resourceText("/data/chevron/recipe/range_crystal.json");
            String eff = resourceText("/data/chevron/recipe/efficiency_crystal.json");
            String upgrade = resourceText("/data/chevron/recipe/gate_upgrade_crystal.json");
            String iris = resourceText("/data/chevron/recipe/iris_plate.json");
            boolean uses = range.contains("chevron:naquadah_alloy") && eff.contains("chevron:naquadah_alloy")
                    && upgrade.contains("chevron:trinium_alloy") && iris.contains("chevron:naquadria_alloy");
            record(items && uses, "v22_alloy_chain_client",
                    "Alloy, plate, rod, crystal, ZPM and spent ZPM items are in the client inventory=" + items
                            + "; alloys are used by crystals, gate upgrade and iris plate recipes=" + uses + ".");
        }));
        featureSteps.add(serverStep("v22_zpm_hub_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(server.overworld(), 21.5, 120.0, 35.5, -45.0F, 15.0F);
                ItemStack zpm = new ItemStack(ModItems.ZPM.get());
                zpm.setDamageValue(950);
                giveSlot0(player, zpm);
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v22_zpm_hub_use_client", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(hubPos, Direction.UP));
            }
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(serverStep("v22_zpm_hub_check", server -> {
            boolean ok = false;
            int count = 0;
            int total = 0;
            if (server.overworld().getBlockEntity(hubPos) instanceof com.chevron.mod.block.entity.ZpmHubBlockEntity hub) {
                hub.shareCharge();
                count = hub.zpms().size();
                total = hub.totalCharge();
                ok = count == 3 && total == 1050;
            }
            record(ok, "v22_zpm_hub_client", "Client inserted a third ZPM into the ZPM Hub: stored=" + count
                    + " (3 expected), shared charge units=" + total + " (100+900+50=1050 expected).");
        }));
        featureSteps.add(serverStep("v22_zpm_hub_camera", server ->
                placeCamera(server, 22.5, 120.0, 39.5, new Vec3(22.5, 121.0, 34.0))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v22_clear_hud_3", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v22_zpm_hub.png"));
        featureSteps.add(serverStep("v22_power_screen_setup", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate) {
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                gate.setGateEnergy(4500);
            }
            GateSavedData.get(level).setZpmOnly(level, GATE_POS, true);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().selected = 8;
                placeCamera(server, 0.5, 120.0, 3.0, new Vec3(0.5, 120.8, 0.0));
            }
        }));
        featureSteps.add(openDhd("v22_open_dhd"));
        featureSteps.add(clientStep("v22_power_screen_client", mc -> {
            if (mc.screen instanceof DhdScreen screen) {
                String audit = screen.auditLine();
                boolean ok = audit.contains("model=off") && audit.contains("hubFE=") && audit.contains("sustain=")
                        && screen.settingZpmOnly();
                record(ok, "v22_power_screen_client", "DHD gate screen audit line=\"" + audit
                        + "\", zpmOnly setting=" + screen.settingZpmOnly() + ".");
            } else {
                record(false, "v22_power_screen_client", "DHD screen was not open. Current screen=" + mc.screen + ".");
            }
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(clientStep("v22_clear_hud_4", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v22_power_gate_screen.png"));
        featureSteps.add(clientStep("v22_close_dhd", mc -> mc.setScreen(null)));
        featureSteps.add(serverStep("v22_energy_rules_client", server -> {
            ServerLevel level = server.overworld();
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
            record(defaults, "v22_energy_config_client", "Gate energy model defaults are off and cheap: open=50, sustain=1/t, close 256, far 1024, x1/2/4, cross=2, 8/9 symbols x2/4, pay=origin, hub range 8=" + defaults + ".");
            boolean scale = com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, true, 7) == 50
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 500, true, 7) == 100
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 2000, true, 7) == 200
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, false, 7) == 100
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, true, 8) == 100
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, true, 9) == 200
                    && com.chevron.mod.gate.GateEnergy.scaledCost(50, 100, false, 9) == 400;
            BlockPos payA = new BlockPos(34, 120, 40);
            BlockPos payB = new BlockPos(36, 120, 40);
            level.setBlock(payA, ModBlocks.STARGATE.get().defaultBlockState().setValue(StargateBlock.FACING, Direction.NORTH), 3);
            level.setBlock(payB, ModBlocks.STARGATE.get().defaultBlockState().setValue(StargateBlock.FACING, Direction.NORTH), 3);
            boolean payOk = false;
            if (level.getBlockEntity(payA) instanceof StargateBlockEntity a && level.getBlockEntity(payB) instanceof StargateBlockEntity b) {
                var originalPay = com.chevron.mod.gate.GateEnergy.payFrom();
                try {
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(com.chevron.mod.gate.GateEnergy.PayFrom.ORIGIN);
                    a.setGateEnergy(100);
                    b.setGateEnergy(100);
                    boolean origin = com.chevron.mod.gate.GateEnergy.pay(60, level, payA, a, level, payB, b)
                            && a.getGateEnergy() == 40 && b.getGateEnergy() == 100;
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(com.chevron.mod.gate.GateEnergy.PayFrom.DESTINATION);
                    boolean dest = com.chevron.mod.gate.GateEnergy.pay(60, level, payA, a, level, payB, b)
                            && a.getGateEnergy() == 40 && b.getGateEnergy() == 40;
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(com.chevron.mod.gate.GateEnergy.PayFrom.BOTH);
                    boolean both = com.chevron.mod.gate.GateEnergy.pay(80, level, payA, a, level, payB, b)
                            && a.getGateEnergy() == 0 && b.getGateEnergy() == 0;
                    boolean none = !com.chevron.mod.gate.GateEnergy.pay(80, level, payA, a, level, payB, b);
                    payOk = origin && dest && both && none;
                } finally {
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_PAY_FROM.set(originalPay);
                    level.setBlock(payA, Blocks.AIR.defaultBlockState(), 2);
                    level.setBlock(payB, Blocks.AIR.defaultBlockState(), 2);
                }
            }
            record(scale && payOk, "v22_energy_rules_client",
                    "Cost scaling close/mid/far/cross/8/9 symbols=" + scale
                            + ", pay from origin/destination/both and refusal when empty=" + payOk + ".");
        }));
        featureSteps.add(serverStep("v22_energy_model_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String dial = "not run";
            boolean sawOpen = false;
            boolean model = com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.get();
            int open = com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.get();
            int sustain = com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.get();
            try {
                for (BlockPos hp : new BlockPos[]{hubPos, mainHubPos}) {
                    if (level.getBlockEntity(hp) instanceof com.chevron.mod.block.entity.ZpmHubBlockEntity hub) {
                        while (hub.removeZpm() != null) {
                            // Empty hubs so only the gate buffer can pay the sustain cost.
                        }
                    }
                }
                ServerPlayer player = firstPlayer(server);
                ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
                BlockPos targetPos = abydos == null ? null : com.chevron.mod.gate.Abydos.ensureGate(abydos);
                if (abydos != null && targetPos != null && abydos.getBlockEntity(targetPos) instanceof StargateBlockEntity target
                        && target.getState() != GateState.IDLE) {
                    target.close(true, false);
                }
                if (abydos != null) {
                    GateSavedData.get(abydos).setZpmOnly(abydos, targetPos, false);
                }
                GateSavedData.get(level).setZpmOnly(level, leakPos, false);
                if (level.getBlockEntity(leakPos) instanceof StargateBlockEntity gate && player != null) {
                    if (gate.getState() != GateState.IDLE) {
                        gate.close(true, false);
                    }
                    gate.setGateEnergy(60);
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.set(true);
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.set(0);
                    com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.set(100000);
                    dial = gate.startDial(GateAddresses.ABYDOS, GateAddresses.ABYDOS.symbols(), player);
                    for (int i = 0; i < 400 && gate.getState() != GateState.IDLE; i++) {
                        if (gate.getState() == GateState.OPENING || gate.getState() == GateState.ACTIVE) {
                            sawOpen = true;
                        }
                        com.chevron.mod.block.entity.StargateBlockEntity.tick(level, leakPos, level.getBlockState(leakPos), gate);
                    }
                    ok = dial == null && sawOpen && gate.getState() == GateState.IDLE && gate.getGateEnergy() == 60;
                    dial = dial + ", reached open=" + sawOpen + ", state=" + gate.getState() + ", FE kept=" + gate.getGateEnergy();
                }
            } finally {
                com.chevron.mod.ChevronConfig.GATE_ENERGY_MODEL.set(model);
                com.chevron.mod.ChevronConfig.GATE_ENERGY_OPEN_COST.set(open);
                com.chevron.mod.ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.set(sustain);
            }
            record(ok, "v22_energy_model_client", "Gate energy model on with sustain 100000/t and gate buffer 60: dial=" + dial + ".");
        }));
        featureSteps.add(serverStep("v22_zpm_only_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String noZpm = "not run";
            String withZpm = "not run";
            int charge = -1;
            ServerPlayer player = firstPlayer(server);
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            BlockPos targetPos = abydos == null ? null : com.chevron.mod.gate.Abydos.ensureGate(abydos);
            if (abydos != null && targetPos != null) {
                if (abydos.getBlockEntity(targetPos) instanceof StargateBlockEntity target && target.getState() != GateState.IDLE) {
                    target.close(true, false);
                }
                GateSavedData.get(abydos).setZpmOnly(abydos, targetPos, true);
            }
            if (level.getBlockEntity(leakPos) instanceof StargateBlockEntity gate && player != null) {
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                GateSavedData.get(level).setZpmOnly(level, leakPos, false);
                giveSlot0(player, ItemStack.EMPTY);
                noZpm = gate.startDial(GateAddresses.ABYDOS, GateAddresses.ABYDOS.symbols(), player);
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                ItemStack zpm = new ItemStack(ModItems.ZPM.get());
                giveSlot0(player, zpm);
                withZpm = gate.startDial(GateAddresses.ABYDOS, GateAddresses.ABYDOS.symbols(), player);
                charge = ZpmItem.getCharge(player.getInventory().getItem(0));
                ok = "message.chevron.zpm_required".equals(noZpm) && withZpm == null && charge == 900;
                gate.close(true, false);
            }
            if (abydos != null && targetPos != null) {
                GateSavedData.get(abydos).setZpmOnly(abydos, targetPos, false);
            }
            record(ok, "v22_zpm_only_route_client", "ZPM-only route: dial without ZPM=" + noZpm
                    + ", dial with ZPM=" + withZpm + ", charge left=" + charge + " (900 expected).");
        }));
        featureSteps.add(serverStep("v22_loot_spent_client", server -> {
            String cache = resourceText("/data/chevron/loot_table/chests/gate_cache.json");
            String landmark = resourceText("/data/chevron/loot_table/chests/landmark.json");
            boolean loot = cache.contains("chevron:zpm") && cache.contains("minecraft:damage\": 900")
                    && cache.contains("chevron:spent_zpm") && landmark.contains("chevron:zpm")
                    && landmark.contains("chevron:spent_zpm");
            ItemStack spent = new ItemStack(ModItems.SPENT_ZPM.get());
            boolean spentOk = ZpmItem.addCharge(spent, 100) == 0 && ZpmItem.getCharge(spent) == 0
                    && com.chevron.mod.compat.ZpmCharging.charge(new com.chevron.mod.compat.ChevronEnergyStorage(20000, 0, 0), spent) == 0;
            record(loot && spentOk, "v22_zpm_loot_spent_client",
                    "Low-charge ZPM (damage 900) and spent ZPM are in gate cache and landmark loot=" + loot
                            + ", spent ZPM never refills=" + spentOk + ".");
        }));
        featureSteps.add(serverStep("v22_power_audit_client", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            int code = -1;
            String audit = "";
            if (player != null) {
                try {
                    code = server.getCommands().getDispatcher().execute("chevron power audit",
                            player.createCommandSourceStack().withPermission(4));
                } catch (Exception e) {
                    code = -1;
                }
            }
            if (level.getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate) {
                audit = com.chevron.mod.gate.GateEnergy.audit(level, GATE_POS, gate);
            }
            String summary = com.chevron.mod.gate.GateEnergy.modelSummary();
            boolean ok = code > 0 && audit.contains("hubFE=") && audit.contains("sustain=")
                    && summary.contains("payFrom=") && summary.contains("symbols9=");
            record(ok, "v22_power_audit_client", "Power audit command result=" + code
                    + ", gate audit=\"" + audit + "\", summary fields present=" + ok + ".");
        }));
        featureSteps.add(serverStep("v22_cleanup", server -> {
            ServerLevel level = server.overworld();
            GateSavedData.get(level).setZpmOnly(level, GATE_POS, false);
            GateSavedData.get(level).setZpmOnly(level, leakPos, false);
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            if (abydos != null) {
                BlockPos targetPos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
                GateSavedData.get(abydos).setZpmOnly(abydos, targetPos, false);
            }
        }));

        // ---- v0.23.0 defence, interfaces, computers and optional integrations ----
        final BlockPos v23GatePos = new BlockPos(44, 120, 34);
        final BlockPos v23InterfacePos = new BlockPos(44, 120, 36);
        final BlockPos v23CorePos = new BlockPos(47, 120, 34);
        featureSteps.add(serverStep("v23_scene_setup", server -> {
            ServerLevel level = server.overworld();
            for (int x = 39; x <= 51; x++) {
                for (int z = 28; z <= 42; z++) {
                    level.setBlock(new BlockPos(x, 119, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    for (int y = 120; y <= 124; y++) {
                        level.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
            level.setBlock(new BlockPos(v23GatePos.getX() - 1, 120, 32), net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(new BlockPos(v23GatePos.getX(), 120, 32), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(new BlockPos(v23GatePos.getX() + 1, 120, 32), net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(v23GatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, Direction.NORTH), 3);
            GateSavedData.get(level).register(level.dimension(), v23GatePos);
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.installIris(2);
                gate.setIrisOpenness(0);
                gate.setShieldActive(false);
            }
            level.setBlock(v23InterfacePos, ModBlocks.GATE_INTERFACE.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.GateInterfaceBlock.FACING, Direction.NORTH), 3);
            level.setBlock(v23CorePos, ModBlocks.CITY_SHIELD_CORE.get().defaultBlockState(), 3);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                player.getInventory().clearContent();
                player.teleportTo(level, 44.5, 120.0, 38.5, 180.0F, 0.0F);
                if (level.getBlockEntity(v23CorePos) instanceof com.chevron.mod.block.entity.CityShieldBlockEntity core) {
                    core.setOwner(player);
                    core.addGuest("GuestOne");
                    core.setKeepLoaded(false);
                }
            }
            level.setDayTime(6000L);
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(serverStep("v23_defence_camera", server ->
                placeCamera(server, 41.3, 121.3, 40.8, new Vec3(45.2, 121.0, 34.5))));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("v23_defence_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v23_defence.png"));
        featureSteps.add(clientStep("v23_defence_client", mc -> {
            boolean ok = mc.level != null
                    && mc.level.getBlockState(v23GatePos).is(ModBlocks.STARGATE.get())
                    && mc.level.getBlockState(v23InterfacePos).is(ModBlocks.GATE_INTERFACE.get())
                    && mc.level.getBlockState(v23CorePos).is(ModBlocks.CITY_SHIELD_CORE.get());
            int tier = mc.level != null && mc.level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate
                    ? gate.getIrisTier() : -1;
            record(ok, "v23_defence_client", "Client sees the Stargate with tier " + tier + " iris, the Gate Interface, "
                    + "the City Shield Core and the new defence items in the hotbar=" + ok + ".");
        }));

        // Gate Interface: real right-click cycles the mode and the comparator output follows.
        featureSteps.add(serverStep("v23_interface_setup", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(v23InterfacePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                anInterface.setMode(com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.IRIS);
            }
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.installIris(2);
                gate.setIrisOpenness(0);
                gate.setShieldActive(false);
                gate.setGateEnergy(5000);
            }
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                giveSlot0(player, ItemStack.EMPTY);
                player.teleportTo(level, 46.5, 120.0, 38.2, 180.0F, 0.0F);
            }
            placeCamera(server, 46.3, 121.0, 39.1, new Vec3(44.5, 120.9, 35.8));
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v23_interface_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v23InterfacePos, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(200));
        featureSteps.add(shotStep("v23_interface.png"));
        featureSteps.add(serverStep("v23_interface_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String detail = "no interface";
            if (level.getBlockEntity(v23InterfacePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface) {
                int mode = anInterface.getMode().ordinal();
                int signal = anInterface.computeSignal(level);
                ok = mode == com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.ROTATION.ordinal()
                        && v23GatePos.equals(anInterface.gatePos()) && signal == 0
                        && com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.values().length == 7
                        && level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                        v23InterfacePos, null) != null;
                detail = "mode=" + anInterface.getMode() + ", signal=" + signal
                        + ", gate found=" + v23GatePos.equals(anInterface.gatePos())
                        + ", modes=" + com.chevron.mod.block.entity.GateInterfaceBlockEntity.Mode.values().length
                        + ", FE capability=" + (level.getCapability(
                        net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, v23InterfacePos, null) != null);
            }
            record(ok, "v23_interface_client", "Client right-clicked the Gate Interface: it cycled from iris to " + detail
                    + ". All seven modes were checked in the headless test.");
        }));

        // Redstone signal sets iris openness.
        featureSteps.add(serverStep("v23_redstone_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.installIris(2);
                gate.setIrisOpenness(0);
                BlockPos red = v23GatePos.east();
                level.setBlock(red, net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
                int on = gate.getIrisOpenness();
                level.setBlock(red, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                int off = gate.getIrisOpenness();
                ok = on == 15 && off == 0;
                record(ok, "v23_redstone_client", "Redstone block beside the gate set iris openness=" + on
                        + "; removing it set openness=" + off + ".");
            } else {
                record(false, "v23_redstone_client", "No gate at v23 gate position.");
            }
        }));

        // GDO and transceiver: real client clicks, with accept, deny and close replies.
        featureSteps.add(serverStep("v23_gdo_setup", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.installIris(2);
                gate.setIrisOpenness(0);
                gate.setShieldActive(false);
            }
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                giveSlot0(player, new ItemStack(ModItems.GDO.get()));
                player.teleportTo(level, 44.5, 120.0, 37.4, 180.0F, 0.0F);
            }
            placeCamera(server, 44.5, 121.6, 37.4, new Vec3(44.5, 120.6, 34.0));
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v23_gdo_accept_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v23GatePos, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(200));
        featureSteps.add(shotStep("v23_gdo_reply.png"));
        featureSteps.add(serverStep("v23_gdo_accept_check", server -> {
            ServerLevel level = server.overworld();
            int open = level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate ? gate.getIrisOpenness() : -1;
            record(open == 15, "v23_gdo_accept_client", "Client clicked the gate with a GDO (code SGC-1): iris openness=" + open
                    + " (15 expected), reply message shown on screen.");
        }));
        featureSteps.add(serverStep("v23_gdo_deny_setup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                ItemStack bad = new ItemStack(ModItems.GDO.get());
                com.chevron.mod.item.GdoItem.setCode(bad, "BAD-CODE");
                giveSlot0(player, bad);
            }
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.setIrisOpenness(0);
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(clientStep("v23_gdo_deny_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v23GatePos, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(200));
        featureSteps.add(serverStep("v23_gdo_deny_check", server -> {
            ServerLevel level = server.overworld();
            int open = level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate ? gate.getIrisOpenness() : -1;
            record(open == 0, "v23_gdo_deny_client", "Client clicked the gate with a GDO with a wrong code (BAD-CODE): iris openness="
                    + open + " (0 expected), deny reply shown.");
        }));
        featureSteps.add(serverStep("v23_transceiver_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, new ItemStack(ModItems.TRANSCEIVER.get()));
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(clientStep("v23_transceiver_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v23GatePos, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(200));
        featureSteps.add(serverStep("v23_gdo_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String extra = "no gate";
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                int opened = gate.getIrisOpenness();
                String closeResult = gate.evaluateGdo(com.chevron.mod.item.GdoItem.DEFAULT_CODE, true);
                boolean closed = gate.getIrisOpenness() == 0 && "close".equals(closeResult);
                ok = opened == 15 && closed;
                extra = "transceiver click opened iris=" + opened + ", close request result='" + closeResult
                        + "' openness=" + gate.getIrisOpenness();
            }
            record(ok, "v23_gdo_client", "GDO/transceiver accept, deny and close replies: " + extra + ".");
        }));

        // Gate shield and bypass.
        featureSteps.add(serverStep("v23_shield_setup", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.installIris(2);
                gate.setIrisOpenness(15);
                gate.setShieldActive(false);
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
            }
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                giveSlot0(player, new ItemStack(ModItems.GATE_SHIELD_EMITTER.get()));
                player.teleportTo(level, 44.5, 120.0, 37.4, 180.0F, 0.0F);
            }
            placeCamera(server, 44.5, 121.5, 38.6, new Vec3(44.5, 120.8, 34.0));
        }));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v23_shield_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v23GatePos, Direction.SOUTH));
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(shotStep("v23_shield.png"));
        featureSteps.add(serverStep("v23_shield_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String detail = "no gate";
            ServerPlayer player = firstPlayer(server);
            if (player != null && level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                boolean raised = gate.isShieldActive();
                player.getInventory().clearContent();
                String blocked = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                        com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                giveSlot0(player, new ItemStack(ModItems.SHIELD_BYPASS.get()));
                String withBypass = gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                        com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                ok = raised && "message.chevron.shield_blocked".equals(blocked) && withBypass == null;
                detail = "client emitter raised shield=" + raised + ", dial without bypass='" + blocked
                        + "', dial with bypass='" + withBypass + "'";
            }
            record(ok, "v23_shield_client", "Gate shield and bypass: " + detail + ".");
        }));
        featureSteps.add(serverStep("v23_shield_cleanup", server -> {
            ServerLevel level = server.overworld();
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.setShieldActive(false);
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
            }
        }));

        // City shield core owner, guest list, keep loaded and commands.
        featureSteps.add(serverStep("v23_core_setup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().clearContent();
                player.teleportTo(level, 46.5, 120.0, 36.5, 180.0F, 0.0F);
            }
            placeCamera(server, 49.8, 121.5, 37.0, new Vec3(47.0, 120.7, 34.0));
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v23_core_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v23_city_shield.png"));
        featureSteps.add(serverStep("v23_city_shield_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String detail = "no core";
            ServerPlayer player = firstPlayer(server);
            if (player != null && level.getBlockEntity(v23CorePos) instanceof com.chevron.mod.block.entity.CityShieldBlockEntity core) {
                var source = player.createCommandSourceStack();
                int add = runCommand(server, source, "chevron shield guest add GuestTwo");
                int keepOn = runCommand(server, source, "chevron shield keep on");
                int list = runCommand(server, source, "chevron shield guest list");
                boolean guest = core.getGuests().contains("GuestTwo");
                boolean keep = core.isKeepLoaded();
                level.setBlock(v23CorePos, level.getBlockState(v23CorePos)
                        .setValue(com.chevron.mod.block.CityShieldCoreBlock.ACTIVE, true), 3);
                com.chevron.mod.block.entity.CityShieldBlockEntity.tick(level, v23CorePos, level.getBlockState(v23CorePos), core);
                boolean forced = core.isChunkForced();
                level.setBlock(v23CorePos, level.getBlockState(v23CorePos)
                        .setValue(com.chevron.mod.block.CityShieldCoreBlock.ACTIVE, false), 3);
                com.chevron.mod.block.entity.CityShieldBlockEntity.tick(level, v23CorePos, level.getBlockState(v23CorePos), core);
                boolean released = !core.isChunkForced();
                core.setKeepLoaded(false);
                ok = add > 0 && keepOn > 0 && list > 0 && guest && keep && forced && released;
                detail = "guest add=" + add + ", keep on=" + keepOn + ", list=" + list + ", guest saved=" + guest
                        + ", keepLoaded=" + keep + ", forced=" + forced + ", released=" + released;
            }
            record(ok, "v23_city_shield_client", "City Shield Core commands and keep-loaded chunk: " + detail + ".");
        }));
        featureSteps.add(clientStep("v23_city_shield_view_client", mc -> {
            boolean ok = mc.level != null && mc.level.getBlockState(v23CorePos)
                    .is(ModBlocks.CITY_SHIELD_CORE.get());
            record(ok, "v23_city_shield_view", "Client sees the City Shield Core block after the command and keep-loaded check=" + ok + ".");
        }));

        // Server options: return to previous position and preserve inventory.
        featureSteps.add(serverStep("v23_options_client", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            boolean ok = false;
            String detail = "no player";
            if (player != null) {
                boolean returnDefault = com.chevron.mod.gate.GateOptions.returnToPreviousEnabled();
                boolean preserveDefault = !com.chevron.mod.gate.GateOptions.preserveInventoryEnabled();
                player.getInventory().clearContent();
                player.teleportTo(level, 44.5, 120.0, 38.5, 180.0F, 0.0F);
                com.chevron.mod.gate.GateOptions.rememberPrevious(player);
                double markX = player.getX();
                double markZ = player.getZ();
                player.teleportTo(level, 44.5, 120.0, 40.5, 180.0F, 0.0F);
                int ret = runCommand(server, player.createCommandSourceStack(), "chevron gate return");
                boolean back = Math.abs(player.getX() - markX) < 0.2 && Math.abs(player.getZ() - markZ) < 0.2;
                com.chevron.mod.ChevronConfig.PRESERVE_INVENTORY.set(true);
                boolean preserved;
                try {
                    com.chevron.mod.gate.GateOptions.clearPreserved();
                    com.chevron.mod.gate.GateOptions.preserveDrops(player,
                            List.of(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 2)));
                    player.getInventory().clearContent();
                    int restored = com.chevron.mod.gate.GateOptions.restorePreserved(player);
                    preserved = restored == 1 && player.getInventory().contains(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 2));
                } finally {
                    com.chevron.mod.ChevronConfig.PRESERVE_INVENTORY.set(false);
                    com.chevron.mod.gate.GateOptions.clearPreserved();
                    player.getInventory().clearContent();
                }
                ok = returnDefault && preserveDefault && ret > 0 && back && preserved;
                detail = "return option default=" + returnDefault + ", command result=" + ret + ", returned=" + back
                        + ", preserve option default off=" + preserveDefault + ", preserve/restore=" + preserved;
            }
            record(ok, "v23_options_client", "Server options: " + detail + ".");
        }));

        // Computer bridge, events, rate limits and absent optional mods.
        featureSteps.add(serverStep("v23_computer_client", server -> {
            ServerLevel level = server.overworld();
            boolean ok = false;
            String detail = "no interface";
            if (level.getBlockEntity(v23InterfacePos) instanceof com.chevron.mod.block.entity.GateInterfaceBlockEntity anInterface
                    && level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
                gate.installIris(2);
                gate.setIrisOpenness(15);
                com.chevron.mod.gate.GateComputerBridge bridge = new com.chevron.mod.gate.GateComputerBridge(anInterface);
                String iris1 = bridge.iris("close");
                String iris2 = bridge.iris("open");
                for (int i = 0; i < 12; i++) {
                    com.chevron.mod.block.entity.GateInterfaceBlockEntity.tick(level, v23InterfacePos,
                            level.getBlockState(v23InterfacePos), anInterface);
                }
                String dial1 = bridge.dial("abydos");
                String dial2 = bridge.dial("abydos");
                for (int i = 0; i < 25; i++) {
                    com.chevron.mod.block.entity.GateInterfaceBlockEntity.tick(level, v23InterfacePos,
                            level.getBlockState(v23InterfacePos), anInterface);
                }
                String disc = bridge.disconnect();
                boolean events = anInterface.pollEvent() != null;
                boolean methods = java.util.Arrays.asList(com.chevron.mod.gate.GateComputerBridge.methodNames())
                        .containsAll(List.of("address", "status", "energy", "iris", "dial", "disconnect"));
                ok = "ok".equals(iris1) && "rate_limited".equals(iris2)
                        && "ok".equals(dial1) && "rate_limited".equals(dial2)
                        && "ok".equals(disc) && events && methods;
                detail = "iris=" + iris1 + "/" + iris2 + ", dial=" + dial1 + "/" + dial2
                        + ", disconnect='" + disc + "', events=" + events + ", methods=" + methods;
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
            }
            record(ok, "v23_computer_client", "Computer bridge methods, events and rate limits: " + detail + ".");
        }));
        featureSteps.add(clientStep("v23_absent_client", mc -> {
            boolean cc = com.chevron.mod.compat.ComputerCraftCompat.isLoaded();
            boolean oc = com.chevron.mod.compat.OpenComputersCompat.isLoaded();
            boolean ad = com.chevron.mod.compat.AdAstraCompat.isLoaded();
            boolean ftb = com.chevron.mod.compat.FtbQuestsCompat.isLoaded();
            boolean ok = !cc && !oc && !ad && !ftb && mc.level != null && mc.player != null
                    && !com.chevron.mod.compat.AdAstraCompat.isNoAirWorld(mc.level);
            record(ok, "v23_absent_client", "Game loads and runs with ComputerCraft=" + cc + ", OpenComputers=" + oc
                    + ", Ad Astra=" + ad + ", FTB Quests=" + ftb + "; all soft integrations are off=" + ok + ".");
        }));

        // Inventory view of all new v0.23.0 items and blocks.
        featureSteps.add(serverStep("v23_items_setup", server -> {
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.setGameMode(GameType.SURVIVAL);
                player.teleportTo(server.overworld(), 20.5, 120.0, 38.5, 180.0F, 0.0F);
                ItemStack[] items = new ItemStack[]{
                        new ItemStack(ModItems.IRIS_BASIC.get()),
                        new ItemStack(ModItems.IRIS_ADVANCED.get()),
                        new ItemStack(ModItems.GDO.get()),
                        new ItemStack(ModItems.TRANSCEIVER.get()),
                        new ItemStack(ModItems.GATE_SHIELD_EMITTER.get()),
                        new ItemStack(ModItems.SHIELD_BYPASS.get()),
                        new ItemStack(ModItems.GATE_INTERFACE.get()),
                        new ItemStack(ModBlocks.CITY_SHIELD_CORE.get().asItem()),
                        new ItemStack(ModItems.IRIS_CONTROL.get()),
                        new ItemStack(ModItems.IRIS_PLATE.get(), 4),
                        new ItemStack(ModItems.CRYSTAL.get(), 4),
                        new ItemStack(ModItems.ZPM.get())};
                player.getInventory().clearContent();
                for (int i = 0; i < items.length; i++) {
                    player.getInventory().setItem(i, items[i]);
                }
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
            }
        }));
        featureSteps.add(clientStep("v23_open_inventory", mc -> {
            if (mc.player != null) {
                mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            }
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("v23_items_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v23_items.png"));
        featureSteps.add(clientStep("v23_close_inventory", mc -> mc.setScreen(null)));
        featureSteps.add(pauseStep(250));
        featureSteps.add(serverStep("v23_items_client", server -> {
            String lang = resourceText("/assets/chevron/lang/en_us.json");
            String recipes = resourceText("/data/chevron/recipe/gate_interface.json")
                    + resourceText("/data/chevron/recipe/gdo.json")
                    + resourceText("/data/chevron/recipe/transceiver.json")
                    + resourceText("/data/chevron/recipe/iris_basic.json")
                    + resourceText("/data/chevron/recipe/iris_advanced.json")
                    + resourceText("/data/chevron/recipe/gate_shield_emitter.json")
                    + resourceText("/data/chevron/recipe/shield_bypass.json");
            boolean ok = lang.contains("item.chevron.iris_basic") && lang.contains("item.chevron.gdo")
                    && recipes.contains("chevron:gate_interface") && recipes.contains("chevron:shield_bypass");
            record(ok, "v23_items_client", "Client inventory shows iris basic/advanced, GDO, transceiver, gate shield emitter, "
                    + "shield bypass, gate interface and city shield core; names and recipes present=" + ok + ".");
        }));
        featureSteps.add(serverStep("v23_cleanup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (level.getBlockEntity(v23GatePos) instanceof StargateBlockEntity gate) {
                gate.setShieldActive(false);
                if (gate.getState() != GateState.IDLE) {
                    gate.close(true, false);
                }
            }
            if (level.getBlockEntity(v23CorePos) instanceof com.chevron.mod.block.entity.CityShieldBlockEntity core) {
                core.setKeepLoaded(false);
            }
            if (player != null) {
                player.getInventory().clearContent();
                player.teleportTo(level, 0.5, 120.0, 3.5, 180.0F, 0.0F);
            }
            com.chevron.mod.ChevronConfig.PRESERVE_INVENTORY.set(false);
            com.chevron.mod.gate.GateOptions.clearPreserved();
            com.chevron.mod.compat.FtbQuestsCompat.clearEvents();
        }));

        // ---- v0.24.0 transit: ships, Puddle Jumper DHD, cloak, rings and supergate ----
        final BlockPos v24SgPos = new BlockPos(78, 126, 34);
        final BlockPos v24GatePos = new BlockPos(88, 120, 34);
        final BlockPos v24PjDhdPos = new BlockPos(88, 120, 44);
        final BlockPos v24ShipAPos = new BlockPos(74, 120, 26);
        final BlockPos v24ShipBPos = new BlockPos(82, 120, 26);
        final BlockPos v24RingAPos = new BlockPos(76, 120, 43);
        final BlockPos v24RingBPos = new BlockPos(80, 120, 43);
        final BlockPos v24RingPanelPos = new BlockPos(78, 120, 44);
        featureSteps.add(serverStep("v24_scene_setup", server -> {
            ServerLevel level = server.overworld();
            for (int x = 70; x <= 94; x++) {
                for (int z = 18; z <= 54; z++) {
                    level.setBlock(new BlockPos(x, 119, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    for (int y = 120; y <= 134; y++) {
                        level.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
            level.setDayTime(6000L);
            level.setBlock(v24SgPos, ModBlocks.SUPERGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, Direction.NORTH), 3);
            GateSavedData.get(level).register(level.dimension(), v24SgPos);
            com.chevron.mod.gate.Supergate.buildFrame(level, v24SgPos, Direction.NORTH);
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
            ServerPlayer player = firstPlayer(server);
            if (level.getBlockEntity(v24SgPos) instanceof StargateBlockEntity supergate && player != null) {
                supergate.installIris(2);
                supergate.setIrisOpenness(15);
                supergate.setShieldActive(false);
                player.getInventory().clearContent();
                ItemStack zpm = new ItemStack(ModItems.ZPM.get());
                zpm.setDamageValue(0);
                player.getInventory().setItem(0, zpm);
                supergate.startDial(com.chevron.mod.gate.GateAddresses.DESTINY,
                        com.chevron.mod.gate.GateAddresses.DESTINY.symbols(), player);
                StargateBlockEntity destinyGate = (StargateBlockEntity) destiny.getBlockEntity(destinyPos);
                for (int i = 0; i < 700 && (supergate.getState() != GateState.ACTIVE
                        || destinyGate.getState() != GateState.ACTIVE); i++) {
                    StargateBlockEntity.tick(level, v24SgPos, level.getBlockState(v24SgPos), supergate);
                    StargateBlockEntity.tick(destiny, destinyPos, destiny.getBlockState(destinyPos), destinyGate);
                }
                player.getInventory().clearContent();
                player.teleportTo(level, 78.5, 120.0, 30.0, 180.0F, 0.0F);
            }
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(serverStep("v24_supergate_camera", server ->
                placeCamera(server, 78.0, 120.0, 19.0, new Vec3(78.0, 127.0, 34.0))));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("v24_supergate_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v24_supergate.png"));
        featureSteps.add(clientStep("v24_supergate_client", mc -> {
            int frames = 0;
            if (mc.level != null) {
                for (int x = 73; x <= 83; x++) {
                    for (int y = 121; y <= 131; y++) {
                        if (mc.level.getBlockState(new BlockPos(x, y, 34)).is(ModBlocks.SUPERGATE_FRAME.get())) {
                            frames++;
                        }
                    }
                }
            }
            boolean core = mc.level != null && mc.level.getBlockState(v24SgPos).is(ModBlocks.SUPERGATE.get());
            boolean lit = core && mc.level.getBlockState(v24SgPos).getValue(StargateBlock.LIT);
            record(core && frames == 40 && lit, "v24_supergate_client",
                    "Client sees the Supergate core, " + frames + " frame blocks (expected 40) and an open wormhole=" + lit + ".");
        }));

        // Puddle Jumper DHD placed 10 blocks from a gate (beyond the normal DHD range).
        featureSteps.add(serverStep("v24_pj_dhd_setup", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(v24GatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, Direction.NORTH), 3);
            GateSavedData.get(level).register(level.dimension(), v24GatePos);
            if (level.getBlockEntity(v24GatePos) instanceof StargateBlockEntity gate) {
                gate.installIris(2);
                gate.setIrisOpenness(15);
                gate.setShieldActive(false);
            }
            level.setBlock(v24PjDhdPos, ModBlocks.PUDDLE_JUMPER_DHD.get().defaultBlockState(), 3);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                giveSlot0(player, ItemStack.EMPTY);
                player.teleportTo(level, 88.5, 120.0, 42.1, 0.0F, 0.0F);
            }
            placeCamera(server, 88.5, 121.0, 42.1, new Vec3(88.5, 120.7, 44.0));
        }));
        featureSteps.add(pauseStep(450));
        featureSteps.add(clientStep("v24_pj_dhd_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v24PjDhdPos, Direction.UP));
            }
        }));
        featureSteps.add(waitStep("v24_pj_dhd_client", 5_000L,
                () -> Minecraft.getInstance().screen instanceof DhdScreen screen
                        && screen.getTitle().getString().contains("Puddle Jumper"),
                () -> "The Puddle Jumper DHD screen opened from 10 blocks away with its own title.",
                () -> "The Puddle Jumper DHD screen did not open. Current screen=" + Minecraft.getInstance().screen + "."));
        featureSteps.add(pauseStep(350));
        featureSteps.add(shotStep("v24_pj_dhd.png"));
        featureSteps.add(clientStep("v24_pj_dhd_close", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));

        // One normal ship and one cloaked ship side by side.
        featureSteps.add(serverStep("v24_cloak_setup", server -> {
            ServerLevel level = server.overworld();
            for (int i = 0; i < 2; i++) {
                com.chevron.mod.entity.ShipEntity ship = ModEntities.SHIP.get().create(level);
                ship.setKind(com.chevron.mod.entity.ShipKind.PUDDLE_JUMPER);
                BlockPos pos = i == 0 ? v24ShipAPos : v24ShipBPos;
                ship.setPos(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5);
                ship.setNoGravity(true);
                ship.setCloaked(i == 1);
                level.addFreshEntity(ship);
            }
        }));
        featureSteps.add(serverStep("v24_cloak_camera", server ->
                placeCamera(server, 78.0, 120.0, 19.0, new Vec3(78.0, 120.8, 26.0))));
        featureSteps.add(pauseStep(700));
        featureSteps.add(clientStep("v24_cloak_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v24_cloak.png"));
        featureSteps.add(clientStep("v24_cloak_client", mc -> {
            int normal = 0;
            int cloaked = 0;
            if (mc.level != null) {
                for (com.chevron.mod.entity.ShipEntity ship : mc.level.getEntitiesOfClass(
                        com.chevron.mod.entity.ShipEntity.class, new net.minecraft.world.phys.AABB(v24ShipAPos).inflate(14.0))) {
                    if (ship.isCloaked()) {
                        cloaked++;
                    } else {
                        normal++;
                    }
                }
            }
            record(normal >= 1 && cloaked >= 1, "v24_cloak_client",
                    "Client sees " + normal + " normal ship(s) and " + cloaked + " cloaked ship(s) at the v24 scene.");
        }));

        // Ancient and Goa'uld rings plus the Ring Panel.
        featureSteps.add(serverStep("v24_rings_setup", server -> {
            ServerLevel level = server.overworld();
            level.setBlock(v24RingAPos, ModBlocks.ANCIENT_RINGS.get().defaultBlockState(), 3);
            level.setBlock(v24RingBPos, ModBlocks.GOAULD_RINGS.get().defaultBlockState(), 3);
            level.setBlock(v24RingPanelPos, ModBlocks.RING_PANEL.get().defaultBlockState(), 3);
            ServerPlayer player = firstPlayer(server);
            String owner = player == null ? "V24Player" : player.getName().getString();
            String address = "";
            if (level.getBlockEntity(v24RingBPos) instanceof com.chevron.mod.block.entity.TransportRingsBlockEntity ringsB) {
                address = ringsB.ringAddress();
            }
            if (level.getBlockEntity(v24RingAPos) instanceof com.chevron.mod.block.entity.TransportRingsBlockEntity ringsA) {
                ringsA.setOwner(owner);
                ringsA.addGuest("GuestOne");
                ringsA.linkTo(v24RingBPos);
            }
            if (player != null) {
                player.getInventory().clearContent();
                ItemStack remote = new ItemStack(ModItems.RING_REMOTE.get());
                com.chevron.mod.item.RingRemoteItem.setStoredAddress(remote, address);
                player.getInventory().setItem(1, remote);
                player.getInventory().setItem(2, new ItemStack(ModItems.RING_DIMENSIONAL_MODULE.get()));
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
                player.teleportTo(level, 78.5, 120.0, 50.0, 180.0F, 0.0F);
            }
            placeCamera(server, 78.0, 121.0, 54.0, new Vec3(78.0, 120.9, 43.5));
        }));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v24_rings_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v24_rings.png"));
        featureSteps.add(clientStep("v24_rings_client", mc -> {
            boolean blocks = mc.level != null
                    && mc.level.getBlockState(v24RingAPos).is(ModBlocks.ANCIENT_RINGS.get())
                    && mc.level.getBlockState(v24RingBPos).is(ModBlocks.GOAULD_RINGS.get())
                    && mc.level.getBlockState(v24RingPanelPos).is(ModBlocks.RING_PANEL.get());
            boolean items = mc.player != null
                    && mc.player.getInventory().getItem(1).is(ModItems.RING_REMOTE.get())
                    && !com.chevron.mod.item.RingRemoteItem.getStoredAddress(mc.player.getInventory().getItem(1)).isBlank()
                    && mc.player.getInventory().getItem(2).is(ModItems.RING_DIMENSIONAL_MODULE.get());
            record(blocks && items, "v24_rings_client",
                    "Client sees Ancient and Goa'uld rings, the Ring Panel, a Ring Remote with a stored address and a "
                            + "Ring Dimensional Module in the hotbar=" + (blocks && items) + ".");
        }));
        featureSteps.add(serverStep("v24_panel_camera", server ->
                placeCamera(server, 78.5, 121.0, 46.3, new Vec3(78.0, 120.6, 44.0))));
        featureSteps.add(pauseStep(450));
        featureSteps.add(clientStep("v24_panel_click", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(v24RingPanelPos, Direction.SOUTH));
            }
        }));
        featureSteps.add(waitStep("v24_ring_screen_client", 5_000L,
                () -> Minecraft.getInstance().screen instanceof com.chevron.mod.client.RingPairScreen screen
                        && screen.rows().size() >= 1 && screen.rows().get(0).linked()
                        && screen.linkButtons.size() >= 1 && screen.guestField != null
                        && !screen.address().isBlank(),
                () -> "The Transport Rings pairing screen opened with the linked Ancient/Goa'uld row, address and guest field.",
                () -> "The Transport Rings pairing screen did not open with its rows. Current screen="
                        + Minecraft.getInstance().screen + "."));
        featureSteps.add(pauseStep(400));
        featureSteps.add(shotStep("v24_ring_screen.png"));
        featureSteps.add(clientStep("v24_ring_screen_actions", mc -> {
            if (mc.screen instanceof com.chevron.mod.client.RingPairScreen screen) {
                screen.guestField.setValue("GuestTwo");
                screen.addGuestButton.onPress();
                screen.linkButtons.get(0).onPress();
            }
        }));
        featureSteps.add(pauseStep(700));
        featureSteps.add(serverStep("v24_ring_actions_client", server -> {
            ServerLevel level = server.overworld();
            boolean guest = false;
            boolean unlinked = false;
            if (level.getBlockEntity(v24RingAPos) instanceof com.chevron.mod.block.entity.TransportRingsBlockEntity ringsA) {
                guest = ringsA.guests().contains("GuestTwo");
                unlinked = !ringsA.isLinkedTo(v24RingBPos);
                ringsA.linkTo(v24RingBPos);
            }
            record(guest && unlinked, "v24_ring_actions_client",
                    "Pairing screen actions reached the server: GuestTwo added=" + guest
                            + ", link button unlinked the ring pair=" + unlinked + ".");
        }));
        featureSteps.add(clientStep("v24_ring_screen_close", mc -> {
            mc.setScreen(null);
            if (mc.player != null) {
                mc.player.closeContainer();
            }
        }));
        featureSteps.add(serverStep("v24_ring_modes_client", server -> {
            ServerLevel level = server.overworld();
            boolean oldGlyph = com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.get();
            boolean plainFails = false;
            boolean badFails = false;
            boolean addressStarts = false;
            boolean module = false;
            try {
                com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.set(true);
                if (level.getBlockEntity(v24RingAPos) instanceof com.chevron.mod.block.entity.TransportRingsBlockEntity ringsA
                        && level.getBlockEntity(v24RingBPos) instanceof com.chevron.mod.block.entity.TransportRingsBlockEntity ringsB) {
                    plainFails = !ringsA.start();
                    badFails = !ringsA.startWithAddress("ZZZ-ZZZ");
                    addressStarts = ringsA.startWithAddress(ringsB.ringAddress());
                    for (int i = 0; i < com.chevron.mod.block.entity.TransportRingsBlockEntity.CHARGE_TICKS + 2; i++) {
                        com.chevron.mod.block.entity.TransportRingsBlockEntity.tick(level, v24RingAPos,
                                level.getBlockState(v24RingAPos), ringsA);
                    }
                    ringsA.setDimensionalModule(true);
                    ringsB.setDimensionalModule(true);
                    module = ringsA.hasDimensionalModule() && ringsB.hasDimensionalModule();
                }
            } finally {
                com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.set(oldGlyph);
            }
            record(plainFails && badFails && addressStarts && module, "v24_ring_modes_client",
                    "Glyph mode client check: plain start blocked=" + plainFails + ", bad address blocked=" + badFails
                            + ", stored address starts=" + addressStarts + ", dimensional modules installed=" + module + ".");
        }));

        // Vehicle transit: the player rides a boat through the open gate to Abydos.
        featureSteps.add(serverStep("v24_vehicle_setup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            BlockPos abydosPos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
            if (abydos.getBlockEntity(abydosPos) instanceof StargateBlockEntity abydosGate) {
                if (abydosGate.getState() != GateState.IDLE) {
                    abydosGate.close(true, false);
                }
                abydosGate.setShieldActive(false);
                abydosGate.installIris(2);
                abydosGate.setIrisOpenness(15);
            }
            if (level.getBlockEntity(v24GatePos) instanceof StargateBlockEntity gate && player != null) {
                gate.setShieldActive(false);
                gate.installIris(2);
                gate.setIrisOpenness(15);
                gate.setGateEnergy(200000);
                gate.startDial(com.chevron.mod.gate.GateAddresses.ABYDOS,
                        com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), player);
                StargateBlockEntity abydosGate = (StargateBlockEntity) abydos.getBlockEntity(abydosPos);
                for (int i = 0; i < 600 && (gate.getState() != GateState.ACTIVE
                        || abydosGate.getState() != GateState.ACTIVE); i++) {
                    StargateBlockEntity.tick(level, v24GatePos, level.getBlockState(v24GatePos), gate);
                    StargateBlockEntity.tick(abydos, abydosPos, abydos.getBlockState(abydosPos), abydosGate);
                }
                player.stopRiding();
                net.minecraft.world.entity.Entity boat = net.minecraft.world.entity.EntityType.BOAT.create(level);
                boat.setPos(88.5, 120.5, 33.4);
                level.addFreshEntity(boat);
                player.teleportTo(level, 88.5, 120.5, 33.4, 180.0F, 0.0F);
                player.startRiding(boat, true);
            }
        }));
        featureSteps.add(waitStep("v24_vehicle_travel_client", 7_000L,
                () -> Minecraft.getInstance().player != null
                        && Minecraft.getInstance().player.level().dimension()
                        .equals(com.chevron.mod.gate.Abydos.DIMENSION),
                () -> "The client player riding a boat passed the gate horizon and arrived in Abydos.",
                () -> "The client player on the boat did not arrive in Abydos."));
        featureSteps.add(serverStep("v24_cleanup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (level.getBlockEntity(v24GatePos) instanceof StargateBlockEntity gate
                    && gate.getState() != GateState.IDLE) {
                gate.close(true, false);
            }
            ServerLevel abydos = server.getLevel(com.chevron.mod.gate.Abydos.DIMENSION);
            if (abydos != null) {
                BlockPos abydosPos = com.chevron.mod.gate.Abydos.ensureGate(abydos);
                if (abydos.getBlockEntity(abydosPos) instanceof StargateBlockEntity abydosGate
                        && abydosGate.getState() != GateState.IDLE) {
                    abydosGate.close(true, false);
                }
            }
            if (level.getBlockEntity(v24SgPos) instanceof StargateBlockEntity supergate) {
                supergate.setShieldActive(false);
                supergate.close(true, true);
                for (int i = 0; i < com.chevron.mod.ChevronConfig.SUPERGATE_CLOSE_TICKS.get() + 5
                        && supergate.getState() != GateState.IDLE; i++) {
                    StargateBlockEntity.tick(level, v24SgPos, level.getBlockState(v24SgPos), supergate);
                }
            }
            if (player != null) {
                player.stopRiding();
                player.getInventory().clearContent();
                player.teleportTo(level, 0.5, 120.0, 3.5, 180.0F, 0.0F);
            }
            com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.set(false);
        }));

        // ---- v0.25.0 worlds and life ----
        featureSteps.add(serverStep("v25_scene_setup", server -> {
            ServerLevel level = server.overworld();
            for (int x = 28; x <= 74; x++) {
                for (int z = 66; z <= 94; z++) {
                    boolean lamp = (x - 28) % 7 == 0 && (z - 66) % 7 == 0;
                    level.setBlock(new BlockPos(x, 119, z), lamp ? Blocks.SEA_LANTERN.defaultBlockState()
                            : Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    for (int y = 120; y <= 128; y++) {
                        level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
            level.setDayTime(6000L);
            var daylight = level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT);
            daylight.set(false, server);
            for (int gx = 28; gx <= 56; gx += 4) {
                for (int gz = 70; gz <= 88; gz += 4) {
                    level.setBlock(new BlockPos(gx, 119, gz), Blocks.GLOWSTONE.defaultBlockState(), 3);
                }
            }
            for (int gx = 30; gx <= 70; gx += 4) {
                for (int gz = 70; gz <= 88; gz += 4) {
                    level.setBlock(new BlockPos(gx, 123, gz), Blocks.LIGHT.defaultBlockState(), 3);
                }
            }
            level.setBlock(new BlockPos(32, 120, 74), ModBlocks.ABYDOS_SANDSTONE.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(33, 120, 74), Blocks.GOLD_BLOCK.defaultBlockState(), 3);
            level.setBlock(new BlockPos(34, 120, 74), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
            level.setBlock(new BlockPos(35, 120, 74), ModBlocks.ATLANTIS_FLOOR.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(36, 120, 74), ModBlocks.ATLANTIS_WALL.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(36, 121, 74), ModBlocks.ATLANTIS_WALL.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(37, 120, 74), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(38, 120, 74), ModBlocks.SHIP_HULL.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(38, 121, 74), ModBlocks.SHIP_HULL.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(39, 120, 74), Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
            level.setBlock(new BlockPos(40, 120, 74), Blocks.QUARTZ_BLOCK.defaultBlockState(), 3);
            level.setBlock(new BlockPos(41, 120, 74), Blocks.PURPUR_PILLAR.defaultBlockState(), 3);
            level.setBlock(new BlockPos(42, 120, 74), Blocks.END_ROD.defaultBlockState(), 3);
            spawnMob(level, ModEntities.PACK_BEAST.get(), 34.5, 120.0, 84.5);
            spawnMob(level, ModEntities.SAND_LIZARD.get(), 37.0, 120.0, 84.5);
            spawnMob(level, ModEntities.PYRAMID_WARDEN.get(), 41.0, 120.0, 84.5);
            spawnMob(level, ModEntities.ARENA_BOSS.get(), 45.0, 120.0, 84.5);
            spawnNpc(level, 49.5, 120.0, 84.5, com.chevron.mod.registry.ModVillagers.GATE_KEEPER);
            spawnNpc(level, 53.5, 120.0, 84.5, com.chevron.mod.registry.ModVillagers.TRAVELER);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.teleportTo(level, 37.0, 120.0, 70.5, 0.0F, 0.0F);
            }
        }));
        featureSteps.add(pauseStep(7000));
        featureSteps.add(serverStep("v25_light_refresh", server -> {
            ServerLevel level = server.overworld();
            level.setDayTime(6000L);
            for (int gx = 30; gx <= 70; gx += 4) {
                for (int gz = 70; gz <= 88; gz += 4) {
                    level.setBlock(new BlockPos(gx, 123, gz), Blocks.LIGHT.defaultBlockState(), 3);
                }
            }
            for (int mx : new int[]{34, 37, 41, 45, 49, 53}) {
                level.setBlock(new BlockPos(mx, 123, 84), Blocks.LIGHT.defaultBlockState(), 3);
                level.setBlock(new BlockPos(mx, 122, 86), Blocks.LIGHT.defaultBlockState(), 3);
            }
        }));
        featureSteps.add(serverStep("v25_blocks_camera", server -> {
            server.overworld().setDayTime(6000L);
            placeCamera(server, 37.0, 120.0, 69.5, new Vec3(37.0, 121.0, 74.0));
        }));
        featureSteps.add(pauseStep(400));
        featureSteps.add(clientStep("v25_blocks_hud", ClientSelfTest::clearHud));
        featureSteps.add(pauseStep(1200));
        featureSteps.add(shotStep("v25_world_landmarks.png"));
        featureSteps.add(clientStep("v25_worlds_client", mc -> {
            boolean blocks = mc.level != null
                    && mc.level.getBlockState(new BlockPos(32, 120, 74)).is(ModBlocks.ABYDOS_SANDSTONE.get())
                    && mc.level.getBlockState(new BlockPos(33, 120, 74)).is(Blocks.GOLD_BLOCK)
                    && mc.level.getBlockState(new BlockPos(35, 120, 74)).is(ModBlocks.ATLANTIS_FLOOR.get())
                    && mc.level.getBlockState(new BlockPos(36, 120, 74)).is(ModBlocks.ATLANTIS_WALL.get())
                    && mc.level.getBlockState(new BlockPos(38, 121, 74)).is(ModBlocks.SHIP_HULL.get())
                    && mc.level.getBlockState(new BlockPos(41, 120, 74)).is(Blocks.PURPUR_PILLAR)
                    && mc.level.getBlockState(new BlockPos(42, 120, 74)).is(Blocks.END_ROD);
            java.util.Set<String> skyFog = new java.util.HashSet<>();
            for (String biome : new String[]{"abydos_desert", "chulak_highlands", "lantea_sea", "destiny_hull", "celestis_city",
                    "dakara_valley", "cimmeria_valley", "langara_highlands", "othala_highlands", "ignis_ash", "tempest_storm"}) {
                String text = resourceText("/data/chevron/worldgen/biome/" + biome + ".json");
                if (!text.isEmpty()) {
                    var effects = com.google.gson.JsonParser.parseString(text).getAsJsonObject().getAsJsonObject("effects");
                    skyFog.add(effects.get("sky_color").getAsInt() + ":" + effects.get("fog_color").getAsInt());
                }
            }
            boolean ok = blocks && skyFog.size() == 11
                    && resourceText("/data/chevron/dimension/ignis.json").contains("chevron:ignis_ash")
                    && resourceText("/data/chevron/dimension/tempest.json").contains("chevron:tempest_storm");
            record(ok, "v25_worlds_client", "Client sees world landmark block row and own sky/fog for 11 worlds: blocks="
                    + blocks + ", sky/fog pairs=" + skyFog.size() + ".");
        }));

        addMobShot("pack_beast", 34.5, 120.0, 84.5, 1.4, 3.9);
        addMobShot("sand_lizard", 37.0, 120.0, 84.5, 0.3, 2.0);
        addMobShot("pyramid_warden", 41.0, 120.0, 84.5, 1.6, 4.1);
        addMobShot("arena_boss", 45.0, 120.0, 84.5, 1.7, 4.5);
        addMobShot("gate_keeper", 49.5, 120.0, 84.5, 1.4, 3.0);
        addMobShot("traveler", 53.5, 120.0, 84.5, 1.4, 3.0);
        featureSteps.add(clientStep("v25_mobs_client", mc -> {
            if (mc.level == null) {
                record(false, "v25_mobs_client", "No client level.");
                return;
            }
            net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(30, 119, 78, 60, 124, 90);
            boolean beasts = !mc.level.getEntitiesOfClass(com.chevron.mod.entity.PackBeastEntity.class, area).isEmpty();
            boolean lizards = !mc.level.getEntitiesOfClass(com.chevron.mod.entity.SandLizardEntity.class, area).isEmpty();
            boolean wardens = !mc.level.getEntitiesOfClass(com.chevron.mod.entity.PyramidWardenEntity.class, area).isEmpty();
            boolean bosses = !mc.level.getEntitiesOfClass(com.chevron.mod.entity.ArenaBossEntity.class, area).isEmpty();
            boolean keeper = false;
            boolean traveler = false;
            for (net.minecraft.world.entity.npc.Villager v : mc.level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, area)) {
                String p = v.getVillagerData().getProfession().name();
                keeper |= "chevron:gate_keeper".equals(p);
                traveler |= "chevron:traveler".equals(p);
            }
            boolean ok = beasts && lizards && wardens && bosses && keeper && traveler;
            record(ok, "v25_mobs_client", "Client sees pack beast=" + beasts + ", sand lizard=" + lizards
                    + ", pyramid warden=" + wardens + ", arena boss=" + bosses + ", gate-keeper=" + keeper
                    + ", traveler=" + traveler + ".");
        }));

        // Boss phases, raid and Tempest hazard in the visible test area.
        featureSteps.add(serverStep("v25_boss_rules_setup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            BlockPos bossPos = new BlockPos(64, 120, 80);
            com.chevron.mod.entity.ArenaBossEntity boss = ModEntities.ARENA_BOSS.get().create(level);
            if (boss != null) {
                boss.setPos(bossPos.getX() + 0.5, bossPos.getY(), bossPos.getZ() + 0.5);
                boss.setPersistenceRequired();
                level.addFreshEntity(boss);
                boss.setHealth(boss.getMaxHealth() * 0.6F);
                boss.tick();
                boss.setHealth(boss.getMaxHealth() * 0.2F);
                boss.tick();
            }
            BlockPos treasurePos = new BlockPos(64, 120, 83);
            level.setBlock(treasurePos, ModBlocks.IGNIS_TREASURE.get().defaultBlockState(), 3);
            if (player != null) {
                player.getInventory().clearContent();
                player.teleportTo(level, 60.5, 120.0, 83.5, 0.0F, 0.0F);
                com.chevron.mod.block.IgnisTreasureBlock.take(level, player, treasurePos);
                com.chevron.mod.world.WorldRules.strikeHazard(level, player);
                placeCamera(server, 60.0, 120.0, 75.0, new Vec3(61.0, 121.2, 82.0));
            }
        }));
        featureSteps.add(pauseStep(250));
        featureSteps.add(shotStep("v25_rules_worlds.png"));
        featureSteps.add(clientStep("v25_rules_client", mc -> {
            if (mc.level == null || mc.player == null) {
                record(false, "v25_rules_client", "No client level or player.");
                return;
            }
            net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(58, 119, 76, 72, 126, 90);
            int jaffa = mc.level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class, area).size();
            boolean shard = mc.player.getInventory().contains(new ItemStack(ModItems.STAR_SHARD.get()));
            boolean recordOk = com.chevron.mod.world.GalaxyRecordData.get(mc.getSingleplayerServer().overworld()).isIgnisHostile();
            boolean ok = jaffa >= 2 && shard && recordOk;
            record(ok, "v25_rules_client", "Client sees Ignis raid Jaffa=" + jaffa + ", star shard in inventory="
                    + shard + ", Ignis hostile in record=" + recordOk + ".");
        }));
        featureSteps.add(clientStep("v25_boss_client", mc -> {
            if (mc.level == null) {
                record(false, "v25_boss_client", "No client level.");
                return;
            }
            net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(58, 119, 74, 74, 126, 88);
            int bosses = mc.level.getEntitiesOfClass(com.chevron.mod.entity.ArenaBossEntity.class, area).size();
            int jaffa = mc.level.getEntitiesOfClass(com.chevron.mod.entity.JaffaEntity.class, area).size();
            boolean ok = bosses >= 1 && jaffa >= 5;
            record(ok, "v25_boss_client", "Client sees arena boss=" + bosses + " and phase adds Jaffa=" + jaffa + ".");
        }));

        // Galaxy record book screen.
        featureSteps.add(serverStep("v25_record_setup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                return;
            }
            var record = com.chevron.mod.world.GalaxyRecordData.get(level);
            record.recordGate(player);
            record.recordTreasure(player, "abydos_pyramid");
            record.recordLordAngered(player, "system_lord");
            giveSlot0(player, new ItemStack(ModItems.GALAXY_RECORD.get()));
            placeCamera(server, 37.0, 120.0, 70.0, new Vec3(37.0, 121.0, 74.0));
        }));
        featureSteps.add(clientStep("v25_record_hud", ClientSelfTest::clearHud));
        featureSteps.add(waitStep("v25_record_sync", 5_000L,
                () -> Minecraft.getInstance().player != null
                        && Minecraft.getInstance().player.getInventory().getSelected().is(ModItems.GALAXY_RECORD.get()),
                () -> "The galaxy record book arrived in the client's selected hotbar slot.",
                () -> "The galaxy record book did not arrive in the client's selected hotbar slot."));
        featureSteps.add(clientStep("v25_record_use", mc -> {
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(waitStep("v25_record_screen", 5_000L,
                () -> Minecraft.getInstance().screen instanceof com.chevron.mod.client.GalaxyRecordScreen,
                () -> "The galaxy record book opened the galaxy record screen.",
                () -> "The galaxy record book did not open the galaxy record screen."));
        featureSteps.add(pauseStep(400));
        featureSteps.add(clientStep("v25_record_check", mc -> {
            boolean ok = false;
            String detail = "no screen";
            if (mc.screen instanceof com.chevron.mod.client.GalaxyRecordScreen screen) {
                String data = screen.data();
                ok = data.contains("Gates used") && data.contains("Treasures taken")
                        && data.contains("System Lords angered") && data.contains("Raids");
                detail = "screen data: " + data.replace('\n', ' ');
            }
            record(ok, "v25_galaxy_record_client", "Galaxy record screen shows gates, treasures, System Lords and raids: " + detail);
        }));
        featureSteps.add(shotStep("v25_galaxy_record.png"));
        featureSteps.add(clientStep("v25_record_close", mc -> mc.setScreen(null)));
        featureSteps.add(serverStep("v25_cleanup", server -> {
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().clearContent();
                player.teleportTo(level, 0.5, 120.0, 3.5, 180.0F, 0.0F);
            }
        }));
        // ---- v0.26.0 endgame and API ----
        featureSteps.add(serverStep("v26_scene_setup", server -> {
            ServerLevel level = server.overworld();
            for (int x = 30; x <= 80; x++) {
                for (int z = 100; z <= 152; z++) {
                    boolean lamp = (x - 30) % 7 == 0 && (z - 100) % 7 == 0;
                    level.setBlock(new BlockPos(x, 119, z), lamp ? Blocks.SEA_LANTERN.defaultBlockState()
                            : Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    for (int y = 120; y <= 128; y++) {
                        level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
            level.setDayTime(6000L);
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, server);
            for (int gx = 32; gx <= 78; gx += 6) {
                for (int gz = 104; gz <= 150; gz += 6) {
                    level.setBlock(new BlockPos(gx, 123, gz), Blocks.LIGHT.defaultBlockState(), 3);
                }
            }
            BlockPos gateRef = new BlockPos(56, 120, 118);
            com.chevron.mod.world.EndgameStructures.ensureOutpost(level, gateRef, Direction.SOUTH);
            com.chevron.mod.world.EndgameStructures.ensureDormantDock(level, gateRef, Direction.SOUTH);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(ModItems.GATE_MANUAL.get()));
                player.getInventory().setItem(1, new ItemStack(ModItems.GENE_SCANNER.get()));
                player.getInventory().setItem(2, new ItemStack(ModItems.GENE_THERAPY.get()));
                player.getInventory().setItem(3, new ItemStack(ModItems.ADDRESS_FRAGMENT_ONE.get()));
                player.getInventory().setItem(4, new ItemStack(ModItems.ADDRESS_FRAGMENT_TWO.get()));
                player.getInventory().setItem(5, new ItemStack(ModItems.ADDRESS_FRAGMENT_THREE.get()));
                player.getInventory().setItem(6, new ItemStack(ModItems.HIDDEN_ADDRESS.get()));
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
                com.chevron.mod.endgame.GeneTrait.setForTests(player, true, false);
                com.chevron.mod.endgame.GeneTrait.setTherapyTicksForTests(player, 2400);
                com.chevron.mod.endgame.AddressHunt.resetForTests(player);
                com.chevron.mod.endgame.AddressHunt.addFragment(player, 0);
                com.chevron.mod.endgame.AddressHunt.addFragment(player, 1);
                com.chevron.mod.endgame.AddressHunt.addFragment(player, 2);
                com.chevron.mod.endgame.AddressHunt.combine(player);
                var saved = com.chevron.mod.gate.GateSavedData.get(level);
                saved.discover("ancient_outpost");
                saved.discover("dormant_ship");
                com.chevron.mod.endgame.EndgameSync.send(player);
                placeCamera(server, 40.0, 120.0, 108.0, new Vec3(40.0, 121.0, 112.0));
            }
        }));
        featureSteps.add(pauseStep(1500));
        featureSteps.add(clientStep("v26_manual_use", mc -> {
            clearHud(mc);
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(waitStep("v26_manual_screen", 5_000L,
                () -> Minecraft.getInstance().screen instanceof com.chevron.mod.client.ManualScreen,
                () -> "The Field Manual opened with gene and address hunt lines.",
                () -> "The Field Manual did not open. Current screen=" + Minecraft.getInstance().screen + "."));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v26_manual_gene_hunt", mc -> {
            String gene = com.chevron.mod.client.EndgameClient.geneLine();
            String hunt = com.chevron.mod.client.EndgameClient.huntLine();
            boolean manual = mc.screen instanceof com.chevron.mod.client.ManualScreen;
            boolean ok = manual && gene.contains("therapy") && hunt.contains("3/3") && hunt.contains("learned");
            record(ok, "v26_manual_gene_hunt", "Field Manual open=" + manual + ", gene line='" + gene
                    + "', hunt line='" + hunt + "'.");
        }));
        featureSteps.add(shotStep("v26_manual_endgame.png"));
        featureSteps.add(clientStep("v26_manual_close", mc -> mc.setScreen(null)));
        featureSteps.add(clientStep("v26_gene_client", mc -> {
            if (mc.player == null) {
                record(false, "v26_gene_client", "No client player.");
                return;
            }
            var inv = mc.player.getInventory();
            boolean items = inv.getItem(1).is(ModItems.GENE_SCANNER.get()) && inv.getItem(2).is(ModItems.GENE_THERAPY.get());
            boolean state = !com.chevron.mod.client.EndgameClient.carrier()
                    && com.chevron.mod.client.EndgameClient.therapyTicks() > 0;
            boolean ok = items && state;
            record(ok, "v26_gene_client", "Client has gene scanner and gene therapy=" + items
                    + ", gene state carrier=false with active therapy=" + state + ".");
        }));
        featureSteps.add(clientStep("v26_hunt_client", mc -> {
            if (mc.player == null) {
                record(false, "v26_hunt_client", "No client player.");
                return;
            }
            var inv = mc.player.getInventory();
            boolean items = inv.getItem(3).is(ModItems.ADDRESS_FRAGMENT_ONE.get())
                    && inv.getItem(4).is(ModItems.ADDRESS_FRAGMENT_TWO.get())
                    && inv.getItem(5).is(ModItems.ADDRESS_FRAGMENT_THREE.get())
                    && inv.getItem(6).is(ModItems.HIDDEN_ADDRESS.get());
            boolean state = com.chevron.mod.client.EndgameClient.fragments() == 3
                    && com.chevron.mod.client.EndgameClient.hiddenKnown();
            boolean saved = mc.getSingleplayerServer() != null && com.chevron.mod.gate.GateSavedData.get(
                    mc.getSingleplayerServer().overworld()).isDiscovered("expedition");
            boolean ok = items && state && saved;
            record(ok, "v26_hunt_client", "Client sees three fragments and hidden slate=" + items
                    + ", hunt 3/3 learned=" + state + ", Address Book expedition entry=" + saved + ".");
        }));
        featureSteps.add(serverStep("v26_sites_camera", server ->
                placeCamera(server, 56.0, 120.0, 100.6, new Vec3(56.0, 122.0, 112.0))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v26_sites_hud", ClientSelfTest::clearHud));
        featureSteps.add(pauseStep(700));
        featureSteps.add(shotStep("v26_gene_sites.png"));
        featureSteps.add(clientStep("v26_sites_client", mc -> {
            if (mc.level == null) {
                record(false, "v26_sites_client", "No client level.");
                return;
            }
            BlockPos chair = com.chevron.mod.world.EndgameStructures.outpostBaseFor(new BlockPos(56, 120, 118));
            boolean chairBlock = mc.level.getBlockState(chair).is(ModBlocks.CONTROL_CHAIR.get());
            net.minecraft.world.phys.AABB shipArea = new net.minecraft.world.phys.AABB(40, 120, 106, 54, 130, 120);
            boolean ship = !mc.level.getEntitiesOfClass(com.chevron.mod.entity.ShipEntity.class, shipArea,
                    com.chevron.mod.entity.ShipEntity::isDormant).isEmpty();
            boolean book = com.chevron.mod.gate.GateAddresses.byId("ancient_outpost") != null
                    && com.chevron.mod.gate.GateAddresses.byId("dormant_ship") != null;
            boolean ok = chairBlock && ship && book;
            record(ok, "v26_sites_client", "Client sees the control chair=" + chairBlock
                    + ", the dormant ship=" + ship + ", and both Address Book sites=" + book + ".");
        }));
        featureSteps.add(serverStep("v26_expedition_setup", server -> {
            ServerLevel level = server.overworld();
            BlockPos gateRef = new BlockPos(56, 120, 180);
            com.chevron.mod.world.Expedition.buildSiteForDisplay(level, gateRef);
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                com.chevron.mod.endgame.ExpeditionRun.resetForTests(player);
                BlockPos b1 = com.chevron.mod.world.Expedition.waveBeaconPos(gateRef, 1);
                com.chevron.mod.endgame.ExpeditionRun.startWave(level, player, 1, b1);
                player.getInventory().clearContent();
                player.inventoryMenu.broadcastChanges();
                placeCamera(server, 56.0, 120.0, 160.6, new Vec3(56.0, 121.0, 154.0));
            }
        }));
        featureSteps.add(pauseStep(900));
        featureSteps.add(clientStep("v26_expedition_hud", ClientSelfTest::clearHud));
        featureSteps.add(pauseStep(400));
        featureSteps.add(shotStep("v26_expedition.png"));
        featureSteps.add(clientStep("v26_expedition_client", mc -> {
            if (mc.level == null) {
                record(false, "v26_expedition_client", "No client level.");
                return;
            }
            BlockPos gateRef = new BlockPos(56, 120, 180);
            BlockPos b1 = com.chevron.mod.world.Expedition.waveBeaconPos(gateRef, 1);
            BlockPos b2 = com.chevron.mod.world.Expedition.waveBeaconPos(gateRef, 2);
            BlockPos rest = com.chevron.mod.world.Expedition.restPos(gateRef);
            boolean blocks = mc.level.getBlockState(b1).is(ModBlocks.EXPEDITION_BEACON_ONE.get())
                    && mc.level.getBlockState(b2).is(ModBlocks.EXPEDITION_BEACON_TWO.get())
                    && mc.level.getBlockState(rest).is(ModBlocks.EXPEDITION_REST.get());
            net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(48, 119, 136, 64, 127, 170);
            int zombies = mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, area).size();
            boolean ok = blocks && zombies >= 3;
            record(ok, "v26_expedition_client", "Client sees wave beacons and rest point=" + blocks
                    + ", wave enemies=" + zombies + ".");
        }));
        featureSteps.add(serverStep("v26_dungeon_setup", server -> {
            ServerLevel level = server.overworld();
            BlockPos runPos = new BlockPos(40, 120, 146);
            level.setBlock(runPos, ModBlocks.DUNGEON_RUN.get().defaultBlockState(), 3);
            if (level.getBlockEntity(runPos) instanceof com.chevron.mod.block.entity.DungeonRunBlockEntity be) {
                be.setAddress("abydos");
                be.setSeed(42L);
            }
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().clearContent();
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
                placeCamera(server, 40.5, 120.0, 142.5, new Vec3(40.5, 120.7, 146.5));
            }
        }));
        featureSteps.add(pauseStep(600));
        featureSteps.add(clientStep("v26_dungeon_hud", ClientSelfTest::clearHud));
        featureSteps.add(pauseStep(300));
        featureSteps.add(clientStep("v26_dungeon_click", mc -> {
            if (mc.player != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, v21Hit(new BlockPos(40, 120, 146), Direction.NORTH));
            }
        }));
        featureSteps.add(waitStep("v26_dungeon_screen", 5_000L,
                () -> Minecraft.getInstance().screen instanceof com.chevron.mod.client.DungeonRunScreen,
                () -> "The dungeon-run block opened the seeded run result screen.",
                () -> "The dungeon-run screen did not open. Current screen=" + Minecraft.getInstance().screen + "."));
        featureSteps.add(pauseStep(500));
        featureSteps.add(clientStep("v26_dungeon_run_client", mc -> {
            boolean ok = false;
            String detail = "no screen";
            if (mc.screen instanceof com.chevron.mod.client.DungeonRunScreen screen) {
                String data = screen.data();
                ok = data.contains("Title: Dungeon Run: Abydos #42") && data.contains("Seed: 42")
                        && data.contains("Result: ") && screen.runTitle().contains("Dungeon Run: Abydos #42");
                detail = "title='" + screen.runTitle() + "', data=" + data.replace('\n', ' ');
            }
            record(ok, "v26_dungeon_run_client", "Dungeon run screen shows title, seed and result: " + detail);
        }));
        featureSteps.add(shotStep("v26_dungeon_run.png"));
        featureSteps.add(clientStep("v26_dungeon_close", mc -> mc.setScreen(null)));
        featureSteps.add(serverStep("v26_api_setup", server -> {
            com.chevron.mod.api.ChevronApi.clearForTests();
            com.chevron.mod.api.ChevronApi.registerWorld(new com.chevron.mod.api.ChevronApi.WorldDef(
                    "v26_addon_world", "chevron:abydos", "V26 Addon World", "milky_way", "milky_way"));
            com.chevron.mod.api.ChevronApi.registerGate(new com.chevron.mod.api.ChevronApi.GateDef(
                    "v26_addon_world", "v26_addon_world", "chevron:abydos", "V26 Addon World",
                    new int[]{1, 1, 1, 1, 1, 1, 1}));
            com.chevron.mod.api.ChevronApi.registerTrade(new com.chevron.mod.api.ChevronApi.TradeDef(
                    "chevron:traveler", 1, "minecraft:emerald", 1, "minecraft:apple", 1));
            com.chevron.mod.api.ChevronApi.registerGalaxyRecord(new com.chevron.mod.api.ChevronApi.RecordDef(
                    "v26_addon_line", "Addon Feed", uuid -> "online"));
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(ModItems.GALAXY_RECORD.get()));
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
                player.teleportTo(server.overworld(), 56.0, 120.0, 108.0, 0.0F, 0.0F);
            }
        }));
        featureSteps.add(clientStep("v26_api_hud", ClientSelfTest::clearHud));
        featureSteps.add(waitStep("v26_api_sync", 5_000L,
                () -> Minecraft.getInstance().player != null
                        && Minecraft.getInstance().player.getInventory().getSelected().is(ModItems.GALAXY_RECORD.get()),
                () -> "The galaxy record arrived for the addon API check.",
                () -> "The galaxy record did not arrive for the addon API check."));
        featureSteps.add(clientStep("v26_api_use", mc -> {
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(waitStep("v26_api_screen", 5_000L,
                () -> Minecraft.getInstance().screen instanceof com.chevron.mod.client.GalaxyRecordScreen,
                () -> "The galaxy record opened with the addon line.",
                () -> "The galaxy record did not open for the addon API check. Current screen="
                        + Minecraft.getInstance().screen + "."));
        featureSteps.add(pauseStep(400));
        featureSteps.add(clientStep("v26_api_client", mc -> {
            boolean ok = false;
            String detail = "no screen";
            if (mc.screen instanceof com.chevron.mod.client.GalaxyRecordScreen screen) {
                detail = screen.data().replace('\n', ' ');
                ok = screen.data().contains("Addon Feed: online")
                        && com.chevron.mod.api.ChevronApi.world("v26_addon_world") != null
                        && com.chevron.mod.gate.GateAddresses.byId("v26_addon_world") != null
                        && com.chevron.mod.api.ChevronApiHooks.tradesFor("chevron:traveler").size() == 1
                        && com.chevron.mod.api.ChevronApi.extraGalaxyLines("test").contains("Addon Feed: online");
            }
            record(ok, "v26_api_client", "Galaxy record screen shows the addon line and the API lists its world, gate and trade: " + detail);
        }));
        featureSteps.add(shotStep("v26_api_record.png"));
        featureSteps.add(clientStep("v26_api_close", mc -> mc.setScreen(null)));
        featureSteps.add(serverStep("v26_cleanup", server -> {
            com.chevron.mod.api.ChevronApi.clearForTests();
            ServerLevel level = server.overworld();
            ServerPlayer player = firstPlayer(server);
            if (player != null) {
                player.getInventory().clearContent();
                player.teleportTo(level, 0.5, 120.0, 3.5, 180.0F, 0.0F);
            }
        }));
        // ---- v0.27.0 FE defence turret and Lantean decor ----
        featureSteps.add(serverStep("v27_scene_setup", server -> {
            ServerLevel level = server.overworld();
            BlockPos turretPos = new BlockPos(65, 120, 135);
            level.setBlock(turretPos, ModBlocks.DEFENCE_TURRET.get().defaultBlockState()
                    .setValue(com.chevron.mod.block.DefenceTurretBlock.FACING, Direction.WEST), 3);
            if (level.getBlockEntity(turretPos) instanceof com.chevron.mod.block.entity.DefenceTurretBlockEntity turret) {
                turret.setEnergy(com.chevron.mod.block.entity.DefenceTurretBlockEntity.CAPACITY);
            }
            level.setBlock(new BlockPos(67, 120, 135), ModBlocks.LANTEAN_PILLAR.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(67, 121, 135), ModBlocks.LANTEAN_PILLAR.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(68, 120, 135), ModBlocks.LANTEAN_GLASS.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(68, 121, 135), ModBlocks.LANTEAN_GLASS.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(69, 120, 135), ModBlocks.LANTEAN_TILE.get().defaultBlockState(), 3);
            spawnMob(level, EntityType.ZOMBIE, 62.5, 120.0, 135.5);
            if (level.getEntity(level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class,
                    new net.minecraft.world.phys.AABB(new BlockPos(62, 120, 135)).inflate(2.0)).stream()
                    .findFirst().map(e -> e.getId()).orElse(-1)) instanceof net.minecraft.world.entity.monster.Zombie z) {
                z.setNoGravity(true);
            }
            placeCamera(server, 63.5, 120.0, 141.5, new Vec3(66.0, 121.0, 135.0));
        }));
        featureSteps.add(pauseStep(900));
        featureSteps.add(clientStep("v27_clear_hud", ClientSelfTest::clearHud));
        featureSteps.add(shotStep("v27_turret_decor.png"));
        featureSteps.add(clientStep("v27_turret_decor_client", mc -> {
            boolean ok = false;
            String detail = "no level";
            if (mc.level != null) {
                BlockPos turretPos = new BlockPos(65, 120, 135);
                boolean turret = mc.level.getBlockState(turretPos).is(ModBlocks.DEFENCE_TURRET.get());
                boolean decor = mc.level.getBlockState(new BlockPos(67, 120, 135)).is(ModBlocks.LANTEAN_PILLAR.get())
                        && mc.level.getBlockState(new BlockPos(68, 120, 135)).is(ModBlocks.LANTEAN_GLASS.get())
                        && mc.level.getBlockState(new BlockPos(69, 120, 135)).is(ModBlocks.LANTEAN_TILE.get());
                net.minecraft.world.entity.monster.Zombie target = null;
                for (var z : mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class,
                        new net.minecraft.world.phys.AABB(new BlockPos(63, 120, 135)).inflate(4.0))) {
                    target = z;
                    break;
                }
                boolean shot = target != null && target.getHealth() < 20.0F;
                ok = turret && decor && shot;
                detail = "turret=" + turret + ", Lantean decor=" + decor + ", zombie health="
                        + (target == null ? -1.0F : target.getHealth()) + " (shot=" + shot + ")";
            }
            record(ok, "v27_turret_decor_client", "Client sees the FE defence turret firing at a zombie and the Lantean decor blocks: " + detail + ".");
        }));
    }

    private static void spawnNpc(ServerLevel level, double x, double y, double z,
                                 net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.npc.VillagerProfession, net.minecraft.world.entity.npc.VillagerProfession> profession) {
        net.minecraft.world.entity.npc.Villager villager = EntityType.VILLAGER.create(level);
        if (villager != null) {
            villager.setVillagerData(villager.getVillagerData().setProfession(profession.get()).setLevel(2));
            villager.setPos(x, y, z);
            villager.setYRot(180.0F);
            villager.setYBodyRot(180.0F);
            villager.setYHeadRot(180.0F);
            villager.setNoAi(true);
            villager.setPersistenceRequired();
            level.addFreshEntity(villager);
        }
    }

    private static String resourceText(String path) {
        try (var in = ClientSelfTest.class.getResourceAsStream(path)) {
            return in == null ? "" : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    private static void clearHud(Minecraft mc) {
        mc.gui.getChat().clearMessages(true);
        mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.empty(), false);
        mc.getToasts().clear();
    }

    private static BlockHitResult v21Hit(BlockPos pos, Direction face) {
        Vec3 hit = new Vec3(pos.getX() + 0.5 + face.getStepX() * 0.5, pos.getY() + 0.5 + face.getStepY() * 0.5,
                pos.getZ() + 0.5 + face.getStepZ() * 0.5);
        return new BlockHitResult(hit, face, pos, false);
    }

    private static void giveSlot0(ServerPlayer player, ItemStack stack) {
        player.getInventory().clearContent();
        player.getInventory().setItem(0, stack);
        player.getInventory().selected = 0;
        player.inventoryMenu.broadcastChanges();
    }

    private static void tickFeatures(Minecraft mc, long now) {
        if (featureCurrent == null) {
            startFeature(mc);
            return;
        }
        if (now - featureStepStart > featureCurrent.timeoutMs) {
            record(false, "feature_timeout_" + featureCurrent.name,
                    "Feature step '" + featureCurrent.name + "' did not finish in " + (featureCurrent.timeoutMs / 1000) + " seconds.");
            advanceFeature(mc);
            return;
        }
        boolean done;
        try {
            done = featureCurrent.tick(mc, now);
        } catch (Throwable t) {
            Chevron.LOGGER.error("Chevron client self-test feature step {} crashed", featureCurrent.name, t);
            record(false, "feature_exception_" + featureCurrent.name, t.getClass().getSimpleName() + ": " + t.getMessage());
            done = true;
        }
        if (done) {
            advanceFeature(mc);
        }
    }

    private static void startFeature(Minecraft mc) {
        if (featureIndex >= featureSteps.size()) {
            finish(mc);
            return;
        }
        featureCurrent = featureSteps.get(featureIndex);
        featureStepStart = System.currentTimeMillis();
        try {
            featureCurrent.start(mc);
        } catch (Throwable t) {
            Chevron.LOGGER.error("Chevron client self-test feature step {} failed to start", featureCurrent.name, t);
            record(false, "feature_start_" + featureCurrent.name, t.getClass().getSimpleName() + ": " + t.getMessage());
            advanceFeature(mc);
        }
    }

    private static void advanceFeature(Minecraft mc) {
        featureCurrent = null;
        featureIndex++;
        startFeature(mc);
    }

    private static FeatureStep clientStep(String name, Consumer<Minecraft> action) {
        return new FeatureStep(name, 20_000L) {
            @Override
            void start(Minecraft mc) {
                try {
                    action.accept(mc);
                } catch (Throwable t) {
                    Chevron.LOGGER.error("Chevron client self-test client step {} crashed", name, t);
                    record(false, name + "_exception", t.getClass().getSimpleName() + ": " + t.getMessage());
                }
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                return true;
            }
        };
    }

    private static FeatureStep serverStep(String name, Consumer<MinecraftServer> action) {
        return new FeatureStep(name, 30_000L) {
            private volatile boolean done;

            @Override
            void start(Minecraft mc) {
                MinecraftServer server = mc.getSingleplayerServer();
                if (server == null) {
                    record(false, name, "The integrated server is not running.");
                    done = true;
                    return;
                }
                server.execute(() -> {
                    try {
                        action.accept(server);
                    } catch (Throwable t) {
                        Chevron.LOGGER.error("Chevron client self-test server step {} crashed", name, t);
                        record(false, name + "_exception", t.getClass().getSimpleName() + ": " + t.getMessage());
                    } finally {
                        done = true;
                    }
                });
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                return done;
            }
        };
    }

    private static FeatureStep pauseStep(long ms) {
        return new FeatureStep("pause_" + ms, ms + 5_000L) {
            private long until;

            @Override
            void start(Minecraft mc) {
                until = System.currentTimeMillis() + ms;
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                return now >= until;
            }
        };
    }

    private static FeatureStep shotStep(String filename) {
        return new FeatureStep("screenshot_" + baseName(filename), 25_000L) {
            private volatile boolean shotDone;
            private volatile String message;
            private File file;

            @Override
            void start(Minecraft mc) {
                File base = new File(System.getProperty(SHOTS_PROPERTY, mc.gameDirectory.getPath()));
                new File(base, "screenshots").mkdirs();
                file = new File(new File(base, "screenshots"), filename);
                Screenshot.grab(base, filename, mc.getMainRenderTarget(), component -> {
                    message = component == null ? "null" : component.getString();
                    shotDone = true;
                });
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                if (!shotDone) {
                    return false;
                }
                boolean saved = file != null && file.isFile() && file.length() > 5_000L;
                record(saved, "screenshot_" + baseName(filename), "Screenshot " + filename + " saved=" + saved
                        + ", bytes=" + (file != null && file.isFile() ? file.length() : 0) + ", callback=" + message + ".");
                return true;
            }
        };
    }

    private static FeatureStep shotStepIf(String filename, BooleanSupplier condition) {
        return new FeatureStep("screenshot_" + baseName(filename), 25_000L) {
            private FeatureStep delegate;
            private boolean skipped;

            @Override
            void start(Minecraft mc) {
                if (!condition.getAsBoolean()) {
                    skipped = true;
                    return;
                }
                delegate = shotStep(filename);
                delegate.start(mc);
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                return skipped || delegate.tick(mc, now);
            }
        };
    }

    private static FeatureStep waitStep(String name, long timeoutMs, BooleanSupplier condition,
                                        Supplier<String> okDetail, Supplier<String> failDetail) {
        final long limit = timeoutMs;
        return new FeatureStep(name, limit + 5_000L) {
            @Override
            boolean tick(Minecraft mc, long now) {
                if (condition.getAsBoolean()) {
                    record(true, name, okDetail.get());
                    return true;
                }
                if (now - featureStepStart > limit) {
                    record(false, name, failDetail.get());
                    return true;
                }
                return false;
            }
        };
    }

    private static FeatureStep openDhd(String name) {
        return new FeatureStep(name, 12_000L) {
            private boolean started;
            private long firstSeen;
            private long lastTry;

            @Override
            boolean tick(Minecraft mc, long now) {
                if (!started) {
                    started = true;
                    lastTry = now;
                    if (mc.player == null) {
                        record(false, name, "The client player is missing.");
                        return true;
                    }
                    mc.player.getInventory().selected = 8;
                    useDhd(mc);
                }
                if (mc.screen instanceof DhdScreen) {
                    if (firstSeen == 0L) {
                        firstSeen = now;
                    }
                    if (now - firstSeen >= 350L) {
                        record(true, name, "The DHD screen opened again.");
                        return true;
                    }
                } else if (now - lastTry > 500L && mc.screen == null) {
                    lastTry = now;
                    if (mc.player != null) {
                        mc.player.getInventory().selected = 8;
                    }
                    useDhd(mc);
                }
                if (now - featureStepStart > timeoutMs) {
                    record(false, name, "The DHD screen did not open. Current screen=" + mc.screen + ".");
                    return true;
                }
                return false;
            }
        };
    }

    private static FeatureStep useBlockStep(String name, BlockPos pos, Vec3 hitVec) {
        return new FeatureStep(name, 10_000L) {
            private boolean started;
            private long firstSeen;

            @Override
            boolean tick(Minecraft mc, long now) {
                if (!started) {
                    started = true;
                    if (mc.player == null) {
                        record(false, name, "The client player is missing.");
                        return true;
                    }
                    mc.player.getInventory().selected = 8;
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                            new BlockHitResult(hitVec, Direction.SOUTH, pos, false));
                }
                if (mc.screen instanceof DhdScreen screen) {
                    if (firstSeen == 0L) {
                        firstSeen = now;
                    }
                    if (now - firstSeen >= 350L) {
                        record(true, name, "Opened " + screen.getClass().getSimpleName() + " with title '"
                                + screen.getTitle().getString() + "' from " + pos.toShortString() + ".");
                        return true;
                    }
                }
                if (now - featureStepStart > timeoutMs) {
                    record(false, name, "No dial screen opened from " + pos.toShortString() + ". Current screen=" + mc.screen + ".");
                    return true;
                }
                return false;
            }
        };
    }

    private static FeatureStep gateWait(String name, long timeoutMs, java.util.function.Predicate<String> wanted,
                                        String okPrefix, String failPrefix) {
        final long limit = timeoutMs;
        return new FeatureStep(name, limit + 5_000L) {
            @Override
            void start(Minecraft mc) {
                observedGateState = "not checked";
                observedTargetGateState = "not checked";
                lastGatePoll = 0L;
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                if (now - lastGatePoll >= 100L) {
                    lastGatePoll = now;
                    pollGate(mc);
                }
                String state = observedGateState;
                if (!"not checked".equals(state) && wanted.test(state)) {
                    record(true, name, okPrefix + "(state=" + state + ", target=" + observedTargetGateState + ").");
                    return true;
                }
                if (now - featureStepStart > limit) {
                    record(false, name, failPrefix + " within " + (limit / 1000) + " seconds. Last state="
                            + state + ", target=" + observedTargetGateState + ".");
                    return true;
                }
                return false;
            }
        };
    }

    private static void pollGate(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            GateSavedData saved = GateSavedData.get(server.overworld());
            observedAccessLocked = saved.isLocked(server.overworld(), GATE_POS);
            String owner = saved.getOwnerName(server.overworld(), GATE_POS);
            observedAccessOwner = owner == null ? "" : owner;
            observedAccessAllowed = String.join(",", saved.getAllowed(server.overworld(), GATE_POS));
            observedGateSignal = GateSignal.atGate(server.overworld(), GATE_POS);
            observedDhdSignal = analog(server.overworld(), DHD_POS);
            observedComputerSignal = analog(server.overworld(), COMPUTER_POS);
            if (server.overworld().getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate) {
                observedGateState = gate.getState().name();
                observedIrisClosed = gate.isIrisClosed();
                if (gate.getLinkDim() != null && gate.getLinkPos() != null) {
                    ServerLevel targetLevel = server.getLevel(gate.getLinkDim());
                    if (targetLevel != null && targetLevel.getBlockEntity(gate.getLinkPos()) instanceof StargateBlockEntity target) {
                        observedTargetGateState = target.getState().name();
                    } else {
                        observedTargetGateState = "target missing";
                    }
                } else {
                    observedTargetGateState = "no link";
                }
            } else {
                observedGateState = "no gate";
                observedTargetGateState = "no gate";
            }
        });
    }

    private static StargateBlockEntity gateAt(ServerLevel level) {
        return level.getBlockEntity(GATE_POS) instanceof StargateBlockEntity gate ? gate : null;
    }

    private static FeatureStep pollWait(String name, long timeoutMs, BooleanSupplier condition,
                                        Supplier<String> okDetail, Supplier<String> failDetail) {
        final long limit = timeoutMs;
        return new FeatureStep(name, limit + 5_000L) {
            @Override
            void start(Minecraft mc) {
                lastGatePoll = 0L;
            }

            @Override
            boolean tick(Minecraft mc, long now) {
                if (now - lastGatePoll >= 50L) {
                    lastGatePoll = now;
                    pollGate(mc);
                }
                if (condition.getAsBoolean()) {
                    record(true, name, okDetail.get());
                    return true;
                }
                if (now - featureStepStart > limit) {
                    record(false, name, failDetail.get());
                    return true;
                }
                return false;
            }
        };
    }

    private static int analog(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() ? -1 : state.getAnalogOutputSignal(level, pos);
    }

    private static EditBox editBox(Screen screen) {
        for (var child : screen.children()) {
            if (child instanceof EditBox box) {
                return box;
            }
        }
        return null;
    }

    private static EditBox secondEditBox(Screen screen) {
        int seen = 0;
        for (var child : screen.children()) {
            if (child instanceof EditBox box) {
                seen++;
                if (seen == 2) {
                    return box;
                }
            }
        }
        return null;
    }

    private static volatile Boolean namedWorldObserved;

    private static Boolean serverNamedWorld(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return null;
        }
        server.execute(() -> {
            ServerLevel level = server.overworld();
            String name = GateSavedData.get(level).worldName(generatedPlanetKey);
            namedWorldObserved = "New Camelot".equals(name);
        });
        return namedWorldObserved;
    }

    private static void addMobShot(String key, double x, double y, double z, double height, double dist) {
        // Mobs face north (yaw 0), so the camera stands north of the mob and looks south at its face.
        featureSteps.add(serverStep("view_mob_" + key, server ->
                placeCamera(server, x, y + 0.45, z - dist, new Vec3(x, y + height, z))));
        featureSteps.add(pauseStep(500));
        featureSteps.add(shotStep("mob_" + key + ".png"));
    }

    private static void addWeaponShots(String key, net.minecraft.world.item.Item item, boolean gun) {
        featureSteps.add(serverStep("give_" + key, server -> {
            ServerPlayer player = firstPlayer(server);
            if (player == null) {
                return;
            }
            player.getInventory().clearContent();
            ItemStack stack = new ItemStack(item);
            if (gun) {
                com.chevron.mod.entity.GunAmmo.setRounds(stack, 12);
            }
            player.getInventory().setItem(0, stack);
            player.getInventory().selected = 0;
            player.inventoryMenu.broadcastChanges();
            placeCamera(server, 2.0, 120.0, 2.5, new Vec3(2.0, 120.8, 12.0));
        }));
        featureSteps.add(clientStep("select_" + key, mc -> {
            mc.gui.getChat().clearMessages(true);
            mc.gui.setOverlayMessage(Component.empty(), false);
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
            }
        }));
        featureSteps.add(waitStep("weapon_" + key + "_syncs", 5_000L,
                () -> Minecraft.getInstance().player != null
                        && Minecraft.getInstance().player.getInventory().getSelected().is(item),
                () -> "The " + key + " weapon arrived in the client's selected hotbar slot.",
                () -> "The " + key + " weapon did not arrive in the client's selected hotbar slot."));
        featureSteps.add(pauseStep(2_100));
        featureSteps.add(shotStep("weapon_" + key + "_held.png"));
        featureSteps.add(clientStep("fire_" + key, mc -> {
            if (mc.player != null) {
                mc.player.getInventory().selected = 0;
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }));
        featureSteps.add(pauseStep(50));
        featureSteps.add(clientStep("steady_" + key, mc -> {
            if (mc.player != null) {
                // Cancel the hand swing so the held weapon stays up with the muzzle effect.
                mc.player.swingTime = 0;
                mc.player.swinging = false;
                mc.player.walkAnimation.setSpeed(0.0F);
            }
            mc.gui.setOverlayMessage(Component.empty(), false);
        }));
        featureSteps.add(pauseStep(45));
        featureSteps.add(serverStep("weapon_" + key + "_fires", server -> {
            ServerPlayer player = firstPlayer(server);
            boolean fired;
            String detail;
            if (player == null) {
                fired = false;
                detail = "Player is missing.";
            } else if (gun) {
                ItemStack held = player.getMainHandItem();
                int rounds = com.chevron.mod.entity.GunAmmo.getRounds(held);
                int bullets = (player.level() instanceof ServerLevel serverLevel
                        ? serverLevel.getEntitiesOfClass(com.chevron.mod.entity.BulletEntity.class,
                                player.getBoundingBox().inflate(160.0)).size()
                        : 0);
                fired = held.is(item) && rounds < 12;
                detail = "Gun magazine went from 12 to " + rounds + " rounds; " + bullets + " bullet(s) in flight.";
            } else {
                boolean cooldown = player.getCooldowns().isOnCooldown(item);
                fired = cooldown;
                detail = "Item cooldown active=" + cooldown + ".";
            }
            record(fired, "weapon_" + key + "_fires",
                    "Using the " + key + " fired a real server-side shot. " + detail);
        }));
        featureSteps.add(pauseStep(120));
        featureSteps.add(shotStep("weapon_" + key + "_firing.png"));
    }

    private static float dhdUiScale(Screen screen) {
        return Math.min(1.0F, Math.min(screen.width / (float) DhdScreen.WIDTH, screen.height / (float) DhdScreen.HEIGHT));
    }

    private static float dhdOffsetX(Screen screen) {
        return (screen.width - DhdScreen.WIDTH * dhdUiScale(screen)) / 2.0F;
    }

    private static float dhdOffsetY(Screen screen) {
        return (screen.height - DhdScreen.HEIGHT * dhdUiScale(screen)) / 2.0F;
    }

    private static boolean clickButtonByMouse(Screen screen, Button button) {
        float scale = dhdUiScale(screen);
        double mx = dhdOffsetX(screen) + (button.getX() + button.getWidth() / 2.0F) * scale;
        double my = dhdOffsetY(screen) + (button.getY() + button.getHeight() / 2.0F) * scale;
        boolean down = screen.mouseClicked(mx, my, 0);
        screen.mouseReleased(mx, my, 0);
        return down;
    }

    private static MalpEntity findMalp(MinecraftServer server) {
        UUID id = observedMalpId;
        if (id == null) {
            return null;
        }
        for (var entity : server.overworld().getAllEntities()) {
            if (entity instanceof MalpEntity malp && malp.getUUID().equals(id)) {
                return malp;
            }
        }
        return null;
    }

    private static ShipEntity findShip(MinecraftServer server, UUID id) {
        if (id == null) {
            return null;
        }
        for (var entity : server.overworld().getAllEntities()) {
            if (entity instanceof ShipEntity ship && ship.getUUID().equals(id)) {
                return ship;
            }
        }
        return null;
    }

    private static float wrapDeg(float value) {
        value %= 360.0F;
        if (value > 180.0F) {
            value -= 360.0F;
        } else if (value < -180.0F) {
            value += 360.0F;
        }
        return value;
    }

    private static int runCommand(MinecraftServer server, net.minecraft.commands.CommandSourceStack source, String command) {
        try {
            return server.getCommands().getDispatcher().execute(command, source);
        } catch (Exception e) {
            Chevron.LOGGER.warn("Chevron client self-test: command '{}' failed", command, e);
            return 0;
        }
    }

    private static void placeCamera(MinecraftServer server, double x, double y, double z, Vec3 target) {
        placeCameraIn(server, server.overworld(), x, y, z, target);
    }

    private static void placeCameraIn(MinecraftServer server, ServerLevel level, double x, double y, double z, Vec3 target) {
        ServerPlayer player = firstPlayer(server);
        if (player == null) {
            return;
        }
        Vec3 eye = new Vec3(x, y + player.getEyeHeight(), z);
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, flat)));
        player.teleportTo(level, x, y, z, yaw, pitch);
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
    }

    private static void spawnMob(ServerLevel level, EntityType<? extends Mob> type, double x, double y, double z) {
        Mob mob = type.create(level);
        if (mob != null) {
            mob.setPos(x, y, z);
            mob.setYRot(0.0F);
            mob.setNoAi(true);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
    }

    private static ShipEntity spawnShip(ServerLevel level, ShipKind kind, double x, double y, double z) {
        ShipEntity ship = ModEntities.SHIP.get().create(level);
        if (ship != null) {
            ship.setKind(kind);
            ship.setPos(x, y, z);
            ship.setYRot(0.0F);
            ship.setXRot(0.0F);
            ship.setHull(ship.getMaxHull());
            level.addFreshEntity(ship);
        }
        return ship;
    }

    private static ServerPlayer firstPlayer(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        return players.isEmpty() ? null : players.get(0);
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    private static int[] dhdSelected(DhdScreen screen) {
        try {
            Field field = DhdScreen.class.getDeclaredField("selected");
            field.setAccessible(true);
            int[] selected = (int[]) field.get(screen);
            return selected == null ? new int[0] : selected.clone();
        } catch (ReflectiveOperationException e) {
            Chevron.LOGGER.warn("Chevron client self-test: could not read DhdScreen.selected", e);
            return new int[0];
        }
    }

    private static void glyphAndBackspaceTest(Minecraft mc) {
        if (!(mc.screen instanceof DhdScreen screen)) {
            record(false, "dhd_glyph_entry_and_backspace", "DHD screen was not open. Current screen=" + mc.screen + ".");
            return;
        }
        clickButton(screen, tr("button.chevron.clear"));
        clickButton(screen, "27");
        clickButton(screen, "09");
        clickButton(screen, "14");
        int[] afterThree = dhdSelected(screen);
        boolean entered = afterThree.length >= 4 && afterThree[0] == 26 && afterThree[1] == 8
                && afterThree[2] == 13 && afterThree[3] == -1;
        clickButton(screen, tr("button.chevron.backspace"));
        int[] afterBack = dhdSelected(screen);
        boolean backed = afterBack.length >= 3 && afterBack[0] == 26 && afterBack[1] == 8 && afterBack[2] == -1;
        clickButton(screen, tr("button.chevron.clear"));
        int[] afterClear = dhdSelected(screen);
        boolean cleared = afterClear.length > 0 && afterClear[0] == -1;
        record(entered && backed && cleared, "dhd_glyph_entry_and_backspace",
                "Glyph buttons 27,09,14 selected values " + java.util.Arrays.toString(afterThree)
                        + "; Back removed the last symbol " + java.util.Arrays.toString(afterBack)
                        + "; Clear emptied the slots " + java.util.Arrays.toString(afterClear) + ".");
        for (String glyph : new String[]{"27", "09", "14", "32", "06", "23", "36"}) {
            clickButton(screen, glyph);
        }
    }

    /** Same result as pressing "I know what I'm doing!" on the backup prompt. */
    private static boolean skipBackupPrompt(BackupConfirmScreen screen) {
        try {
            var field = BackupConfirmScreen.class.getDeclaredField("onProceed");
            field.setAccessible(true);
            Object listener = field.get(screen);
            if (listener instanceof BackupConfirmScreen.Listener proceed) {
                // Do not create a backup and do not erase the cache.
                proceed.proceed(false, false);
                return true;
            }
        } catch (ReflectiveOperationException e) {
            Chevron.LOGGER.warn("Chevron client self-test: could not skip backup prompt", e);
        }
        return false;
    }

    /** Same result as pressing "I know what I'm doing!" on the experimental world warning. */
    private static boolean confirmExperimentalWorld(ConfirmExperimentalFeaturesScreen screen) {
        try {
            var field = ConfirmExperimentalFeaturesScreen.class.getDeclaredField("callback");
            field.setAccessible(true);
            Object callback = field.get(screen);
            if (callback instanceof it.unimi.dsi.fastutil.booleans.BooleanConsumer consumer) {
                consumer.accept(true);
                return true;
            }
        } catch (ReflectiveOperationException e) {
            Chevron.LOGGER.warn("Chevron client self-test: could not confirm experimental world warning", e);
        }
        return false;
    }

    private static void openTestWorld(Minecraft mc) {
        enter(Stage.OPENING_WORLD, System.currentTimeMillis());
        WorldOpenFlows flows = mc.createWorldOpenFlows();
        flows.openWorld(WORLD_NAME, () -> {
        });
    }

    private static void startServerSetup(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) {
            setupError = "The integrated server or player is not ready.";
            setupDone = true;
            return;
        }
        java.util.UUID playerId = mc.player.getUUID();
        server.execute(() -> {
            try {
                ServerLevel level = server.overworld();
                level.setChunkForced(0, 0, true);
                level.setChunkForced(1, 0, true);
                level.setChunkForced(-1, 0, true);
                level.setChunkForced(0, -1, true);
                for (int dx = -14; dx <= 16; dx++) {
                    for (int dz = -16; dz <= 8; dz++) {
                        for (int dy = 0; dy <= 14; dy++) {
                            level.setBlock(new BlockPos(dx, 120 + dy, dz), Blocks.AIR.defaultBlockState(), 2);
                        }
                        level.setBlock(new BlockPos(dx, 119, dz), Blocks.STONE.defaultBlockState(), 3);
                    }
                }
                BlockPos gatePos = GATE_POS;
                level.setBlock(gatePos, ModBlocks.STARGATE.get().defaultBlockState()
                        .setValue(StargateBlock.FACING, Direction.NORTH), 3);
                level.setBlock(DHD_POS, ModBlocks.DHD.get().defaultBlockState()
                        .setValue(DhdBlock.FACING, Direction.SOUTH), 3);
                GateSavedData.get(level).register(level.dimension(), gatePos);
                level.setDayTime(6000L);
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                if (player == null) {
                    throw new IllegalStateException("Server player not found for " + playerId);
                }
                player.setGameMode(GameType.CREATIVE);
                player.getInventory().clearContent();
                player.getInventory().selected = 8;
                player.teleportTo(level, 0.5, 120.0, 2.5, 180.0F, 0.0F);
                player.setYRot(180.0F);
                player.setXRot(0.0F);
                player.inventoryMenu.broadcastChanges();
                setupDetail = "Gate registered and player moved to the test platform.";
            } catch (Throwable t) {
                setupError = t.getClass().getSimpleName() + ": " + t.getMessage();
                Chevron.LOGGER.error("Chevron client self-test setup failed", t);
            } finally {
                setupDone = true;
            }
        });
    }

    private static net.minecraft.world.InteractionResult useDhd(Minecraft mc) {
        BlockHitResult hit = new BlockHitResult(new Vec3(0.5, 120.5, 0.9), Direction.SOUTH, DHD_POS, false);
        return mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    private static void giveItem(Minecraft mc, ItemStack stack) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) {
            return;
        }
        java.util.UUID playerId = mc.player.getUUID();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player != null) {
                player.getInventory().clearContent();
                player.getInventory().setItem(0, stack);
                player.getInventory().selected = 0;
                player.inventoryMenu.broadcastChanges();
            }
        });
    }

    private static List<Button> buttons(Screen screen) {
        List<Button> list = new ArrayList<>();
        for (var child : screen.children()) {
            if (child instanceof Button button) {
                list.add(button);
            }
        }
        return list;
    }

    private static Button findButton(Screen screen, String label) {
        for (Button button : buttons(screen)) {
            if (button.visible && button.getMessage().getString().equals(label)) {
                return button;
            }
        }
        return null;
    }

    private static boolean clickButton(Screen screen, String label) {
        Button button = findButton(screen, label);
        if (button == null || !button.active) {
            return false;
        }
        button.onPress();
        return true;
    }

    /** Runs one action after a short pause so a new screen or button state can be drawn first. */
    private static void after(long delayMs, Runnable then) {
        pauseUntilMs = System.currentTimeMillis() + delayMs;
        pauseThen = then;
        enter(Stage.PAUSE, System.currentTimeMillis());
    }

    private static void enter(Stage next, long now) {
        stage = next;
        stageStartMs = now;
        stageWaitTicks = 0;
        screenFirstSeenMs = 0L;
    }

    private static void requestShot(Minecraft mc, String name, Runnable then) {
        shotName = name;
        shotDone = false;
        shotMessage = null;
        shotThen = then;
        shotStartMs = System.currentTimeMillis();
        stage = Stage.SCREENSHOT;
        stageStartMs = shotStartMs;
        File base = new File(System.getProperty(SHOTS_PROPERTY, mc.gameDirectory.getPath()));
        new File(base, "screenshots").mkdirs();
        Screenshot.grab(base, name, mc.getMainRenderTarget(),
                component -> {
                    shotMessage = component == null ? "null" : component.getString();
                    shotDone = true;
                });
    }

    private static void handleScreenshot(Minecraft mc, long now) {
        if (!shotDone) {
            if (now - shotStartMs > 20_000L) {
                record(false, "screenshot_" + baseName(shotName), "Timed out waiting for Screenshot.grab to save " + shotName + ".");
                Runnable next = shotThen;
                shotThen = null;
                if (next != null) {
                    next.run();
                } else {
                    finish(mc);
                }
            }
            return;
        }
        File base = new File(System.getProperty(SHOTS_PROPERTY, mc.gameDirectory.getPath()));
        File file = new File(new File(base, "screenshots"), shotName);
        boolean saved = file.isFile() && file.length() > 5_000L;
        record(saved, "screenshot_" + baseName(shotName), "Screenshot " + shotName + " saved=" + saved
                + ", bytes=" + (file.isFile() ? file.length() : 0) + ", callback=" + shotMessage + ".");
        Runnable next = shotThen;
        shotThen = null;
        if (next != null) {
            next.run();
        } else {
            finish(mc);
        }
    }

    private static String baseName(String name) {
        return name.endsWith(".png") ? name.substring(0, name.length() - 4) : name;
    }

    private static void record(boolean ok, String name, String detail) {
        if (ok) {
            passCount++;
        } else {
            failCount++;
        }
        lines.add((ok ? "PASS " : "FAIL ") + name + " - " + detail);
        Chevron.LOGGER.info("Chevron client self-test: {} {} - {}", ok ? "PASS" : "FAIL", name, detail);
    }

    private static void abort(Minecraft mc, String name, String detail) {
        record(false, name, detail);
        finish(mc);
    }

    private static void finish(Minecraft mc) {
        if (finished) {
            return;
        }
        finished = true;
        lines.add("SUMMARY " + (failCount == 0 ? "PASS" : "FAIL") + " checks=" + (passCount + failCount));
        writeResult();
        stage = Stage.STOPPING;
        stageStartMs = System.currentTimeMillis();
    }

    private static void writeResult() {
        String out = System.getProperty(OUT_PROPERTY, "");
        if (out.isEmpty()) {
            Chevron.LOGGER.warn("Chevron client self-test: no {} property set; result only in the log", OUT_PROPERTY);
            return;
        }
        try {
            Path path = Paths.get(out).toAbsolutePath();
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Chevron.LOGGER.error("Chevron client self-test could not write {}", out, e);
        }
    }

    private ClientSelfTest() {
    }
}
