package xmasevent.com.misty.tournament;

import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class MusicManager
{
    private static String currentMusic = null;
    private static int ticksRemaining = 0;

    public static void playLobbyMusic(MinecraftServer server)
    {
        playMusic(server, "lobby", 7480);
    }

    public static void playPresentHuntMusic(MinecraftServer server)
    {
        playMusic(server, "present_hunt", 2080);
    }

    public static void playSurvivalGamesMusic(MinecraftServer server)
    {
        playMusic(server, "survival_games", 5120);
    }

    public static void playCapturePointMusic(MinecraftServer server)
    {
        playMusic(server, "capture_point", 1480);
    }

    public static void playSpleefMusic(MinecraftServer server)
    {
        playMusic(server, "spleef", 2460);
    }

    public static void playBlockPartyMusic(MinecraftServer server)
    {
        playMusic(server, "block_party", 3200);
    }

    public static void playBrewingCompetitionMusic(MinecraftServer server)
    {
        playMusic(server, "brewing", 1960);
    }

    public static void playFinaleMusic(MinecraftServer server)
    {
        playMusic(server, "finale", 4700);
    }

    private static void playMusic(
            MinecraftServer server,
            String soundName,
            int duration)
    {
        if (soundName.equals(currentMusic))
            return;

        currentMusic = soundName;
        ticksRemaining = duration;

        sendMusic(server, soundName);
    }

    private static void sendMusic(MinecraftServer server, String soundName)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            sendMusicToPlayer(player, soundName);
        }
    }

    public static void tick(MinecraftServer server)
    {
        if (currentMusic == null)
            return;

        ticksRemaining--;

        if (ticksRemaining <= 0)
        {
            ticksRemaining = getDuration(currentMusic);
            sendMusic(server, currentMusic);
        }
    }

    private static int getDuration(String soundName)
    {
        return switch (soundName)
        {
            case "lobby" -> 7480;
            case "present_hunt" -> 2080;
            case "survival_games" -> 5120;
            case "capture_point" -> 1480;
            case "spleef" -> 2460;
            case "finale" -> 4700;
            case "block_party" -> 3200;
            case "brewing" -> 1960;
            default -> 0;
        };
    }

    public static void stopMusic(MinecraftServer server)
    {
        currentMusic = null;
        ticksRemaining = 0;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.connection.send(
                    new ClientboundStopSoundPacket(null, SoundSource.RECORDS)
            );
        }
    }

    private static void sendMusicToPlayer(ServerPlayer player, String soundName)
    {
        player.connection.send(
                new ClientboundStopSoundPacket(null, SoundSource.RECORDS)
        );

        Identifier soundId =
                Identifier.fromNamespaceAndPath("minecraft", soundName);

        Holder<SoundEvent> sound =
                Holder.direct(SoundEvent.createVariableRangeEvent(soundId));

        player.connection.send(
                new ClientboundSoundPacket(
                        sound,
                        SoundSource.RECORDS,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        1.0F,
                        1.0F,
                        0L
                )
        );
    }

    public static void playCurrentMusicForPlayer(ServerPlayer player)
    {
        if (currentMusic == null)
            return;

        sendMusicToPlayer(player, currentMusic);
    }

    public static void stopMusicForPlayer(ServerPlayer player)
    {
        player.connection.send(
                new ClientboundStopSoundPacket(null, SoundSource.RECORDS)
        );
    }
}