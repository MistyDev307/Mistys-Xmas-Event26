package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

public class BrewingIngredientLocationScanner
{
    public static void scan(MinecraftServer server)
    {
        ServerLevel level = server.overworld();

        int minX = -296;
        int maxX = 74;
        int minY = -59;
        int maxY = -38;
        int minZ = 2019;
        int maxZ = 2098;

        for (int x = minX; x <= maxX; x++)
        {
            for (int y = minY; y <= maxY; y++)
            {
                for (int z = minZ; z <= maxZ; z++)
                {
                    BlockPos pos = new BlockPos(x, y, z);

                    Block block = level.getBlockState(pos).getBlock();

                    boolean matches = BrewingIngredientSpawnRules.getRules()
                            .stream()
                            .anyMatch(rule -> rule.spawnBlock() == block);

                    if (matches)
                    {
                        BrewingIngredientSpawnManager.registerPosition(level, pos);
                    }
                }
            }
        }
    }
}