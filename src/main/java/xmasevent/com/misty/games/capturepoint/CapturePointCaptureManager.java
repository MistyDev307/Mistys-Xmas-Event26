package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.HashMap;
import java.util.Map;

public class CapturePointCaptureManager
{
    private static final int NORMAL_CAPTURE_TIME = 45 * 20;
    private static final int ELIMINATED_CAPTURE_TIME = 10 * 20;

    private static final Map<String, Integer> CAPTURE_PROGRESS = new HashMap<>();

    private static boolean captureActive = false;

    public static void start()
    {
        CAPTURE_PROGRESS.clear();

        CAPTURE_PROGRESS.put("red", 0);
        CAPTURE_PROGRESS.put("blue", 0);
        CAPTURE_PROGRESS.put("green", 0);
        CAPTURE_PROGRESS.put("purple", 0);
        CAPTURE_PROGRESS.put("yellow", 0);

        captureActive = true;
    }

    public static void tick(MinecraftServer server)
    {
        if (!captureActive || !CapturePointMatchManager.isMatchRunning())
            return;

        BlockPos center = CapturePointLocations.getCapturePoint();

        if (center == null)
            return;

        String teamOne = getCurrentTeamOne();
        String teamTwo = getCurrentTeamTwo();

        if (teamOne == null || teamTwo == null)
            return;

        boolean teamOneInside = false;
        boolean teamTwoInside = false;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!CapturePointPlayerManager.isParticipant(player.getUUID()))
                continue;

            if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR)
                continue;

            if (!isInsideCaptureArea(player, center))
                continue;

            String playerTeam =
                    CapturePointPlayerManager.getPlayerTeam(player.getUUID());

            if (teamOne.equals(playerTeam))
                teamOneInside = true;

            if (teamTwo.equals(playerTeam))
                teamTwoInside = true;
        }

        // Both teams contesting the point: pause progress.
        if (teamOneInside && teamTwoInside)
            return;

        // Neither team is controlling the point.
        if (!teamOneInside && !teamTwoInside)
            return;

        String capturingTeam = teamOneInside ? teamOne : teamTwo;
        String opposingTeam = teamOneInside ? teamTwo : teamOne;

        int opposingPlayersAlive = getAlivePlayers(server, opposingTeam);

        int requiredTime = opposingPlayersAlive == 0
                ? ELIMINATED_CAPTURE_TIME
                : NORMAL_CAPTURE_TIME;

        int progress = CAPTURE_PROGRESS.getOrDefault(capturingTeam, 0) + 1;

        CAPTURE_PROGRESS.put(capturingTeam, progress);

        if (progress >= requiredTime)
        {
            captureActive = false;

            CapturePointMatchManager.finishMatch(
                    teamOneInside
                            ? CapturePointMatchManager.Result.TEAM_ONE_WIN
                            : CapturePointMatchManager.Result.TEAM_TWO_WIN
            );
        }
    }

    private static boolean isInsideCaptureArea(
            ServerPlayer player,
            BlockPos center)
    {
        BlockPos playerPos = player.blockPosition();

        return playerPos.getX() >= center.getX() - 2
                && playerPos.getX() <= center.getX() + 2
                && playerPos.getZ() >= center.getZ() - 2
                && playerPos.getZ() <= center.getZ() + 2
                && playerPos.getY() >= center.getY() + 1
                && playerPos.getY() <= center.getY() + 2;
    }

    private static int getAlivePlayers(
            MinecraftServer server,
            String team)
    {
        int alive = 0;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!CapturePointPlayerManager.isParticipant(player.getUUID()))
                continue;

            if (!team.equals(
                    CapturePointPlayerManager.getPlayerTeam(player.getUUID())))
                continue;

            if (player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR)
                alive++;
        }

        return alive;
    }

    private static String getCurrentTeamOne()
    {
        return CapturePointMatchManager.getCurrentTeamOne();
    }

    private static String getCurrentTeamTwo()
    {
        return CapturePointMatchManager.getCurrentTeamTwo();
    }

    public static int getProgress(String team)
    {
        return CAPTURE_PROGRESS.getOrDefault(team.toLowerCase(), 0);
    }

    public static void stop()
    {
        captureActive = false;
        CAPTURE_PROGRESS.clear();
    }
}