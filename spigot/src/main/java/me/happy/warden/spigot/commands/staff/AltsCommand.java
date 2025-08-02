package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.CommandHelp;
import co.aikar.commands.annotation.*;
import com.mongodb.client.model.Filters;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.util.Tasks;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;
import org.enforcedpvp.commons.utils.CC;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@CommandAlias("alts")
@CommandPermission("warden.command.alts")
public class AltsCommand extends BaseCommand {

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

                StringBuilder builder = new StringBuilder();
                builder.append(CC.Green).append("Alts for ").append(CC.Yellow).append(profile.getName()).append(CC.Green).append(": ");
                WardenHook.getInstance().getProfileManager().getKnownProfiles(profile, punishmentProfiles -> {
                    if (punishmentProfiles == null) {
                        sender.sendMessage(CC.Red + "No data found.");
                        return;
                    }

                    for (PunishmentProfile alt : punishmentProfiles) {
                        if (alt.getActivePunishmentType(PunishmentType.BAN).isPresent()) {
                            builder.append(CC.Red).append(alt.getName()).append(CC.Green).append(", ");
                            continue;
                        }

                        if (alt.getActivePunishmentType(PunishmentType.BLACKLIST).isPresent()) {
                            builder.append(CC.Red).append(alt.getName()).append(CC.Green).append(", ");
                            continue;
                        }

                        builder.append(CC.Yellow).append(Bukkit.getPlayer(alt.getUuid()) != null ? CC.Green : CC.Gray).append(alt.getName()).append(", ");
                    }

                    sender.sendMessage(builder.substring(0, builder.length() - 2));
                }, true);

            });
        });
    }
}