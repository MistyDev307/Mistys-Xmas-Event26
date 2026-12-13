package xmasevent.com.misty.games.capturepoint;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class CapturePointManager
{
    private static MinecraftServer server;

    private static boolean gameRunning = false;

    public static boolean start(MinecraftServer minecraftServer)
    {
        if (gameRunning)
            return false;

        // Make sure the arena is configured.
        if (!CapturePointLocations.isCapturePointConfigured()
                || !CapturePointLocations.areSpawnsConfigured())
        {
            minecraftServer.getPlayerList().broadcastSystemMessage(
                    Component.literal(
                            "§cCapture Point cannot start: arena locations are missing!"
                    ),
                    false
            );

            return false;
        }

        server = minecraftServer;
        gameRunning = true;

        CapturePointScoring.initialize(minecraftServer);

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§6========== CAPTURE POINT =========="),
                false
        );

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§eThe Capture Point tournament is starting!"),
                false
        );

        CapturePointRoundManager.start(minecraftServer);

        return true;
    }

    public static void stop()
    {
        if (!gameRunning)
            return;

        gameRunning = false;

        CapturePointRoundManager.stop();
        CapturePointPlayerManager.reset();
        CapturePointScoring.reset();

        if (server != null)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§cCapture Point has ended!"),
                    false
            );
        }

        server = null;
    }

    public static boolean isGameRunning()
    {
        return gameRunning;
    }

    public static MinecraftServer getServer()
    {
        return server;
    }
}