package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import xmasevent.com.misty.tournament.TournamentLeaderboard;
import xmasevent.com.misty.tournament.teams.TeamManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SnowballShowdownManager
{
    private static boolean matchRunning = false;
    private static String teamOne;
    private static String teamTwo;
    private static int teamOneRoundWins;
    private static int teamTwoRoundWins;

    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();

    public static boolean start(MinecraftServer server)
    {
        if (matchRunning)
        {
            return false;
        }// end false

        List<String> finalists = TournamentLeaderboard.getTopTwoTeamKeys(server);

        if (finalists.size() < 2)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("Not enough teams to start Snowball Showdown!"),false);
        }// end if

        teamOne = finalists.get(0);
        teamTwo = finalists.get(1);

        ORIGINAL_GAME_MODES.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            ORIGINAL_GAME_MODES.put(player.getUUID(), player.gameMode.getGameModeForPlayer());

            PlayerTeam playerTeam = server.getScoreboard().getPlayerTeam(player.getScoreboardName());

            boolean isFinalist = playerTeam != null && (playerTeam.getName().equals(teamOne) || playerTeam.getName().equals(teamTwo));

            if (isFinalist)
            {
                player.setGameMode(GameType.SURVIVAL);
            }// end if
            else
            {
                player.setGameMode(GameType.SPECTATOR);
            }// end else
        }// end for

        matchRunning = true;

        String teamOneName = TeamManager.TEAMS.get(teamOne);
        String teamTwoName = TeamManager.TEAMS.get(teamTwo);

        server.getPlayerList().broadcastSystemMessage(Component.literal("§6§lSNOWBALL SHOWDOWN"),false);
        server.getPlayerList().broadcastSystemMessage(Component.literal("§eFinalists: §c" + teamOneName + " §eagainst §b" + teamTwoName),false);
        server.getPlayerList().broadcastSystemMessage(Component.literal("§eFirst team to 5 round wins becomes champion!"),false);

        return true;
    }// end start method

    public static boolean isMatchRunning()
    {
        return matchRunning;
    }// end isMatchRunning method

    public static String getTeamOne()
    {
        return teamOne;
    }// end getTeamOne method

    public static String getTeamTwo()
    {
        return teamTwo;
    }// end getTeamTwo method

    public static int getTeamOneRoundWins()
    {
        return teamOneRoundWins;
    }// end getTeamOneRoundWins method

    public static int getTeamTwoRoundWins()
    {
        return teamTwoRoundWins;
    }//end getTeamTwoRoundWins method

    public static void addTeamOneRoundWin()
    {
        teamOneRoundWins++;
    }// end addTeamOneRoundWin method

    public static void addTeamTwoRoundWin()
    {
        teamTwoRoundWins++;
    }// end addTeamTwoRoundWin method
}// end class
