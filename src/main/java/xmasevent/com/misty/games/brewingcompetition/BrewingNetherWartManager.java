package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class BrewingNetherWartManager
{
    private record WartPosition(ServerLevel level, BlockPos pos)
    {
    }

    private static final List<WartPosition> POSITIONS = new ArrayList<>();

    private static int tickCounter = 0;

    public static void registerPosition(ServerLevel level, BlockPos soulSandPos)
    {
        WartPosition position = new WartPosition(level, soulSandPos.immutable());

        if (!POSITIONS.contains(position))
        {
            POSITIONS.add(position);
        }
    }

    public static void tick(MinecraftServer server)
    {
        if (!BrewingCompetitionManager.isRunning())
        {
            return;
        }

        tickCounter++;

        // Check every 20 seconds.
        if (tickCounter < 400)
        {
            return;
        }

        tickCounter = 0;

        for (WartPosition position : POSITIONS)
        {
            ServerLevel level = position.level();
            BlockPos soulSandPos = position.pos();
            BlockPos wartPos = soulSandPos.above();

            if (!level.getBlockState(soulSandPos).is(Blocks.SOUL_SAND))
            {
                continue;
            }

            if (!level.getBlockState(wartPos).isAir())
            {
                continue;
            }

            level.setBlock(
                    wartPos,
                    Blocks.NETHER_WART.defaultBlockState(),
                    3
            );
        }
    }

    public static void reset()
    {
        POSITIONS.clear();
        tickCounter = 0;
    }
}