package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.server.MinecraftServer;
import java.util.ArrayList;
import java.util.List;

public class BrewingChestManager
{
    public static void populateChest(ServerLevel level, BlockPos pos)
    {
        var state = level.getBlockState(pos);
        Block chestBlock = state.getBlock();

        BrewingChestLootRules.ChestLootRule matchingRule = null;

        for (BrewingChestLootRules.ChestLootRule rule : BrewingChestLootRules.getRules())
        {
            if (rule.chestBlock() == chestBlock)
            {
                matchingRule = rule;
                break;
            }
        }

        if (matchingRule == null)
        {
            return;
        }

        if (!(level.getBlockEntity(pos) instanceof Container container))
        {
            return;
        }

        container.clearContent();

        int amount = ThreadLocalRandom.current().nextInt(
                matchingRule.minimumAmount(),
                matchingRule.maximumAmount() + 1
        );

        container.setItem(
                0,
                new ItemStack(matchingRule.ingredient(), amount)
        );

        container.setChanged();
    }

    public static void tick(MinecraftServer server)
    {
        if (!BrewingCompetitionManager.isRunning())
        {
            return;
        }

        tickCounter++;

        // Regenerate every 30 seconds.
        if (tickCounter < 600)
        {
            return;
        }

        tickCounter = 0;

        for (ChestPosition chest : CHESTS)
        {
            populateChest(chest.level(), chest.pos());
        }
    }

    public static void reset()
    {
        CHESTS.clear();
        tickCounter = 0;
    }

    private record ChestPosition(ServerLevel level, BlockPos pos) {}

    private static final List<ChestPosition> CHESTS = new ArrayList<>();
    private static int tickCounter = 0;

    public static void registerChest(ServerLevel level, BlockPos pos)
    {
        ChestPosition chest = new ChestPosition(level, pos.immutable());

        if (!CHESTS.contains(chest))
        {
            CHESTS.add(chest);
            populateChest(level, pos);
        }
    }
}