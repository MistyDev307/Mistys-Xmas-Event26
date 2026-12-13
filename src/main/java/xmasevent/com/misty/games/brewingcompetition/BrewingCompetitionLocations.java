package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BrewingCompetitionLocations
{
    private static final Map<String, List<BlockPos>> TEAM_BREWING_STATIONS = new HashMap<>();

    public static void registerBrewingStation(String team, BlockPos pos)
    {
        TEAM_BREWING_STATIONS
                .computeIfAbsent(team.toLowerCase(), key -> new ArrayList<>())
                .add(pos.immutable());
    }

    public static List<BlockPos> getBrewingStations(String team)
    {
        return TEAM_BREWING_STATIONS.getOrDefault(
                team.toLowerCase(),
                List.of()
        );
    }

    public static void reset()
    {
        TEAM_BREWING_STATIONS.clear();
    }
}