package net.bluethedude.sculkevolution.block.entity.custom;

import net.bluethedude.sculkevolution.block.custom.SculkResonatorBlock;
import net.bluethedude.sculkevolution.block.entity.SculkBlockEntities;
import net.bluethedude.sculkevolution.tag.SculkGameEventTags;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.SculkSensorBlockEntity;
import net.minecraft.entity.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.event.Vibrations;
import org.jetbrains.annotations.Nullable;

public class SculkResonatorBlockEntity extends SculkSensorBlockEntity {
    public SculkResonatorBlockEntity(BlockPos pos, BlockState state) {
        this(SculkBlockEntities.SCULK_RESONATOR, pos, state);
    }

    public SculkResonatorBlockEntity(BlockEntityType<SculkResonatorBlockEntity> sculkResonator, BlockPos pos, BlockState state) {
        super(sculkResonator, pos, state);
    }

    @Override
    public Vibrations.Callback createCallback() {
        return new SculkResonatorBlockEntity.Callback(this.getPos());
    }

    protected class Callback extends SculkSensorBlockEntity.VibrationCallback {
        public Callback(final BlockPos pos) {
            super(pos);
        }

        @Override
        public int getRange() {
            return 16;
        }

        @Override
        public TagKey<GameEvent> getTag() {
            return SculkGameEventTags.RESONATIONS;
        }

        @Override
        public boolean accepts(ServerWorld world, BlockPos pos, RegistryEntry<GameEvent> event, @Nullable GameEvent.Emitter emitter) {
            return (!pos.equals(SculkResonatorBlockEntity.this.pos) || !event.matches(GameEvent.BLOCK_DESTROY) && !event.matches(GameEvent.BLOCK_PLACE)) && SculkResonatorBlock.isInactive(SculkResonatorBlockEntity.this.getCachedState());
        }

        @Override
        public void accept(ServerWorld world, BlockPos pos, RegistryEntry<GameEvent> event, @Nullable Entity sourceEntity, @Nullable Entity entity, float distance) {
            BlockState blockState = SculkResonatorBlockEntity.this.getCachedState();
            if (SculkResonatorBlock.isInactive(blockState)) {
                SculkResonatorBlockEntity.this.setLastVibrationFrequency(Vibrations.getFrequency(event));
                int i = Vibrations.getSignalStrength(distance, this.getRange());
                if (blockState.getBlock() instanceof SculkResonatorBlock sculkResonatorBlock) {
                    sculkResonatorBlock.setActive(sourceEntity, world, SculkResonatorBlockEntity.this.pos, blockState, i, SculkResonatorBlockEntity.this.getLastVibrationFrequency());
                }
            }
        }

        @Override
        public void onListen() {
            SculkResonatorBlockEntity.this.markDirty();
        }
    }
}

