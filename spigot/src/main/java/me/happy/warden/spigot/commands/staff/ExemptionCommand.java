package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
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

@CommandAlias("exemption")
@CommandPermission("warden.command.exemption")
public class ExemptionCommand extends BaseCommand {

    @Subcommand("add")
    @CommandCompletion("@players @players")
    @Syntax("<player> <alt>")
    @CommandPermission("warden.command.alts.add")
    public void onAdd(CommandSender sender, String target, String alt) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);
            UUID altUUID = UUIDFetcher.fetchUUID(alt).orElse(null);

            if (uuid == null) {
                sender.sendMessage(CC.Red + "No data found for " + target + ".");
                return;
            }

            if (altUUID == null) {
                sender.sendMessage(CC.Red + "No data found for " + alt + ".");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");

            WardenHook.getInstance().getProfileManager().getOrLoadProfile(uuid, profile -> {
                if (profile == null) {
                    sender.sendMessage(CC.Red + "No data found.");
                    return;
                }

                WardenHook.getInstance().getProfileManager().getOrLoadProfile(altUUID, altProfile -> {
                    if (altProfile == null) {
                        sender.sendMessage(CC.Red + "No data found.");
                        return;
                    }

                    if (profile.getAlts().contains(altUUID)) {
                        sender.sendMessage(CC.Red + "This player is already an alt of " + profile.getName() + ".");
                        return;
                    }

                    if (!profile.getActivePunishmentType(PunishmentType.BAN).isPresent() && !profile.getActivePunishmentType(PunishmentType.BLACKLIST).isPresent()) {
                        sender.sendMessage(CC.Yellow + "Warning: " + profile.getName() + " isn't banned or blacklisted. The first argument should be the player that is banned or blacklisted and second argument should be exempted player.");
                    }

                    profile.getAlts().add(altUUID);
                    profile.save();

                    sender.sendMessage(CC.Green + "Added " + altProfile.getName() + " as an alt to " + profile.getName() + ".");
                });
            });
        });
    }

    @Subcommand("remove")
    @CommandCompletion("@players @players")
    @Syntax("<player> <alt>")
    @CommandPermission("warden.command.alts.remove")
    public void onRemove(CommandSender sender, String target, String alt) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);
            UUID altUUID = UUIDFetcher.fetchUUID(alt).orElse(null);

            if (uuid == null) {
                sender.sendMessage(CC.Red + "No data found for " + target + ".");
                return;
            }

            if (altUUID == null) {
                sender.sendMessage(CC.Red + "No data found for " + alt + ".");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");

            WardenHook.getInstance().getProfileManager().getOrLoadProfile(uuid, profile -> {
                if (profile == null) {
                    sender.sendMessage(CC.Red + "No data found.");
                    return;
                }

                WardenHook.getInstance().getProfileManager().getOrLoadProfile(altUUID, altProfile -> {
                    if (altProfile == null) {
                        sender.sendMessage(CC.Red + "No data found.");
                        return;
                    }

                    if (!profile.getAlts().contains(altUUID)) {
                        sender.sendMessage(CC.Red + "This player is not an alt of " + profile.getName() + ".");
                        return;
                    }

                    profile.getAlts().remove(altUUID);
                    profile.save();

                    sender.sendMessage(CC.Green + "Removed " + altProfile.getName() + " as an alt to " + profile.getName() + ".");
                });
            });
        });
    }

    @Subcommand("list")
    @CommandCompletion("@players")
    @Syntax("<player>")
    public void onList(CommandSender sender, String target) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(CC.Red + "No data found for " + target + ".");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");
            WardenHook.getInstance().getProfileManager().getOrLoadProfile(uuid, profile -> {
                StringBuilder builder = new StringBuilder();

                builder.append(CC.Green).append("Exempted alts for ").append(CC.Yellow).append(profile.getName()).append(CC.Green).append(": ");

                for (UUID alt : profile.getAlts()) {
                    java.util.Optional<String> name = UUIDFetcher.fetchName(alt);
                    builder.append(CC.Yellow).append(name.isPresent() ? CC.Green : CC.Gray).append(name.orElse("???")).append(", ");
                }

                sender.sendMessage(builder.substring(0, builder.length() - 2));
            });
        });
    }

    @Subcommand("lookup")
    @CommandCompletion("@players")
    @Syntax("<player>")
    public void onLookUp(CommandSender sender, String target) {
        Tasks.runAsync(() -> {
            Optional<UUID> uuid = UUIDFetcher.fetchUUID(target);

            if (!uuid.isPresent()) {
                sender.sendMessage(CC.Red + "No data found for " + target + ".");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");
            PunishmentProfile.PROFILE_COLLECTION.getAsync().find(Filters.in("alts", uuid.get().toString())).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
                private final List<PunishmentProfile> profiles = new ArrayList<>();
                @Override
                public void onNext(Document document) {
                    profiles.add(new PunishmentProfile(document));
                }

                @Override
                public void onComplete() {
                    StringBuilder builder = new StringBuilder(CC.Gold).append(target).append(CC.Green).append(" is associated with: ");

                    for (PunishmentProfile profile : profiles) {
                        builder.append(CC.Yellow).append(Bukkit.getPlayer(profile.getUuid()) != null ? CC.Green : CC.Gray).append(profile.getName()).append(", ");
                    }

                    sender.sendMessage(builder.substring(0, builder.length() - 2));
                    profiles.clear();
                }
            });

        });
    }
}
