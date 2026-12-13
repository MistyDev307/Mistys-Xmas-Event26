package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BrewingStationManager
{
    private static final Map<BlockPos, UUID> STATION_OWNERS = new HashMap<>();

    public static void assignStation(BlockPos pos, UUID playerUUID)
    {
        STATION_OWNERS.put(pos.immutable(), playerUUID);
    }

    public static boolean canUseStation(BlockPos pos, UUID playerUUID)
    {
        UUID owner = STATION_OWNERS.get(pos);

        return owner != null && owner.equals(playerUUID);
    }

    public static void removeStation(BlockPos pos)
    {
        STATION_OWNERS.remove(pos);
    }

    public static void reset()
    {
        STATION_OWNERS.clear();
    }
}