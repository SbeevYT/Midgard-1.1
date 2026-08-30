package net.sbeev.midgard.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin extends Block {

    LeavesBlockMixin(Properties pProperties) { super(pProperties); }

    private static final BlockPos[] ALL_OFFSETS = new BlockPos[] {
            new BlockPos(-1, -1, -1), new BlockPos(-1, -1,  0), new BlockPos(-1, -1,  1),
            new BlockPos(-1,  0, -1), new BlockPos(-1,  0,  0), new BlockPos(-1,  0,  1),
            new BlockPos(-1,  1, -1), new BlockPos(-1,  1,  0), new BlockPos(-1,  1,  1),

            new BlockPos( 0, -1, -1), new BlockPos( 0, -1,  0), new BlockPos( 0, -1,  1),
            new BlockPos( 0,  0, -1), /*new BlockPos( 0,  0,  0),*/ new BlockPos( 0,  0,  1), // Skip center
            new BlockPos( 0,  1, -1), new BlockPos( 0,  1,  0), new BlockPos( 0,  1,  1),

            new BlockPos( 1, -1, -1), new BlockPos( 1, -1,  0), new BlockPos( 1, -1,  1),
            new BlockPos( 1,  0, -1), new BlockPos( 1,  0,  0), new BlockPos( 1,  0,  1),
            new BlockPos( 1,  1, -1), new BlockPos( 1,  1,  0), new BlockPos( 1,  1,  1)};

    private static final BlockPos[] ALL_OFFSETS_NO_FACES = new BlockPos[] { // Name based on cube parts.
            new BlockPos(-1, -1, -1), new BlockPos(-1, -1,  0), new BlockPos(-1, -1,  1),
            new BlockPos(-1,  0, -1), /*new BlockPos(-1,  0,  0),*/ new BlockPos(-1,  0,  1), // Skip WEST
            new BlockPos(-1,  1, -1), new BlockPos(-1,  1,  0), new BlockPos(-1,  1,  1),

            new BlockPos( 0, -1, -1), /*new BlockPos( 0, -1,  0),*/ new BlockPos( 0, -1,  1), // Skip DOWN
            /*new BlockPos( 0,  0, -1), new BlockPos( 0,  0,  0), new BlockPos( 0,  0,  1),*/ // Skip center, NORTH, SOUTH
            new BlockPos( 0,  1, -1), /*new BlockPos( 0,  1,  0),*/ new BlockPos( 0,  1,  1), // Skip UP

            new BlockPos( 1, -1, -1), new BlockPos( 1, -1,  0), new BlockPos( 1, -1,  1),
            new BlockPos( 1,  0, -1), /*new BlockPos( 1,  0,  0),*/ new BlockPos( 1,  0,  1), // Skip EAST
            new BlockPos( 1,  1, -1), new BlockPos( 1,  1,  0), new BlockPos( 1,  1,  1)};

    @WrapMethod(method = "updateDistance")
    private static BlockState midgard$updateDistance(BlockState state, LevelAccessor level, BlockPos pos, Operation<BlockState> original) {
        int shortestDistance = 7;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (BlockPos offset : ALL_OFFSETS) {
            mutablePos.setWithOffset(pos, offset);
            BlockState neighborState = level.getBlockState(mutablePos);

            int distance = 7;
            if (neighborState.is(BlockTags.LOGS)) {
                distance = 0;
            } else if (neighborState.getBlock() instanceof LeavesBlock) {
                distance = neighborState.getValue(LeavesBlock.DISTANCE);
            }

            shortestDistance = Math.min(shortestDistance, distance + 1);
            if (shortestDistance == 1)
                break;
        }

        return state.setValue(LeavesBlock.DISTANCE, shortestDistance);
    }

    @Override
    public void updateIndirectNeighbourShapes(BlockState state, LevelAccessor level, BlockPos pos, int flags, int recursionLeft) {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (BlockPos offset : ALL_OFFSETS_NO_FACES) { // Faces are already updated in #updateNeighbourShapes
            mutablePos.setWithOffset(pos, offset);
            BlockState neighborState = level.getBlockState(mutablePos);
            if (neighborState.getBlock() instanceof LeavesBlock)
                // NOTE: leaves in our new regimen shouldn't really rely on facing but this could use some work. Not one too happy with UP always --ritchie
                level.neighborShapeChanged(Direction.UP, neighborState, mutablePos, pos, flags, recursionLeft);
        }
    }

}