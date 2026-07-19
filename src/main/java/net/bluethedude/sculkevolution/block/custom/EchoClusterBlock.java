package net.bluethedude.sculkevolution.block.custom;

import net.bluethedude.sculkevolution.block.SculkBlocks;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class EchoClusterBlock extends AmethystClusterBlock {
    public static final BooleanProperty BLOOM = Properties.BLOOM;

    public EchoClusterBlock(float height, float xzOffset, Settings settings) {
        super(height, xzOffset, settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(BLOOM, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(BLOOM);
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        BlockPos blockPos = pos.offset(Direction.DOWN);
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.isOf(SculkBlocks.CALIBRATED_SCULK_CATALYST)) {
            world.setBlockState(pos, state.with(BLOOM, true), Block.NOTIFY_ALL);
        } else {
            world.setBlockState(pos, state.with(BLOOM, false), Block.NOTIFY_ALL);
        }
    }
}
