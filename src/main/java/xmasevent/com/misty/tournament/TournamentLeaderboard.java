package xmasevent.com.misty.tournament;

import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.*;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import xmasevent.com.misty.tournament.teams.TeamManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class TournamentLeaderboard
{
    public static void createLeaderBoard(MinecraftServer server)
    {
        ServerScoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective("tournament");

        if (objective == null)
        {
            objective = scoreboard.addObjective("tournament",ObjectiveCriteria.DUMMY,Component.literal("Christmas Games"),ObjectiveCriteria.RenderType.INTEGER,false,null);
        }// end if

        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR,objective);
        TeamManager.registerTeams(server);

        for (String  teamName : TeamManager.TEAMS.keySet())
        {
            initialiseTeamScore(scoreboard,objective,teamName);
        }// end for
    }// end createLeaderBoard method

    private static void initialiseTeamScore(ServerScoreboard scoreboard,Objective objective,String teamName)
    {
        ScoreAccess score = scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(teamName), objective);
        score.set(0);
    }// end initialiseTeamScore

    public static void addPoints(Scoreboard scoreboard, Objective objective, String teamName, int points)
    {
        ScoreAccess score = scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(teamName), objective);
        score.add(points);
    }// end addPoints

    public static void awardPoints(MinecraftServer server, String teamName, int points)
    {
        ServerScoreboard scoreboard = server.getScoreboard();

        Objective objective = scoreboard.getObjective("tournament");

        if (objective == null)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("ERROR: Tournament leaderboard hasn't been created"),false);
            return;
        }// end if
        addPoints(scoreboard, objective, teamName, points);
    }// end awardPoints method

    public static int getTeamScore(MinecraftServer server, String teamName)
    {
        ServerScoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective("tournament");

        if (objective == null)
        {
            return 0;
        }// end if
        ScoreAccess score = scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(teamName), objective);
        return score.get();
    }// end getTeamScore method

    public record TeamStanding(String teamName,int score,int position)
    {

    }// end TeamStanding

    public static List<TeamStanding> getTeamStandings(MinecraftServer server)
    {
        ServerScoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective("tournament");

        List<TeamStanding> teamStandings = new ArrayList<>();

        if (objective == null)
        {
            return teamStandings;
        }// end if

        for (String team : TeamManager.TEAMS.keySet())
        {
            int score = getTeamScore(server, team);
            String displayName = TeamManager.TEAMS.get(team);
            teamStandings.add(new TeamStanding(displayName,score,0));
        }

        teamStandings.sort(Comparator.comparingInt(TeamStanding::score).reversed());

        List<TeamStanding> rankedStanding = new ArrayList<>();

        int position = 1;

        for (int i = 0; i < teamStandings.size(); i++)
        {
            TeamStanding standing = teamStandings.get(i);

            if (i > 0 && standing.score() < teamStandings.get(i - 1).score())
            {
                position = i + 1;
            }// end if

            rankedStanding.add(
                    new TeamStanding(standing.teamName(),standing.score(),position));
        }// end for

        return rankedStanding;
    }// end getTeamStandings method

    public static void announceStandings(MinecraftServer server)
    {
        List<TeamStanding> teamStanding = getTeamStandings(server);

        server.getPlayerList().broadcastSystemMessage(Component.literal("===== TOURNAMENT LEADERBOARD ====="),false);

        for (TeamStanding standing : teamStanding)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("#" + standing.position()+ " " + standing.teamName()+ " - " + standing.score() + " points"),false);
        }// end for
    }// end announceStandings

    public static List<String> getWinningTeams(MinecraftServer server)
    {
        List<TeamStanding> standings = getTeamStandings(server);
        List<String> winners = new ArrayList<>();

        if (standings.isEmpty())
        {
            return winners;
        }// end if

        int highestScore = standings.get(0).score();

        for (TeamStanding standing : standings)
        {
            if (standing.score() == highestScore)
            {
                winners.add(standing.teamName());
            }// end if
            else
            {
                break;
            }// end else
        }// end for

        return winners;
    }// end getWinningTeams method

    public static List<String> getTopTwoTeamKeys(MinecraftServer server)
    {
        List<String> teams = new ArrayList<>(TeamManager.TEAMS.keySet());

        teams.sort(Comparator.comparingInt((String teamName) -> getTeamScore(server, teamName)).reversed());

        if (teams.size() < 2)
        {
            return new ArrayList<>();
        }// end if

        return new ArrayList<>(teams.subList(0, 2));
    }// end getTopTwoTeamKeys method

    public static void announceWinner(MinecraftServer server)
    {
        List<String> winners = getWinningTeams(server);

        if (winners.isEmpty())
        {
            return;
        }// end if

        String winnerMessage;

        if (winners.size() == 1)
        {
            winnerMessage = "THE WINNING TEAM IS " + winners.get(0).toUpperCase() + "!";
        }// end if
        else
        {
            winnerMessage = "IT'S A TIE! THE WINNERS ARE: "
                    + String.join(", ", winners).toUpperCase() + "!";
        }// end else

        server.getPlayerList().broadcastSystemMessage(Component.literal("================================"),false);

        server.getPlayerList().broadcastSystemMessage(Component.literal(winnerMessage),false);

        server.getPlayerList().broadcastSystemMessage(Component.literal("================================"),false);
    }// end announceWinner method

    public static void announceFinalists(MinecraftServer server)
    {
        List<TeamStanding> standings = getTeamStandings(server);

        if (standings.size() < 2)
        {
            return;
        }// end if

        TeamStanding first = standings.get(0);
        TeamStanding second = standings.get(1);

        server.getPlayerList().broadcastSystemMessage(Component.literal("===== SNOWBALL SHOWDOWN FINALISTS ====="),false);
        server.getPlayerList().broadcastSystemMessage(Component.literal("1st place: " + first.teamName),false);
        server.getPlayerList().broadcastSystemMessage(Component.literal("2nd place: " + second.teamName),false);
        server.getPlayerList().broadcastSystemMessage(Component.literal("These two teams qualify for SNOWBALL SHOWDOWN!"),false);
    }// end announceFinalists method
}// end class
