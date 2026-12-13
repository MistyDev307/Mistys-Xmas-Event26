package xmasevent.com.misty.games.brewingcompetition;

import java.util.HashMap;
import java.util.Map;

public class BrewingTeamScoreManager
{
    private static final Map<String, Integer> SCORES = new HashMap<>();

    public static void addPoints(String team, int position)
    {
        int points = switch (position)
        {
            case 1 -> 5;
            case 2 -> 4;
            case 3 -> 3;
            case 4 -> 2;
            case 5 -> 1;
            default -> 0;
        };

        SCORES.merge(team.toLowerCase(), points, Integer::sum);
    }

    public static int getScore(String team)
    {
        return SCORES.getOrDefault(team.toLowerCase(), 0);
    }

    public static void reset()
    {
        SCORES.clear();
    }
}