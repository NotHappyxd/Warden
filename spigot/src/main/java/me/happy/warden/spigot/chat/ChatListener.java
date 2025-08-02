package me.happy.warden.spigot.chat;

import me.happy.warden.spigot.Warden;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    private final Warden warden;

    public ChatListener(Warden warden) {
        this.warden = warden;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onChat(AsyncPlayerChatEvent event) {
        if (this.warden.getChatManager().isMuted() && !event.getPlayer().hasPermission("warden.staff")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Warden.prefix("&cChat is currently muted."));
        }
    }
}
