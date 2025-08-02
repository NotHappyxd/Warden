package me.happy.warden.spigot.commands.punishments;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.happy.warden.commons.Counter;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.config.MessageConfig;
import me.happy.warden.spigot.config.WebhookConfig;
import me.happy.warden.spigot.packet.PunishmentExecutePacket;
import me.happy.warden.spigot.util.Tasks;
import me.happy.warden.spigot.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.database.redis.JedisManager;
import org.enforcedpvp.commons.utils.CC;
import org.enforcedpvp.commons.utils.WebHookUtils;

import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@CommandAlias("warn")
@CommandPermission("warden.command.warn")
public class WarnCommand extends BaseCommand {

    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @CommandCompletion("@players @nothing")
    @Default
    @Syntax("<player> <reason> [-s]")
    public void onCommand(CommandSender sender, String target, @Default("Violating Rules") String reason, @Default("perm") String duration) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(Warden.prefix("&cThat player does not exist."));
                return;
            }

            long durationLong = duration.toLowerCase().contains("perm") ? Long.MAX_VALUE : TimeUtil.parseTime(duration);
            String finalReason = reason;

            if (durationLong == -1) {
                sender.sendMessage(Warden.prefix("&cInvalid duration."));
                return;
            }

            boolean silent = finalReason.toLowerCase().endsWith("-s");

            if (silent) {
                finalReason = finalReason.substring(0, finalReason.length() - 3);
            }

            List<Punishment> foundPunishment = WardenHook.getInstance().getPunishmentManager().loadPunishmentsForPlayerBlocking(uuid).stream()
                    .filter(punishment -> punishment.isActive() && !punishment.isRemoved() && !punishment.hasExpired() &&
                            punishment.getType() == PunishmentType.WARN)
                    .collect(Collectors.toList());

            Punishment punishment = new Punishment(Counter.getAndIncrementCount("punishments"), uuid, PunishmentType.WARN,
                    sender instanceof Player ? ((Player) sender).getUniqueId() : null, System.currentTimeMillis(),
                    finalReason, durationLong);

            punishment.saveBlocking();

            String message = silent ? CC.DarkRed + "[SILENT] " : "";
            String player = UUIDFetcher.fetchName(uuid).orElse("Unknown");

            if (punishment.isPermanent()) {
                message += Warden.prefix(MessageConfig.WARN_ANNOUNCE_PERMANENT
                        .replace("{player}", player)
                        .replace("{issuer}", punishment.getIssuer() == null ? "&4Console" : sender.getName())
                        .replace("{reason}", punishment.getAddedReason()));
            } else {
                message += Warden.prefix(MessageConfig.WARN_ANNOUNCE_TEMPORARY
                        .replace("{player}", player)
                        .replace("{issuer}", punishment.getIssuer() == null ? "&4Console" : sender.getName())
                        .replace("{reason}", punishment.getAddedReason())
                        .replace("{duration}", TimeUtil.formatDetailed(punishment.getDuration())));
            }

            if (!silent) {
                Bukkit.broadcastMessage(message);
            }

            if (foundPunishment.size() + 1 >= MessageConfig.WARN_THRESHOLD) {
                Bukkit.getScheduler().runTask(this.warden, () -> {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "ban " + target + " Warn threshold exceeded. 1d -s");
                });
            }

            JedisManager.writePacket(new PunishmentExecutePacket(punishment.getId(), silent, message));

            try {
                WebHookUtils webhook = new WebHookUtils(WebhookConfig.PUNISHMENT_WEBHOOK_URL);
                String addedBy = punishment.getIssuer() == null ? "Console" : UUIDFetcher.fetchName(punishment.getIssuer()).orElse("Unknown");
                webhook.addEmbed(new WebHookUtils.EmbedObject()
                        .setTitle("New Warn (ID: " + punishment.getId() + ")")
                        .setDescription((punishment.getIssuer() == null ? "Console" : UUIDFetcher.fetchName(punishment.getIssuer()).orElse("Unknown"))
                                + " punished " + player)
                        .setColor(Color.GREEN)
                        .addField("Punisher", addedBy, true)
                        .addField("Player", player, true)
                        .addField("Reason", finalReason, true)
                        .addField("Duration", punishment.isPermanent() ? "Permanent" : TimeUtil.formatDetailed(punishment.getDuration()), true)
                        .addField("Type", "Warn", true)
                        .addField("Executed At", TimeUtil.formatDate(punishment.getAddedAt()), true)
                        .setFooter(addedBy, "https://cravatar.eu/helmavatar/" + addedBy + "/100.png"));
                webhook.execute();
            } catch (IOException e) {
                sender.sendMessage(Warden.prefix("&cFailed to send webhook."));
                e.printStackTrace();
            }
        });
    }
}