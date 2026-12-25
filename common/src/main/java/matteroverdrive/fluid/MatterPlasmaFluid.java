package matteroverdrive.fluid;

import matteroverdrive.init.MOBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Matter Plasma, 1.7.10 BlockFluidMatterPlasma: water-like, viscosity 8000 (a Forge tick rate of 40), light 15, no
 * bucket. 26.4: one fluid for the source and the flowing states, and how it carries entities is part of its properties
 * (the values are the ones NeoForge's fluid type gave it before); it is in the minecraft:swimmable tag.
 */
public class MatterPlasmaFluid extends FlowingFluid {
    public MatterPlasmaFluid(Fluid.Properties properties) {
        super(properties);
    }

    /** The properties both loaders share; NeoForge adds its own (light in tanks, boats, putting out fires, the name) */
    public static Fluid.Properties properties() {
        return Fluid.Properties.of().soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(1).drag(0.8f).fallDistanceMultiplier(0.5f);
    }

    /** Pushes entities as strongly as water */
    @Override
    public double getFlowScale(Level level) {
        return 0.014;
    }

    @Override
    protected boolean canConvertToSource(net.minecraft.server.level.ServerLevel level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 4;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return 1;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return 40;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        return direction == Direction.DOWN && !other.is(this);
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        return MOBlocks.MATTER_PLASMA.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
}
