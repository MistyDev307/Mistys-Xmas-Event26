package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.core.BlockPos;

public class SnowballLocations
{
    private static BlockPos teamOneSpawn;
    private static BlockPos teamTwoSpawn;
    private static BlockPos spectatorSpawn;

    public static void setTeamOneSpawn(BlockPos position)
    {
        teamOneSpawn = position;
    }// end setTeamOneSpawn method

    public static BlockPos getTeamOneSpawn()
    {
        return teamOneSpawn;
    }// end getTeamOneSpawn method

    public static void setTeamTwoSpawn(BlockPos position)
    {
        teamTwoSpawn = position;
    }// end setTeamTwoSpawn method

    public static BlockPos getTeamTwoSpawn()
    {
        return teamTwoSpawn;
    }// end getTeamTwoSpawn method

    public static void setSpectatorSpawn(BlockPos position)
    {
        spectatorSpawn = position;
    }// end setSpectatorSpawn method

    public static BlockPos getSpectatorSpawn()
    {
        return spectatorSpawn;
    }// end getSpectatorSpawn method
}// end class
