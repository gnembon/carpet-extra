package carpetextra.commands;

import carpet.utils.CommandHelper;
import carpetextra.CarpetExtraSettings;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.literal;

public class PingCommand
{
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher)
    {
        // 26.4 requires a native permission check instead of a plain lambda in requires()
        LiteralArgumentBuilder<ServerCommandSource> command = literal("ping").
                requires(CommandHelper.requireCondition(() -> CarpetExtraSettings.commandPing)).
                executes( c ->
                {
                    if (!c.getSource().isExecutedByPlayer()) return 0;
                    ServerPlayerEntity player = c.getSource().getPlayer();
                    int ping = player.networkHandler.getLatency();
                    c.getSource().sendFeedback(() -> Text.literal("Your ping is: " + ping + " ms"), false);
                    return 1;
                });

        dispatcher.register(command);
    }
}
