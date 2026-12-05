//#if !FABRIC_GAMETEST
package com.correctarrow.test;

//#if FABRIC
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//#elseif NEOFORGE
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
//#else
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
//#endif
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
//#if MC < 26.1
//#if MC >= 1.19.3
import net.minecraft.world.flag.FeatureFlags;
//#endif
//#if MC >= 1.21.11
import net.minecraft.world.level.gamerules.GameRules;
//#else
import net.minecraft.world.level.GameRules;
//#endif
//#endif
//#if MC >= 1.21.6
import net.minecraft.network.chat.Component;
//#endif
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
//#if MC >= 1.19.3
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
//#else
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.DataPackConfig;
//#endif
//#if MC >= 1.19
import net.minecraft.world.level.levelgen.presets.WorldPresets;
//#else
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.StructureSet;
//#endif

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

final class OwnHarness implements Harness {
    private static final AtomicLong TICKS = new AtomicLong();
    private static boolean started;
    private static volatile boolean createWorld;

    static void install() {
        //#if FABRIC
        ClientTickEvents.END_CLIENT_TICK.register(OwnHarness::onTick);
        //#elseif NEOFORGE
        NeoForge.EVENT_BUS.addListener(OwnHarness::onClientTick);
        //#else
        MinecraftForge.EVENT_BUS.addListener(OwnHarness::onClientTick);
        //#endif
    }

