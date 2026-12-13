package xmasevent.com.misty.games.spleef;

import net.minecraft.server.MinecraftServer;

import java.util.HashSet;
import java.util.Set;

public class SpleefPlacementManager
{
    private static final Set<String> ELIMINATED_TEAMS = new HashSet<>();

    public static void startRound()
    {
        ELIMINATED_TEAMS.clear();
    }

    public static void eliminateTeams(
            MinecraftServer server,
            Set<String> teamNames)
    {
        Set<String> newlyEliminated = new HashSet<>();

        for (String teamName : teamNames)
        {
            if (ELIMINATED_TEAMS.add(teamName))
                newlyEliminated.add(teamName);
        }

        if (newlyEliminated.isEmpty())
            return;

        // All teams eliminated together receive the same placement.
        int placement = 5 - (ELIMINATED_TEAMS.size()
                - newlyEliminated.size());

        for (String teamName : newlyEliminated)
        {
            awardPlacement(server, teamName, placement);
        }
    }

    public static void awardWinner(
            MinecraftServer server,
            String teamName)
    {
        if (ELIMINATED_TEAMS.contains(teamName))
            return;

        ELIMINATED_TEAMS.add(teamName);
        awardPlacement(server, teamName, 1);
    }

    private static void awardPlacement(
            MinecraftServer server,
            String teamName,
            int placement)
    {
        int points = switch (placement)
        {
            case 1 -> 50;
            case 2 -> 30;
            case 3 -> 15;
            case 4 -> 5;
            default -> 0;
        };

        if (points > 0)
        {
            SpleefScoring.awardTeamPlacement(
                    server,
                    teamName,
                    points
            );
        }
    }
}