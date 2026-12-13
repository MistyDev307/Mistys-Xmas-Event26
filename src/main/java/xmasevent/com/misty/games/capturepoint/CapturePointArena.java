package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;

public record CapturePointArena(
        String name,
        BlockPos teamOneSpawn,
        BlockPos teamTwoSpawn,
        BlockPos capturePoint,
        BarrierRegion teamOneBarrier,
        BarrierRegion teamTwoBarrier
)
{
    public record BarrierRegion(BlockPos cornerOne, BlockPos cornerTwo)
    {
        public BlockPos getMin()
        {
            return new BlockPos(
                    Math.min(cornerOne.getX(), cornerTwo.getX()),
                    Math.min(cornerOne.getY(), cornerTwo.getY()),
                    Math.min(cornerOne.getZ(), cornerTwo.getZ())
            );
        }

        public BlockPos getMax()
        {
            return new BlockPos(
                    Math.max(cornerOne.getX(), cornerTwo.getX()),
                    Math.max(cornerOne.getY(), cornerTwo.getY()),
                    Math.max(cornerOne.getZ(), cornerTwo.getZ())
            );
        }
    }
}