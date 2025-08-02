package me.happy.warden.spigot.listener;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.config.MessageConfig;
import me.happy.warden.spigot.util.TimeUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.enforcedpvp.commons.utils.CC;
import org.enforcedpvp.commons.utils.TimeUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class PunishmentListener implements Listener {

    private static final Set<String> blockCommands = Sets.newHashSet("/whisper", "/emsg ", "/msg ", "/message ", "/reply ", "/r ", "/pm ", "/tell", "/etell", "/say", "/t");

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        PunishmentProfile profile = WardenHook.getInstance().getProfileManager().getProfile(event.getPlayer().getUniqueId());
        Optional<Punishment> punishment = profile.getActivePunishmentType(PunishmentType.MUTE);

        if (punishment.isPresent()) {
            event.setCancelled(true);
            sendMessage(event.getPlayer(), punishment.get());
        }
    }


    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        PunishmentProfile profile = WardenHook.getInstance().getProfileManager().getProfile(event.getPlayer().getUniqueId());
        if (profile == null) return;

        Optional<Punishment> punishment = profile.getActivePunishmentType(PunishmentType.MUTE);

        if (punishment.isPresent()) {
            String command = event.getMessage().toLowerCase();

            if (contains(command)) {
                event.setCancelled(true);
                sendMessage(event.getPlayer(), punishment.get());
            }
        }
    }

    private void sendMessage(Player player, Punishment punishment) {
        long expiresIn = (punishment.getAddedAt() + punishment.getDuration()) - System.currentTimeMillis();
        player.sendMessage(CC.translate("&8&l&m-------------------------------"));
        player.sendMessage(CC.translate("&7You have been muted for '&f" + punishment.getAddedReason() + "&7'"));
        player.sendMessage(CC.translate("&7Your mute will expire in &c" + (punishment.isPermanent() ? "Never" : TimeUtils.formatSeconds(expiresIn / 1000L))));
        player.sendMessage("");
        player.sendMessage(CC.translate("&7Find out more information at &6discord.gg/hyperpvp"));
        player.sendMessage(CC.translate("&7Mute ID: &r#" + punishment.getId()));
        player.sendMessage(CC.translate("&8&l&m-------------------------------"));
    }


    private boolean contains(String command) {
        return blockCommands.stream().anyMatch(command::startsWith);
    }
}
