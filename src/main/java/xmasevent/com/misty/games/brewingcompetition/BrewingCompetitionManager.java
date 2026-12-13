package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.tournament.MusicManager;

public class BrewingCompetitionManager
{
    private static boolean running = false;

    private static MinecraftServer server;

    public static boolean isRunning()
    {
        return running;
    }

    public static void start(MinecraftServer minecraftServer)
    {
        if (running)
        {
            return;
        }

        // Reset previous game data
        BrewingIngredientSpawnManager.reset();
        BrewingChestManager.reset();
        BrewingNetherWartManager.reset();
        BrewingCompetitionLocations.reset();
        BrewingSubmissionManager.reset();
        BrewingTeamScoreManager.reset();
        BrewingOrderManager.reset();
        BrewingOrderSubmissionManager.reset();

        // Register section locations
        BrewingCompetitionLocationSetup.registerLocations();

        // Scan all locations
        BrewingIngredientLocationScanner.scan(minecraftServer);
        BrewingChestLocationScanner.scan(minecraftServer);
        BrewingNetherWartLocationScanner.scan(minecraftServer);
        BrewingStationLocationScanner.scan(minecraftServer);




        server = minecraftServer;
        running = true;
        MusicManager.playBrewingCompetitionMusic(minecraftServer);


        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            BrewingTeamManager.registerPlayerFromTournament(player, server);
        }

        BrewingSectionSelectionManager.reset();
        BrewingSectionSelectionTimer.start(server);

    }

    public static void end()
    {
        if (!running)
        {
            return;
        }


        BrewingCompetitionTimer.reset();
        BrewingIngredientSpawnManager.reset();
        BrewingChestManager.reset();
        BrewingNetherWartManager.reset();
        BrewingSubmissionManager.reset();
        BrewingTeamScoreManager.reset();
        BrewingOrderManager.reset();
        BrewingOrderSubmissionManager.reset();
        BrewingCompetitionLocations.reset();
        BrewingSectionSelectionTimer.reset();
        BrewingSectionSelectionManager.reset();

        MusicManager.stopMusic(server);

        running = false;
        server = null;



    }

    public static void reset()
    {
        running = false;
        server = null;

        BrewingSectionSelectionTimer.reset();
        BrewingSectionSelectionManager.reset();
    }

    public static MinecraftServer getServer()
    {
        return server;
    }
}