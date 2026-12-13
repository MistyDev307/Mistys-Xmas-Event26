package xmasevent.com.misty.games.blockparty;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BlockPartyFloorManager
{
    private static final Random RANDOM = new Random();

    private static final List<Block> WOOL_COLOURS = List.of(
            Blocks.WOOL.white(),
            Blocks.WOOL.orange(),
            Blocks.WOOL.magenta(),
            Blocks.WOOL.lightBlue(),
            Blocks.WOOL.yellow(),
            Blocks.WOOL.lime(),
            Blocks.WOOL.pink(),
            Blocks.WOOL.gray(),
            Blocks.WOOL.lightGray(),
            Blocks.WOOL.cyan(),
            Blocks.WOOL.purple(),
            Blocks.WOOL.blue(),
            Blocks.WOOL.brown(),
            Blocks.WOOL.green(),
            Blocks.WOOL.red(),
            Blocks.WOOL.black()
    );

    public static void generateFloor(MinecraftServer server)
    {
        ServerLevel level = server.overworld();

        List<BlockPos> positions = new ArrayList<>();

        for (int x = BlockPartyArenaConfig.MIN_X;
             x <= BlockPartyArenaConfig.MAX_X; x++)
        {
            for (int z = BlockPartyArenaConfig.MIN_Z;
                 z <= BlockPartyArenaConfig.MAX_Z; z++)
            {
                positions.add(new BlockPos(
                        x,
                        BlockPartyArenaConfig.FLOOR_Y,
                        z
                ));
            }
        }

        for (BlockPos pos : positions)
        {
            Block colour = WOOL_COLOURS.get(
                    RANDOM.nextInt(WOOL_COLOURS.size())
            );

            level.setBlockAndUpdate(
                    pos,
                    colour.defaultBlockState()
            );
        }
    }

    public static void removeOtherColours(
            MinecraftServer server,
            Block selectedColour)
    {
        ServerLevel level = server.overworld();

        for (int x = BlockPartyArenaConfig.MIN_X;
             x <= BlockPartyArenaConfig.MAX_X; x++)
        {
            for (int z = BlockPartyArenaConfig.MIN_Z;
                 z <= BlockPartyArenaConfig.MAX_Z; z++)
            {
                BlockPos pos = new BlockPos(
                        x,
                        BlockPartyArenaConfig.FLOOR_Y,
                        z
                );

                BlockState state = level.getBlockState(pos);

                if (state.is(Blocks.WOOL.white())
                        || state.is(Blocks.WOOL.orange())
                        || state.is(Blocks.WOOL.magenta())
                        || state.is(Blocks.WOOL.lightBlue())
                        || state.is(Blocks.WOOL.yellow())
                        || state.is(Blocks.WOOL.lime())
                        || state.is(Blocks.WOOL.pink())
                        || state.is(Blocks.WOOL.gray())
                        || state.is(Blocks.WOOL.lightGray())
                        || state.is(Blocks.WOOL.cyan())
                        || state.is(Blocks.WOOL.purple())
                        || state.is(Blocks.WOOL.blue())
                        || state.is(Blocks.WOOL.brown())
                        || state.is(Blocks.WOOL.green())
                        || state.is(Blocks.WOOL.red())
                        || state.is(Blocks.WOOL.black()))
                {
                    if (!state.is(selectedColour))
                    {
                        level.setBlockAndUpdate(
                                pos,
                                Blocks.AIR.defaultBlockState()
                        );
                    }
                }
            }
        }
    }

    public static Block getRandomColour()
    {
        return WOOL_COLOURS.get(
                RANDOM.nextInt(WOOL_COLOURS.size())
        );
    }

    public static void regenerateFloor(MinecraftServer server)
    {
        generateFloor(server);
    }
}