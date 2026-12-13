package xmasevent.com.misty.games.survivalgames;


import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import xmasevent.com.misty.tournament.teams.TeamManager;

public class SurvivalGamesBarrierManager
{
    private static final int BOTTOM_Y = 213;
    private static final int TOP_Y = 214;

    private static final int RADIUS = 2;

    public static void removeAllBarriers(MinecraftServer server)
    {
        var world = server.overworld();

        for (String teamName : TeamManager.TEAMS.keySet())
        {
            BlockPos spawn = SurvivalGamesLocations.getSpawn(teamName);

            if (spawn == null)
                continue;

            removeTeamBarriers(world, spawn);
        }

        server.getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal(
                        "§aAll Survival Games spawn barriers have been removed!"
                ),
                false
        );
    }


    private static void removeTeamBarriers(
            net.minecraft.server.level.ServerLevel world,
            BlockPos spawn)
    {
        for (int x = -3; x <= 3; x++)
        {
            for (int y = 210; y <= 214; y++)
            {
                for (int z = -3; z <= 3; z++)
                {
                    BlockPos pos = spawn.offset(x, y - spawn.getY(), z);

                    if (world.getBlockState(pos).is(Blocks.BARRIER))
                    {
                        world.setBlock(
                                pos,
                                Blocks.AIR.defaultBlockState(),
                                3
                        );
                    }
                }
            }
        }
    }

    private static void removeBarrier(
            net.minecraft.server.level.ServerLevel world,
            int x,
            int y,
            int z)
    {
        BlockPos pos = new BlockPos(x, y, z);

        // Only remove actual barrier blocks.
        if (world.getBlockState(pos).is(Blocks.BARRIER))
        {
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
}