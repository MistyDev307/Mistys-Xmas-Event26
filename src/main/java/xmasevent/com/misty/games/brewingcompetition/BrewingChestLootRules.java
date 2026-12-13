package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class BrewingChestLootRules
{
    public record ChestLootRule(
            Block chestBlock,
            Item ingredient,
            int minimumAmount,
            int maximumAmount
    )
    {
    }

    private static final List<ChestLootRule> RULES = List.of(

            // COPPER CHEST - BLAZE RODS
            new ChestLootRule(
                    Blocks.COPPER_CHEST.waxed().oxidized(),
                    Items.BLAZE_ROD,
                    1, 3
            ),

            // WAXED EXPOSED COPPER CHEST - SPIDER EYES
            new ChestLootRule(
                    Blocks.COPPER_CHEST.waxed().exposed(),
                    Items.SPIDER_EYE,
                    1, 3
            ),

            // NORMAL CHEST - GHAST TEARS
            new ChestLootRule(
                    Blocks.CHEST,
                    Items.GHAST_TEAR,
                    1, 2
            ),

            // TRAPPED CHEST - MAGMA CREAM
            new ChestLootRule(
                    Blocks.TRAPPED_CHEST,
                    Items.MAGMA_CREAM,
                    1, 3
            )
    );

    public static List<ChestLootRule> getRules()
    {
        return RULES;
    }
}