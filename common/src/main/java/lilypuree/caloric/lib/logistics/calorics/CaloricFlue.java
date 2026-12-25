package lilypuree.caloric.lib.logistics.calorics;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public interface CaloricFlue {
    /**
     * @return Position to which the current flue is connected.
     * returns null if the current flue has no further connections.
     */
    @Nullable
    BlockPos nextFluePos(BlockState currentFlue, BlockPos currentPos);

    /**
     * @return list of positions to search for previous connections
     */
    List<BlockPos> possiblePreviousFluePos(BlockState currentFlue, BlockPos currentPos);

    Temperature getMaxTemp();

    int getMaxTransfer();

    boolean canConnect(CaloricFlue other);

    boolean validDestination(BlockGetter level, BlockPos pos, BlockState block);

    boolean validSource(BlockGetter level, BlockPos pos, BlockState block);

    static void findSources(BlockGetter level, BlockPos startPos, CaloricFlue startFlue) {
        Queue<BlockPos> posQueue = new LinkedList<>();
        LongSet visited = new LongOpenHashSet();

        posQueue.add(startPos);
        visited.add(startPos.asLong());

        while (!posQueue.isEmpty()) {
            BlockPos currentPos = posQueue.poll();
            BlockState currentBlock = level.getBlockState(currentPos);
            CaloricFlue currentFlue = (CaloricFlue) currentBlock.getBlock();
            for (BlockPos prevPos : currentFlue.possiblePreviousFluePos(currentBlock, currentPos)) {
                if (visited.contains(prevPos.asLong())) continue;

                BlockState prevBlock = level.getBlockState(prevPos);
                if (prevBlock.getBlock() instanceof CaloricFlue prevFlue) {
                    if (currentPos.equals(prevFlue.nextFluePos(prevBlock, prevPos))) {
                        //Flue in the searching position is connected to the current block
                        posQueue.add(prevPos);
                    }
                } else if (currentFlue.validSource(level, prevPos, prevBlock)) {

                }
                visited.add(prevPos.asLong());
            }
        }
    }

    /**
     * @return Position of the last node in a flue network
     * if it is a valid caloric handler.<br>
     * Returns null if the flues are disconnected or the network points
     * to a non-caloric handler block.
     */
    @Nullable
    static BlockPos findFinalDestination(BlockGetter level, BlockPos start) {
        BlockPos pos = start;
        while (pos != null) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CaloricFlue flue) {
                pos = flue.nextFluePos(state, pos);
            } else if () { //check if destination block handles calorics
                return pos;
            } else {        //destination is neither flue nor caloric handler
                return null;
            }
        }
        return null;
    }

}
