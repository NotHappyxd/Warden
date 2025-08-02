package me.happy.warden.spigot.commands.punishments;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.config.MessageConfig;
import me.happy.warden.spigot.packet.StaffCustomMessagePacket;
import me.happy.warden.spigot.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.database.redis.JedisManager;
import org.enforcedpvp.commons.utils.CC;

import java.util.stream.Collectors;

@CommandAlias("kick")
@CommandPermission("warden.command.kick")
public class KickCommand extends BaseCommand {

    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @CommandCompletion("@players @nothing")
    @Default
    @Syntax("<player> <reason> [-s]")
    public void onCommand(CommandSender sender, String target, @Default("Unspecified") String reason) {
        Tasks.runAsync(() -> {
            Player player = Bukkit.getPlayer(target);

            if (player == null) {
                sender.sendMessage(Warden.prefix("&cThat player is not online."));
                return;
            }

            String finalReason = reason.endsWith("-s") ? reason.substring(0, reason.length() - 3) : reason;

            boolean silent = reason.toLowerCase().endsWith("-s");

            String message = (silent ? CC.DarkRed + "[SILENT] " : "") + Warden.prefix(MessageConfig.KICK_ANNOUNCE);

            message = message.replace("{player}", player.getName())
                    .replace("{issuer}", sender.getName())
                    .replace("{reason}", finalReason);

            String kickMessage = MessageConfig.KICK_MESSAGE.stream()
                    .map(s -> CC.translate(s)
                            .replace("{issuer}", sender instanceof Player ? sender.getName() : CC.Red + "Console")
                            .replace("{reason}", finalReason))
                    .collect(Collectors.joining("\n"));

            Tasks.runSync(() -> player.kickPlayer(kickMessage));
            JedisManager.writePacket(new StaffCustomMessagePacket(message, "warden.staff", silent));
        });
    }
}
