package net.bluethedude.sculkevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.bluethedude.sculkevolution.block.entity.SculkBlockEntities;
import net.bluethedude.sculkevolution.block.entity.custom.SculkResonatorBlockEntity;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.SculkSensorPhase;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.event.Vibrations;
import org.jetbrains.annotations.Nullable;

public class SculkResonatorBlock extends SculkSensorBlock {
    public static final MapCodec<SculkResonatorBlock> CODEC = createCodec(SculkResonatorBlock::new);
    private static final float[] RESONATION_NOTE_PITCHES = Util.make(new float[16], frequency -> {
        int[] is = new int[]{0, 0, 2, 4, 6, 7, 9, 10, 12, 14, 15, 18, 19, 21, 22, 24};

        for (int i = 0; i < 16; i++) {
            frequency[i] = NoteBlock.getNotePitch(is[i]);
        }
    });

    @Override
    public MapCodec<? extends SculkResonatorBlock> getCodec() {
        return CODEC;
    }

    public SculkResonatorBlock(AbstractBlock.Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(SCULK_SENSOR_PHASE, SculkSensorPhase.INACTIVE).with(POWER, 0).with(WATERLOGGED, false));
    }

    private static void updateNeighbors(World world, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        world.updateNeighborsAlways(pos, block);
        world.updateNeighborsAlways(pos.down(), block);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SculkResonatorBlockEntity(pos, state);
    }

    @Override
    public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {}

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return !world.isClient
                ? validateTicker(
                type,
                SculkBlockEntities.SCULK_RESONATOR,
                (worldx, pos, statex, blockEntity) -> Vibrations.Ticker.tick(worldx, blockEntity.getVibrationListenerData(), blockEntity.getVibrationCallback())
        )
                : null;
    }

    public void setActive(@Nullable Entity sourceEntity, World world, BlockPos pos, BlockState state, int power, int frequency) {
        world.setBlockState(pos, state.with(SCULK_SENSOR_PHASE, SculkSensorPhase.ACTIVE).with(POWER, power), Block.NOTIFY_ALL);
        world.scheduleBlockTick(pos, state.getBlock(), this.getCooldownTime());
        updateNeighbors(world, pos, state);
        world.emitGameEvent(Vibrations.getResonation(frequency), pos, GameEvent.Emitter.of(sourceEntity, state));
        if (!(Boolean)state.get(WATERLOGGED)) {
            float f = RESONATION_NOTE_PITCHES[frequency];
            world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 1.0F, f);
        }
    }
}