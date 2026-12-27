package io.github.mortuusars.envelope.fabric;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Registry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import io.github.mortuusars.envelope.client.render.SealBlockTintSource;
import java.util.List;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.EnvelopeClient;
import io.github.mortuusars.envelope.client.gui.screen.*;
import io.github.mortuusars.envelope.client.model.BatBackpackModel;
import io.github.mortuusars.envelope.client.model.CharredPigeonModel;
import io.github.mortuusars.envelope.client.model.PigeonModel;
import io.github.mortuusars.envelope.client.renderer.entity.CharredPigeonRenderer;
import io.github.mortuusars.envelope.client.renderer.entity.CourierBatRenderer;
import io.github.mortuusars.envelope.client.renderer.entity.PigeonRenderer;
import io.github.mortuusars.envelope.client.renderer.entity.layer.BatBackpackLayer;
import io.github.mortuusars.envelope.client.renderer.entity.layer.CharredPigeonBackpackLayer;
import io.github.mortuusars.envelope.client.renderer.entity.layer.PigeonBackpackLayer;
import io.github.mortuusars.envelope.client.renderer.entity.layer.PigeonHatLayer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;

public class EnvelopeFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EnvelopeClient.init();

        ConfigScreenFactoryRegistry.INSTANCE.register(Envelope.ID, ConfigurationScreen::new);

        registerRenderer(Envelope.EntityTypes.PIGEON.get(), PigeonRenderer::new);
        registerRenderer(Envelope.EntityTypes.CHARRED_PIGEON.get(), CharredPigeonRenderer::new);
        registerRenderer(Envelope.EntityTypes.COURIER_BAT.get(), CourierBatRenderer::new);

        ModelLayerRegistry.registerModelLayer(PigeonRenderer.MODEL_LAYER, PigeonModel::createLayerDefinition);
        // 1.21.11: babies use their own baked layer (AgeableListModel's runtime scaling was removed)
        ModelLayerRegistry.registerModelLayer(PigeonRenderer.BABY_MODEL_LAYER,
              () -> PigeonModel.createLayerDefinition().apply(PigeonModel.BABY_TRANSFORMER));
        ModelLayerRegistry.registerModelLayer(CharredPigeonRenderer.BABY_MODEL_LAYER,
              () -> CharredPigeonModel.createLayerDefinition().apply(CharredPigeonModel.BABY_TRANSFORMER));
        ModelLayerRegistry.registerModelLayer(PigeonBackpackLayer.MODEL_LAYER, PigeonModel::createLayerDefinition);
        ModelLayerRegistry.registerModelLayer(PigeonHatLayer.MODEL_LAYER, PigeonModel::createLayerDefinition);
        ModelLayerRegistry.registerModelLayer(CharredPigeonRenderer.MODEL_LAYER, CharredPigeonModel::createLayerDefinition);
        ModelLayerRegistry.registerModelLayer(CharredPigeonBackpackLayer.MODEL_LAYER, CharredPigeonModel::createLayerDefinition);
        ModelLayerRegistry.registerModelLayer(BatBackpackLayer.MODEL_LAYER, BatBackpackModel::createLayerDefinition);

        // 1.21.11: item colors moved to item model definitions; sealed items use the envelope:seal tint source
        // registered in EnvelopeClient.ItemModelOverrides

        BlockColorRegistry.register(List.of(new SealBlockTintSource()), Envelope.Blocks.SEALED_PACKAGE.get());

        registerScreen(Envelope.MenuTypes.MAILBOX.get(), MailboxScreen::new);
        registerScreen(Envelope.MenuTypes.PACKING.get(), PackingScreen::new);
        registerScreen(Envelope.MenuTypes.PACKAGE.get(), PackageScreen::new);
        registerScreen(Envelope.MenuTypes.PAYBACK_PACKING.get(), PaybackPackingScreen::new);
        registerScreen(Envelope.MenuTypes.PAYBACK_PACKAGE.get(), PaybackPackageScreen::new);
        registerScreen(Envelope.MenuTypes.PAYBACK_TAG.get(), PaybackTagScreen::new);
    }

    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerScreen(
          MenuType<M> menuType, MenuScreens.ScreenConstructor<M, S> screen) {
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, menuType, screen);
    }

    private static <T extends Entity> void registerRenderer(EntityType<? extends T> entityType, EntityRendererProvider<T> renderer) {
        EntityRenderers.register((Registry<EntityRendererProvider<?>>) BuiltInClientRegistries.ENTITY_RENDERER, entityType, renderer);
    }
}
