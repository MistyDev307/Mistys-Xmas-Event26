package xmasevent.com.misty.games.survivalgames;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import xmasevent.com.misty.tournament.TournamentLeaderboard;
import xmasevent.com.misty.tournament.TournamentManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.world.level.GameType;

import java.util.*;

public class SurvivalGamesEliminationManager
{
    private static final Set<UUID> ALIVE_PLAYERS = new HashSet<>();
    private static final Map<UUID, String> PLAYER_TEAMS = new HashMap<>();

    private static MinecraftServer server;
    private static boolean active = false;
    private static boolean winnerDeclared = false;

    // Called when Survival Games begins preparing.
    public static void start(MinecraftServer minecraftServer)
    {
        server = minecraftServer;

        ALIVE_PLAYERS.clear();
        PLAYER_TEAMS.clear();

        active = true;
        winnerDeclared = false;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PlayerTeam team = server.getScoreboard()
                    .getPlayersTeam(player.getScoreboardName());

            if (team == null)
                continue;

            UUID uuid = player.getUUID();

            ALIVE_PLAYERS.add(uuid);
            PLAYER_TEAMS.put(uuid, team.getName());
        }
    }

    // Register death and disconnect events.
    public static void registerEvents()
    {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) ->
        {
            if (!(entity instanceof ServerPlayer player))
                return;

            ServerPlayer killer = null;

            if (damageSource.getEntity() instanceof ServerPlayer attackingPlayer)
                killer = attackingPlayer;

            eliminatePlayer(player.getUUID(), killer);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, minecraftServer) ->
        {
            eliminatePlayer(handler.player.getUUID(), null);
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
        {
            if (active && !isAlive(newPlayer.getUUID()))
            {
                newPlayer.setGameMode(GameType.SPECTATOR);

                newPlayer.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal(
                                "§cYou have been eliminated! You are now spectating."
                        )
                );
            }
        });
    }

    private static void eliminatePlayer(UUID playerUUID, ServerPlayer killer)
    {
        if (!active || !ALIVE_PLAYERS.remove(playerUUID))
            return;

        String eliminatedTeam = PLAYER_TEAMS.get(playerUUID);

        // Everyone still alive earns 10 points.
        awardAlivePlayers(10);

        // The killer's team earns 20 points.
        // The killer earns 20 individual points.
        if (killer != null && ALIVE_PLAYERS.contains(killer.getUUID()))
        {
            TournamentLeaderboard.awardIndividualPoints(
                    server,
                    killer.getScoreboardName(),
                    20
            );
        }

        // Check whether the eliminated player was the last
        // surviving member of their team.
        if (eliminatedTeam != null && isTeamEliminated(eliminatedTeam))
        {
            awardAlivePlayers(15);

            server.getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§cThe " + eliminatedTeam.toUpperCase() +
                                    " team has been eliminated!"
                    ),
                    false
            );
        }

        checkForWinner();
    }

    private static boolean isTeamEliminated(String teamName)
    {
        for (UUID uuid : ALIVE_PLAYERS)
        {
            if (teamName.equals(PLAYER_TEAMS.get(uuid)))
                return false;
        }

        return true;
    }

    private static void awardAlivePlayers(int points)
    {
        for (UUID uuid : ALIVE_PLAYERS)
        {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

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

    private static void checkForWinner()
    {
        if (winnerDeclared || !active)
            return;

        Set<String> survivingTeams = new HashSet<>();

        for (UUID uuid : ALIVE_PLAYERS)
        {
            String team = PLAYER_TEAMS.get(uuid);

            if (team != null)
                survivingTeams.add(team);
        }

        if (survivingTeams.size() > 1)
            return;

        winnerDeclared = true;
        active = false;

        // Preserve the server reference before resetting anything.
        MinecraftServer gameServer = server;

        if (survivingTeams.size() == 1)
        {
            String winningTeam = survivingTeams.iterator().next();

            TournamentLeaderboard.awardPoints(
                    gameServer,
                    winningTeam,
                    75
            );

            gameServer.getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§6" + winningTeam.toUpperCase() +
                                    " TEAM WINS SURVIVAL GAMES!"
                    ),
                    false
            );
        }
        else
        {
            gameServer.getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§cSurvival Games ended with no surviving teams!"
                    ),
                    false
            );
        }

        SurvivalGamesManager.stop();

        TournamentManager.finishCurrentGame(gameServer);
    }

    public static boolean isAlive(UUID uuid)
    {
        return ALIVE_PLAYERS.contains(uuid);
    }

    public static void reset()
    {
        active = false;
        winnerDeclared = false;

        ALIVE_PLAYERS.clear();
        PLAYER_TEAMS.clear();

        server = null;
    }
}// end class