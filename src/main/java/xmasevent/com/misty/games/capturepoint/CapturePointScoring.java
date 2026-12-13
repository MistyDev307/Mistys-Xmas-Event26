package xmasevent.com.misty.games.capturepoint;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.tournament.TournamentLeaderboard;

import java.util.HashMap;
import java.util.Map;

public class CapturePointScoring
{
    private static final Map<String, Integer> MATCH_WINS = new HashMap<>();
    private static final Map<String, Integer> MATCH_LOSSES = new HashMap<>();
    private static final Map<String, Integer> MATCH_DRAWS = new HashMap<>();
    private static final Map<String, Integer> ELIMINATIONS = new HashMap<>();

    private static MinecraftServer server;

    public static void initialize(MinecraftServer minecraftServer)
    {
        reset();

        server = minecraftServer;

        String[] teams = {"red", "blue", "green", "purple", "yellow"};

        for (String team : teams)
        {
            MATCH_WINS.put(team, 0);
            MATCH_LOSSES.put(team, 0);
            MATCH_DRAWS.put(team, 0);
            ELIMINATIONS.put(team, 0);
        }
    }

    public static void recordWin(String winner, String loser)
    {
        MATCH_WINS.merge(winner.toLowerCase(), 1, Integer::sum);
        MATCH_LOSSES.merge(loser.toLowerCase(), 1, Integer::sum);
    }

    public static void recordDraw(String teamOne, String teamTwo)
    {
        MATCH_DRAWS.merge(teamOne.toLowerCase(), 1, Integer::sum);
        MATCH_DRAWS.merge(teamTwo.toLowerCase(), 1, Integer::sum);
    }

    public static void recordElimination(
            MinecraftServer server,
            ServerPlayer killer)
    {
        if (killer == null || server == null)
            return;

        var team = server.getScoreboard()
                .getPlayersTeam(killer.getScoreboardName());

        if (team == null)
            return;

        String teamName = team.getName().toLowerCase();

        ELIMINATIONS.merge(teamName, 1, Integer::sum);

        // Award 5 individual points to the killer.
        TournamentLeaderboard.awardIndividualPoints(
                server,
                killer.getScoreboardName(),
                5
        );
    }

    public static void awardTournamentPoints(MinecraftServer server, String team, int points)
    {
        if (server == null || team == null)
        {
            return;
        }

        TournamentLeaderboard.awardPoints(server, team.toLowerCase(), points);
    }

    public static int getWins(String team)
    {
        return MATCH_WINS.getOrDefault(team.toLowerCase(), 0);
    }

    public static int getLosses(String team)
    {
        return MATCH_LOSSES.getOrDefault(team.toLowerCase(), 0);
    }

    public static int getDraws(String team)
    {
        return MATCH_DRAWS.getOrDefault(team.toLowerCase(), 0);
    }

    public static int getEliminations(String team)
    {
        return ELIMINATIONS.getOrDefault(team.toLowerCase(), 0);
    }

    public static void reset()
    {
        MATCH_WINS.clear();
        MATCH_LOSSES.clear();
        MATCH_DRAWS.clear();
        ELIMINATIONS.clear();
        server = null;
    }
}