package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;

public class CapturePointLocations
{
    // Capture point centre
    private static BlockPos capturePoint = null;

    // Capture zone dimensions
    public static final int CAPTURE_SIZE = 5;

    // Team spawn locations
    private static BlockPos redSpawn = null;
    private static BlockPos blueSpawn = null;
    private static BlockPos greenSpawn = null;
    private static BlockPos purpleSpawn = null;
    private static BlockPos yellowSpawn = null;

    public static BlockPos getCapturePoint()
    {
        return capturePoint;
    }

    public static void setCapturePoint(BlockPos pos)
    {
        capturePoint = pos;
    }

    public static BlockPos getTeamSpawn(String team)
    {
        return switch (team.toLowerCase())
        {
            case "red" -> redSpawn;
            case "blue" -> blueSpawn;
            case "green" -> greenSpawn;
            case "purple" -> purpleSpawn;
            case "yellow" -> yellowSpawn;
            default -> null;
        };
    }

    public static void setTeamSpawn(String team, BlockPos pos)
    {
        switch (team.toLowerCase())
        {
            case "red" -> redSpawn = pos;
            case "blue" -> blueSpawn = pos;
            case "green" -> greenSpawn = pos;
            case "purple" -> purpleSpawn = pos;
            case "yellow" -> yellowSpawn = pos;
        }
    }

    public static boolean isCapturePointConfigured()
    {
        return capturePoint != null;
    }

    public static boolean areSpawnsConfigured()
    {
        return redSpawn != null
                && blueSpawn != null
                && greenSpawn != null
                && purpleSpawn != null
                && yellowSpawn != null;
    }

    public static void reset()
    {
        capturePoint = null;

        redSpawn = null;
        blueSpawn = null;
        greenSpawn = null;
        purpleSpawn = null;
        yellowSpawn = null;
    }
}