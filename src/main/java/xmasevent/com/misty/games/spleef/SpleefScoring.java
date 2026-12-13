package xmasevent.com.misty.games.spleef;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.tournament.TournamentLeaderboard;

public class SpleefScoring
{
    // Award 7 points to the killer's team.
    // Award 7 individual points to the killer.
    public static void awardKill(MinecraftServer server, ServerPlayer killer)
    {
        TournamentLeaderboard.awardIndividualPoints(
                server,
                killer.getScoreboardName(),
                7
        );
    }

    // Award 2 individual points to every player who is still alive.
    public static void awardSurvivalPoints(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!SpleefPlayerManager.isParticipant(player))
                continue;

            if (SpleefEliminationManager.isEliminated(player))
                continue;

            TournamentLeaderboard.awardIndividualPoints(
                    server,
                    player.getScoreboardName(),
                    2
            );
        }
    }

    public static void awardTeamPlacement(
            MinecraftServer server,
            String teamName,
            int points)
    {
        TournamentLeaderboard.awardPoints(
                server,
                teamName,
                points
        );
    }
}