    //#if NEOFORGE
    private static void onClientTick(ClientTickEvent.Post event) {
        onTick(Minecraft.getInstance());
    }
    //#elseif FORGE
    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            onTick(Minecraft.getInstance());
        }
    }
    //#endif

    private static void onTick(Minecraft mc) {
        synchronized (TICKS) {
            TICKS.incrementAndGet();
            TICKS.notifyAll();
        }
        if (!started) {
            mc.options.pauseOnLostFocus = false;
        }
        //#if MC >= 1.19.4
        if (!started && mc.options.onboardAccessibility) {
            mc.options.onboardAccessibility = false;
            mc.options.save();
            setScreen(mc, new TitleScreen());
        }
        //#endif
        //#if NEOFORGE && MC >= 26.2
        if (!started && noOverlay(mc) && screen(mc) != null && !(screen(mc) instanceof TitleScreen)
                && screen(mc).getClass().getName().startsWith("net.neoforged.")) {
            setScreen(mc, new TitleScreen());
        }
        //#endif
        if (createWorld && noOverlay(mc)) {
            createWorld = false;
            createWorld(mc);
        }
        if (!started && screen(mc) instanceof TitleScreen && noOverlay(mc)) {
            started = true;
            Thread thread = new Thread(() -> new OwnHarness(mc).run(), "CorrectArrow test");
            thread.setDaemon(true);
            thread.start();
        }
    }

    private final Minecraft mc;

    private OwnHarness(Minecraft mc) {
        this.mc = mc;
    }

    private void run() {
        Scenarios scenarios = new Scenarios(this);
        try {
            scenarios.mute();
            onClient(m -> m.getWindow().setWindowed(1280, 720));
            waitTicks(20);
            createWorld = true;
            if (!waitFor(m -> m.level != null && m.player != null && m.getSingleplayerServer() != null, 2400)) {
                throw new IllegalStateException("the test world did not open");
            }
            waitTicks(20);
            onClient(m -> setScreen(m, null));
            waitForChunks();
            scenarios.runInWorld();
            scenarios.runDedicated();
            scenarios.finish();
        } catch (Throwable t) {
            Scenarios.LOG.error("test run failed", t);
        } finally {
            shutDown();
        }
    }

    private void shutDown() {
        Thread watchdog = new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                return;
            }
            Scenarios.LOG.warn("the game did not close; halting");
            Runtime.getRuntime().halt(0);
        }, "CorrectArrow test watchdog");
        watchdog.setDaemon(true);
        watchdog.start();
        try {
            onClient(m -> {
                if (m.level != null) {
                    //#if MC >= 1.21.6
                    m.level.disconnect(Component.empty());
                    //#else
                    m.level.disconnect();
                    //#endif
                }
                //#if MC >= 1.21.6
                m.disconnect(new TitleScreen(), false);
                //#elseif MC >= 1.20.2
                m.disconnect();
                //#else
                m.clearLevel();
                //#endif
            });
            waitFor(m -> m.getSingleplayerServer() == null, 600);
        } catch (Throwable t) {
            Scenarios.LOG.warn("leaving the test world failed", t);
        }
        onClient(Minecraft::stop);
    }

    private static Screen screen(Minecraft mc) {
        //#if MC >= 26.2
        return mc.gui.screen();
        //#else
        return mc.screen;
        //#endif
    }

    private static void setScreen(Minecraft mc, Screen screen) {
        //#if MC >= 26.2
        mc.gui.setScreen(screen);
        //#else
        mc.setScreen(screen);
        //#endif
    }

    private static boolean noOverlay(Minecraft mc) {
        //#if MC >= 26.2
        return mc.gui.overlay() == null;
        //#else
        return mc.getOverlay() == null;
        //#endif
    }

    private static RenderTarget mainTarget(Minecraft mc) {
        //#if MC >= 26.2
        return mc.gameRenderer.mainRenderTarget();
        //#else
        return mc.getMainRenderTarget();
        //#endif
    }

    private static void createWorld(Minecraft mc) {
        //#if MC < 1.19
        LevelSettings settings = new LevelSettings("correctarrow_test", GameType.CREATIVE, false, Difficulty.EASY, true, new GameRules(),
                DataPackConfig.DEFAULT);
        RegistryAccess.Frozen registries = RegistryAccess.BUILTIN.get();
        net.minecraft.core.Registry<StructureSet> sets = registries.registryOrThrow(Registries.STRUCTURE_SET);
        ChunkGenerator generator = new FlatLevelSource(sets, FlatLevelGeneratorSettings.getDefault(registries.registryOrThrow(Registries.BIOME), sets));
        mc.createLevel("correctarrow_test_" + System.currentTimeMillis(), settings, registries, new WorldGenSettings(1L, false, false,
                WorldGenSettings.withOverworld(registries.registryOrThrow(Registries.DIMENSION_TYPE), DimensionType.defaultDimensions(registries, 1L), generator)));
        //#elseif MC < 1.19.3
        LevelSettings settings = new LevelSettings("correctarrow_test", GameType.CREATIVE, false, Difficulty.EASY, true, new GameRules(),
                DataPackConfig.DEFAULT);
        RegistryAccess.Frozen registries = RegistryAccess.BUILTIN.get();
        mc.createWorldOpenFlows().createFreshLevel("correctarrow_test_" + System.currentTimeMillis(), settings, registries,
                registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldGenSettings(1L, false, false));
        //#else
        //#if MC >= 26.1
        LevelSettings settings = new LevelSettings("correctarrow_test", GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.EASY, false, false), true, WorldDataConfiguration.DEFAULT);
        //#else
        //#if MC >= 1.21.2
        GameRules rules = new GameRules(FeatureFlags.DEFAULT_FLAGS);
        //#else
        GameRules rules = new GameRules();
        //#endif
        LevelSettings settings = new LevelSettings("correctarrow_test", GameType.CREATIVE, false, Difficulty.EASY, true, rules,
                WorldDataConfiguration.DEFAULT);
        //#endif
        mc.createWorldOpenFlows().createFreshLevel("correctarrow_test_" + System.currentTimeMillis(), settings,
                new WorldOptions(1L, false, false),
                //#if MC >= 1.21.2
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions()
                //#else
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions()
                //#endif
                //#if MC >= 1.20.3
                , null
                //#endif
        );
        //#endif
    }

    @Override
    public void waitTicks(int ticks) {
        long until = TICKS.get() + ticks;
        synchronized (TICKS) {
            while (TICKS.get() < until) {
                try {
                    TICKS.wait(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(e);
                }
            }
        }
    }

    @Override
    public boolean waitFor(Predicate<Minecraft> condition, int maxTicks) {
        for (int i = 0; i <= maxTicks; i++) {
            if (fromClient(condition::test)) {
                return true;
            }
            waitTicks(1);
        }
        return false;
    }

    @Override
    public void onClient(Consumer<Minecraft> action) {
        fromClient(m -> {
            action.accept(m);
            return null;
        });
    }

    @Override
    public <T> T fromClient(Function<Minecraft, T> action) {
        CompletableFuture<T> result = mc.submit(() -> action.apply(mc));
        return result.join();
    }

    @Override
    public <T> T fromServer(Function<MinecraftServer, T> action) {
        MinecraftServer server = fromClient(Minecraft::getSingleplayerServer);
        return server.submit(() -> action.apply(server)).join();
    }

    @Override
    public void command(String command) {
        fromServer(server -> {
            //#if MC >= 1.19
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
            //#else
            server.getCommands().performCommand(server.createCommandSourceStack(), command);
            //#endif
            return null;
        });
    }

    @Override
    public void screenshot(String name) {
        waitTicks(2);
        //#if MC >= 1.21.6
        onClient(m -> Screenshot.grab(m.gameDirectory, name + ".png", mainTarget(m), 1, message -> { }));
        //#else
        onClient(m -> Screenshot.grab(m.gameDirectory, name + ".png", mainTarget(m), message -> { }));
        //#endif
        waitTicks(2);
    }

    @Override
    public void holdUse(int ticks) {
        onClient(m -> KeyMapping.set(m.options.keyUse.getDefaultKey(), true));
        waitTicks(ticks);
        onClient(m -> KeyMapping.set(m.options.keyUse.getDefaultKey(), false));
        waitTicks(2);
    }

    @Override
    public void hideHud() {
        //#if MC >= 26.2
        onClient(m -> {
            if (!m.gui.hud.isHidden()) {
                m.gui.hud.toggle();
            }
        });
        //#else
        onClient(m -> m.options.hideGui = true);
        //#endif
    }

    @Override
    public void waitForChunks() {
        waitTicks(100);
    }

    @Override
    public boolean onDedicatedServer(Runnable scenario) {
        return false;
    }
}
//#endif
