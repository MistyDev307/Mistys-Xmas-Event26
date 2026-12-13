package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;

public class BrewingSubmissionManager
{
    private record SubmissionBarrel(ServerLevel level, BlockPos pos) {}

    private static final Map<String, SubmissionBarrel> BARRELS = new HashMap<>();
    private static int nextOrderCountdown = -1;

    public static void registerBarrel(ServerLevel level, BlockPos pos)
    {
        String team = getTeamFromPosition(pos);

        if (team == null) return;

        BARRELS.put(team, new SubmissionBarrel(level, pos.immutable()));
    }

    public static SubmissionBarrel getBarrel(String team)
    {
        return BARRELS.get(team.toLowerCase());
    }

    private static String getTeamFromPosition(BlockPos pos)
    {
        int x = pos.getX();

        if (x >= 25 && x <= 55) return "blue";
        if (x >= -50 && x <= -20) return "green";
        if (x >= -125 && x <= -95) return "purple";
        if (x >= -200 && x <= -165) return "red";
        if (x >= -275 && x <= -240) return "yellow";

        return null;
    }

    public static void reset()
    {
        BARRELS.clear();
        nextOrderCountdown = -1;
    }

    public static BlockPos getBarrelPosition(String team)
    {
        SubmissionBarrel barrel = BARRELS.get(team.toLowerCase());

        return barrel == null ? null : barrel.pos();
    }

    public static ServerLevel getBarrelLevel(String team)
    {
        SubmissionBarrel barrel = BARRELS.get(team.toLowerCase());

        return barrel == null ? null : barrel.level();
    }

    public static void tick(MinecraftServer server)
    {
        if (!BrewingCompetitionManager.isRunning()) return;

        BrewingOrder order = BrewingOrderManager.getCurrentOrder();

        if (order == null) return;

        for (String team : new String[]{"red", "blue", "green", "purple", "yellow"})
        {
            if (BrewingOrderSubmissionManager.hasSubmitted(team)) continue;

            ServerLevel level = getBarrelLevel(team);
            BlockPos pos = getBarrelPosition(team);

            if (level == null || pos == null) continue;

            if (!(level.getBlockEntity(pos) instanceof Container container)) continue;

            for (int slot = 0; slot < container.getContainerSize(); slot++)
            {
                ItemStack stack = container.getItem(slot);

                if (!BrewingPotionValidator.isCorrectPotion(stack, order)) continue;

                int position = BrewingOrderSubmissionManager.submitOrder(team);

                if (nextOrderCountdown == -1)
                {
                    nextOrderCountdown = 15 * 20;
                    server.getPlayerList().broadcastSystemMessage(
                            Component.literal("§eThe next order arrives in 15 seconds!"), false
                    );
                }
                BrewingTeamScoreManager.addPoints(team, position);

                container.removeItem(slot, stack.getCount());
                container.setChanged();

                server.getPlayerList().broadcastSystemMessage(
                        Component.literal(
                                "§6[Brewery] §e" + team.toUpperCase()
                                        + " §fcompleted order #" + BrewingOrderManager.getCurrentOrderNumber()
                                        + " in position §a" + position + "§f!"
                        ),
                        false
                );

                break;
            }
        }

        if (nextOrderCountdown > 0)
        {
            nextOrderCountdown--;

            if (nextOrderCountdown == 0)
            {
                server.getPlayerList().broadcastSystemMessage(
                        Component.literal("§6§l===== BREWING LEADERBOARD ====="), false
                );

                for (String team : new String[]{"red", "blue", "green", "purple", "yellow"})
                {
                    server.getPlayerList().broadcastSystemMessage(
                            Component.literal("§e" + team.toUpperCase() + ": §a" +
                                    BrewingTeamScoreManager.getScore(team) + " points"), false
                    );
                }

                server.getPlayerList().broadcastSystemMessage(
                        Component.literal("§6§l=============================="), false
                );

                BrewingOrderSubmissionManager.nextOrder();
                BrewingOrderManager.nextOrder(server);
                nextOrderCountdown = -1;
            }
        }
    }
}