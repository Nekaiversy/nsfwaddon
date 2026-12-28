package io.github.nekaiversy.nsfwaddon.server;

import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.nekaiversy.nsfwaddon.network.SelfHarmNetwork;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public final class AddonCommands {
    private AddonCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            dispatcher.register(Commands.literal("suicide").executes(context -> {
                var source = context.getSource();
                if (ServerSuicideSystem.start(source.getPlayerOrException())) return 1;
                source.sendFailure(Component.translatable("nsfwaddon.suicide.unavailable"));
                return 0;
            }));

            // Brigadier merges the new child into both existing command roots.
            var gamemaster = Commands.<CommandSourceStack>hasPermission(
                    new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
            for (String root : new String[]{"abjection", "aftermath"}) {
                dispatcher.register(Commands.literal(root).then(Commands.literal("self_harm")
                        .requires(gamemaster).executes(context -> {
                            var source = context.getSource();
                            if (!gamemaster.test(source)) {
                                throw new SimpleCommandExceptionType(Component.translatable("commands.generic.permission")).create();
                            }
                            if (SelfHarmNetwork.triggerNow(source.getPlayerOrException())) return 1;
                            source.sendFailure(Component.translatable("nsfwaddon.self_harm.unavailable"));
                            return 0;
                        })));
            }
        });
    }
}
