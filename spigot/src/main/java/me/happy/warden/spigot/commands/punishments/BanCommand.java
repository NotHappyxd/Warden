package me.happy.warden.spigot.commands.punishments;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.google.common.collect.Lists;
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

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@CommandAlias("ban")
@CommandPermission("warden.command.ban")
public class BanCommand extends BaseCommand {

    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    //TODO: make commands less case sensitive, for example /ban <player> 1h (no need for a reason)

    @CommandCompletion("@players @nothing")
    @Default
    @Syntax("<player> <reason> <duration> [-s]")
    public void onCommand(CommandSender sender, String target, @co.aikar.commands.annotation.Optional String argument) {

        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(Warden.prefix("&cThat player does not exist."));
                return;
            }

            String[] args = argument == null || argument.isEmpty() ? new String[]{""} : argument.split(" ");
            List<String> argList = Lists.newArrayList(args);

            boolean silent = argList.contains("-") || argList.contains("-S");
            long durationLong = Long.MAX_VALUE;
            String reason = "Violating Rules";

            if (silent) {
                if (argList.contains("-s")) {
                    argList.remove("-s");
                } else {
                    argList.remove("-S");
                }
            }

            if (!argList.isEmpty()) {
                for (String str : argList) {
                    boolean perm = str.equalsIgnoreCase("perm") || str.equalsIgnoreCase("permanent");

                    if (TimeUtil.parseTime(str) <= 0 && !perm) {
                        continue;
                    }

                    durationLong = perm ? Long.MAX_VALUE : TimeUtil.parseTime(str);
                    argList.remove(str);
                    break;
                }
            }

            if (!argList.isEmpty()) {
                reason = String.join(" ", argList);
            }

            reason = reason.isEmpty() || reason.equals(" ") ? "Violating Rules" : reason;

            if (durationLong == -1) {
                sender.sendMessage(Warden.prefix("&cInvalid duration."));
                return;
            }

            if (!sender.hasPermission("warden.admin") && durationLong > TimeUnit.DAYS.toMillis(30)) {
                durationLong = TimeUnit.DAYS.toMillis(30);
            }

            Optional<Punishment> foundPunishment = WardenHook.getInstance().getPunishmentManager().loadPunishmentsForPlayerBlocking(uuid).stream()
                    .filter(punishment -> punishment.isActive() && !punishment.isRemoved() && !punishment.hasExpired() &&
                            (punishment.getType() == PunishmentType.BAN)).findAny();

            if (foundPunishment.isPresent()) {
                sender.sendMessage(Warden.prefix("&cThat player is already banned."));
                return;
            }

            Punishment punishment = new Punishment(Counter.getAndIncrementCount("punishments"), uuid, PunishmentType.BAN,
                    sender instanceof Player ? ((Player) sender).getUniqueId() : null, System.currentTimeMillis(),
                    reason, durationLong);

            punishment.saveBlocking();

            String message = (silent ? CC.DarkRed + "[SILENT] " : "");
            String player = UUIDFetcher.fetchName(uuid).orElse("Unknown");

            if (punishment.isPermanent()) {
                message += Warden.prefix(MessageConfig.BAN_ANNOUNCE_PERMANENT
                        .replace("{player}", player)
                        .replace("{issuer}", punishment.getIssuer() == null ? "&4Console" : sender.getName())
                        .replace("{reason}", punishment.getAddedReason()));
            } else {
                message += Warden.prefix(MessageConfig.BAN_ANNOUNCE_TEMPORARY
                        .replace("{player}", player)
                        .replace("{issuer}", punishment.getIssuer() == null ? "&4Console" : sender.getName())
                        .replace("{reason}", punishment.getAddedReason())
                        .replace("{duration}", TimeUtil.formatDetailed(punishment.getDuration())));
            }

            /*
            if (!silent) {
                Bukkit.broadcastMessage(message);
            }

             */

            JedisManager.writePacket(new PunishmentExecutePacket(punishment.getId(), silent, message));

            try {
                WebHookUtils webhook = new WebHookUtils(WebhookConfig.BAN_WEBHOOK_URL);
                String addedBy = punishment.getIssuer() == null ? "Console" : UUIDFetcher.fetchName(punishment.getIssuer()).orElse("Unknown");
                webhook.addEmbed(new WebHookUtils.EmbedObject()
                        .setTitle("New Ban (ID: " + punishment.getId() + ")")
                        .setDescription((punishment.getIssuer() == null ? "Console" : UUIDFetcher.fetchName(punishment.getIssuer()).orElse("Unknown"))
                                + " punished " + player)
                        .setColor(java.awt.Color.RED)
                        .addField("Punisher", addedBy, true)
                        .addField("Player", player, true)
                        .addField("Reason", reason, true)
                        .addField("Duration", punishment.isPermanent() ? "Permanent" : TimeUtil.formatDetailed(punishment.getDuration()), true)
                        .addField("Type", "Ban", true)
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
