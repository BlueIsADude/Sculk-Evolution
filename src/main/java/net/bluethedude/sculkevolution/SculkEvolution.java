package net.bluethedude.sculkevolution;

import eu.midnightdust.lib.config.MidnightConfig;
import net.bluethedude.sculkevolution.block.SculkBlocks;
import net.bluethedude.sculkevolution.block.entity.SculkBlockEntities;
import net.bluethedude.sculkevolution.enchantment.SculkEnchantmentEffects;
import net.bluethedude.sculkevolution.entity.SculkEntityTypes;
import net.bluethedude.sculkevolution.entity.custom.EchomiteEntity;
import net.bluethedude.sculkevolution.item.SculkItemGroups;
import net.bluethedude.sculkevolution.item.SculkItems;
import net.bluethedude.sculkevolution.particle.SculkParticleTypes;
import net.bluethedude.sculkevolution.sound.SculkSoundEvents;
import net.bluethedude.sculkevolution.util.SculkDataComponents;
import net.bluethedude.sculkevolution.util.SculkLootTableModifiers;
import net.bluethedude.sculkevolution.world.gen.SculkEntitySpawns;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SculkEvolution implements ModInitializer {

    public static final String MOD_ID = "sculkevolution";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SculkBlocks.registerSculkBlocks();
        SculkItems.registerSculkItems();
        SculkEntityTypes.registerSculkEntities();
        SculkBlockEntities.registerBlockEntities();

        SculkEnchantmentEffects.registerEnchantmentEffects();
        SculkDataComponents.registerDataComponentTypes();

        SculkParticleTypes.registerParticles();
        SculkSoundEvents.registerSoundEvents();

        SculkLootTableModifiers.modifyLootTables();

        SculkEntitySpawns.addSpawns();

        if (SculkEvolutionConfig.creativeTab) {
            SculkItemGroups.registerSculkItemGroups();
        }

        FabricDefaultAttributeRegistry.register(SculkEntityTypes.ECHOMITE, EchomiteEntity.createEchomiteAttributes());

        MidnightConfig.init(MOD_ID, SculkEvolutionConfig.class);
    }
}
