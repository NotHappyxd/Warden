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

@CommandAlias("mutechat|shushchat")
@CommandPermission("warden.command.mutechat")
public class MuteChatCommand extends BaseCommand {
    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @Default
    public void onCommand(CommandSender sender) {
        String executor = sender instanceof Player ? sender.getName() : CC.DarkRed + "Console";
        boolean muted = this.warden.getChatManager().isMuted();

        if (muted) {
            this.warden.getChatManager().setMuted(false);
            Bukkit.broadcastMessage(Warden.prefix("&aChat has been unmuted by {0}.", executor));
        } else {
            this.warden.getChatManager().setMuted(true);
            Bukkit.broadcastMessage(Warden.prefix("&cChat has been muted by {0}.", executor));
        }
    }
}

