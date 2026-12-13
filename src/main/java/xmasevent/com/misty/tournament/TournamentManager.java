package xmasevent.com.misty.tournament;

import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.*;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.scores.PlayerTeam;
import xmasevent.com.misty.XMasMisty;
import xmasevent.com.misty.games.blockparty.BlockPartyManager;
import xmasevent.com.misty.games.presenthunt.PresentHuntManager;
import xmasevent.com.misty.games.presenthunt.PresentHuntRotation;
import xmasevent.com.misty.games.snowballshowdown.SnowballShowdownManager;
import xmasevent.com.misty.games.spleef.SpleefManager;
import xmasevent.com.misty.tournament.teams.TeamManager;
import xmasevent.com.misty.games.survivalgames.SurvivalGamesManager;
import xmasevent.com.misty.games.capturepoint.CapturePointRoundManager;
import xmasevent.com.misty.games.brewingcompetition.BrewingCompetitionManager;



public class TournamentManager
{
    private static boolean tournamentRunning = false;
    private static String currentGame = null;
    private static final Map<String, GameStarter> REGISTERED_GAMES = new HashMap<>();
    private static TournamentPhase currentPhase = TournamentPhase.NOT_STARTED;
    private static final List<String> PLAYED_GAMES = new ArrayList<>();
    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();


