package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;

import java.util.List;

public class CapturePointArenaConfig
{
    public static final BlockPos MAIN_BREAK_AREA =
            new BlockPos(-491, -13, -264);

    public static final CapturePointArena ARENA_ONE =
            new CapturePointArena(
                    "Arena 1",

                    // Team 1 spawn
                    new BlockPos(-486, -17, -265),

                    // Team 2 spawn
                    new BlockPos(-461, -17, -265),

                    // Capture point
                    new BlockPos(-474, -19, -265),

                    // Team 1 glass barrier
                    new CapturePointArena.BarrierRegion(
                            new BlockPos(-484, -18, -261),
                            new BlockPos(-484, -16, -269)
                    ),

                    // Team 2 glass barrier
                    new CapturePointArena.BarrierRegion(
                            new BlockPos(-464, -18, -269),
                            new BlockPos(-464, -16, -261)
                    )
            );

    public static final CapturePointArena ARENA_TWO =
            new CapturePointArena(
                    "Arena 2",

                    // Team 1 spawn
                    new BlockPos(-495, -17, -265),

                    // Team 2 spawn
                    new BlockPos(-521, -17, -265),

                    // Capture point
                    new BlockPos(-508, -19, -265),

                    // Team 1 glass barrier
                    new CapturePointArena.BarrierRegion(
                            new BlockPos(-498, -16, -261),
                            new BlockPos(-498, -18, -269)
                    ),

                    // Team 2 glass barrier
                    new CapturePointArena.BarrierRegion(
                            new BlockPos(-518, -18, -269),
                            new BlockPos(-518, -16, -261)
                    )
            );

    public static final List<CapturePointArena> ARENAS =
            List.of(ARENA_ONE, ARENA_TWO);
}