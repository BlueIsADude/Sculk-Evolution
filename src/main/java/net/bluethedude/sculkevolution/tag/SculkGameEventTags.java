package net.bluethedude.sculkevolution.tag;

import net.bluethedude.sculkevolution.SculkEvolution;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.event.GameEvent;

public class SculkGameEventTags {
    public static final TagKey<GameEvent> RESONATIONS = createTag("resonations");

    private static TagKey<GameEvent> createTag(String name) {
        return TagKey.of(RegistryKeys.GAME_EVENT, Identifier.of(SculkEvolution.MOD_ID, name));
    }
}
