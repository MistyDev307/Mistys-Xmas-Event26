package xmasevent.com.misty.tournament;

import net.minecraft.core.BlockPos;

public class TournamentLocations
{
    private static final BlockPos LOBBY_SPAWN = new BlockPos(0, -60, 0);

    public static BlockPos getLobbySpawn()
    {
        return LOBBY_SPAWN;
    }// end getLobbspawn method
}// end class
