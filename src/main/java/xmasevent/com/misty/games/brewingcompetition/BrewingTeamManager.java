package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import xmasevent.com.misty.tournament.teams.TeamManager;
import net.minecraft.server.MinecraftServer;

public class BrewingTeamManager
{
    private static final Map<UUID, String> PLAYER_TEAMS = new HashMap<>();

    public static void registerPlayer(ServerPlayer player, String team)
    {
        PLAYER_TEAMS.put(player.getUUID(), team.toLowerCase());
    }

    public static String getTeam(ServerPlayer player)
    {
        return PLAYER_TEAMS.get(player.getUUID());
    }

    public static void removePlayer(ServerPlayer player)
    {
        PLAYER_TEAMS.remove(player.getUUID());
    }

    public static void reset()
    {
        PLAYER_TEAMS.clear();
    }

    public static void registerPlayerFromTournament(ServerPlayer player, MinecraftServer server)
    {
        var playerTeam = server.getScoreboard().getPlayersTeam(player.getScoreboardName());

        if (playerTeam == null)
        {
            return;
        }

        String team = playerTeam.getName();

        if (TeamManager.TEAMS.containsKey(team))
        {
            registerPlayer(player, team);
        }
    }
}