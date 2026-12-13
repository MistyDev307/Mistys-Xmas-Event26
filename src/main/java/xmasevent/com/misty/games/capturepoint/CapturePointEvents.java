package xmasevent.com.misty.games.capturepoint;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.server.MinecraftServer;

import java.util.UUID;

public class CapturePointEvents
{
    public static void register()
    {
        // Handle player deaths.
        ServerLivingEntityEvents.AFTER_DEATH.register(
                (entity, damageSource) ->
                {
                    if (entity instanceof ServerPlayer player)
                    {
                        MinecraftServer server = player.level().getServer();

                        if (server != null)
                        {
                            UUID killerUUID = null;

                            if (damageSource.getEntity() instanceof ServerPlayer killer)
                            {
                                killerUUID = killer.getUUID();
                            }

                            MinecraftServer minecraftServer = player.level().getServer();

                            if (minecraftServer != null)
                            {
                                CapturePointEliminationManager.eliminatePlayer(
                                        player,
                                        minecraftServer,
                                        killerUUID
                                );
                            }
                        }
                    }
                }
        );

        // Handle player disconnections.
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) ->
                {
                    CapturePointEliminationManager.eliminatePlayer(
                            handler.player,
                            server,
                            null
                    );
                }
        );

        // Keep eliminated players in spectator mode after respawning.
        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) ->
                {
                    if (CapturePointEliminationManager.isEliminated(
                            newPlayer.getUUID()))
                    {
                        newPlayer.setGameMode(GameType.SPECTATOR);

                        CapturePointRoundManager
                                .teleportEliminatedPlayerToTeamSpawn(newPlayer);
                    }
                }
        );
    }
}