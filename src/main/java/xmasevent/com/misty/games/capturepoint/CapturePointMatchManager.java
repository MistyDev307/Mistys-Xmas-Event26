package xmasevent.com.misty.games.capturepoint;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import xmasevent.com.misty.XMasMisty;

import java.util.ArrayList;
import java.util.List;

public class CapturePointMatchManager
{
    public enum Result
    {
        TEAM_ONE_WIN,
        TEAM_TWO_WIN,
        DRAW
    }

    public record MatchResult(
            int round,
            String teamOne,
            String teamTwo,
            String winner
    )
    {
        public boolean isDraw()
        {
            return winner == null;
        }
    }

    private static MinecraftServer server;

    private static int currentRound = 1;
    private static int currentMatch = 0;

    private static boolean tournamentRunning = false;
    private static boolean matchRunning = false;

    private static final int PREPARATION_TIME = 10;
    private static final int INTERMISSION_TIME = 10;

    private static final List<MatchResult> RESULTS = new ArrayList<>();

    public static void start(MinecraftServer minecraftServer)
    {
        if (tournamentRunning)
            return;

        server = minecraftServer;

        currentRound = 1;
        currentMatch = 0;

        tournamentRunning = true;
        matchRunning = false;

        RESULTS.clear();

        CapturePointScoring.initialize(minecraftServer);

        announceRound();
        startNextMatch();
    }

    private static void announceRound()
    {
        CapturePointRotation.Round round =
                CapturePointRotation.getRound(currentRound);

        if (round == null)
            return;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6========== CAPTURE POINT =========="),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eROUND " + currentRound + " OF "
                        + CapturePointRotation.getTotalRounds()),
                false
        );

        for (CapturePointRotation.Match match : round.matches())
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(
                            "§a" + match.teamOne().toUpperCase()
                                    + " §7VS §c"
                                    + match.teamTwo().toUpperCase()
                    ),
                    false
            );
        }

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(
                        "§e" + round.byeTeam().toUpperCase()
                                + " TEAM HAS A BYE THIS ROUND!"
                ),
                false
        );
    }

    public static void startNextMatch()
    {
        if (!tournamentRunning || matchRunning)
            return;

        CapturePointRotation.Round round =
                CapturePointRotation.getRound(currentRound);

        if (round == null)
        {
            finishTournament();
            return;
        }

        if (currentMatch >= round.matches().size())
        {
            currentRound++;
            currentMatch = 0;

            if (currentRound > CapturePointRotation.getTotalRounds())
            {
                finishTournament();
                return;
            }

            announceRound();

            round = CapturePointRotation.getRound(currentRound);
        }

        CapturePointRotation.Match match =
                round.matches().get(currentMatch);

        try
        {
            CapturePointPlayerManager.prepareMatch(
                    server,
                    match.teamOne(),
                    match.teamTwo()
            );
        }
        catch (IllegalStateException exception)
        {
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§cCould not prepare match: "
                            + exception.getMessage()),
                    false
            );

            stop();
            return;
        }

        matchRunning = true;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6NEXT MATCH!"),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(
                        "§a" + match.teamOne().toUpperCase()
                                + " §7VS §c"
                                + match.teamTwo().toUpperCase()
                ),
                false
        );

        XMasMisty.COUNTDOWN.start(
                server,
                PREPARATION_TIME,
                "Match begins in",
                CapturePointMatchManager::beginMatch
        );
    }

    private static void beginMatch(MinecraftServer minecraftServer)
    {
        if (!tournamentRunning || !matchRunning)
            return;

        CapturePointPlayerManager.releasePlayers();

        minecraftServer.getPlayerList().broadcastSystemMessage(
                Component.literal("§aFIGHT!"),
                false
        );

        CapturePointCaptureManager.start();
    }

    public static void finishMatch(Result result)
    {
        if (!tournamentRunning || !matchRunning)
            return;

        CapturePointRotation.Round round =
                CapturePointRotation.getRound(currentRound);

        CapturePointRotation.Match match =
                round.matches().get(currentMatch);

        String winner = switch (result)
        {
            case TEAM_ONE_WIN -> match.teamOne();
            case TEAM_TWO_WIN -> match.teamTwo();
            case DRAW -> null;
        };

        RESULTS.add(new MatchResult(
                currentRound,
                match.teamOne(),
                match.teamTwo(),
                winner
        ));

        matchRunning = false;

        CapturePointCaptureManager.stop();
        CapturePointPlayerManager.restorePlayers();

        if (winner == null)
        {
            CapturePointScoring.recordDraw(
                    match.teamOne(),
                    match.teamTwo()
            );

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§eMATCH ENDED IN A DRAW!"),
                    false
            );
        }
        else
        {
            String loser = winner.equals(match.teamOne())
                    ? match.teamTwo()
                    : match.teamOne();

            CapturePointScoring.recordWin(winner, loser);

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(
                            "§6" + winner.toUpperCase()
                                    + " TEAM WINS THE MATCH!"
                    ),
                    false
            );
        }

        currentMatch++;

        if (currentRound == CapturePointRotation.getTotalRounds()
                && currentMatch >= round.matches().size())
        {
            finishTournament();
            return;
        }

        XMasMisty.COUNTDOWN.start(
                server,
                INTERMISSION_TIME,
                "Next match starts in",
                countdownServer -> startNextMatch()
        );
    }

    private static void finishTournament()
    {
        tournamentRunning = false;
        matchRunning = false;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6CAPTURE POINT TOURNAMENT COMPLETE!"),
                false
        );
    }

    public static void stop()
    {
        XMasMisty.COUNTDOWN.stop();

        CapturePointCaptureManager.stop();
        CapturePointPlayerManager.restorePlayers();

        tournamentRunning = false;
        matchRunning = false;

        currentRound = 1;
        currentMatch = 0;

        RESULTS.clear();
        server = null;
    }

    public static boolean isTournamentRunning()
    {
        return tournamentRunning;
    }

    public static boolean isMatchRunning()
    {
        return matchRunning;
    }

    public static int getCurrentRound()
    {
        return currentRound;
    }

    public static int getCurrentMatch()
    {
        return currentMatch;
    }

    public static List<MatchResult> getResults()
    {
        return List.copyOf(RESULTS);
    }

    public static String getCurrentTeamOne()
    {
        CapturePointRotation.Round round =
                CapturePointRotation.getRound(currentRound);

        if (round == null)
            return null;

        if (currentMatch >= round.matches().size())
            return null;

        return round.matches().get(currentMatch).teamOne();
    }

    public static String getCurrentTeamTwo()
    {
        CapturePointRotation.Round round =
                CapturePointRotation.getRound(currentRound);

        if (round == null)
            return null;

        if (currentMatch >= round.matches().size())
            return null;

        return round.matches().get(currentMatch).teamTwo();
    }
}