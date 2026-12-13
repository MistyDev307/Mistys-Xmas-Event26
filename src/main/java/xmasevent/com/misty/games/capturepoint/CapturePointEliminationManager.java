package xmasevent.com.misty.games.capturepoint;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CapturePointEliminationManager
{
    private static class MatchPlayers
    {
        private final String teamOne;
        private final String teamTwo;

        private final Map<UUID, String> playerTeams = new HashMap<>();
        private final Set<UUID> alivePlayers = new HashSet<>();
        private final Map<String, Integer> teamEliminations = new HashMap<>();

        private MatchPlayers(String teamOne, String teamTwo)
        {
            this.teamOne = teamOne;
            this.teamTwo = teamTwo;

            teamEliminations.put(teamOne, 0);
            teamEliminations.put(teamTwo, 0);
        }
    }

    private static final Map<String, MatchPlayers> MATCHES =
            new HashMap<>();

    private static final Map<UUID, String> PLAYER_ARENAS =
            new HashMap<>();

    private static final Set<UUID> ELIMINATED_PLAYERS =
            new HashSet<>();

    // Called when an arena match begins.
    public static void startMatch(
            MinecraftServer server,
            String arenaName,
            String teamOne,
            String teamTwo)
    {
        MatchPlayers match = new MatchPlayers(teamOne, teamTwo);

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            var scoreboardTeam = server.getScoreboard()
                    .getPlayersTeam(player.getScoreboardName());

            if (scoreboardTeam == null)
                continue;

            String playerTeam = scoreboardTeam.getName().toLowerCase();

            if (!playerTeam.equalsIgnoreCase(teamOne)
                    && !playerTeam.equalsIgnoreCase(teamTwo))
                continue;

            UUID uuid = player.getUUID();

            match.playerTeams.put(uuid, playerTeam);
            match.alivePlayers.add(uuid);

            PLAYER_ARENAS.put(uuid, arenaName);
            ELIMINATED_PLAYERS.remove(uuid);
        }

        MATCHES.put(arenaName, match);
    }

    // Called when a player dies or disconnects.
    public static void eliminatePlayer(
            ServerPlayer player,
            MinecraftServer server,
            UUID killerUUID)
    {
        UUID playerUUID = player.getUUID();

        String arenaName = PLAYER_ARENAS.get(playerUUID);

        if (arenaName == null)
            return;

        MatchPlayers match = MATCHES.get(arenaName);

        if (match == null)
            return;

        // Prevent duplicate eliminations.
        if (!match.alivePlayers.remove(playerUUID))
            return;

        ELIMINATED_PLAYERS.add(playerUUID);
        // Only count kills from a living player in the same arena.
        if (killerUUID != null)
        {
            String killerArena = PLAYER_ARENAS.get(killerUUID);

            if (arenaName.equals(killerArena) && isAlive(killerUUID))
            {
                String killerTeam = getPlayerTeam(killerUUID);
                String eliminatedTeam = match.playerTeams.get(playerUUID);

                if (killerTeam != null
                        && eliminatedTeam != null
                        && !killerTeam.equalsIgnoreCase(eliminatedTeam))
                {
                    match.teamEliminations.merge(killerTeam, 1, Integer::sum);

                    ServerPlayer killer = server.getPlayerList().getPlayer(killerUUID);

                    CapturePointScoring.recordElimination(server, killer);
                }
            }
        }

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(
                        player.getName().getString()
                                + " has been eliminated from "
                                + arenaName + "!"
                ),
                false
        );

        checkMatchResult(arenaName, match, server);
    }

    private static void checkMatchResult(
            String arenaName,
            MatchPlayers match,
            MinecraftServer server)
    {
        int teamOneAlive = getAliveCount(arenaName, match.teamOne);
        int teamTwoAlive = getAliveCount(arenaName, match.teamTwo);

        // Both teams eliminated: draw.
        if (teamOneAlive == 0 && teamTwoAlive == 0)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(arenaName + ": The match ended in a draw!"),
                    false
            );

            CapturePointRoundManager.finishArenaMatch(
                    arenaName,
                    CapturePointRoundManager.Result.DRAW
            );

            return;
        }

        // One team eliminated:
        // Do NOT finish the match yet.
        // The surviving team must capture the point.
        if (teamOneAlive == 0)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(
                            match.teamOne.toUpperCase()
                                    + " has been eliminated! "
                                    + match.teamTwo.toUpperCase()
                                    + " must capture the point!"
                    ),
                    false
            );
        }
        else if (teamTwoAlive == 0)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(
                            match.teamTwo.toUpperCase()
                                    + " has been eliminated! "
                                    + match.teamOne.toUpperCase()
                                    + " must capture the point!"
                    ),
                    false
            );
        }
    }
    public static int getAliveCount(String arenaName, String team)
    {
        MatchPlayers match = MATCHES.get(arenaName);

        if (match == null)
            return 0;

        int count = 0;

        for (UUID uuid : match.alivePlayers)
        {
            String playerTeam = match.playerTeams.get(uuid);

            if (playerTeam != null && playerTeam.equalsIgnoreCase(team))
                count++;
        }

        return count;
    }

    public static boolean isAlive(UUID playerUUID)
    {
        String arenaName = PLAYER_ARENAS.get(playerUUID);

        if (arenaName == null)
            return false;

        MatchPlayers match = MATCHES.get(arenaName);

        return match != null && match.alivePlayers.contains(playerUUID);
    }

    public static boolean isPlayerInMatch(UUID playerUUID)
    {
        return PLAYER_ARENAS.containsKey(playerUUID);
    }

    public static String getPlayerTeam(UUID playerUUID)
    {
        String arenaName = PLAYER_ARENAS.get(playerUUID);

        if (arenaName == null)
            return null;

        MatchPlayers match = MATCHES.get(arenaName);

        return match == null ? null : match.playerTeams.get(playerUUID);
    }

    public static void removeMatch(String arenaName)
    {
        MatchPlayers match = MATCHES.remove(arenaName);

        if (match == null)
            return;

        for (UUID uuid : match.playerTeams.keySet())
        {
            PLAYER_ARENAS.remove(uuid);
        }
    }

    public static void reset()
    {
        MATCHES.clear();
        PLAYER_ARENAS.clear();
        ELIMINATED_PLAYERS.clear();
    }

    public static boolean isEliminated(UUID playerUUID)
    {
        return ELIMINATED_PLAYERS.contains(playerUUID);
    }
    public static int getTeamEliminations(
            String arenaName,
            String team)
    {
        MatchPlayers match = MATCHES.get(arenaName);

        if (match == null)
            return 0;

        return match.teamEliminations.getOrDefault(team, 0);
    }

    public static String getPlayerArena(UUID playerUUID)
    {
        return PLAYER_ARENAS.get(playerUUID);
    }
}