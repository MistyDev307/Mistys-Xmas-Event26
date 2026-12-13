package xmasevent.com.misty.games.presenthunt;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.apache.logging.log4j.core.jmx.Server;
import xmasevent.com.misty.XMasMisty;
import xmasevent.com.misty.tournament.teams.TeamManager;
import xmasevent.com.misty.tournament.TournamentLocations;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import xmasevent.com.misty.tournament.TournamentManager;
import xmasevent.com.misty.tournament.TournamentLeaderboard;
import xmasevent.com.misty.tournament.MusicManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PresentHuntManager
{
    private static Boolean gameRunning = false;
    private static boolean roundRunning = false;
    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();
    private static int completedRounds = 0;
    private static final Map<UUID, Long> HIDER_SURVIVAL_START = new HashMap<>();
    private static final Map<UUID, String> HIDER_TEAMS = new HashMap<>();


    public static boolean isRoundRunning()
    {
        return roundRunning;
    }// end isRoundRunning method

    public static Boolean start(MinecraftServer server)
    {
        String seekerTeam = PresentHuntRotation.getCurrentSeekerTeam();

        return start(server, seekerTeam);
    }

    public static Boolean start(MinecraftServer server, String seekerTeamName)
    {
        MusicManager.playPresentHuntMusic(server);
        if (gameRunning)
        {

            return false;
        }// end if

        BlockPos hiderSpawn = PresentHuntLocations.getHiderSpawn();
        BlockPos seekerCageSpawn = PresentHuntLocations.getSeekerSpawnCage();

        if (hiderSpawn == null || seekerCageSpawn == null)
        {

            return false;
        }// end if

        if (!assignRoles(server, seekerTeamName))
        {

            return false;
        }// end if

        String displayName = xmasevent.com.misty.tournament.teams.TeamManager.TEAMS.get(seekerTeamName);
        server.getPlayerList().broadcastSystemMessage(Component.literal("The  " + displayName.toUpperCase() + " TEAM are the seekers"), false);

        ORIGINAL_GAME_MODES.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            ORIGINAL_GAME_MODES.put(player.getUUID(),player.gameMode.getGameModeForPlayer());
        }// end for

        BlockPos explorationSpawn = PresentHuntLocations.getExplorationSpawn();

        if (explorationSpawn == null)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("explorationSpawn is missing, game not found"), false);
            return false;
        }// end if

        completedRounds = 0;
        gameRunning = true;
        roundRunning = false;

        PresentHuntTeleports.teleportEveryone(server, explorationSpawn);
        server.getPlayerList().broadcastSystemMessage(Component.literal("You have 60 seconds to explore the map!"), false);

        XMasMisty.COUNTDOWN.start(server,60,"Map exploration ends in",PresentHuntManager::beginHidingPhase);


        return true;
    }// end start method

    public static void stop(MinecraftServer server)
    {
        if (!gameRunning)
        {
            return;
        }// end if

        gameRunning = false;
        roundRunning = false;


        XMasMisty.COUNTDOWN.stop();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.removeEffect(MobEffects.BLINDNESS);
        }// end for

        restorePlayers(server);


        ORIGINAL_GAME_MODES.clear();
        HIDER_SURVIVAL_START.clear();
        HIDER_TEAMS.clear();

        PresentHuntRoles.clearRoles();

        completedRounds = 0;


        PresentHuntTeleports.teleportEveryoneToLobby(server);
    }// end stop method

    public static Boolean assignRoles(MinecraftServer server, String seekerTeamName)
    {
        if (!TeamManager.TEAMS.containsKey(seekerTeamName))
        {
            return false;
        }// end if

        PresentHuntRoles.clearRoles();
        HIDER_SURVIVAL_START.clear();
        HIDER_TEAMS.clear();

        Scoreboard scoreboard = server.getScoreboard();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {

            for (String teamName : TeamManager.TEAMS.keySet())
            {
                PlayerTeam team = scoreboard.getPlayerTeam(teamName);

                if (team != null && team.getPlayers().contains(player.getScoreboardName()))
                {
                    if (teamName.equals(seekerTeamName))
                    {
                        PresentHuntRoles.addSeeker(player.getUUID());
                    }// end if
                    else
                    {
                        PresentHuntRoles.addHider(player.getUUID());
                        HIDER_TEAMS.put(player.getUUID(),teamName);
                    }// end else

                    break;
                }// end if
            }// end for
        }// end for
        if (!PresentHuntRoles.hasSeekersRemaining())
        {
            return false;
        }// end if
        if (!PresentHuntRoles.hasHidersRemaining())
        {
            return false;
        }// end if

        return true;
    }// end assignRoles

    public static void applySeekerBlindness(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (PresentHuntRoles.isSeeker(player.getUUID()))
            {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * 30, 0));
            }// end if
        }// end for
    }// end applySeekerBlindness method

    public static void releaseSeekers(MinecraftServer server)
    {
        roundRunning = true;
        BlockPos releaseSpawn = PresentHuntLocations.getSeekerReleaseSpawn();

        if (releaseSpawn == null)
        {
            server.getPlayerList().broadcastSystemMessage(Component.literal("Present Hunt could not start: seeker release location is missing!"),false);
            endGame(server);
            return;
        }// end if

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (PresentHuntRoles.isSeeker(player.getUUID()))
            {
                PresentHuntTeleports.teleportPlayer(player, releaseSpawn);
                player.removeEffect(MobEffects.BLINDNESS);
            }// end if


        }// end for
        startSurvivalTracking(server);
        XMasMisty.COUNTDOWN.start(server,300,"Time left",countdownServer -> endRound(countdownServer,false, true));
    }// end releaseSpawn method

    public static void endRound(MinecraftServer server, boolean seekersWon)
    {
        endRound(server, seekersWon, false);
    }// end endRound method

    public static void endRound(MinecraftServer server, boolean seekersWon, boolean fullTimeSurvival)
    {

        if (!gameRunning || !roundRunning)
        {
            return;
        }// end if

        roundRunning = false;

        XMasMisty.COUNTDOWN.stop();

        // Award survival points to any hiders still alive.
        for (UUID hider : new HashMap<>(HIDER_SURVIVAL_START).keySet())
        {
            awardHiderSurvival(server, hider, fullTimeSurvival);
        }// end for

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.removeEffect(MobEffects.BLINDNESS);
        }// end for

        String winnerMessage = seekersWon ? "The seekers have won the round!" : "The hiders have won the round!";

        server.getPlayerList().broadcastSystemMessage(Component.literal(winnerMessage), false);

        PresentHuntRotation.advanceRotation();
        completedRounds++;

        if (completedRounds >= 5)
        {
            endGame(server);
            return;
        }// end if

        XMasMisty.COUNTDOWN.start(server,10,"Next round starts in",PresentHuntManager::startNextRound);
    }// end endRound method

    public static void restorePlayers(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            GameType originalGameMode = ORIGINAL_GAME_MODES.get(player.getUUID());

            if (originalGameMode != null)
            {
                player.setGameMode(originalGameMode);
            }// end if
        }// end for
    }// end restorePlayers method

    public static void registerDisconnectEvent()
    {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.player;

            ORIGINAL_GAME_MODES.remove(player.getUUID());

            if (!gameRunning)
            {
                return;
            }// end if

            if (PresentHuntRoles.isHider(player.getUUID()))
            {
                awardHiderSurvival(server, player.getUUID(), false);
                PresentHuntRoles.eliminateHider(player.getUUID());
            }// end if
            else if (PresentHuntRoles.isSeeker(player.getUUID()))
            {
                PresentHuntRoles.removeSeeker(player.getUUID());
            }// end else if

            if (!roundRunning)
            {
                return;
            }// end if

            if (!PresentHuntRoles.hasHidersRemaining())
            {
                endRound(server, true,true);
            }// end if
            else if (!PresentHuntRoles.hasSeekersRemaining())
            {
                endRound(server, false,false);
            }// end else if
        });
    }// end registerDisconnectEvent method

    public static void endGame(MinecraftServer server)
    {
        if (!gameRunning)
        {
            return;
        }// end if

        gameRunning = false;
        roundRunning = false;

        XMasMisty.COUNTDOWN.stop();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.removeEffect(MobEffects.BLINDNESS);
        }//  end for

        restorePlayers(server);

        ORIGINAL_GAME_MODES.clear();

        PresentHuntRoles.clearRoles();

        PresentHuntTeleports.teleportEveryoneToLobby(server);

        server.getPlayerList().broadcastSystemMessage(Component.literal("Present Hunt has finished!"),false);

        TournamentManager.finishCurrentGame(server);
    }// end endGame method

    public static void startNextRound(MinecraftServer server)
    {

        if (!gameRunning || roundRunning)
        {
            return;
        }// end if
        MusicManager.playPresentHuntMusic(server);
        if (completedRounds >= 5)
        {
            endGame(server);
            return;
        }// end if

        String seekerTeam = PresentHuntRotation.getCurrentSeekerTeam();



        restorePlayers(server);

        if (!assignRoles(server, seekerTeam))
        {
            endGame(server);
            return;
        }// end if

        String displayName = xmasevent.com.misty.tournament.teams.TeamManager.TEAMS.get(seekerTeam);

        server.getPlayerList().broadcastSystemMessage(Component.literal("The " + displayName.toUpperCase() + " TEAM are the seekers!"),false);

        BlockPos hiderSpawn = PresentHuntLocations.getHiderSpawn();
        BlockPos seekerCageSpawn = PresentHuntLocations.getSeekerSpawnCage();

        if (hiderSpawn == null || seekerCageSpawn == null)
        {
            endGame(server);
            return;
        }// end if

        PresentHuntTeleports.teleportHiders(server, hiderSpawn);
        PresentHuntTeleports.teleportSeekers(server, seekerCageSpawn);

        applySeekerBlindness(server);
        roundRunning = false;

        XMasMisty.COUNTDOWN.start(server,15,"Seekers released in", PresentHuntManager::releaseSeekers);

    }// end startNextRound method

    public static void startSurvivalTracking(MinecraftServer server)
    {
        HIDER_SURVIVAL_START.clear();

        long currentTime = server.overworld().getGameTime();

        for (UUID hider : HIDER_TEAMS.keySet())
        {
            if (PresentHuntRoles.isHider(hider))
            {
                HIDER_SURVIVAL_START.put(hider, currentTime);
            }// end if
        }// end for
    }// end startSurvivalTracking method

    public static void awardHiderSurvival(MinecraftServer server, UUID hider, Boolean fullSurvivalBonus)
    {
        Long startTime = HIDER_SURVIVAL_START.remove(hider);

        if (startTime == null)
        {
            return;
        }

        long elapsedTime = server.overworld().getGameTime() - startTime;

        int completedIntervals = (int)(elapsedTime / 1200);
        int points = completedIntervals;

        if (fullSurvivalBonus)
        {
            points += 5;
        }

        if (points > 0)
        {
            ServerPlayer player = server.getPlayerList().getPlayer(hider);

            if (player != null)
            {
                TournamentLeaderboard.awardIndividualPoints(
                        server,
                        player.getScoreboardName(),
                        points
                );
            }
        }
    }

    public static void awardSeekerPoints(MinecraftServer server, ServerPlayer seeker)
    {
        TournamentLeaderboard.awardIndividualPoints(
                server,
                seeker.getScoreboardName(),
                10
        );
    }

    public static void beginHidingPhase(MinecraftServer server)
    {
        if (!gameRunning)
        {
            return;
        }// end if

        BlockPos hiderSpawn = PresentHuntLocations.getHiderSpawn();
        BlockPos seekerCageSpawn = PresentHuntLocations.getSeekerSpawnCage();

        if (hiderSpawn == null || seekerCageSpawn == null)
        {
            endGame(server);
        }// end if
        PresentHuntTeleports.teleportHiders(server, hiderSpawn);
        PresentHuntTeleports.teleportSeekers(server, seekerCageSpawn);

        applySeekerBlindness(server);

        server.getPlayerList().broadcastSystemMessage(Component.literal("Time to hide"),false);

        XMasMisty.COUNTDOWN.start(server,15,"Seekers released in", PresentHuntManager::releaseSeekers);
    }// end beginHidingPhase method
}// end class
