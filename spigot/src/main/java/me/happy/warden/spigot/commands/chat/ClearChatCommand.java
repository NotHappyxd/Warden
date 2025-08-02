package me.happy.warden.spigot.commands.chat;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import me.happy.warden.spigot.Warden;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.utils.CC;


@CommandAlias("clearchat|cc")
@CommandPermission("warden.command.clearchat")
public class ClearChatCommand extends BaseCommand {
    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @Default
    public void onCommand(CommandSender sender) {
        String executor = sender instanceof Player ? ((Player) sender).getDisplayName() : CC.DarkRed + "Console";

        String[] empty = new String[101];

        Bukkit.getOnlinePlayers().stream()
                .filter(player -> !player.hasPermission("warden.staff"))
                .forEach(player -> player.sendMessage(empty));

        Bukkit.broadcastMessage(Warden.prefix("&cChat has been cleared by " + executor + "&c."));
    }
}

