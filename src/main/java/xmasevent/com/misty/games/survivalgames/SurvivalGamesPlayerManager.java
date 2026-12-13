package xmasevent.com.misty.games.survivalgames;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SurvivalGamesPlayerManager
{
    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();

    public static void preparePlayers(MinecraftServer server)
    {
        ORIGINAL_GAME_MODES.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PlayerTeam team = server.getScoreboard()
                    .getPlayersTeam(player.getScoreboardName());

            if (team == null)
            {
                continue;
            }

            var spawn = SurvivalGamesLocations.getSpawn(team.getName());

            if (spawn == null)
            {
                continue;
            }

            // Save the player's original game mode.
            ORIGINAL_GAME_MODES.put(
                    player.getUUID(),
                    player.gameMode.getGameModeForPlayer()
            );

            // Clear inventory.
            player.getInventory().clearContent();

            // Set Adventure mode during the countdown.
            player.setGameMode(GameType.ADVENTURE);

            // Teleport to their team spawn.
            player.teleportTo(spawn.getX() + 0.5,spawn.getY(),spawn.getZ() + 0.5);
        }// end for
    }// end preparePlayers method

    public static void releasePlayers(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (ORIGINAL_GAME_MODES.containsKey(player.getUUID()))
            {
                player.setGameMode(GameType.SURVIVAL);
            }// end if
        }// end for
    }// end releasePlayers method

    public static void restoreOriginalGameModes(MinecraftServer server)
    {
        for (Map.Entry<UUID, GameType> entry : ORIGINAL_GAME_MODES.entrySet())
        {
            ServerPlayer player = server.getPlayerList()
                    .getPlayer(entry.getKey());

            if (player != null)
            {
                player.setGameMode(entry.getValue());
            }// end if
        }// end for

        ORIGINAL_GAME_MODES.clear();
    }// end restoreOriginalGameModes method

    public static void makeLateJoinerSpectator(ServerPlayer player)
    {
        ORIGINAL_GAME_MODES.putIfAbsent(
                player.getUUID(),
                player.gameMode.getGameModeForPlayer()
        );

        player.setGameMode(GameType.SPECTATOR);
    }
}// end class