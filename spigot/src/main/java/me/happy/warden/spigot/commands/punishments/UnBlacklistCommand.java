package me.happy.warden.spigot.commands.punishments;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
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

import java.util.Optional;
import java.util.UUID;

@CommandAlias("unblacklist")
@CommandPermission("warden.command.unblacklist")
public class UnBlacklistCommand extends BaseCommand {

    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @Default
    @Syntax("<player> <reason> [-s]")
    public void onCommand(CommandSender sender, String target, @Default("Unspecified") String reason) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(Warden.prefix("&cThat player does not exist."));
                return;
            }

            Optional<Punishment> foundPunishment = WardenHook.getInstance().getPunishmentManager().loadPunishmentsForPlayerBlocking(uuid).stream()
                    .filter(punishment -> punishment.isActive() && !punishment.isRemoved() && !punishment.hasExpired() &&
                            (punishment.getType() == PunishmentType.BLACKLIST)).findAny();

            if (!foundPunishment.isPresent()) {
                sender.sendMessage(Warden.prefix("&cThat player is not blacklisted."));
                return;
            }

            Punishment punishment = foundPunishment.get();
            boolean silent = reason.toLowerCase().endsWith("-s");

            punishment.setRemoved(true);
            punishment.setRemovedBy(sender instanceof Player ? ((Player) sender).getUniqueId() : null);
            punishment.setRemovedAt(System.currentTimeMillis());
            punishment.setRemovedReason(silent ? reason.substring(0, reason.length() - 3) : reason);

            punishment.saveBlocking();

            String message = (silent ? CC.DarkRed + "[SILENT] " : "") + Warden.prefix(MessageConfig.UNBLACKLIST_ANNOUNCE)
                    .replace("{player}", target)
                    .replace("{issuer}", sender instanceof Player ? sender.getName() : CC.Red + "Console")
                    .replace("{reason}", punishment.getRemovedReason());

            if (silent) {
                JedisManager.writePacket(new StaffCustomMessagePacket(message, "warden.staff", true));
                return;
            }

            Bukkit.broadcastMessage(message);
            JedisManager.writePacket(new StaffCustomMessagePacket(message, "warden.staff", false));
        });
    }
}