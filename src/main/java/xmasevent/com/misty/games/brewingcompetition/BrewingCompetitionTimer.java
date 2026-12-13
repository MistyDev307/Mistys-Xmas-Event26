package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import xmasevent.com.misty.tournament.TournamentManager;

public class BrewingCompetitionTimer
{
    private static final int GAME_DURATION = 10 * 60 * 20;

    private static int ticksRemaining = 0;

    public static void start()
    {
        ticksRemaining = GAME_DURATION;
    }

    public static void tick(MinecraftServer server)
    {
        if (!BrewingCompetitionManager.isRunning() || ticksRemaining <= 0)
        {
            return;
        }

        ticksRemaining--;

        if (ticksRemaining % 1200 == 0)
        {
            int minutes = ticksRemaining / 1200;

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§6Brewing Competition: " + minutes + " minutes remaining!"),
                    false
            );
        }

        if (ticksRemaining == 0)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§c§lBREWING COMPETITION HAS ENDED!"),
                    false
            );

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§6§l===== FINAL LEADERBOARD ====="),
                    false
            );

            for (String team : new String[]{"red", "blue", "green", "purple", "yellow"})
            {
                server.getPlayerList().broadcastSystemMessage(
                        Component.literal("§e" + team.toUpperCase() + ": §a" +
                                BrewingTeamScoreManager.getScore(team) + " points"),
                        false
                );
            }

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§6§l============================"),
                    false
            );

            int highestScore = -1;
            java.util.List<String> winners = new java.util.ArrayList<>();

            for (String team : new String[]{"red", "blue", "green", "purple", "yellow"})
            {
                int score = BrewingTeamScoreManager.getScore(team);

                if (score > highestScore)
                {
                    highestScore = score;
                    winners.clear();
                    winners.add(team);
                }
                else if (score == highestScore)
                {
                    winners.add(team);
                }
            }

            if (winners.size() == 1)
            {
                server.getPlayerList().broadcastSystemMessage(
                        Component.literal("§6§l" + winners.get(0).toUpperCase() + " TEAM WINS BREWING COMPETITION!"),
                        false
                );
            }
            else
            {
                server.getPlayerList().broadcastSystemMessage(
                        Component.literal("§6§lIT'S A TIE BETWEEN: " + String.join(", ", winners).toUpperCase() + "!"),
                        false
                );
            }

            BrewingCompetitionManager.end();
            TournamentManager.finishCurrentGame(server);
        }
    }

    public static int getTicksRemaining()
    {
        return ticksRemaining;
    }

    public static void reset()
    {
        ticksRemaining = 0;
    }
}