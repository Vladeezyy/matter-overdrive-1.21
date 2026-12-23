package matteroverdrive.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** 1.7.10 BlockCT: joins with its neighbours of the same block. The connections are block states, so the models are baked. */
public interface ConnectedTexture {
    /** The state with the connection towards {@code side} set, unchanged where the block has no such connection. */
    BlockState connect(BlockState state, Direction side, boolean connected);

    /** All connections from the world: also joins blocks placed before the connections existed, once something next to them changes. */
    static BlockState connectAll(BlockState state, BlockGetter level, BlockPos pos) {
        ConnectedTexture block = (ConnectedTexture) state.getBlock();
        for (Direction side : Direction.values()) {
            state = block.connect(state, side, level.getBlockState(pos.relative(side)).is(state.getBlock()));
        }
        return state;
    }
}
