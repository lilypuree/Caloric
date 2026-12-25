package lilypuree.caloric.block.flue;

import lilypuree.caloric.lib.logistics.calorics.CaloricFlue;
import lilypuree.caloric.lib.util.Shape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;

public class FlueBlock extends Block implements CaloricFlue {

    public static final BooleanProperty CONNECTED = BlockStateProperties.ATTACHED;

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private VoxelShape CENTER;
    private EnumMap<Direction, VoxelShape> voxelShapes = new EnumMap<>(Direction.class);
    private EnumMap<Direction, VoxelShape> neighborVoxelShapes = new EnumMap<>(Direction.class);
    private EnumMap<Direction, VoxelShape> halfVoxelShapes = new EnumMap<>(Direction.class);


    public FlueBlock(Properties properties, float diameter) {
        super(properties);
        this.registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(CONNECTED, true));
        createShapes(diameter);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONNECTED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityCtx) {
            var entity = entityCtx.getEntity();
            if (entity != null) {
                Vec3 start = entity.getEyePosition(0);
                Vec3 look = entity.getViewVector(0);
                Vec3 end = start.add(look.scale(6));
                BlockHitResult result = Shape.rayTraceInBranch(start, end, pos, level);
                if (result != null && !result.getBlockPos().equals(pos)) {
                    BlockState hitBlock = level.getBlockState(result.getBlockPos());
                    Direction dir = hitBlock.getValue(FACING);
                    return neighborVoxelShapes.get(dir.getOpposite());
                }
            }
        }
        if (state.getValue(CONNECTED)) {
            return voxelShapes.get(state.getValue(FACING));
        } else {
            return CENTER;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(CONNECTED)) {
            return halfVoxelShapes.get(state.getValue(FACING));
        } else {
            return CENTER;
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getClickedFace().getOpposite();
        BlockState state = this.defaultBlockState().setValue(FACING, facing);
        return state.setValue(CONNECTED, hasValidDest(context.getLevel(), state, context.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (pos.relative(state.getValue(FACING)).equals(fromPos)) {
            boolean attached = state.getValue(CONNECTED);
            boolean validDest = hasValidDest(level, state, pos);
            if (attached != validDest) {
                level.setBlock(pos, state.setValue(CONNECTED, !attached), Block.UPDATE_CLIENTS);
                //DO SOMETHING???
            }
        }
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }

    @Override
    public void onPlace(BlockState $$0, Level $$1, BlockPos $$2, BlockState $$3, boolean $$4) {
        super.onPlace($$0, $$1, $$2, $$3, $$4);
    }

    @Override
    public void onRemove(BlockState $$0, Level $$1, BlockPos $$2, BlockState $$3, boolean $$4) {
        super.onRemove($$0, $$1, $$2, $$3, $$4);
    }


    @Override
    public BlockState rotate(BlockState $$0, Rotation $$1) {
        return super.rotate($$0, $$1);
    }

    @Override
    public BlockState mirror(BlockState $$0, Mirror $$1) {
        return super.mirror($$0, $$1);
    }

    @Override
    public @Nullable BlockPos nextFluePos(BlockState currentFlue, BlockPos currentPos) {
        if (currentFlue.getValue(CONNECTED)) {
            Direction facing = currentFlue.getValue(FACING);
            return currentPos.relative(facing);
        }
        return null;
    }

    @Override
    public List<BlockPos> possiblePreviousFluePos(BlockState currentFlue, BlockPos currentPos) {
        Direction facing = currentFlue.getValue(FACING);
        return Arrays.stream(Direction.values())
                .filter(dir -> dir != facing)
                .map(currentPos::relative)
                .toList();
    }

    /**
     * check if source block at given position is facing a valid destination
     */
    private boolean hasValidDest(BlockGetter level, BlockState source, BlockPos pos) {
        Direction facing = source.getValue(FACING);
        BlockState dest = level.getBlockState(pos.relative(facing));
        if (dest.getBlock() instanceof FlueBlock) {
            if () {          //return false if destination is flue of different type
                return false;
            } else if (dest.getValue(FACING).getOpposite() == facing) { //if two flues face each other
                return false;
            }
            //add other checks if necessary
        }
        return true;
    }

    private void createShapes(float diameter) {
        float r = diameter / 2;
        float a = 8 - r;
        float b = 8 + r;
        CENTER = box(a, a, a, b, b, b);
        VoxelShape[] shapes = {
                box(a, a, b - 16, b, b, b),
                box(a, a, a, a + 16, b, b),
                box(a, a, a, b, b, a + 16),
                box(b - 16, a, a, b, b, b),
                box(a, a, a, b, a + 16, b),
                box(a, b - 16, a, b, b, b)
        };
        VoxelShape[] neighborShapes = {
                box(a, a, a - 16, b, b, a),
                box(b, a, a, b + 16, b, b),
                box(a, a, b, b, b, b + 16),
                box(a - 16, a, a, a, b, b),
                box(a, b, a, b, b + 16, b),
                box(a, a - 16, a, b, a, b)
        };
        VoxelShape[] halfShapes = {
                box(a, a, 0, b, b, b),
                box(a, a, a, 16, b, b),
                box(a, a, a, b, b, 16),
                box(0, a, a, b, b, b),
                box(a, a, a, b, 16, b),
                box(a, 0, a, b, b, b)
        };
        for (Direction dir : Direction.values()) {
            voxelShapes.put(dir, shapes[dir.ordinal()]);
            neighborVoxelShapes.put(dir, neighborShapes[dir.ordinal()]);
            halfVoxelShapes.put(dir, halfShapes[dir.ordinal()]);
        }
    }
}
