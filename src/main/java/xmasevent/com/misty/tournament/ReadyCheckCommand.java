package xmasevent.com.misty.tournament;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public class ReadyCheckCommand
{
    public static void register()
    {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
        {
            dispatcher.register(
                    Commands.literal("readycheck")

                            // Start individual check
                            .then(Commands.literal("indiv")
                                    .requires(source -> source.permissions()
                                            .hasPermission(Permissions.COMMANDS_MODERATOR))
                                    .executes(context ->
                                    {
                                        ReadyCheckManager.startIndividual(
                                                context.getSource().getServer()
                                        );
                                        return Command.SINGLE_SUCCESS;
                                    })
                            )

                            // Start team check
                            .then(Commands.literal("team")
                                    .requires(source -> source.permissions()
                                            .hasPermission(Permissions.COMMANDS_MODERATOR))
                                    .executes(context ->
                                    {
                                        ReadyCheckManager.startTeam(
                                                context.getSource().getServer()
                                        );
                                        return Command.SINGLE_SUCCESS;
                                    })
                            )

                            // Display outstanding players and teams
                            .then(Commands.literal("list")
                                    .requires(source -> source.permissions()
                                            .hasPermission(Permissions.COMMANDS_MODERATOR))
                                    .executes(context ->
                                    {
                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                        ReadyCheckManager.showList(player);
                                        return Command.SINGLE_SUCCESS;
                                    })
                            )

                            // Individual confirmation
                            .then(Commands.literal("confirm")
                                    .executes(context ->
                                    {
                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                        ReadyCheckManager.confirmIndividual(player);
                                        return Command.SINGLE_SUCCESS;
                                    })
                            )

                            // Team confirmation
                            .then(Commands.literal("confirmteam")
                                    .executes(context ->
                                    {
                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                        ReadyCheckManager.confirmTeam(player);
                                        return Command.SINGLE_SUCCESS;
                                    })
                            )
                            .then(Commands.literal("cancel")
                                    .requires(source -> source.permissions()
                                            .hasPermission(Permissions.COMMANDS_MODERATOR))
                                    .executes(context ->
                                    {
                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                        ReadyCheckManager.cancel(player);
                                        return Command.SINGLE_SUCCESS;
                                    })
                            )
            );
        });
    }


}