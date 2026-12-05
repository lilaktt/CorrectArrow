package com.correctarrow.test;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
//#if FABRIC
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//#elseif NEOFORGE
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
//#else
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
//#endif

//#if !FABRIC
@Mod("correctarrow_test")
//#endif
public final class TestEntities
//#if FABRIC
        implements ModInitializer
//#endif
{
    //#if FABRIC
    private static EntityType<Dummy> spinner;
    private static EntityType<Dummy> blob;

    public static EntityType<Dummy> spinner() {
        return spinner;
    }

    public static EntityType<Dummy> blob() {
        return blob;
    }

    @Override
    public void onInitialize() {
        spinner = register("spinner", 1.0F, 1.8F);
        blob = register("blob", 0.8F, 0.8F);
    }

    private static EntityType<Dummy> register(String name, float width, float height) {
        EntityType<Dummy> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key(name), build(name, width, height));
        FabricDefaultAttributeRegistry.register(type, Mob.createMobAttributes());
        return type;
    }
    //#elseif NEOFORGE
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "correctarrow_test");
    private static final DeferredHolder<EntityType<?>, EntityType<Dummy>> SPINNER = TYPES.register("spinner", () -> build("spinner", 1.0F, 1.8F));
    private static final DeferredHolder<EntityType<?>, EntityType<Dummy>> BLOB = TYPES.register("blob", () -> build("blob", 0.8F, 0.8F));

    public static EntityType<Dummy> spinner() {
        return SPINNER.get();
    }

    public static EntityType<Dummy> blob() {
        return BLOB.get();
    }

    public TestEntities(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(TestEntities::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(spinner(), Mob.createMobAttributes().build());
        event.put(blob(), Mob.createMobAttributes().build());
    }
    //#else
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "correctarrow_test");
    private static final RegistryObject<EntityType<Dummy>> SPINNER = TYPES.register("spinner", () -> build("spinner", 1.0F, 1.8F));
    private static final RegistryObject<EntityType<Dummy>> BLOB = TYPES.register("blob", () -> build("blob", 0.8F, 0.8F));

    public static EntityType<Dummy> spinner() {
        return SPINNER.get();
    }

    public static EntityType<Dummy> blob() {
        return BLOB.get();
    }

    public TestEntities() {
        TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
        FMLJavaModLoadingContext.get().getModEventBus().addListener(TestEntities::attributes);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TestEntitiesClient.init();
        } else if (Boolean.getBoolean("correctarrow.server.smoke")) {
            MinecraftForge.EVENT_BUS.addListener(TestEntities::serverStarted);
        }
    }

    private static void serverStarted(ServerStartedEvent event) {
        org.slf4j.LoggerFactory.getLogger("CorrectArrowTest").info("dedicated server smoke: started with {}", event.getServer().getServerModName());
        event.getServer().halt(false);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(spinner(), Mob.createMobAttributes().build());
        event.put(blob(), Mob.createMobAttributes().build());
    }
    //#endif

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("correctarrow_test", name));
    }

    private static EntityType<Dummy> build(String name, float width, float height) {
        EntityType.Builder<Dummy> builder = EntityType.Builder.of(Dummy::new, MobCategory.MISC).sized(width, height);
        //#if MC >= 1.21.2
        return builder.build(key(name));
        //#else
        return builder.build(name);
        //#endif
    }

    public static final class Dummy extends PathfinderMob {
        public Dummy(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level);
        }
    }
}
