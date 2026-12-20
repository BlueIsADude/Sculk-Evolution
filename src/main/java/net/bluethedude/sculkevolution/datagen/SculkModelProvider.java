package net.bluethedude.sculkevolution.datagen;

import net.bluethedude.sculkevolution.block.SculkBlocks;
import net.bluethedude.sculkevolution.block.custom.UmbraVaultBlock;
import net.bluethedude.sculkevolution.item.SculkItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.Block;
import net.minecraft.block.enums.SculkSensorPhase;
import net.minecraft.data.client.*;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;

import java.util.Optional;

public class SculkModelProvider  extends FabricModelProvider {
    public SculkModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator modelGenerator) {
        this.registerUmbraVault(modelGenerator);
        this.registerCalibratedSculkCatalyst(modelGenerator);
        this.registerSculkResonator(modelGenerator);

        this.registerEcho(modelGenerator, SculkBlocks.SMALL_ECHO_BUD);
        this.registerEcho(modelGenerator, SculkBlocks.MEDIUM_ECHO_BUD);
        this.registerEcho(modelGenerator, SculkBlocks.LARGE_ECHO_BUD);
        this.registerEcho(modelGenerator, SculkBlocks.ECHO_CLUSTER);
    }

    private void registerUmbraVault(BlockStateModelGenerator modelGenerator) {
        Block block = SculkBlocks.UMBRA_VAULT;
        TextureMap textureMap = TextureMap.vault(block, "_front_off", "_side_off", "_top_off", "_bottom");
        TextureMap textureMap2 = TextureMap.vault(block, "_front_on", "_side_on", "_top_on", "_bottom");
        TextureMap textureMap3 = TextureMap.vault(block, "_front_ejecting", "_side_on", "_top_on", "_bottom");
        TextureMap textureMap4 = TextureMap.vault(block, "_front_ejecting", "_side_on", "_top_ejecting", "_bottom");
        Identifier identifier = Models.TEMPLATE_VAULT.upload(block, textureMap, modelGenerator.modelCollector);
        Identifier identifier2 = Models.TEMPLATE_VAULT.upload(block, "_active", textureMap2, modelGenerator.modelCollector);
        Identifier identifier3 = Models.TEMPLATE_VAULT.upload(block, "_unlocking", textureMap3, modelGenerator.modelCollector);
        Identifier identifier4 = Models.TEMPLATE_VAULT.upload(block, "_ejecting_reward", textureMap4, modelGenerator.modelCollector);
        modelGenerator.registerParentedItemModel(block, identifier);
        modelGenerator.blockStateCollector
                .accept(
                        VariantsBlockStateSupplier.create(block)
                                .coordinate(BlockStateModelGenerator.createNorthDefaultHorizontalRotationStates())
                                .coordinate(BlockStateVariantMap.create(UmbraVaultBlock.UMBRA_VAULT_STATE).register((vaultState) -> switch (vaultState) {
                                    case INACTIVE -> BlockStateVariant.create().put(VariantSettings.MODEL, identifier);
                                    case ACTIVE -> BlockStateVariant.create().put(VariantSettings.MODEL, identifier2);
                                    case UNLOCKING -> BlockStateVariant.create().put(VariantSettings.MODEL, identifier3);
                                    case EJECTING -> BlockStateVariant.create().put(VariantSettings.MODEL, identifier4);
                                }))
                );
    }

    private void registerCalibratedSculkCatalyst(BlockStateModelGenerator modelGenerator) {
        TextureMap textureMap = new TextureMap()
                .put(TextureKey.BOTTOM, TextureMap.getSubId(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_bottom"))
                .put(TextureKey.TOP, TextureMap.getSubId(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_top"))
                .put(TextureKey.SIDE, TextureMap.getSubId(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_side"));
        TextureMap textureMap2 = new TextureMap()
                .put(TextureKey.BOTTOM, TextureMap.getSubId(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_bottom_bloom"))
                .put(TextureKey.TOP, TextureMap.getSubId(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_top_bloom"))
                .put(TextureKey.SIDE, TextureMap.getSubId(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_side_bloom"));
        Identifier identifier = Models.CUBE_BOTTOM_TOP.upload(SculkBlocks.CALIBRATED_SCULK_CATALYST, "", textureMap, modelGenerator.modelCollector);
        Identifier identifier2 = Models.CUBE_BOTTOM_TOP.upload(SculkBlocks.CALIBRATED_SCULK_CATALYST, "_bloom", textureMap2, modelGenerator.modelCollector);
        modelGenerator.blockStateCollector
                .accept(
                        VariantsBlockStateSupplier.create(SculkBlocks.CALIBRATED_SCULK_CATALYST)
                                .coordinate(
                                        BlockStateVariantMap.create(Properties.BLOOM).register(bloom -> BlockStateVariant.create().put(VariantSettings.MODEL, bloom ? identifier2 : identifier))
                                )
                );
        modelGenerator.registerParentedItemModel(SculkBlocks.CALIBRATED_SCULK_CATALYST, identifier);
    }

    public final void registerEcho(BlockStateModelGenerator modelGenerator, Block block) {
        TextureMap textureMap = new TextureMap().put(TextureKey.CROSS, TextureMap.getSubId(block, "_bloom"));
        modelGenerator.excludeFromSimpleItemModelGeneration(block);
        modelGenerator.blockStateCollector
                .accept(
                        VariantsBlockStateSupplier.create(block)
                                .coordinate(modelGenerator.createUpDefaultFacingVariantMap())
                                .coordinate(BlockStateVariantMap.create(Properties.BLOOM)
                                        .register(false, BlockStateVariant.create()
                                                .put(VariantSettings.MODEL, Models.CROSS.upload(block, TextureMap.cross(block), modelGenerator.modelCollector))
                                        )
                                        .register(true, BlockStateVariant.create()
                                                .put(VariantSettings.MODEL, Models.CROSS.upload(
                                                        ModelIds.getBlockSubModelId(block, "_bloom"), textureMap, modelGenerator.modelCollector))
                                        )
                                )
                );
    }

    private void registerSculkResonator(BlockStateModelGenerator modelGenerator) {
        Identifier identifier = ModelIds.getBlockSubModelId(SculkBlocks.SCULK_RESONATOR, "_inactive");
        Identifier identifier2 = ModelIds.getBlockSubModelId(SculkBlocks.SCULK_RESONATOR, "_active");
        modelGenerator.registerParentedItemModel(SculkBlocks.SCULK_RESONATOR, identifier);
        modelGenerator.blockStateCollector
                .accept(
                        VariantsBlockStateSupplier.create(SculkBlocks.SCULK_RESONATOR)
                                .coordinate(
                                        BlockStateVariantMap.create(Properties.SCULK_SENSOR_PHASE)
                                                .register(
                                                        phase -> BlockStateVariant.create()
                                                                .put(VariantSettings.MODEL, phase != SculkSensorPhase.ACTIVE && phase != SculkSensorPhase.COOLDOWN ? identifier : identifier2)
                                                )
                                )
                );
    }

    @Override
    public void generateItemModels(ItemModelGenerator modelGenerator) {
        modelGenerator.register(SculkItems.HAUNTED_ECHO_SHARD, Models.GENERATED);
        modelGenerator.register(SculkItems.ECHO_ARROW, Models.GENERATED);
        modelGenerator.register(SculkItems.WARDEN_KEY, Models.GENERATED);
        modelGenerator.register(SculkItems.BLADED_HOOK, Models.GENERATED);

//        modelGenerator.register(SculkItems.SOUL_SPAWN_EGG,
//                new Model(Optional.of(Identifier.of("item/template_spawn_egg")), Optional.empty())
//        );
        modelGenerator.register(SculkItems.ECHOMITE_SPAWN_EGG,
                new Model(Optional.of(Identifier.of("item/template_spawn_egg")), Optional.empty())
        );
    }
}
