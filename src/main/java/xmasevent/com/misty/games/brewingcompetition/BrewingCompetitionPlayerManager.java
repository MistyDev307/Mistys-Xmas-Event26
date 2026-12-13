package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import java.util.List;

public class BrewingCompetitionPlayerManager
{
    public static boolean preparePlayers(MinecraftServer server)
    {
        BrewingTeamManager.reset();



        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            BrewingTeamManager.registerPlayerFromTournament(player, server);

            String team = BrewingTeamManager.getTeam(player);

            if (team == null)
            {
                continue;
            }


        }

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            BrewingTeamManager.registerPlayerFromTournament(player, server);

            String team = BrewingTeamManager.getTeam(player);

            if (team == null)
            {
                continue;
            }
        }


        BrewingStationManager.reset();

        for (String team : new String[]{"red", "blue", "green", "purple", "yellow"})
        {
            List<ServerPlayer> teamPlayers = new ArrayList<>();

            for (ServerPlayer player : server.getPlayerList().getPlayers())
            {
                if (team.equals(BrewingTeamManager.getTeam(player)))
                {
                    teamPlayers.add(player);
                }
            }

            List<BlockPos> stations = BrewingCompetitionLocations.getBrewingStations(team);

            if (stations.size() != 4)
            {
                server.getPlayerList().broadcastSystemMessage(
                        net.minecraft.network.chat.Component.literal(
                                "Brewing Competition: " + team + " has " + stations.size()
                                        + " brewing stands instead of 4!"
                        ),
                        false
                );

                return false;
            }

            for (int i = 0; i < Math.min(teamPlayers.size(), stations.size()); i++)
            {
                BrewingStationManager.assignStation(
                        stations.get(i),
                        teamPlayers.get(i).getUUID()
                );
            }
        }


        return true;
    }
}