package xmasevent.com.misty.games.blockparty;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import xmasevent.com.misty.XMasMisty;
import xmasevent.com.misty.tournament.TournamentManager;
import net.minecraft.server.level.ServerPlayer;
import xmasevent.com.misty.tournament.MusicManager;

public class BlockPartyManager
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

    public static void start(MinecraftServer minecraftServer)
    {
        if (gameRunning)
            return;

        server = minecraftServer;

        gameRunning = true;
        gameStarted = false;
        currentRound = 0;

        BlockPartyPlayerManager.preparePlayers(server);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§bBlock Party is preparing to start!"),
                false
        );

        beginRound();
    }

    private static void beginRound()
    {
        if (!gameRunning)
            return;

        if (currentRound >= BlockPartyArenaConfig.TOTAL_ROUNDS)
        {
            stop();
            return;
        }

        currentRound++;
        gameStarted = false;

        BlockPartyEliminationManager.startRound(server);

        BlockPartyPlayerManager.prepareForNextRound(server);

        BlockPartyPlayerManager.teleportPlayers(server);

        BlockPartyFloorManager.generateFloor(server);


        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6========== BLOCK PARTY =========="),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eROUND " + currentRound + " OF "
                        + BlockPartyArenaConfig.TOTAL_ROUNDS),
                false
        );

        XMasMisty.COUNTDOWN.start(
                server,
                5,
                "Round " + currentRound + " starts in",
                BlockPartyManager::beginGame
        );
    }

    private static void beginGame(MinecraftServer minecraftServer)
    {
        if (!gameRunning)
            return;

        gameStarted = true;

        MusicManager.playBlockPartyMusic(minecraftServer);

        BlockPartyColourCycleManager.start(minecraftServer);

        BlockPartyPlayerManager.releasePlayers(minecraftServer);

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§aRound " + currentRound + " has started!"),
                false
        );

        XMasMisty.COUNTDOWN.start(
                minecraftServer,
                BlockPartyArenaConfig.ROUND_DURATION,
                "Round " + currentRound + " ends in",
                BlockPartyManager::finishRound
        );
    }

    public static void finishRound(MinecraftServer minecraftServer)
    {
        if (!gameRunning || !gameStarted)
            return;

        BlockPartyColourCycleManager.awardFinalSurvivalInterval(minecraftServer);
        gameStarted = false;
        BlockPartyScoring.awardRoundPoints(minecraftServer);
        BlockPartyColourCycleManager.stop();

        XMasMisty.COUNTDOWN.stop();

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§cRound " + currentRound + " has ended!"),
                false
        );

        if (currentRound >= BlockPartyArenaConfig.TOTAL_ROUNDS)
        {
            stop();
            TournamentManager.finishCurrentGame(minecraftServer);
            return;
        }

        XMasMisty.COUNTDOWN.start(
                minecraftServer,
                10,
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
        BlockPartyColourCycleManager.stop();

        XMasMisty.COUNTDOWN.stop();

        if (server != null)
        {
            MusicManager.stopMusic(server);

            BlockPartyPlayerManager.restorePlayers(server);

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§cBlock Party has ended!"),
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

        BlockPartyPlayerManager.makeLateJoinerSpectator(player);
    }
}