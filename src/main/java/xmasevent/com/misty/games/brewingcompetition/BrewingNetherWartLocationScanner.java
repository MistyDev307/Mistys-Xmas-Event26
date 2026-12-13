package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public class BrewingNetherWartLocationScanner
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

                    if (level.getBlockState(pos).is(Blocks.SOUL_SAND))
                    {
                        BrewingNetherWartManager.registerPosition(level, pos);
                    }
                }
            }
        }
    }
}