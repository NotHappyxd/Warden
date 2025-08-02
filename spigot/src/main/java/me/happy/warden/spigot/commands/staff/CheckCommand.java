package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.menu.history.HistoryMenu;
import me.happy.warden.spigot.util.Tasks;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.utils.CC;

import java.util.UUID;


@CommandAlias("check|history|c")
@CommandPermission("warden.command.check")
public class CheckCommand extends BaseCommand {
    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @CommandCompletion("@players")
    @Syntax("<player>")
    @Default
    public void onCommand(CommandSender sender, String target) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(CC.Red + "No data found.");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");

            WardenHook.getInstance().getProfileManager().getOrLoadProfile(uuid, profile -> {
                if (profile == null) {
                    sender.sendMessage(CC.Red + "No data found.");
                    return;
                }

                Tasks.runSync(() -> new HistoryMenu(profile, profile.getPunishments()).getInventory().open((Player) sender));
            }, true);
        });
    }
}

