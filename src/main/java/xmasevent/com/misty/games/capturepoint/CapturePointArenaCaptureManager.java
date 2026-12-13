package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.HashMap;
import java.util.Map;

public class CapturePointArenaCaptureManager
{
    private static final int NORMAL_CAPTURE_TIME = 45 * 20;
    private static final int ELIMINATED_CAPTURE_TIME = 10 * 20;

    private static class CaptureState
    {
        private int progress = 0;
        private String capturingTeam = null;
        private boolean contested = false;
        private String progressTeam = null;

        private int timeRemaining = 3 * 60 * 20;
    }

    private static final Map<String, CaptureState> STATES =
            new HashMap<>();

    public static void start(String arenaName)
    {
        STATES.put(arenaName, new CaptureState());
    }

    public static void tick(MinecraftServer server)
    {
        if (!CapturePointRoundManager.isTournamentRunning())
            return;

        for (CapturePointArena arena : CapturePointArenaConfig.ARENAS)
        {
            if (!CapturePointRoundManager.isArenaMatchActive(arena.name()))
                continue;

            CaptureState state = STATES.get(arena.name());

            if (state == null)
                continue;

            updateArena(server, arena, state);
        }
    }

    private static void updateArena(
            MinecraftServer server,
            CapturePointArena arena,
            CaptureState state)
    {
        String teamOne =
                CapturePointRoundManager.getArenaTeamOne(arena.name());

        String teamTwo =
                CapturePointRoundManager.getArenaTeamTwo(arena.name());

        if (teamOne == null || teamTwo == null)
            return;

        // Three-minute match timer.
        state.timeRemaining--;

        if (state.timeRemaining <= 0)
        {
            CapturePointRoundManager.finishArenaMatch(
                    arena.name(),
                    CapturePointRoundManager.Result.DRAW
            );

            return;
        }

        boolean teamOneInside = false;
        boolean teamTwoInside = false;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR)
                continue;

            String playerTeam = getPlayerTeam(server, player);

            if (playerTeam == null)
                continue;

            if (!isInsideCaptureArea(player, arena.capturePoint()))
                continue;

            if (playerTeam.equalsIgnoreCase(teamOne))
                teamOneInside = true;

            if (playerTeam.equalsIgnoreCase(teamTwo))
                teamTwoInside = true;
        }

        state.contested = teamOneInside && teamTwoInside;

        if (state.contested)
        {
            state.capturingTeam = null;
            return;
        }

        if (!teamOneInside && !teamTwoInside)
        {
            state.capturingTeam = null;
            return;
        }

        String capturingTeam = teamOneInside ? teamOne : teamTwo;
        String opposingTeam = teamOneInside ? teamTwo : teamOne;

        // Reset progress if the opposing team takes control.
        if (state.progressTeam != null
                && !state.progressTeam.equalsIgnoreCase(capturingTeam))
        {
            state.progress = 0;
        }

        state.progressTeam = capturingTeam;
        state.capturingTeam = capturingTeam;

        int opposingPlayers = getAlivePlayers(arena.name(), opposingTeam);

        int requiredTime = opposingPlayers == 0
                ? ELIMINATED_CAPTURE_TIME
                : NORMAL_CAPTURE_TIME;

        state.progress++;

        if (state.progress >= requiredTime)
        {
            // Award 15 points to the capturing team.
            CapturePointScoring.awardTournamentPoints(server, capturingTeam, 15);

            CapturePointRoundManager.finishArenaMatch(
                    arena.name(),
                    teamOneInside
                            ? CapturePointRoundManager.Result.TEAM_ONE_WIN
                            : CapturePointRoundManager.Result.TEAM_TWO_WIN
            );

            STATES.remove(arena.name());
        }
    }

    private static String getPlayerTeam(
            MinecraftServer server,
            ServerPlayer player)
    {
        var team = server.getScoreboard().getPlayersTeam(
                player.getScoreboardName()
        );

        return team == null ? null : team.getName().toLowerCase();
    }

    private static int getAlivePlayers(
            String arenaName,
            String team)
    {
        return CapturePointEliminationManager.getAliveCount(
                arenaName,
                team
        );
    }

    private static boolean isInsideCaptureArea(
            ServerPlayer player,
            BlockPos center)
    {
        BlockPos pos = player.blockPosition();

        return pos.getX() >= center.getX() - 2
                && pos.getX() <= center.getX() + 2
                && pos.getZ() >= center.getZ() - 2
                && pos.getZ() <= center.getZ() + 2
                && pos.getY() >= center.getY() + 1
                && pos.getY() <= center.getY() + 2;
    }

    public static String getCapturingTeam(String arenaName)
    {
        CaptureState state = STATES.get(arenaName);

        return state == null ? null : state.capturingTeam;
    }

    public static int getRemainingSeconds(
            String arenaName,
            MinecraftServer server)
    {
        CaptureState state = STATES.get(arenaName);

        if (state == null || state.capturingTeam == null)
            return 0;

        String teamOne =
                CapturePointRoundManager.getArenaTeamOne(arenaName);

        String teamTwo =
                CapturePointRoundManager.getArenaTeamTwo(arenaName);

        String opposingTeam =
                state.capturingTeam.equalsIgnoreCase(teamOne)
                        ? teamTwo
                        : teamOne;

        int opposingPlayers = getAlivePlayers(arenaName, opposingTeam);

        int requiredTime = opposingPlayers == 0
                ? ELIMINATED_CAPTURE_TIME
                : NORMAL_CAPTURE_TIME;

        return Math.max(
                0,
                (requiredTime - state.progress + 19) / 20
        );
    }

    public static boolean isContested(String arenaName)
    {
        CaptureState state = STATES.get(arenaName);

        return state != null && state.contested;
    }

    public static void stop(String arenaName)
    {
        STATES.remove(arenaName);
    }

    public static void reset()
    {
        STATES.clear();
    }

    public static int getMatchTimeRemaining(String arenaName)
    {
        CaptureState state = STATES.get(arenaName);

        if (state == null)
            return 0;

        return Math.max(0, (state.timeRemaining + 19) / 20);
    }
}