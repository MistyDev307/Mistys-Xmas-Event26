package xmasevent.com.misty.games.blockparty;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BlockPartyEliminationManager
{
    private static final Set<UUID> ELIMINATED = new HashSet<>();
    private static final Map<UUID, String> PLAYER_TEAMS = new HashMap<>();

    public static void startRound(MinecraftServer server)
    {
        ELIMINATED.clear();
        PLAYER_TEAMS.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            var team = server.getScoreboard()
                    .getPlayersTeam(player.getScoreboardName());

            if (team != null)
            {
                PLAYER_TEAMS.put(player.getUUID(), team.getName());
            }
        }
    }

    public static void tick(MinecraftServer server)
    {
        if (!BlockPartyManager.isGameRunning()
                || !BlockPartyManager.isGameStarted())
            return;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!PLAYER_TEAMS.containsKey(player.getUUID())
                    || ELIMINATED.contains(player.getUUID()))
                continue;

            if (player.getY() <= BlockPartyArenaConfig.SCULK_Y)
            {
                eliminate(player, server);
            }
        }
    }

    private static void eliminate(ServerPlayer player, MinecraftServer server)
    {
        if (!ELIMINATED.add(player.getUUID()))
            return;

        player.setGameMode(GameType.SPECTATOR);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§c" + player.getName().getString()
                        + " has been eliminated!"),
                false
        );
    }

    public static boolean isEliminated(ServerPlayer player)
    {
        return ELIMINATED.contains(player.getUUID());
    }

    public static String getPlayerTeam(UUID uuid)
    {
        return PLAYER_TEAMS.get(uuid);
    }

    public static int getSurvivorCount(String teamName, MinecraftServer server)
    {
        int survivors = 0;

        for (Map.Entry<UUID, String> entry : PLAYER_TEAMS.entrySet())
        {
            if (!entry.getValue().equals(teamName)
                    || ELIMINATED.contains(entry.getKey()))
                continue;

            if (server.getPlayerList().getPlayer(entry.getKey()) != null)
            {
                survivors++;
            }
        }

        return survivors;
    }

    public static void reset()
    {
        ELIMINATED.clear();
        PLAYER_TEAMS.clear();
    }
}