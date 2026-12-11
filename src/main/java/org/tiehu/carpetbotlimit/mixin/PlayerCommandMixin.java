package org.tiehu.carpetbotlimit.mixin;

import carpet.commands.PlayerCommand;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tiehu.carpetbotlimit.BotLimitConfig;
import org.tiehu.carpetbotlimit.BotNames;

/**
 * Hooks the permission checks inside Carpet's {@code /player} command itself.
 * <p>
 * Every {@code /player} sub-command runs through {@code cantSpawn} (spawn) or
 * {@code cantManipulate} (all other actions, shadow and kill included), no matter how
 * the command was reached: {@code /player}, {@code /carpet:player}, a redirect or alias
 * added by another mod, {@code /execute ... run player ...}, and so on. Checking here
 * instead of matching the typed command text means none of those spellings get around the limit.
 */
@Mixin(PlayerCommand.class)
public class PlayerCommandMixin {

    @Inject(method = "cantSpawn", at = @At("HEAD"), cancellable = true)
    private static void carpetbotlimit$limitSpawn(CommandContext<CommandSourceStack> context, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer sender = carpetbotlimit$restrictedSender(context.getSource());
        if (sender == null) return;

        String playerName = sender.getScoreboardName();
        String target = StringArgumentType.getString(context, "player");
        int maxBots = BotLimitConfig.maxBotsPerPlayer();

        if (!BotNames.isSpawnable(playerName, target, maxBots)) {
            context.getSource().sendFailure(Component.literal(maxBots <= 0
                    ? "You are not allowed to spawn fake players."
                    : "You can only spawn fake players named " + BotNames.describeAllowed(playerName, maxBots) + "."));
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "cantManipulate", at = @At("HEAD"), cancellable = true)
    private static void carpetbotlimit$limitControl(CommandContext<CommandSourceStack> context, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer sender = carpetbotlimit$restrictedSender(context.getSource());
        if (sender == null) return;

        String playerName = sender.getScoreboardName();
        String target = StringArgumentType.getString(context, "player");

        // Any of the player's own bot numbers (1-99) may be controlled, even above the current
        // spawn limit, so bots left over after the limit is lowered can still be killed.
        if (!target.equalsIgnoreCase(playerName) && BotNames.ownedBotNumber(playerName, target) < 0) {
            context.getSource().sendFailure(Component.literal(
                    "You can only control yourself or your own fake players (" + BotNames.botName(playerName, 1)
                            + ", " + BotNames.botName(playerName, 2) + ", ...)."));
            cir.setReturnValue(true);
        }
    }

    /** The player who sent the command, or null when it is not a player or is an operator. */
    @Unique
    private static ServerPlayer carpetbotlimit$restrictedSender(CommandSourceStack source) {
        if (!source.isPlayer()) return null;
        if (Commands.LEVEL_GAMEMASTERS.check(source.permissions())) return null;
        return source.getPlayer();
    }
}
