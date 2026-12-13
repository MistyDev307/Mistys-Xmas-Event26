package xmasevent.com.misty.games.survivalgames;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashSet;
import java.util.Set;

public class SurvivalGamesChestHandler
{
    private static boolean lootGenerationEnabled = false;

    private static final Set<BlockPos> GENERATED_CHESTS = new HashSet<>();

    private static final ResourceKey<LootTable> NORMAL_LOOT =
            ResourceKey.create(
                    Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath(
                            "xmasmisty",
                            "chests/survival_games_normal"
                    )
            );

    private static final ResourceKey<LootTable> TRAPPED_LOOT =
            ResourceKey.create(
                    Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath(
                            "xmasmisty",
                            "chests/survival_games_trapped"
                    )
            );

    public static void register()
    {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
        {
            if (world.isClientSide() || !lootGenerationEnabled)
                return InteractionResult.PASS;

            BlockPos pos = hitResult.getBlockPos().immutable();

            var block = world.getBlockState(pos).getBlock();

            if (block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST)
                return InteractionResult.PASS;

            if (GENERATED_CHESTS.contains(pos))
                return InteractionResult.PASS;

            if (world.getBlockEntity(pos) instanceof ChestBlockEntity chest)
            {
                if (chest.getLootTable() == null)
                {
                    ResourceKey<LootTable> lootTable =
                            block == Blocks.TRAPPED_CHEST
                                    ? TRAPPED_LOOT
                                    : NORMAL_LOOT;

                    chest.setLootTable(
                            lootTable,
                            world.getRandom().nextLong()
                    );

                    GENERATED_CHESTS.add(pos);
                }
            }

            return InteractionResult.PASS;
        });
    }

    public static void enableLootGeneration()
    {
        lootGenerationEnabled = true;
    }

    public static void disableLootGeneration()
    {
        lootGenerationEnabled = false;
    }

    public static void reset()
    {
        lootGenerationEnabled = false;
        GENERATED_CHESTS.clear();
    }
}