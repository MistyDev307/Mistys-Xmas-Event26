package xmasevent.com.misty.games.brewingcompetition;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

public class BrewingSectionCommand
{
    public static void register()
    {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) ->
                        registerCommands(dispatcher)
        );
    }

    private static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher
    )
    {
        dispatcher.register(
                Commands.literal("brewingsection")
                        .then(Commands.literal("nature")
                                .executes(context -> select(
                                        context.getSource(), BrewingSection.NATURE
                                )))
                        .then(Commands.literal("cave")
                                .executes(context -> select(
                                        context.getSource(), BrewingSection.CAVE
                                )))
                        .then(Commands.literal("nether")
                                .executes(context -> select(
                                        context.getSource(), BrewingSection.NETHER
                                )))
                        .then(Commands.literal("brewing")
                                .executes(context -> select(
                                        context.getSource(), BrewingSection.BREWING
                                )))
        );
    }

    private static int select(
            CommandSourceStack source,
            BrewingSection section
    )
    {
        ServerPlayer player = source.getPlayer();

        if (player == null)
        {
            return 0;
        }

        String team = BrewingTeamManager.getTeam(player);

        if (team == null)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "You are not assigned to a tournament team."
                    )
            );
            return 0;
        }

        if (BrewingSectionSelectionManager.hasPlayerSelected(player.getUUID()))
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "You have already selected a section!"
                    )
            );
            return 0;
        }

        if (BrewingSectionSelectionManager.isClaimedByAnotherPlayer(
                team, section, player.getUUID()))
        {
            BrewingSectionTeleportManager.teleportToTeamSpawn(player, team);

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "That section is already taken! Please choose another."
                    )
            );

            BrewingSectionChatManager.sendSelectionMessage(player);
            return 0;
        }

        boolean selected = BrewingSectionSelectionManager.selectSection(
                team,
                player.getUUID(),
                section
        );

        if (!selected)
        {
            return 0;
        }

        BrewingSectionTeleportManager.teleportToSection(player, team, section);

        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                        "You selected: " + section.getDisplayName() + "!"
                )
        );

        if (!selected)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "You couldn't select that section. Please try again."
                    )
            );
            return 0;
        }



        return 1;
    }


}