package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.phys.Vec3;

public class BrewingSectionLocations
{
    private static final Map<String, Map<BrewingSection, Vec3>> SECTION_SPAWNS =
            new HashMap<>();

    private static final Map<String, Vec3> TEAM_STARTING_SPAWNS =
            new HashMap<>();

    public static void setSectionSpawn(String team, BrewingSection section, Vec3 pos)
    {
        SECTION_SPAWNS
                .computeIfAbsent(team.toLowerCase(), key -> new HashMap<>())
                .put(section, pos);
    }

    public static Vec3 getSectionSpawn(String team, BrewingSection section)
    {
        return SECTION_SPAWNS
                .getOrDefault(team.toLowerCase(), Map.of())
                .get(section);
    }

    public static void setTeamStartingSpawn(String team, Vec3 pos)
    {
        TEAM_STARTING_SPAWNS.put(team.toLowerCase(), pos);
    }

    public static Vec3 getTeamStartingSpawn(String team)
    {
        return TEAM_STARTING_SPAWNS.get(team.toLowerCase());
    }

    public static void reset()
    {
        SECTION_SPAWNS.clear();
        TEAM_STARTING_SPAWNS.clear();
    }
}