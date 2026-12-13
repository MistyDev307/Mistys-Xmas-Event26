package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class CapturePointBarrierManager
{
    private static final Map<String, Map<BlockPos, BlockState>> SAVED_BLOCKS =
            new HashMap<>();

    /**
     * Removes both glass barriers belonging to an arena.
     */
    public static void removeBarriers(
            ServerLevel level,
            CapturePointArena arena)
    {
        String arenaName = arena.name();

        // Don't overwrite the original blocks if already removed.
        if (SAVED_BLOCKS.containsKey(arenaName))
            return;

        Map<BlockPos, BlockState> savedBlocks = new LinkedHashMap<>();

        saveAndRemove(level, arena.teamOneBarrier(), savedBlocks);
        saveAndRemove(level, arena.teamTwoBarrier(), savedBlocks);

        SAVED_BLOCKS.put(arenaName, savedBlocks);
    }

    /**
     * Saves every original block and replaces it with air.
     */
    private static void saveAndRemove(
            ServerLevel level,
            CapturePointArena.BarrierRegion barrier,
            Map<BlockPos, BlockState> savedBlocks)
    {
        BlockPos min = barrier.getMin();
        BlockPos max = barrier.getMax();

        for (BlockPos pos : BlockPos.betweenClosed(
                min.getX(), min.getY(), min.getZ(),
                max.getX(), max.getY(), max.getZ()))
        {
            BlockPos immutablePos = pos.immutable();

            BlockState originalState = level.getBlockState(immutablePos);

            savedBlocks.put(immutablePos, originalState);

            level.setBlock(
                    immutablePos,
                    Blocks.AIR.defaultBlockState(),
                    3
            );
        }
    }

    /**
     * Restores both original barriers belonging to an arena.
     */
    public static void restoreBarriers(
            ServerLevel level,
            CapturePointArena arena)
    {
        Map<BlockPos, BlockState> savedBlocks =
                SAVED_BLOCKS.remove(arena.name());

        if (savedBlocks == null)
        {
            System.out.println("[CapturePoint] No saved blocks for " + arena.name());
            return;
        }

        long nonAirBlocks = savedBlocks.values()
                .stream()
                .filter(state -> !state.isAir())
                .count();

        System.out.println(
                "[CapturePoint] Restoring " + arena.name()
                        + ": " + savedBlocks.size()
                        + " blocks saved, "
                        + nonAirBlocks + " non-air blocks."
        );

        for (Map.Entry<BlockPos, BlockState> entry : savedBlocks.entrySet())
        {
            level.setBlock(
                    entry.getKey(),
                    entry.getValue(),
                    3
            );
        }
    }

    /**
     * Restores every arena that still has saved blocks.
     */
    public static void restoreAll(ServerLevel level)
    {
        for (CapturePointArena arena : CapturePointArenaConfig.ARENAS)
        {
            restoreBarriers(level, arena);
        }
    }

    public static boolean areBarriersRemoved(CapturePointArena arena)
    {
        return SAVED_BLOCKS.containsKey(arena.name());
    }

    public static void reset()
    {
        SAVED_BLOCKS.clear();
    }
}