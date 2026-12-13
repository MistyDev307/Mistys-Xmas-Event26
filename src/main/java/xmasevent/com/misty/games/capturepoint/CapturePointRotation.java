package xmasevent.com.misty.games.capturepoint;

import java.util.List;

public class CapturePointRotation
{
    public record Match(String teamOne, String teamTwo)
    {
    }

    public record Round(int roundNumber, List<Match> matches, String byeTeam)
    {
    }

    private static final List<Round> ROUNDS = List.of(

            // Round 1
            new Round(1, List.of(
                    new Match("red", "blue"),
                    new Match("green", "purple")
            ), "yellow"),

            // Round 2
            new Round(2, List.of(
                    new Match("red", "green"),
                    new Match("blue", "yellow")
            ), "purple"),

            // Round 3
            new Round(3, List.of(
                    new Match("red", "purple"),
                    new Match("green", "yellow")
            ), "blue"),

            // Round 4
            new Round(4, List.of(
                    new Match("red", "yellow"),
                    new Match("blue", "purple")
            ), "green"),

            // Round 5
            new Round(5, List.of(
                    new Match("blue", "green"),
                    new Match("purple", "yellow")
            ), "red")
    );

    public static List<Round> getRounds()
    {
        return ROUNDS;
    }

    public static Round getRound(int roundNumber)
    {
        if (roundNumber < 1 || roundNumber > ROUNDS.size())
            return null;

        return ROUNDS.get(roundNumber - 1);
    }

    public static int getTotalRounds()
    {
        return ROUNDS.size();
    }
}