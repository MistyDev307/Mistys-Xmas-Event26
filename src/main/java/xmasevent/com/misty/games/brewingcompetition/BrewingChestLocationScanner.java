package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class BrewingChestLocationScanner
{
    public static void scan(MinecraftServer server)
    {
        ServerLevel level = server.overworld();

        Block[] chestBlocks =
                {
                        Blocks.CHEST,
                        Blocks.TRAPPED_CHEST,
                        Blocks.COPPER_CHEST.waxed().oxidized(),
                        Blocks.COPPER_CHEST.waxed().exposed()
                };

        for (int x = -296; x <= 74; x++)
        {
            for (int y = -59; y <= -38; y++)
            {
                for (int z = 2019; z <= 2098; z++)
                {
                    BlockPos pos = new BlockPos(x, y, z);
                    Block block = level.getBlockState(pos).getBlock();

                    for (Block chestBlock : chestBlocks)
                    {
                        if (block == chestBlock)
                        {
                            BrewingChestManager.registerChest(level, pos);
                            break;
                        }
                    }
                }
            }
        }
    }
}