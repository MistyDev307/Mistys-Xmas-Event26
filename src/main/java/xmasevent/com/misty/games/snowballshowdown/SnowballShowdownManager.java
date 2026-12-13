package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import xmasevent.com.misty.tournament.TournamentLeaderboard;
import xmasevent.com.misty.tournament.teams.TeamManager;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import xmasevent.com.misty.tournament.TournamentManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import xmasevent.com.misty.tournament.MusicManager;
public class SnowballShowdownManager
{
    private static boolean matchRunning = false;
    private static String teamOne;
    private static String teamTwo;
    private static int teamOneRoundWins;
    private static int teamTwoRoundWins;
    private static boolean roundRunning = false;

    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();

    public static boolean start(MinecraftServer server)
    {

        if (matchRunning)
        {
            return false;
        }// end false


        teamOneRoundWins = 0;
        teamTwoRoundWins = 0;

        List<String> finalists = TournamentLeaderboard.getTopTwoTeamKeys(server);

        if (finalists.size() < 2)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("Not enough teams to start Snowball Showdown!"), false);
            return false;
        }

        if (!SnowballShowdownTeleports.areLocationsSet())
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("Snowball Showdown spawn locations have not been configured!"), false);
            return false;
        }// end if



        teamOne = finalists.get(0);
        teamTwo = finalists.get(1);

        ORIGINAL_GAME_MODES.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            ORIGINAL_GAME_MODES.put(
                    player.getUUID(),
                    player.gameMode.getGameModeForPlayer()
            );
        }

        SnowballShowdownTeleports.preparePlayersForRound(server);

        SnowballMechanics.reset();
        roundRunning = true;
        matchRunning = true;
        SnowballPickupManager.start(server);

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

    public static boolean isRoundRunning()
    {
        return roundRunning;
    }// end isRoundRunning method

    public static void endRound (MinecraftServer server)
    {
        if (!matchRunning || !roundRunning)
        {
            return;
        }// end if

        roundRunning = false;
        SnowballPickupManager.clear(server);

        server.getPlayerList().broadcastSystemMessage(Component.literal("§6Round over! Next round starting in 5 seconds..."),false);

        xmasevent.com.misty.XMasMisty.COUNTDOWN.start(server,5,"Next round starts in",countdownServer -> startNextRound(countdownServer));
    }// end isRoundRunning method

    private static void startNextRound(MinecraftServer server)
    {
        if (!matchRunning)
        {
            return;
        }// end if
        MusicManager.playFinaleMusic(server);

        clearSnowballs(server);
        SnowballMechanics.reset();

        SnowballShowdownTeleports.preparePlayersForRound(server);

        roundRunning = true;
        SnowballPickupManager.start(server);

        server.getPlayerList().broadcastSystemMessage(Component.literal("The next round has started!"),false);
    }// end startNextRound method

    public static void endMatch(MinecraftServer server,String winningTeam)
    {
        if(!matchRunning)
        {
            return;
        }// end if

        matchRunning = false;
        roundRunning = false;
        SnowballPickupManager.clear(server);

        xmasevent.com.misty.XMasMisty.COUNTDOWN.stop();

        String championName = TeamManager.TEAMS.get(winningTeam);

        server.getPlayerList().broadcastSystemMessage(Component.literal("SNOWBALL SHOWDOWN CHAMPIONS!"),false);
        server.getPlayerList().broadcastSystemMessage(Component.literal("§eCongratulations to §6§l" + championName + "§e!"),false);

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            GameType originalMode = ORIGINAL_GAME_MODES.get(player.getUUID());

            if (originalMode != null)
            {
                player.setGameMode(originalMode);
            }// end if
        }// end for

        ORIGINAL_GAME_MODES.clear();
        SnowballMechanics.reset();
        TournamentManager.finishFinale(server,winningTeam);
    }// end match method

    private static void clearSnowballs(MinecraftServer server)
    {
        for (var level : server.getAllLevels())
        {
            for (Snowball snowball : level.getEntitiesOfClass(
                    Snowball.class,
                    new net.minecraft.world.phys.AABB(-30000000, -2048, -30000000, 30000000, 2048, 3000000)))
            {
                snowball.discard();
            }// end for
        }// end for
    }// end clearSnowballs method


}// end class
