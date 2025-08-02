package me.happy.warden.spigot.packet;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.config.MessageConfig;
import me.happy.warden.spigot.util.Tasks;
import me.happy.warden.spigot.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.database.redis.Packet;
import org.enforcedpvp.commons.utils.CC;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
public class PunishmentExecutePacket extends Packet {

    private final transient Warden warden = JavaPlugin.getPlugin(Warden.class);

    private int punishmentId;
    private boolean silent;
    private String message;

    @Override
    public void onReceive() {
        WardenHook.getInstance().getPunishmentManager().getPunishmentById(punishmentId, punishment -> {
            if (punishment == null) {
                warden.getLogger().severe(CC.Red + "An error occurred while trying to process punishment with id " + punishmentId + ". Please report to administration.");
                // Bukkit.getConsoleSender().sendMessage(Warden.prefix(CC.Red + "An error occurred while trying to process punishment (id={0})", punishmentId));

                return;
            }

            if (silent) {
                Bukkit.broadcast(message, "warden.staff");
                Bukkit.getConsoleSender().sendMessage(message);
            }else {
                Bukkit.broadcastMessage(message);
            }
            if (silent && isSame()) {
                Bukkit.getConsoleSender().sendMessage(message);
            }

            Player player = Bukkit.getPlayer(punishment.getOwner());

            if (player != null) {
                handle(player, punishment);
            }

            if (punishment.getType() == PunishmentType.BAN || punishment.getType() == PunishmentType.BLACKLIST) {
                WardenHook.getInstance().getProfileManager().getOrLoadProfile(punishment.getOwner(), profile -> {
                    WardenHook.getInstance().getProfileManager().getProfiles().values()
                            .stream()
                            .filter(online -> online.getIp().equals(profile.getIp()) || profile.getIps().contains(online.getIp()))
                            .filter(online -> !profile.getAlts().contains(online.getUuid()))
                            .filter(online -> !online.getUuid().equals(punishment.getOwner()))
                            .map(online -> Bukkit.getPlayer(online.getUuid()))
                            .filter(Objects::nonNull)
                            .forEach(online -> {
                                handle(online, punishment);

                                Bukkit.broadcast(Warden.prefix("&c{0} &7has been banned for a punishment related to &c{1}.", online.getName(),
                                        UUIDFetcher.fetchName(punishment.getOwner()).orElse("Unknown")), "warden.staff");
                            });
                }, false);
            }
        });
    }

    private void handle(Player player, Punishment punishment) {
        PunishmentProfile profile = WardenHook.getInstance().getProfileManager().getProfile(player.getUniqueId());

        if (profile != null)
            profile.getPunishments().add(punishment);

        switch (punishment.getType()) {
            case BAN: {
                List<String> messages = punishment.isPermanent() ? MessageConfig.BAN_KICK_PERMANENT : MessageConfig.BAN_KICK_TEMPORARY;

                String message = messages.stream()
                        .map(s -> CC.translate(s)
                                .replace("{issuer}", getIssuerName(punishment.getIssuer()))
                                .replace("{reason}", punishment.getAddedReason())
                                .replace("{expires}", TimeUtil.formatDetailed((punishment.getAddedAt() + punishment.getDuration()) - System.currentTimeMillis()))
                                .replace("{duration}", TimeUtil.formatDetailed(punishment.getDuration()))
                                .replace("{id}", String.valueOf(punishment.getId())))
                        .collect(Collectors.joining("\n"));

                Tasks.runSync(() -> player.kickPlayer(message));
                break;
            }

            case BLACKLIST: {
                List<String> messages = MessageConfig.BLACKLIST_KICK;

                String message = messages.stream()
                        .map(s -> CC.translate(s)
                                .replace("{issuer}", getIssuerName(punishment.getIssuer()))
                                .replace("{reason}", punishment.getAddedReason())
                                .replace("{id}", String.valueOf(punishment.getId())))
                        .collect(Collectors.joining("\n"));

                Tasks.runSync(() -> {
                    player.kickPlayer(message);
                });
                break;
            }

            case MUTE: {
                String message = CC.translate(punishment.isPermanent() ? MessageConfig.MUTE_MESSAGE_PERMANENT : MessageConfig.MUTE_MESSAGE_TEMPORARY);

                message = message.replace("{reason}", punishment.getAddedReason())
                        .replace("{duration}", TimeUtil.formatDetailed(punishment.getDuration()))
                        .replace("{issuer}", getIssuerName(punishment.getIssuer()))
                        .replace("{remaining}", TimeUtil.formatDetailed((punishment.getAddedAt() + punishment.getDuration()) + System.currentTimeMillis()));

                player.sendMessage(message);

                break;
            }

            case WARN: {
                String message = CC.translate(punishment.isPermanent() ? MessageConfig.WARN_MESSAGE_PERMANENT : MessageConfig.WARN_MESSAGE_TEMPORARY);

                message = message.replace("{issuer}", getIssuerName(punishment.getIssuer()))
                        .replace("{reason}", punishment.getAddedReason())
                        .replace("{id}", String.valueOf(punishment.getId()))
                        .replace("{duration}", TimeUtil.formatDetailed(punishment.getDuration()));

                player.sendMessage(message);
                break;
            }
        }
    }

    private String getIssuerName(UUID uuid) {
        if (uuid == null)
            return CC.Red + "Console";

        return UUIDFetcher.fetchName(uuid).orElse(CC.Red + "Unknown");
    }

    @Override
    public String getIdentifier() {
        return "PunishmentExecutePacket";
    }
}
