package me.happy.warden.spigot.listener;

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.config.MessageConfig;
import me.happy.warden.spigot.util.HashUtil;
import me.happy.warden.spigot.util.TimeUtil;
import org.bson.Document;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.enforcedpvp.commons.utils.CC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ProfileListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncJoin(AsyncPlayerPreLoginEvent event) {
        PunishmentProfile profile = WardenHook.getInstance().getProfileManager().loadSync(event.getUniqueId());

        if (profile == null) {
            profile = new PunishmentProfile(event.getUniqueId(), event.getName());
        }

        String ip = HashUtil.getHash(event.getAddress().getHostAddress());

        if (profile.getIp() == null || !profile.getIp().equals(ip)) {
            profile.getIps().add(ip);
            profile.setIp(ip);
        }

        if (!profile.getName().equals(event.getName()))
            profile.setName(event.getName());

        profile.save();

        WardenHook.getInstance().getProfileManager().getProfiles().put(event.getUniqueId(), profile);

        UUIDFetcher.setName(event.getUniqueId(), event.getName());
        UUIDFetcher.setUUID(event.getName(), event.getUniqueId());

        handlePunishment(event, profile);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        PunishmentProfile profile = WardenHook.getInstance().getProfileManager().getProfile(event.getPlayer().getUniqueId());

        if (profile == null) {
            event.getPlayer().kickPlayer(CC.Red + "Your data failed to load. Please try joining again.");
        }
    }

    private void handlePunishment(AsyncPlayerPreLoginEvent event, PunishmentProfile profile) {
        if (checkPunishments(profile.getPunishments(), event)) return;

        List<Punishment> punishments = new ArrayList<>();

        PunishmentProfile.PROFILE_COLLECTION.getSync().aggregate(Arrays.asList(
                Aggregates.match(Filters.and(
                        Filters.in("ips", profile.getIp()),
                        Filters.not(Filters.in("alts", profile.getUuid().toString())))),
                Aggregates.lookup("punishments", "_id", "owner", "punishments")
        )).forEach(document -> {
            if (document.get("punishments") != null) {
                document.getList("punishments", Document.class)
                        .stream()
                        .map(Punishment::new)
                        .forEach(punishments::add);
            }
        });

        checkPunishments(punishments, event);

        punishments.clear();
    }

    private boolean checkPunishments(List<Punishment> punishments, AsyncPlayerPreLoginEvent event) {
        for (Punishment punishment : punishments) {
            if (punishment.isRemoved() || !punishment.isActive()) continue;

            if (punishment.getType() != PunishmentType.BAN && punishment.getType() != PunishmentType.BLACKLIST) continue;

            List<String> messages;

            if (punishment.getType() == PunishmentType.BAN && !MessageConfig.JOINABLE) {
                messages = punishment.isPermanent() ? MessageConfig.BAN_KICK_PERMANENT : MessageConfig.BAN_KICK_TEMPORARY;

                String message = messages.stream()
                        .map(s -> CC.translate(s)
                                .replace("{issuer}", punishment.getIssuer() == null ? CC.Red + "Console" :
                                        UUIDFetcher.fetchName(punishment.getIssuer()).orElse(CC.Red + "Unknown???"))
                                .replace("{reason}", punishment.getAddedReason())
                                .replace("{expires}", TimeUtil.formatDetailed((punishment.getAddedAt() + punishment.getDuration()) - System.currentTimeMillis()))
                                .replace("{duration}", TimeUtil.formatDetailed(punishment.getDuration())))
                        .collect(Collectors.joining("\n"));


/*                event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_OTHER);
                event.setKickMessage(message);*/
                return true;
            }

            if (punishment.getType() == PunishmentType.BLACKLIST) {
                messages = MessageConfig.BLACKLIST_KICK;

                String message = messages.stream()
                        .map(s -> CC.translate(s)
                                .replace("{issuer}", punishment.getIssuer() == null ? CC.Red + "Console" : UUIDFetcher.fetchName(punishment.getIssuer())
                                        .orElse(CC.Red + "Unknown???"))
                                .replace("{reason}", punishment.getAddedReason()))
                        .collect(Collectors.joining("\n"));

                event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_OTHER);
                event.setKickMessage(message);
                return true;
            }
        }

        return false;
    }
}