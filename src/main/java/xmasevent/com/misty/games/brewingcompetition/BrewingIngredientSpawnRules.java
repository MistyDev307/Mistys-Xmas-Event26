package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class BrewingIngredientSpawnRules
{
    public record SpawnRule(Block spawnBlock, Item ingredient)
    {
    }

    private static final List<SpawnRule> RULES = List.of(

            // NATURE AREA
            new SpawnRule(Blocks.SAND, Items.SUGAR_CANE),
            new SpawnRule(Blocks.SMOOTH_SANDSTONE, Items.RABBIT_FOOT),
            new SpawnRule(Blocks.GRASS_BLOCK, Items.GLISTERING_MELON_SLICE),
            new SpawnRule(Blocks.HORN_CORAL_BLOCK, Items.PUFFERFISH),
            new SpawnRule(Blocks.FARMLAND, Items.GOLDEN_CARROT),
            new SpawnRule(Blocks.SAND, Items.TURTLE_HELMET),
            new SpawnRule(Blocks.PRISMARINE, Items.PHANTOM_MEMBRANE),
            new SpawnRule(Blocks.GRASS_BLOCK, Items.BROWN_MUSHROOM),

            // CAVE SECTION
            new SpawnRule(Blocks.COPPER_BLOCK.waxed().unaffected(), Items.BREEZE_ROD),
            new SpawnRule(Blocks.STONE_BRICKS, Items.STONE),
            new SpawnRule(Blocks.MOSSY_COBBLESTONE, Items.COBWEB),
            new SpawnRule(Blocks.SLIME_BLOCK, Items.SLIME_BALL),

            // SPRUCE PLANK AREA
            new SpawnRule(Blocks.SPRUCE_PLANKS, Items.REDSTONE),
            new SpawnRule(Blocks.SPRUCE_PLANKS, Items.GUNPOWDER),
            new SpawnRule(Blocks.SPRUCE_PLANKS, Items.GLOWSTONE_DUST)
    );

    public static List<SpawnRule> getRules()
    {
        return RULES;
    }
}