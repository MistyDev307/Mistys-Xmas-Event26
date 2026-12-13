package xmasevent.com.misty.games.survivalgames;


import net.minecraft.core.BlockPos;

public class SurvivalGamesLocations
{
    private static BlockPos redSpawn = new BlockPos(1847, 214, -1008);
    private static BlockPos blueSpawn = new BlockPos(1835, 214, -1003);
    private static BlockPos greenSpawn = new BlockPos(1818, 214, -1020);
    private static BlockPos purpleSpawn = new BlockPos(1835, 214, -1037);
    private static BlockPos yellowSpawn = new BlockPos(1852, 214, -1020);

    public static BlockPos getSpawn(String team)
    {
        return switch (team.toLowerCase())
        {
            case "red" -> redSpawn;
            case "blue" -> blueSpawn;
            case "green" -> greenSpawn;
            case "purple" -> purpleSpawn;
            case "yellow" -> yellowSpawn;
            default -> null;};
    }// end getSpawn method

    public static void setSpawn(String team, BlockPos pos)
    {
        switch (team.toLowerCase())
        {
            case "red" -> redSpawn = pos;
            case "blue" -> blueSpawn = pos;
            case "green" -> greenSpawn = pos;
            case "purple" -> purpleSpawn = pos;
            case "yellow" -> yellowSpawn = pos;
        }// end switch
    }//end setSpawn method
}// end class