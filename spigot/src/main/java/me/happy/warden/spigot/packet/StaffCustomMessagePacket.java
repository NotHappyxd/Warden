package me.happy.warden.spigot.packet;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.bukkit.Bukkit;
import org.enforcedpvp.commons.database.redis.Packet;

@AllArgsConstructor
@NoArgsConstructor
public class StaffCustomMessagePacket extends Packet {

    private String message;
    private String permission;
    private boolean sendSameServer;

    public StaffCustomMessagePacket(String message) {
        this.message = message;
        this.permission = "warden.staff";
    }

    @Override
    public void onReceive() {
        if (!sendSameServer && isSame()) return;

        Bukkit.broadcast(message, this.permission);
    }


    @Override
    public String getIdentifier() {
        return "StaffCustomMessagePacket";
    }
}
