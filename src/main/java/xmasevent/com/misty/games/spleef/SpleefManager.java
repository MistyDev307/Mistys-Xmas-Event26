package xmasevent.com.misty.games.spleef;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import xmasevent.com.misty.XMasMisty;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.tournament.MusicManager;
import xmasevent.com.misty.tournament.TournamentManager;


public class SpleefManager
{
    private static boolean gameRunning = false;
    private static boolean gameStarted = false;

    private static MinecraftServer server;

    private static int currentRound = 0;

    public static boolean isGameRunning()
    {
        return gameRunning;
    }

    public static boolean isGameStarted()
    {
        return gameStarted;
    }

    public static int getCurrentRound()
    {
        return currentRound;
    }

    public static void start(MinecraftServer minecraftServer)
    {
        if (gameRunning)
            return;

        server = minecraftServer;
        gameRunning = true;
        gameStarted = false;
        currentRound = 0;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§bSpleef is preparing to start!"),
                false
        );

        beginRound();
    }

    private static void beginRound()
    {

        if (!gameRunning)
            return;

        if (currentRound >= 3)
        {
            stop();
            return;
        }

        currentRound++;
        gameStarted = false;

        SpleefPlayerManager.preparePlayers(server, currentRound - 1);
        SpleefEliminationManager.startRound(server);
        SpleefPlacementManager.startRound();

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§b========== SPLEEF =========="),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eROUND " + currentRound + " OF 3"),
                false
        );

        XMasMisty.COUNTDOWN.start(
                server,
                10,
                "Round " + currentRound + " starts in",
                SpleefManager::beginGame
        );
    }

    private static void beginGame(MinecraftServer minecraftServer)
    {
        if (!gameRunning)
            return;

        gameStarted = true;
        MusicManager.playSpleefMusic(minecraftServer);

        SpleefPlayerManager.releasePlayers(minecraftServer);
        SpleefToolManager.giveShovels(minecraftServer);

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§aRound " + currentRound + " has started!"),
                false
        );

        XMasMisty.COUNTDOWN.start(
                minecraftServer,
                300,
                "Round " + currentRound + " ends in",
                SpleefManager::finishRound
        );
    }

    public static void finishRound(MinecraftServer minecraftServer)
    {
        if (!gameRunning || !gameStarted)
            return;

        gameStarted = false;

        XMasMisty.COUNTDOWN.stop();

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§cRound " + currentRound + " has ended!"),
                false
        );

        if (currentRound >= 3)
        {
            stop();

            TournamentManager.finishCurrentGame(minecraftServer);

            return;
        }

        XMasMisty.COUNTDOWN.start(
                minecraftServer,
                15,
                "Next round starts in",
                server -> beginRound()
        );
    }

    public static void stop()
    {
        if (!gameRunning)
            return;

        gameRunning = false;
        gameStarted = false;

        XMasMisty.COUNTDOWN.stop();

        if (server != null)
        {
            SpleefPlayerManager.restorePlayers(server);

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§cSpleef has ended!"),
                    false
            );
        }

        currentRound = 0;
        server = null;
    }

    public static void handlePlayerJoin(ServerPlayer player)
    {
        if (!gameRunning)
            return;

        SpleefPlayerManager.makeLateJoinerSpectator(player);

        player.sendSystemMessage(
                Component.literal("§cSpleef is already underway. You are now spectating.")
        );
    }
}