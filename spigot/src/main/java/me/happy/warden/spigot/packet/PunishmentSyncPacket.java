package me.happy.warden.spigot.packet;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.spigot.Warden;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.database.redis.Packet;
import org.enforcedpvp.commons.utils.CC;

import java.util.Optional;


@AllArgsConstructor
@NoArgsConstructor
public class PunishmentSyncPacket extends Packet {

    private final transient Warden warden = JavaPlugin.getPlugin(Warden.class);
    private int punishmentId;

    @Override
    public void onReceive() {
        WardenHook.getInstance().getPunishmentManager().getPunishmentById(punishmentId, punishment -> {
            if (punishment == null) {
                warden.getLogger().severe(CC.Red + "An error occurred while trying to sync punishment with id " + punishmentId + ". Please report to administration.");
                return;
            }

            Player player = Bukkit.getPlayer(punishment.getOwner());

            if (player == null) return;

            PunishmentProfile profile = WardenHook.getInstance().getProfileManager().getProfile(player.getUniqueId());

            Optional<Punishment> optionalPunishment = profile.getPunishments().stream()
                    .filter(punishment1 -> punishment1.getId() == punishmentId)
                    .findAny();

            if (!optionalPunishment.isPresent()) {
                warden.getLogger().severe(CC.Red + "An error occurred while trying to sync punishment with id " + punishmentId + ". Punishment not in profile. Please report to administration.");
                return;
            }

            Punishment punishment1 = optionalPunishment.get();

            punishment1.setRemoved(punishment.isRemoved());
            punishment1.setRemovedAt(punishment.getRemovedAt());
            punishment1.setRemovedBy(punishment.getRemovedBy());
            punishment1.setRemovedReason(punishment.getRemovedReason());
        });
    }


    @Override
    public String getIdentifier() {
        return "PunishmentSyncPacket";
    }
}
