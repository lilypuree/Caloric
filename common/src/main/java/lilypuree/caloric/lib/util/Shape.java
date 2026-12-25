package lilypuree.caloric.lib.util;

import lilypuree.caloric.block.flue.FlueBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class Shape {

    public static boolean isFlue(BlockState block) {
        return block.getBlock() instanceof FlueBlock;
    }

    public static BlockHitResult rayTraceInBranch(Vec3 start, Vec3 end, BlockPos pos, BlockGetter blockGetter) {
        BlockHitResult result = null;
        BlockState state = blockGetter.getBlockState(pos);

        if (isFlue(state)) {
            result = state.getShape(blockGetter, pos).clip(start, end, pos);
        }
        double distance = result == null ? Double.MAX_VALUE : start.distanceToSqr(result.getLocation());


        for (Direction dir : Direction.values()) {
            BlockHitResult tempResult;
            BlockPos newPos = pos.relative(dir);
            state = blockGetter.getBlockState(newPos);
            if (isFlue(state) && state.getValue(BlockStateProperties.FACING) == dir.getOpposite()) {
                tempResult = state.getShape(blockGetter, newPos).clip(start, end, newPos);
            } else {
                continue;
            }
            double tempDistance = tempResult == null ? Double.MAX_VALUE : start.distanceToSqr(tempResult.getLocation());
            if (tempDistance < distance) {
                result = tempResult;
                distance = tempDistance;
            }
        }
        return result;
    }
}
