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
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import java.util.Map;

public class TournamentLeaderboard
{
    public static void createLeaderBoard(MinecraftServer server)
    {
        ServerScoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective("tournament");

        PlayerTeam oldTeam = scoreboard.getPlayerTeam("orange");
        if (oldTeam != null)
        {
            scoreboard.removePlayerTeam(oldTeam);
        }// end if
        scoreboard.resetSinglePlayerScore(ScoreHolder.forNameOnly("orange"), objective);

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

    public static void initialiseIndividualScore(
            ServerScoreboard scoreboard,
            Objective objective,
            String playerName)
    {
        ScoreAccess score = scoreboard.getOrCreatePlayerScore(
                ScoreHolder.forNameOnly(playerName),
                objective
        );

        score.set(0);
    }

    public static void addPoints(Scoreboard scoreboard, Objective objective, String teamName, int points)
    {
        int completedGames = TournamentManager.getCompletedGameCount();

        double multiplier = 1.0 + (completedGames * 0.25);

        int adjustedPoints = (int) Math.round(points * multiplier);

        ScoreAccess score = scoreboard.getOrCreatePlayerScore(
                ScoreHolder.forNameOnly(teamName), objective
        );

        score.add(adjustedPoints);
    }

    public static void awardPoints(
            MinecraftServer server,
            String teamName,
            int points)
    {
        ServerScoreboard scoreboard = server.getScoreboard();

        Objective teamObjective = scoreboard.getObjective("tournament");

        if (teamObjective == null)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("Leaderboard objective not found!"),
                    false
            );
            return;
        }

        teamName = teamName.toLowerCase().trim();

        // Award points to the team leaderboard.
        addPoints(scoreboard, teamObjective, teamName, points);

        // Apply the same multiplier to the shared individual points.
        int completedGames = TournamentManager.getCompletedGameCount();
        double multiplier = 1.0 + (completedGames * 0.25);
        int adjustedPoints = (int) Math.round(points * multiplier);

        // Find the registered team.
        PlayerTeam playerTeam = scoreboard.getPlayerTeam(teamName);

        if (playerTeam == null)
        {
            return;
        }

        // Divide the points equally between all four registered members.
        Objective individualObjective = getIndividualObjective(scoreboard);

        for (String playerName : playerTeam.getPlayers())
        {
            ScoreAccess score = scoreboard.getOrCreatePlayerScore(
                    ScoreHolder.forNameOnly(playerName),
                    individualObjective
            );

            // Four internal units equal one displayed individual point.
            score.add(adjustedPoints);
        }
    }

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

    public static Objective getIndividualObjective(ServerScoreboard scoreboard)
    {
        Objective objective = scoreboard.getObjective("individual");

        if (objective == null)
        {
            objective = scoreboard.addObjective(
                    "individual",
                    ObjectiveCriteria.DUMMY,
                    Component.literal("Individual Scores"),
                    ObjectiveCriteria.RenderType.INTEGER,
                    false,
                    null
            );
        }

        return objective;
    }

    public static void awardIndividualPoints(
            MinecraftServer server,
            String playerName,
            int points)
    {
        ServerScoreboard scoreboard = server.getScoreboard();

        Objective objective = getIndividualObjective(scoreboard);

        int completedGames = TournamentManager.getCompletedGameCount();
        double multiplier = 1.0 + (completedGames * 0.25);

        int adjustedPoints = (int) Math.round(points * multiplier);

        ScoreAccess score = scoreboard.getOrCreatePlayerScore(
                ScoreHolder.forNameOnly(playerName),
                objective
        );

        // Store four units per point to support quarter-points.
        score.add(adjustedPoints * 4);
    }

    public static void displayLeaderboards(CommandSourceStack source)
    {
        ServerScoreboard scoreboard = source.getServer().getScoreboard();

        Objective teamObjective = scoreboard.getObjective("tournament");
        Objective individualObjective = scoreboard.getObjective("individual");

        if (teamObjective == null)
        {
            source.sendFailure(Component.literal(
                    "The tournament leaderboard has not been created!"
            ));
            return;
        }

        source.sendSuccess(() -> Component.literal(
                "§6§l===== CHRISTMAS GAMES LEADERBOARD ====="
        ), false);

        // TEAM STANDINGS
        source.sendSuccess(() -> Component.literal(
                "§e§lTEAM STANDINGS"
        ), false);

        List<TeamStanding> teamStandings = getTeamStandings(source.getServer());

        int placement = 0;
        int previousScore = Integer.MIN_VALUE;

        for (int i = 0; i < teamStandings.size(); i++)
        {
            TeamStanding standing = teamStandings.get(i);

            if (standing.score() != previousScore)
            {
                placement = i + 1;
                previousScore = standing.score();
            }

            String teamDisplay = TeamManager.TEAMS.getOrDefault(
                    standing.teamName(),
                    standing.teamName()
            );

            int finalPlacement = placement;

            source.sendSuccess(() -> Component.literal(
                    "§f" + finalPlacement + ". §b" + teamDisplay +
                            " §7- §a" + standing.score() + " points"
            ), false);
        }

        // INDIVIDUAL STANDINGS
        source.sendSuccess(() -> Component.literal(
                "§e§lINDIVIDUAL STANDINGS"
        ), false);

        if (individualObjective == null)
        {
            source.sendSuccess(() -> Component.literal(
                    "§7No individual scores have been recorded yet."
            ), false);
            return;
        }

        List<Map.Entry<String, Integer>> individualStandings = new ArrayList<>();

        for (PlayerTeam team : scoreboard.getPlayerTeams())
        {
            for (String playerName : team.getPlayers())
            {
                int storedScore = scoreboard.getOrCreatePlayerScore(
                        ScoreHolder.forNameOnly(playerName),
                        individualObjective
                ).get();

                // Four stored units equal one displayed point.
                individualStandings.add(
                        Map.entry(playerName, storedScore)
                );
            }
        }

        individualStandings.sort(
                Comparator.comparingInt(Map.Entry<String, Integer>::getValue)
                        .reversed()
        );

        placement = 0;
        previousScore = Integer.MIN_VALUE;

        for (int i = 0; i < individualStandings.size(); i++)
        {
            Map.Entry<String, Integer> entry = individualStandings.get(i);

            if (entry.getValue() != previousScore)
            {
                placement = i + 1;
                previousScore = entry.getValue();
            }

            int finalPlacement = placement;
            double displayedScore = entry.getValue() / 4.0;

            source.sendSuccess(() -> Component.literal(
                    "§f" + finalPlacement + ". §b" + entry.getKey() +
                            " §7- §a" + displayedScore + " points"
            ), false);
        }
    }
}// end class
