package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public class BrewingStationLocationScanner
{
    public static void scan(MinecraftServer server)
    {
        ServerLevel level = server.overworld();

        for (int x = -296; x <= 74; x++)
        {
            for (int y = -59; y <= -38; y++)
            {
                for (int z = 2019; z <= 2098; z++)
                {
                    BlockPos pos = new BlockPos(x, y, z);

                    if (level.getBlockState(pos).is(Blocks.BREWING_STAND))
                    {
                        String team = getTeamFromPosition(pos);

                        if (team != null)
                        {
                            BrewingCompetitionLocations.registerBrewingStation(team, pos);
                        }
                    }

                    if (level.getBlockState(pos).is(Blocks.BARREL))
                    {
                        BrewingSubmissionManager.registerBarrel(level, pos);
                    }
                }
            }
        }
    }

    private static String getTeamFromPosition(BlockPos pos)
    {
        int x = pos.getX();

        if (x >= 25 && x <= 55) return "blue";
        if (x >= -50 && x <= -20) return "green";
        if (x >= -125 && x <= -95) return "purple";
        if (x >= -200 && x <= -165) return "red";
        if (x >= -275 && x <= -240) return "yellow";

        return null;
    }
}