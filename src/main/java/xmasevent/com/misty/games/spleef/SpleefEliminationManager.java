package xmasevent.com.misty.games.spleef;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.*;


public class SpleefEliminationManager
{
    private static final Set<UUID> ELIMINATED = new HashSet<>();
    private static final Map<UUID, String> PLAYER_TEAMS = new HashMap<>();

    public static void startRound(MinecraftServer server)
    {
        ELIMINATED.clear();
        PLAYER_TEAMS.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!SpleefPlayerManager.isParticipant(player))
                continue;

            var team = server.getScoreboard()
                    .getPlayersTeam(player.getScoreboardName());

            if (team != null)
                PLAYER_TEAMS.put(player.getUUID(), team.getName());
        }
    }

    public static boolean isEliminated(ServerPlayer player)
    {
        return ELIMINATED.contains(player.getUUID());
    }

    public static void tick(MinecraftServer server)
    {
        if (!SpleefManager.isGameRunning()
                || !SpleefManager.isGameStarted())
            return;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!PLAYER_TEAMS.containsKey(player.getUUID())
                    || ELIMINATED.contains(player.getUUID()))
                continue;

            if (player.getY() <= SpleefArenaConfig.SCULK_Y_LEVEL + 1)
            {
                eliminate(player, server);
            }
        }

        checkRemainingTeams(server);
    }

    private static void eliminate(ServerPlayer player, MinecraftServer server)
    {
        if (!ELIMINATED.add(player.getUUID()))
            return;

        player.setGameMode(GameType.SPECTATOR);

        SpleefScoring.awardSurvivalPoints(server);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§c" + player.getName().getString()
                        + " has been eliminated!"),
                false
        );
    }

    private static void checkRemainingTeams(MinecraftServer server)
    {
        Set<String> remainingTeams = new HashSet<>();

        for (Map.Entry<UUID, String> entry : PLAYER_TEAMS.entrySet())
        {
            UUID uuid = entry.getKey();
            String teamName = entry.getValue();

            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player != null && !ELIMINATED.contains(uuid))
                remainingTeams.add(teamName);
        }

        Set<String> newlyEliminatedTeams = new HashSet<>();

        for (String teamName : PLAYER_TEAMS.values().stream().distinct().toList())
        {
            if (!remainingTeams.contains(teamName))
            {
                newlyEliminatedTeams.add(teamName);
            }
        }

        SpleefPlacementManager.eliminateTeams(
                server,
                newlyEliminatedTeams
        );

        if (remainingTeams.size() == 1)
        {
            String winner = remainingTeams.iterator().next();

            SpleefPlacementManager.awardWinner(server, winner);

            SpleefManager.finishRound(server);
        }
        else if (remainingTeams.isEmpty())
        {
            SpleefManager.finishRound(server);
        }
    }

    public static void eliminateBySnowball(
            ServerPlayer target,
            ServerPlayer attacker,
            MinecraftServer server)
    {
        if (!SpleefPlayerManager.isParticipant(target)
                || !SpleefPlayerManager.isParticipant(attacker))
            return;

        if (ELIMINATED.contains(target.getUUID()))
            return;

        if (ELIMINATED.add(target.getUUID()))
        {
            target.setGameMode(GameType.SPECTATOR);

            SpleefScoring.awardKill(server, attacker);
            SpleefScoring.awardSurvivalPoints(server);

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§c" + target.getName().getString()
                            + " was eliminated by "
                            + attacker.getName().getString() + "!"),
                    false
            );
        }
    }

    public static void handleDisconnect(
            ServerPlayer player,
            MinecraftServer server)
    {
        if (!SpleefManager.isGameRunning()
                || !SpleefManager.isGameStarted())
            return;

        if (!PLAYER_TEAMS.containsKey(player.getUUID())
                || ELIMINATED.contains(player.getUUID()))
            return;

        eliminate(player, server);
    }
}