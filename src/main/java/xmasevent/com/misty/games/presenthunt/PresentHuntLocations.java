package xmasevent.com.misty.games.presenthunt;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PresentHuntLocations
{
    private static BlockPos hiderSpawn;
    private static BlockPos seekerSpawnCage;
    private static BlockPos SeekerReleaseSpawn;

    public static void setHiderSpawn(BlockPos position)
    {
        hiderSpawn = position;
    }// end setHiderSpawn method

    public static void setSeekerSpawn(BlockPos position)
    {
        seekerSpawnCage = position;
    }// end setSeekerSpawn method

    private static BlockPos explorationSpawn;

    public static void setSeekerReleaseSpawn(BlockPos position)
    {
        SeekerReleaseSpawn = position;
    }// end setSeekerReleaseSpawn method

    public static BlockPos getHiderSpawn()
    {
        return hiderSpawn;
    }// end method

    public static BlockPos getSeekerSpawnCage()
    {
        return seekerSpawnCage;
    }// end getSeekerReleaseSpawn method

    public static BlockPos getSeekerReleaseSpawn()
    {
        return SeekerReleaseSpawn;
    }// end getSeekerReleaseSpawn method

    public static void setExplorationSpawn(BlockPos position)
    {
        explorationSpawn = position;
    }// end setExplorationSpawn method

    public static BlockPos getExplorationSpawn()
    {
        return explorationSpawn;
    }// end getExplorationSpawn method
}// end class

