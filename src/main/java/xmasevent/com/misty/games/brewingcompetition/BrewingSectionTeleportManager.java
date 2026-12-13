package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class BrewingSectionTeleportManager
{
    public static void teleportToSection(
            ServerPlayer player,
            String team,
            BrewingSection section
    )
    {
        Vec3 pos = BrewingSectionLocations.getSectionSpawn(team, section);

        if (pos == null)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "The spawn location for this section hasn't been registered."
                    )
            );
            return;
        }

        player.teleportTo(
                player.level(),
                pos.x,
                pos.y,
                pos.z,
                Set.of(),
                player.getYRot(),
                player.getXRot(),
                true
        );
    }

    public static void teleportToTeamSpawn(ServerPlayer player, String team)
    {
        Vec3 pos = BrewingSectionLocations.getTeamStartingSpawn(team);

        if (pos == null)
        {
            return;
        }

        player.teleportTo(
                player.level(),
                pos.x,
                pos.y,
                pos.z,
                Set.of(),
                player.getYRot(),
                player.getXRot(),
                true
        );
    }
}