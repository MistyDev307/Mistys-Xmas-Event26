package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BrewingSectionSelectionTimer
{
    private static final int SELECTION_TIME = 30 * 20;

    private static int ticksRemaining = 0;
    private static boolean running = false;

    public static void start(MinecraftServer server)
    {
        ticksRemaining = SELECTION_TIME;
        running = true;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (BrewingTeamManager.getTeam(player) != null)
            {
                BrewingSectionChatManager.sendSelectionMessage(player);
            }
        }
    }

    public static void tick(MinecraftServer server)
    {
        if (!running)
        {
            return;
        }

        ticksRemaining--;

        if (ticksRemaining <= 0)
        {
            finish(server);
        }
    }

    private static void finish(MinecraftServer server)
    {
        running = false;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            String team = BrewingTeamManager.getTeam(player);

            if (team == null ||
                    BrewingSectionSelectionManager.hasPlayerSelected(player.getUUID()))
            {
                continue;
            }

            List<BrewingSection> available =
                    BrewingSectionSelectionManager.getUnclaimedSections(team);

            if (available.isEmpty())
            {
                player.sendSystemMessage(
                        Component.literal("No sections were available for automatic assignment!")
                );
                continue;
            }

            BrewingSection selected = available.get(
                    ThreadLocalRandom.current().nextInt(available.size())
            );

            if (BrewingSectionSelectionManager.selectSection(
                    team, player.getUUID(), selected))
            {
                BrewingSectionTeleportManager.teleportToSection(
                        player, team, selected
                );

                player.sendSystemMessage(
                        Component.literal(
                                "You were automatically assigned to: "
                                        + selected.getDisplayName()
                        )
                );
            }
        }

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("Section selection is complete!"),
                false
        );

        // Start the actual brewing competition
        BrewingOrderManager.nextOrder(server);
        BrewingCompetitionTimer.start();
    }

    public static void reset()
    {
        ticksRemaining = 0;
        running = false;
    }
}