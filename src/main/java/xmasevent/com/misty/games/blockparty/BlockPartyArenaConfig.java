package xmasevent.com.misty.games.blockparty;

import net.minecraft.core.BlockPos;

public class BlockPartyArenaConfig
{
    // Arena boundaries
    public static final int MIN_X = -136;
    public static final int MAX_X = -115;

    public static final int MIN_Z = 790;
    public static final int MAX_Z = 811;

    // Sculk area boundaries
    public static final int SCULK_MIN_X = -185;
    public static final int SCULK_MAX_X = -101;

    public static final int SCULK_MIN_Z = 762;
    public static final int SCULK_MAX_Z = 838;

    public static final int SCULK_Y = 57;

    // Floor height
    public static final int FLOOR_Y = 60;

    // Players are eliminated when they fall to this height
    public static final int SCULK_Y_LEVEL = 59;

    // Game settings
    public static final int TOTAL_ROUNDS = 3;
    public static final int ROUND_DURATION = 90;

    public static BlockPos getCornerOne()
    {
        return new BlockPos(MIN_X, FLOOR_Y, MIN_Z);
    }

    public static BlockPos getCornerTwo()
    {
        return new BlockPos(MAX_X, FLOOR_Y, MAX_Z);
    }
}