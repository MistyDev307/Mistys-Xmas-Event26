package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.world.phys.Vec3;

public class BrewingCompetitionLocationSetup
{
    public static void registerLocations()
    {
        // BLUE
        registerTeam(
                "blue",
                new Vec3(39.98, -50.00, 2070.10),
                new Vec3(32.13, -50.00, 2070.75),
                new Vec3(40.36, -50.00, 2062.20),
                new Vec3(46.36, -50.00, 2070.51)
        );

        // GREEN
        registerTeam(
                "green",
                new Vec3(-35.09, -50.00, 2070.51),
                new Vec3(-42.61, -50.00, 2070.52),
                new Vec3(-35.01, -50.00, 2063.20),
                new Vec3(-28.99, -50.00, 2070.04)
        );

        // PURPLE
        registerTeam(
                "purple",
                new Vec3(-107.90, -50.00, 2070.10),
                new Vec3(-114.63, -50.00, 2069.97),
                new Vec3(-108.03, -50.00, 2063.48),
                new Vec3(-102.13, -50.00, 2070.27)
        );

        // RED
        registerTeam(
                "red",
                new Vec3(-180.76, -50.00, 2070.20),
                new Vec3(-187.70, -50.00, 2069.78),
                new Vec3(-180.96, -50.00, 2063.40),
                new Vec3(-174.69, -50.00, 2069.76)
        );

        // YELLOW
        registerTeam(
                "yellow",
                new Vec3(-261.04, -50.00, 2070.16),
                new Vec3(-267.94, -50.00, 2070.33),
                new Vec3(-261.10, -50.00, 2063.44),
                new Vec3(-254.77, -50.00, 2070.40)
        );
    }

    private static void registerTeam(
            String team,
            Vec3 spawn,
            Vec3 nature,
            Vec3 cave,
            Vec3 nether
    )
    {
        BrewingSectionLocations.setTeamStartingSpawn(team, spawn);

        BrewingSectionLocations.setSectionSpawn(
                team, BrewingSection.NATURE, nature
        );

        BrewingSectionLocations.setSectionSpawn(
                team, BrewingSection.CAVE, cave
        );

        BrewingSectionLocations.setSectionSpawn(
                team, BrewingSection.NETHER, nether
        );

        // Brewing and Spruce Planks share the team's starting location.
        BrewingSectionLocations.setSectionSpawn(
                team, BrewingSection.BREWING, spawn
        );
    }
}