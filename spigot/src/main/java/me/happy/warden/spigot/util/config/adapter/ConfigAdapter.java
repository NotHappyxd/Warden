package me.happy.warden.spigot.util.config.adapter;

import org.bukkit.configuration.file.FileConfiguration;

public interface ConfigAdapter<T> {

    T deserialize(String path, FileConfiguration config);

    void serialize(Object value, String path, FileConfiguration config);
}
