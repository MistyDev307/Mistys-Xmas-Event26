package xmasevent.com.misty.games.brewingcompetition;

import java.util.ArrayList;
import java.util.List;

public class BrewingOrderSubmissionManager
{
    private static final List<String> SUBMITTED_TEAMS = new ArrayList<>();

    public static int submitOrder(String team)
    {
        team = team.toLowerCase();

        if (SUBMITTED_TEAMS.contains(team))
        {
            return 0;
        }

        SUBMITTED_TEAMS.add(team);

        return SUBMITTED_TEAMS.size();
    }

    public static boolean hasSubmitted(String team)
    {
        return SUBMITTED_TEAMS.contains(team.toLowerCase());
    }

    public static List<String> getSubmissionOrder()
    {
        return List.copyOf(SUBMITTED_TEAMS);
    }

    public static boolean haveAllTeamsSubmitted()
    {
        return SUBMITTED_TEAMS.size() >= 5;
    }

    public static void nextOrder()
    {
        SUBMITTED_TEAMS.clear();
    }

    public static void reset()
    {
        SUBMITTED_TEAMS.clear();
    }


}