    public static void startTournament(MinecraftServer server)
    {
        if (tournamentRunning)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("A tournament is already running"),false);
            return;
        }// end if
        tournamentRunning = true;
        putPlayersInAdventure(server);
        TournamentLeaderboard.createLeaderBoard(server);

        MusicManager.playLobbyMusic(server);
        server.getPlayerList().broadcastSystemMessage(Component.literal("The tournament has started"),false);

        startNextVotingRound(server);
    }// end startTournament method

    public static void startNextVotingRound(MinecraftServer server)
    {
        if (currentGame != null)
        {
            return;
        }// end if
        if (!tournamentRunning)
        {
            return;
        }// end if
        currentPhase = TournamentPhase.VOTING;
        GameVotingManager.startingVoting(server,60);
    }// end startNextVotingRound

    public static void onVotingFinished(MinecraftServer server)
    {
        String winningGame = GameVotingManager.endVoting(server);

        if (winningGame == null)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("Nobody voted, Voting will restart in 10 seconds."),false);

            XMasMisty.COUNTDOWN.start(server,10,"Restarting voting in",completedServer -> startNextVotingRound(completedServer));
            currentPhase = TournamentPhase.WAITING;
            return;
        }// end if


        server.getPlayerList().broadcastSystemMessage(Component.literal("Preparing " + winningGame + "!"),false);
        startGame(server,winningGame);
    }// end onVotingFinished method

    private static void startTournamentBreak(MinecraftServer server)
    {
        currentPhase = TournamentPhase.BREAK;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6§l===== MID-EVENT BREAK ====="),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eThe tournament is taking a 10-minute break!"),
                false
        );

        XMasMisty.COUNTDOWN.start(
                server,
                600,
                "Event break ends in",
                completedServer ->
                {
                    completedServer.getPlayerList().broadcastSystemMessage(
                            Component.literal("§a§lTHE BREAK IS OVER!"),
                            false
                    );

                    startNextVotingRound(completedServer);
                }
        );
    }

    public static void finishCurrentGame(MinecraftServer server)
    {
        if (currentGame == null)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("ERROR: There is no game currently running"),
                    false
            );
            return;
        }

        String completedGame = currentGame;

        GameVotingManager.markGamesAsPlayed(server, completedGame);
        PLAYED_GAMES.add(completedGame);

        currentGame = null;

        // Return everyone to the lobby
        teleportPlayersToLobby(server);
        MusicManager.playLobbyMusic(server);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6The game has finished! Returning to the lobby."),
                false
        );

        if (completedGame.equals("snowballshowdown"))
        {
            endTournament(server);
            return;
        }

        if (PLAYED_GAMES.size() == 3)
        {
            startTournamentBreak(server);
            return;
        }

        // Two-minute intermission before the next stage
        XMasMisty.COUNTDOWN.start(
                server,
                120,
                "Next tournament round in",
                countdownServer ->
                {
                    if (GameVotingManager.hasAvailableGames())
                    {
                        startNextVotingRound(countdownServer);
                    }
                    else
                    {
                        countdownServer.getPlayerList().broadcastSystemMessage(
                                Component.literal("§6All regular games are complete!"),
                                false
                        );

                        countdownServer.getPlayerList().broadcastSystemMessage(
                                Component.literal("§eHere are the final tournament standings:"),
                                false
                        );

                        TournamentLeaderboard.announceStandings(countdownServer);

                        countdownServer.getPlayerList().broadcastSystemMessage(
                                Component.literal("§eThe following teams have qualified for Snowball Showdown:"),
                                false
                        );

                        TournamentLeaderboard.announceFinalists(countdownServer);

                        countdownServer.getPlayerList().broadcastSystemMessage(
                                Component.literal("§6Preparing the Snowball Showdown finale!"),
                                false
                        );

                        XMasMisty.COUNTDOWN.start(
                                countdownServer,
                                120,
                                "Snowball Showdown starts in",
                                countdownServer2 -> startGame(countdownServer2, "snowballshowdown")
                        );
                    }
                }
        );
    }

    public static String getCurrentGame()
    {
        return currentGame;
    }// end getCurrentGame method

    public static boolean isTournamentRunning ()
    {
        return tournamentRunning;
    }// end isTournamentRunning method

    public static void registerGame(String gameName, GameStarter gameStarter)
    {
        if (REGISTERED_GAMES.containsKey(gameName))
        {
            throw new IllegalStateException("Game " + gameName + " is already registered!");
        }// end if

        REGISTERED_GAMES.put(gameName, gameStarter);
    }// end registerGame method

    public static void startGame(MinecraftServer server,String gameName)
    {
        if (currentGame != null)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("A game is already running"),false);
            return;
        }// end if

        GameStarter starter = REGISTERED_GAMES.get(gameName);

        if (starter == null)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("ERROR: There is no game registered!"),false);
            return;
        }// end if

        currentGame = gameName;
        currentPhase = TournamentPhase.WAITING;

        boolean started = starter.start(server);

        if (!started)
        {
            currentGame = null;
            currentPhase = TournamentPhase.WAITING;

            server.getPlayerList().broadcastSystemMessage(Component.literal("Failed to start :("),false);
        }
    }// end startGame method

    public static void endTournament(MinecraftServer server)
    {
        server.getPlayerList().broadcastSystemMessage(Component.literal("DEBUG: endTournament() was called"),false);
        tournamentRunning = false;
        currentPhase = TournamentPhase.ENDED;
        currentGame = null;

        TournamentLeaderboard.announceStandings(server);
        TournamentLeaderboard.announceWinner(server);
        TournamentLeaderboard.announceFinalists(server);

        server.getPlayerList().broadcastSystemMessage(Component.literal("The tournament has ended"),false);
        restoreOriginalGameModes(server);
    }// end endTournament method

    public static void registerTournamentGame(String gameName, GameStarter gameStarter, String displayName, BlockPos platformPosition, Block platformBlock)
    {
        registerGame(gameName,gameStarter);

        GameVotingManager.registerVotingPlatform(gameName,displayName,platformPosition,platformBlock);
    }// end registerTournamentGame method

    public static void registerAllGames()
    {
        registerTournamentGame(
                "presenthunt",
                server -> PresentHuntManager.start(server),
                "Present Hunt",
                new BlockPos(25, -61, -2),
                Blocks.CONCRETE.red()
        );

        registerTournamentGame(
                "survivalgames",
                server -> {SurvivalGamesManager.start(server);return true;},
                "Survival Games",
                new BlockPos(-2, -61, -28),
                Blocks.CONCRETE.lime()
        );
        registerTournamentGame(
                "capturepoint",
                server -> {
                    CapturePointRoundManager.start(server);
                    return true;
                },
                "Capture Point",
                new BlockPos(-2, -61, 25),
                Blocks.CONCRETE.blue()
        );

        registerTournamentGame(
                "spleef",
                server -> {
                    SpleefManager.start(server);
                    return true;
                },
                "Spleef",
                new BlockPos(-27, -61, -2),
                Blocks.CONCRETE.yellow()
        );

        registerTournamentGame(
                "blockparty",
                server -> {
                    BlockPartyManager.start(server);
                    return true;
                },
                "Block Party",
                new BlockPos(-27, -61, -28),
                Blocks.CONCRETE.orange()
        );

        /* registerTournamentGame(
                "brewingcompetition",
                server -> {
                    BrewingCompetitionManager.start(server);
                    return BrewingCompetitionManager.isRunning();
                },
                "Brewing Competition",
                new BlockPos(25, -61, -28),
                Blocks.CONCRETE.purple()
        );

         */

        registerGame("snowballshowdown", SnowballShowdownManager::start);
    }

    public static String getTournamentStatus()
    {
        if (!tournamentRunning)
        {
            return "Not Running";
        }// end if

        if (currentGame != null)
        {
            return "Playing " + currentGame;
        }// end game

        if (currentPhase == TournamentPhase.BREAK)
        {
            return "Mid-event Break";
        }

        return "Waiting for voters";
    }// end getTournamentStatus

    public static Boolean isGameRegistered()
    {
        return REGISTERED_GAMES.containsKey(currentGame);
    }// end isGameRegistered

    public static int getRegisteredGameCount()
    {
        return REGISTERED_GAMES.size();
    }// end getRegisteredGameCount

    public enum TournamentPhase
    {
        NOT_STARTED,
        VOTING,
        WAITING,
        PLAYING,
        BREAK,
        ENDED
    }

    public static TournamentPhase getCurrentPhase()
    {
        return currentPhase;
    }// end getCurrentPhase method

    public static String getCurrentPhaseName()
    {
        return switch (currentPhase)
        {
            case NOT_STARTED -> "Not Started";
            case VOTING -> "Voting";
            case WAITING -> "Waiting";
            case PLAYING -> "Playing";
            case ENDED -> "Ended";
            case BREAK -> "Mid-event Break";
        };// end switch
    }// end getCurrentPhaseName method

    public static int getCompletedGameCount()
    {
        return PLAYED_GAMES.size();
    }// end getCompletedGameCount method

    public static String getLastPlayedGame()
    {
        if (PLAYED_GAMES.isEmpty())
        {
            return null;
        }// end if
        return PLAYED_GAMES.get(PLAYED_GAMES.size()-1);
    }// end getLastPlayedGame

    public static Boolean hasGameBeenPlayed()
    {
        return PLAYED_GAMES.contains(currentGame);
    }// end hasGameBeenPlayed


    public static void resetTournament(MinecraftServer server)
    {
        restoreOriginalGameModes(server);

        XMasMisty.COUNTDOWN.stop();


        PresentHuntManager.stop(server);
        CapturePointRoundManager.stop();
        SpleefManager.stop();


        GameVotingManager.resetVoting(server);


        tournamentRunning = false;
        currentGame = null;
        currentPhase = TournamentPhase.NOT_STARTED;

        PLAYED_GAMES.clear();


        PresentHuntRotation.resetRotation();


        var scoreboard = server.getScoreboard();

        // Remove team leaderboard
        var objective = scoreboard.getObjective("tournament");

        if (objective != null)
        {
            scoreboard.removeObjective(objective);
        }

        // Remove individual leaderboard
        var individualObjective = scoreboard.getObjective("individual");

        if (individualObjective != null)
        {
            scoreboard.removeObjective(individualObjective);
        }

        TournamentLeaderboard.createLeaderBoard(server);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("The tournament has been completely reset!"),false);
    }// end resetTournament method

    public static void putPlayersInAdventure(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            ORIGINAL_GAME_MODES.putIfAbsent(player.getUUID(),player.gameMode.getGameModeForPlayer());
            player.setGameMode(GameType.ADVENTURE);
        }// end for
    }// end putPlayersInAdventure method

    private static void restoreOriginalGameModes(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            GameType originalGameMode = ORIGINAL_GAME_MODES.remove(player.getUUID());

            if (originalGameMode != null)
            {
                player.setGameMode(originalGameMode);
            }// end if
        }// end for
    }// end restoreOriginalGameModes method

    public static void handlePlayerJoin(ServerPlayer player)
    {
        if (tournamentRunning)
        {
            ORIGINAL_GAME_MODES.putIfAbsent(player.getUUID(),player.gameMode.getGameModeForPlayer());
            player.setGameMode(GameType.ADVENTURE);
        }// end if
        else
        {
            GameType originalGameMode = ORIGINAL_GAME_MODES.remove(player.getUUID());

            if (originalGameMode != null)
            {
                player.setGameMode(originalGameMode);
            }// end if
        }// end else
    }// end handlePlayerJoin method

    public static void finishFinale(MinecraftServer server, String winningTeam)
    {
        if (!"snowballshowdown".equals(currentGame))
        {
            return;
        }

        PLAYED_GAMES.add(currentGame);
        currentGame = null;

        tournamentRunning = false;
        currentPhase = TournamentPhase.ENDED;

        String championName = TeamManager.TEAMS.get(winningTeam);

        server.getPlayerList().broadcastSystemMessage(Component.literal("§6§lTOURNAMENT CHAMPIONS!"), false);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eThe Christmas Games champions are §6§l" + championName + "§e!"), false);

        server.getPlayerList().broadcastSystemMessage(Component.literal("The tournament has ended!"), false);

        restoreOriginalGameModes(server);

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PlayerTeam playerTeam = server.getScoreboard().getPlayersTeam(player.getScoreboardName());

            String playerTeamName = playerTeam == null ? null : playerTeam.getName();

            if (winningTeam.equalsIgnoreCase(playerTeamName))
            {
                // Winners' stage
                server.getCommands().performPrefixedCommand(
                        server.createCommandSourceStack(),
                        "execute as " + player.getUUID() + " in minecraft:overworld run tp @s -2.18 -50.00 -81.54 -1798.41 1.93"
                );
            }
            else
            {
                // Audience
                server.getCommands().performPrefixedCommand(
                        server.createCommandSourceStack(),
                        "execute as " + player.getUUID() + " in minecraft:overworld run tp @s -1.45 -52.00 -73.69 -1619.71 90.00"
                );
            }
        }

        MusicManager.playLobbyMusic(server);
    }// end finishFinale method

    private static void teleportPlayersToLobby(MinecraftServer server)
    {
        for (var player : server.getPlayerList().getPlayers())
        {
            player.teleportTo(0.5, -60, 0.5);
        }
    }

    public static Set<String> getRegisteredGameNames()
    {
        return REGISTERED_GAMES.keySet();
    }
}// end class
