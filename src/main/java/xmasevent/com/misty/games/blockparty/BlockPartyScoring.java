package xmasevent.com.misty.games.blockparty;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.tournament.TournamentLeaderboard;

import java.util.List;

public class BlockPartyScoring
{
    private static final List<String> TEAMS = List.of(
            "red", "blue", "green", "purple", "yellow"
    );

    public static void awardRoundPoints(MinecraftServer server)
    {
        int highestSurvivors = 0;


        // Award 5 individual points to every surviving player.
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!BlockPartyPlayerManager.isParticipant(player))
                continue;

            if (BlockPartyEliminationManager.isEliminated(player))
                continue;

            TournamentLeaderboard.awardIndividualPoints(
                    server,
                    player.getScoreboardName(),
                    5
            );
        }

        // Find the highest number of survivors on any team.
        for (String team : TEAMS)
        {
            int survivors = BlockPartyEliminationManager.getSurvivorCount(
                    team,
                    server
            );

            highestSurvivors = Math.max(highestSurvivors, survivors);
        }

        // Award 5 bonus points to the team(s) with the most survivors.
        if (highestSurvivors == 0)
            return;

        for (String team : TEAMS)
        {
            int survivors = BlockPartyEliminationManager.getSurvivorCount(
                    team,
                    server
            );

            if (survivors == highestSurvivors)
            {
                TournamentLeaderboard.awardPoints(
                        server,
                        team,
                        5
                );
            }
        }
    }

    public static void awardSurvivalTimePoint(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!BlockPartyPlayerManager.isParticipant(player))
                continue;

            if (BlockPartyEliminationManager.isEliminated(player))
                continue;

            TournamentLeaderboard.awardIndividualPoints(
                    server,
                    player.getScoreboardName(),
                    1
            );
        }
    }
}