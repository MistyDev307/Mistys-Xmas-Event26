package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BrewingIngredientSpawnManager
{
    private record SpawnPosition(ServerLevel level, BlockPos pos)
    {
    }

    private static final int MAX_ITEMS_PER_TEAM = 40;
    private static final int MAX_ITEMS_PER_POSITION = 3;

    private static final List<SpawnPosition> SPAWN_POSITIONS = new ArrayList<>();

    private static int tickCounter = 0;

    public static void registerPosition(ServerLevel level, BlockPos pos)
    {
        SpawnPosition position = new SpawnPosition(level, pos.immutable());

        if (!SPAWN_POSITIONS.contains(position))
        {
            SPAWN_POSITIONS.add(position);
        }
    }

    public static void tick(MinecraftServer server)
    {
        if (!BrewingCompetitionManager.isRunning())
        {
            return;
        }

        tickCounter++;

        // Run every 30 seconds.
        if (tickCounter < 600)
        {
            return;
        }

        tickCounter = 0;

        for (SpawnPosition position : SPAWN_POSITIONS)
        {
            String team = null;
            int x = position.pos().getX();

            if (x >= 25 && x <= 55) team = "blue";
            else if (x >= -50 && x <= -20) team = "green";
            else if (x >= -125 && x <= -95) team = "purple";
            else if (x >= -200 && x <= -165) team = "red";
            else if (x >= -275 && x <= -240) team = "yellow";

            if (team == null || countTeamItems(team) >= MAX_ITEMS_PER_TEAM)
            {
                continue;
            }

            ServerLevel level = position.level();
            BlockPos pos = position.pos();

            Block block = level.getBlockState(pos).getBlock();

            List<BrewingIngredientSpawnRules.SpawnRule> matchingRules =
                    BrewingIngredientSpawnRules.getRules().stream()
                            .filter(rule -> rule.spawnBlock() == block)
                            .toList();

            if (matchingRules.isEmpty())
            {
                continue;
            }

            AABB searchArea = new AABB(
                    pos.getX(),
                    pos.getY() + 1,
                    pos.getZ(),
                    pos.getX() + 1,
                    pos.getY() + 2,
                    pos.getZ() + 1
            ).inflate(0.2, 0.1, 0.2);

            int existingItems =
                    level.getEntitiesOfClass(ItemEntity.class, searchArea).size();

            if (existingItems >= MAX_ITEMS_PER_POSITION)
            {
                continue;
            }

            int amountToSpawn = ThreadLocalRandom.current().nextInt(2, 4);

            for (int i = 0; i < amountToSpawn; i++)
            {
                if (countTeamItems(team) >= MAX_ITEMS_PER_TEAM)
                {
                    break;
                }

                int currentItems =
                        level.getEntitiesOfClass(ItemEntity.class, searchArea).size();

                if (currentItems >= MAX_ITEMS_PER_POSITION)
                {
                    break;
                }

                BrewingIngredientSpawnRules.SpawnRule selectedRule =
                        matchingRules.get(
                                ThreadLocalRandom.current().nextInt(matchingRules.size())
                        );

                ItemEntity itemEntity = new ItemEntity(
                        level,
                        pos.getX() + 0.5,
                        pos.getY() + 1.1,
                        pos.getZ() + 0.5,
                        new ItemStack(selectedRule.ingredient(), 1)
                );

                level.addFreshEntity(itemEntity);
            }
        }
    }

    public static void reset()
    {
        SPAWN_POSITIONS.clear();
        tickCounter = 0;
    }

    private static int countTeamItems(String team)
    {
        int count = 0;

        for (SpawnPosition position : SPAWN_POSITIONS)
        {
            int x = position.pos().getX();

            String positionTeam = null;

            if (x >= 25 && x <= 55) positionTeam = "blue";
            else if (x >= -50 && x <= -20) positionTeam = "green";
            else if (x >= -125 && x <= -95) positionTeam = "purple";
            else if (x >= -200 && x <= -165) positionTeam = "red";
            else if (x >= -275 && x <= -240) positionTeam = "yellow";

            if (!team.equals(positionTeam))
            {
                continue;
            }

            BlockPos pos = position.pos();

            AABB area = new AABB(
                    pos.getX(),
                    pos.getY() + 1,
                    pos.getZ(),
                    pos.getX() + 1,
                    pos.getY() + 2,
                    pos.getZ() + 1
            ).inflate(0.2, 0.1, 0.2);

            count += position.level()
                    .getEntitiesOfClass(ItemEntity.class, area)
                    .size();
        }

        return count;
    }
}