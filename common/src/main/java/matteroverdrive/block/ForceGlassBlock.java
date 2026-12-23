package matteroverdrive.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** 1.7.10 ForceGlass (tritanium glass): glass with connected textures. */
public class ForceGlassBlock extends TransparentBlock implements ConnectedTexture {
    public ForceGlassBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (Direction side : Direction.values()) state = connect(state, side, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PipeBlock.PROPERTY_BY_DIRECTION.values().forEach(builder::add);
    }

    @Override
    public BlockState connect(BlockState state, Direction side, boolean connected) {
        return state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), connected);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return ConnectedTexture.connectAll(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return ConnectedTexture.connectAll(state, level, pos);
    }
}
