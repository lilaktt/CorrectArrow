package com.correctarrow.test;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;
//#if FABRIC
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//#if MC >= 26.1
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
//#else
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
//#endif
//#elseif NEOFORGE
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//#else
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//#endif
//#if MC >= 1.21.2
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//#else
import net.minecraft.client.model.HierarchicalModel;
//#endif

//#if NEOFORGE
@Mod(value = "correctarrow_test", dist = Dist.CLIENT)
//#endif
public final class TestEntitiesClient
//#if FABRIC
        implements ClientModInitializer
//#endif
{
    static final ModelLayerLocation SPINNER_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath("correctarrow_test", "spinner"), "main");

    public static final float WHEEL_SPEED = 0.15F;

    //#if FABRIC
    @Override
    public void onInitializeClient() {
        //#if MC >= 26.1
        ModelLayerRegistry.registerModelLayer(SPINNER_LAYER, TestEntitiesClient::createSpinnerLayer);
        //#else
        EntityModelLayerRegistry.registerModelLayer(SPINNER_LAYER, TestEntitiesClient::createSpinnerLayer);
        //#endif
        EntityRendererRegistry.register(TestEntities.spinner(), SpinnerRenderer::new);
        EntityRendererRegistry.register(TestEntities.blob(), NoopRenderer::new);
        //#if !FABRIC_GAMETEST
        if ("own".equals(System.getProperty("correctarrow.harness"))) {
            OwnHarness.install();
        }
        //#endif
    }
    //#elseif NEOFORGE
    public TestEntitiesClient(IEventBus modBus) {
        modBus.addListener(TestEntitiesClient::layers);
        modBus.addListener(TestEntitiesClient::renderers);
        if ("own".equals(System.getProperty("correctarrow.harness"))) {
            OwnHarness.install();
        }
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SPINNER_LAYER, TestEntitiesClient::createSpinnerLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TestEntities.spinner(), SpinnerRenderer::new);
        event.registerEntityRenderer(TestEntities.blob(), NoopRenderer::new);
    }
    //#else
    static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(TestEntitiesClient::layers);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(TestEntitiesClient::renderers);
        if ("own".equals(System.getProperty("correctarrow.harness"))) {
            OwnHarness.install();
        }
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SPINNER_LAYER, TestEntitiesClient::createSpinnerLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TestEntities.spinner(), SpinnerRenderer::new);
        event.registerEntityRenderer(TestEntities.blob(), NoopRenderer::new);
    }
    //#endif

    static LayerDefinition createSpinnerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("post", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 24.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("wheel", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -1.0F, -8.0F, 16.0F, 2.0F, 16.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");

    //#if MC >= 1.21.2
    static final class SpinnerModel extends EntityModel<LivingEntityRenderState> {
        final ModelPart wheel;
        final ModelPart post;

        SpinnerModel(ModelPart root) {
            super(root);
            this.wheel = root.getChild("wheel");
            this.post = root.getChild("post");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            wheel.yRot = state.ageInTicks * WHEEL_SPEED;
        }
    }

    static final class SpinnerRenderer extends MobRenderer<TestEntities.Dummy, LivingEntityRenderState, SpinnerModel> {
        SpinnerRenderer(EntityRendererProvider.Context context) {
            super(context, new SpinnerModel(context.bakeLayer(SPINNER_LAYER)), 0.4F);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return TEXTURE;
        }
    }
    //#else
    static final class SpinnerModel extends HierarchicalModel<TestEntities.Dummy> {
        private final ModelPart root;
        final ModelPart wheel;
        final ModelPart post;

        SpinnerModel(ModelPart root) {
            this.root = root;
            this.wheel = root.getChild("wheel");
            this.post = root.getChild("post");
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(TestEntities.Dummy entity, float walkPos, float walkSpeed, float ageInTicks, float headYaw, float pitch) {
            //#if MC >= 1.19
            root.getAllParts().forEach(ModelPart::resetPose);
            //#endif
            wheel.yRot = ageInTicks * WHEEL_SPEED;
        }
    }

    static final class SpinnerRenderer extends MobRenderer<TestEntities.Dummy, SpinnerModel> {
        SpinnerRenderer(EntityRendererProvider.Context context) {
            super(context, new SpinnerModel(context.bakeLayer(SPINNER_LAYER)), 0.4F);
        }

        @Override
        public Identifier getTextureLocation(TestEntities.Dummy entity) {
            return TEXTURE;
        }
    }
    //#endif
}
