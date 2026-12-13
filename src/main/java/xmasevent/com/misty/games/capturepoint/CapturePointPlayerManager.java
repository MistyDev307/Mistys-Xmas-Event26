package xmasevent.com.misty.games.capturepoint;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

public class CapturePointPlayerManager
{
    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();
    private static final Map<UUID, String> PLAYER_TEAMS = new HashMap<>();
    private static final Set<UUID> ALIVE_PLAYERS = new HashSet<>();

    private static MinecraftServer server;

    private static boolean matchActive = false;

    private static final int[][] SPAWN_OFFSETS =
            {
                    {-1, -1},
                    {1, -1},
                    {-1, 1},
                    {1, 1}
            };

    public static void prepareMatch(
            MinecraftServer minecraftServer,
            String teamOne,
            String teamTwo)
    {
        server = minecraftServer;

        ORIGINAL_GAME_MODES.clear();
        PLAYER_TEAMS.clear();
        ALIVE_PLAYERS.clear();

        matchActive = true;

        prepareTeam(teamOne);
        prepareTeam(teamTwo);
    }

    private static void prepareTeam(String teamName)
    {
        var spawn = CapturePointLocations.getTeamSpawn(teamName);

        if (spawn == null)
        {
            throw new IllegalStateException(
                    "No spawn configured for team: " + teamName
            );
        }

        int playerIndex = 0;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PlayerTeam playerTeam = server.getScoreboard()
                    .getPlayersTeam(player.getScoreboardName());

            if (playerTeam == null ||
                    !playerTeam.getName().equalsIgnoreCase(teamName))
                continue;

            if (playerIndex >= SPAWN_OFFSETS.length)
            {
                throw new IllegalStateException(
                        "Team " + teamName + " has more than four players!"
                );
            }

            UUID uuid = player.getUUID();

            ORIGINAL_GAME_MODES.put(
                    uuid,
                    player.gameMode.getGameModeForPlayer()
            );

            PLAYER_TEAMS.put(uuid, teamName.toLowerCase());
            ALIVE_PLAYERS.add(uuid);
            player.setGameMode(GameType.ADVENTURE);

            int offsetX = SPAWN_OFFSETS[playerIndex][0];
            int offsetZ = SPAWN_OFFSETS[playerIndex][1];

            player.teleportTo(
                    spawn.getX() + offsetX + 0.5,
                    spawn.getY(),
                    spawn.getZ() + offsetZ + 0.5
            );

            playerIndex++;
        }
    }

    public static void releasePlayers()
    {
        if (!matchActive)
            return;

        for (UUID uuid : PLAYER_TEAMS.keySet())
        {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player != null)
                player.setGameMode(GameType.SURVIVAL);
        }
    }

    public static boolean eliminatePlayer(UUID uuid)
    {
        if (!matchActive || !ALIVE_PLAYERS.remove(uuid))
            return false;

        ServerPlayer player = server.getPlayerList().getPlayer(uuid);

        if (player != null)
            player.setGameMode(GameType.SPECTATOR);

        return true;
    }

    public static boolean isParticipant(UUID uuid)
    {
        return PLAYER_TEAMS.containsKey(uuid);
    }

    public static String getPlayerTeam(UUID uuid)
    {
        return PLAYER_TEAMS.get(uuid);
    }

    public static void restorePlayers()
    {
        if (server == null)
            return;

        for (Map.Entry<UUID, GameType> entry : ORIGINAL_GAME_MODES.entrySet())
        {
            ServerPlayer player = server.getPlayerList()
                    .getPlayer(entry.getKey());

            if (player != null)
                player.setGameMode(entry.getValue());
        }

        ORIGINAL_GAME_MODES.clear();
        PLAYER_TEAMS.clear();
        ALIVE_PLAYERS.clear();

        matchActive = false;
        server = null;
    }

    public static void reset()
    {
        restorePlayers();
    }

    public static boolean isAlive(UUID uuid)
    {
        return ALIVE_PLAYERS.contains(uuid);
    }

    public static int getAliveCount(String team)
    {
        int count = 0;

        for (UUID uuid : ALIVE_PLAYERS)
        {
            if (team.equalsIgnoreCase(PLAYER_TEAMS.get(uuid)))
                count++;
        }

        return count;
    }
}