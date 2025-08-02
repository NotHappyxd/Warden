package me.happy.warden.spigot.util;

import me.happy.warden.spigot.Warden;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Tasks {

    public static void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(JavaPlugin.getPlugin(Warden.class), runnable);
    }

    public static void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(JavaPlugin.getPlugin(Warden.class), runnable);
    }
}
