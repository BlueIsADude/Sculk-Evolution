package net.bluethedude.sculkevolution.datagen;

import net.bluethedude.sculkevolution.tag.SculkGameEventTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.event.GameEvent;

import java.util.concurrent.CompletableFuture;

public class SculkGameEventTagProvider extends FabricTagProvider<GameEvent> {

    public SculkGameEventTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> completableFuture) {
        super(output, RegistryKeys.GAME_EVENT, completableFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {

        getOrCreateTagBuilder(SculkGameEventTags.RESONATIONS)
                .add(GameEvent.RESONATE_1.registryKey())
                .add(GameEvent.RESONATE_2.registryKey())
                .add(GameEvent.RESONATE_3.registryKey())
                .add(GameEvent.RESONATE_4.registryKey())
                .add(GameEvent.RESONATE_5.registryKey())
                .add(GameEvent.RESONATE_6.registryKey())
                .add(GameEvent.RESONATE_7.registryKey())
                .add(GameEvent.RESONATE_8.registryKey())
                .add(GameEvent.RESONATE_9.registryKey())
                .add(GameEvent.RESONATE_10.registryKey())
                .add(GameEvent.RESONATE_11.registryKey())
                .add(GameEvent.RESONATE_12.registryKey())
                .add(GameEvent.RESONATE_13.registryKey())
                .add(GameEvent.RESONATE_14.registryKey())
                .add(GameEvent.RESONATE_15.registryKey());
    }
}
