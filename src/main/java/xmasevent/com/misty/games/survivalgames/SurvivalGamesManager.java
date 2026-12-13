package xmasevent.com.misty.games.survivalgames;


import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.XMasMisty;
import xmasevent.com.misty.tournament.MusicManager;

public class SurvivalGamesManager
{
    private static boolean gameRunning = false;
    private static boolean gameStarted = false;

    private static MinecraftServer server;

    public static boolean isGameRunning()
    {
        return gameRunning;
    }// end

    public static boolean isGameStarted()
    {
        return gameStarted;
    }// end if

    public static void start(MinecraftServer minecraftServer)
    {
        if (gameRunning)
        {
            return;
        }// end if

        server = minecraftServer;
        gameRunning = true;
        gameStarted = false;

        SurvivalGamesChestHandler.disableLootGeneration();

        // Prepare and teleport players.
        SurvivalGamesPlayerManager.preparePlayers(server);
        SurvivalGamesEliminationManager.start(server);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6Survival Games is preparing to start!"),
                false);

        // One-minute countdown.
        XMasMisty.COUNTDOWN.start(server,60,"Survival Games starts in",SurvivalGamesManager::beginGame);
    }// end start method

    private static void beginGame(MinecraftServer minecraftServer)
    {
        if (!gameRunning)
        {
            return;
        }

        gameStarted = true;

        MusicManager.playSurvivalGamesMusic(minecraftServer);

        SurvivalGamesBarrierManager.removeAllBarriers(minecraftServer);

        SurvivalGamesPlayerManager.releasePlayers(minecraftServer);
        SurvivalGamesBorderManager.start(minecraftServer);

        SurvivalGamesChestHandler.enableLootGeneration();

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§aSurvival Games has started!"),
                false
        );
    }

    public static void stop()
    {
        if (!gameRunning)
        {
            return;
        }

        gameRunning = false;
        gameStarted = false;

        XMasMisty.COUNTDOWN.stop();

        SurvivalGamesEliminationManager.reset();
        SurvivalGamesChestHandler.reset();
        SurvivalGamesBorderManager.stop();

        if (server != null)
        {
            SurvivalGamesPlayerManager.restoreOriginalGameModes(server);

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§cSurvival Games has ended!"),
                    false
            );
        }

        server = null;
    }

    public static void handlePlayerJoin(ServerPlayer player)
    {
        if (!gameRunning)
            return;

        SurvivalGamesPlayerManager.makeLateJoinerSpectator(player);

        player.sendSystemMessage(
                Component.literal(
                        "§cSurvival Games is already underway. You are now spectating."
                )
        );
    }
}