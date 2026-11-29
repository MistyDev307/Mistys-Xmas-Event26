package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.core.BlockPos;

public class SnowballLocations
{
    private static BlockPos teamOneSpawn = new BlockPos(0, 64, 0);
    private static BlockPos teamTwoSpawn = new BlockPos(0, 64, 50);
    private static BlockPos spectatorSpawn = new BlockPos(0, 80, 25);
    private static BlockPos lobbySpawn = new BlockPos(0, 64, 0);

    public static BlockPos getTeamOneSpawn()
    {
        return teamOneSpawn;
    }// end getTeamOneSpawn method

    public static BlockPos getTeamTwoSpawn()
    {
        return teamTwoSpawn;
    }// end getTeamTwoSpawn

    public static BlockPos getSpectatorSpawn()
    {
        return spectatorSpawn;
    }// end getSpectatorSpawn method

    public static BlockPos getLobbySpawn()
    {
        return lobbySpawn;
    }// end getLobbySpawn method

    public static void setTeamOneSpawn(BlockPos pos)
    {
        teamOneSpawn = pos;
    }// end setTeamOneSpawn method

    public static void setTeamTwoSpawn(BlockPos pos)
    {
        teamTwoSpawn = pos;
    }// end setTeamTwoSpawn method

    public static void setSpectatorSpawn(BlockPos pos)
    {
        spectatorSpawn = pos;
    }// end setSpectatorSpawn

    public static void setLobbySpawn(BlockPos pos)
    {
        lobbySpawn = pos;
    }// end setLobbySpawn method
}// end class
