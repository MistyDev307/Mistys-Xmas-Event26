package xmasevent.com.misty.games.survivalgames;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SurvivalGamesLootManager
{
    private record LootEntry(Item item,int minCount,int maxCount,int weight) {}
    private static final List<LootEntry> NORMAL_LOOT = List.of(
            new LootEntry(Items.BREAD, 1, 3, 35),
            new LootEntry(Items.COOKED_BEEF, 1, 2, 20),
            new LootEntry(Items.WOODEN_SWORD, 1, 1, 15),
            new LootEntry(Items.STONE_SWORD, 1, 1, 8),
            new LootEntry(Items.LEATHER_CHESTPLATE, 1, 1, 10),
            new LootEntry(Items.ARROW, 4, 8, 12));

    private static final List<LootEntry> TRAPPED_LOOT = List.of(
            new LootEntry(Items.COOKED_BEEF, 2, 4, 15),
            new LootEntry(Items.IRON_SWORD, 1, 1, 20),
            new LootEntry(Items.BOW, 1, 1, 15),
            new LootEntry(Items.ARROW, 8, 16, 15),
            new LootEntry(Items.IRON_CHESTPLATE, 1, 1, 15),
            new LootEntry(Items.IRON_LEGGINGS, 1, 1, 10),
            new LootEntry(Items.GOLDEN_APPLE, 1, 2, 10));

    public static List<ItemStack> generateLoot(boolean trapped)
    {
        List<LootEntry> lootPool = trapped ? TRAPPED_LOOT : NORMAL_LOOT;

        int minRolls = trapped ? 4 : 3;
        int maxRolls = trapped ? 7 : 6;

        int rolls = ThreadLocalRandom.current().nextInt(minRolls,maxRolls + 1);
        List<ItemStack> generatedLoot = new ArrayList<>();

        for (int i = 0; i < rolls; i++)
        {
            LootEntry entry = chooseWeighted(lootPool);

            int count = ThreadLocalRandom.current().nextInt(entry.minCount(),entry.maxCount() + 1);

            generatedLoot.add(new ItemStack(entry.item(), count));
        }// end for

        return generatedLoot;
    }// end generateLootMethod

    private static LootEntry chooseWeighted(List<LootEntry> lootPool)
    {
        int totalWeight = 0;

        for (LootEntry entry : lootPool)
        {
            totalWeight += entry.weight();
        }// end for

        int randomWeight = ThreadLocalRandom.current().nextInt(totalWeight);

        for (LootEntry entry : lootPool)
        {
            randomWeight -= entry.weight();

            if (randomWeight < 0)
            {
                return entry;
            }// end if
        }// end for

        return lootPool.getLast();

    }// end chooseWeighted method
}// end class
