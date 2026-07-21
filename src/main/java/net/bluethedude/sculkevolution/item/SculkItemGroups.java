package net.bluethedude.sculkevolution.item;

import net.bluethedude.sculkevolution.SculkEvolution;
import net.bluethedude.sculkevolution.block.SculkBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SculkItemGroups {
    public static final ItemGroup SCULK_EVOLUTION_GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(SculkEvolution.MOD_ID, "sculkevolution_group"),
            FabricItemGroup.builder().icon(() -> new ItemStack(SculkBlocks.UMBRA_VAULT))
                    .displayName(Text.translatable("itemgroup.sculkevolution.title"))
                    .entries((displayContext, entries) -> {
                        entries.add(SculkBlocks.UMBRA_VAULT);
                        entries.add(SculkItems.WARDEN_KEY);
                        entries.add(SculkItems.BLADED_HOOK);
                        entries.add(SculkItems.SICKLE);
                        entries.add(Items.ENCHANTED_BOOK);
                        entries.add(SculkItems.ECHO_ARROW);
                        entries.add(SculkBlocks.SCULK_RESONATOR);
                        entries.add(SculkBlocks.CALIBRATED_SCULK_CATALYST);
                        entries.add(SculkBlocks.SMALL_ECHO_BUD);
                        entries.add(SculkBlocks.MEDIUM_ECHO_BUD);
                        entries.add(SculkBlocks.LARGE_ECHO_BUD);
                        entries.add(SculkBlocks.ECHO_CLUSTER);
                        entries.add(SculkItems.ECHOMITE_SPAWN_EGG);
                    }).build());

    public static void registerSculkItemGroups() {
        SculkEvolution.LOGGER.info("Registering Mod Item Groups for " + SculkEvolution.MOD_ID);
    }
}
