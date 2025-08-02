package me.happy.warden.spigot.util.config.adapter.impl;

import me.happy.warden.spigot.util.config.adapter.ConfigAdapter;
import org.bukkit.configuration.file.FileConfiguration;

public class BooleanAdapter implements ConfigAdapter<Boolean> {
    @Override
    public Boolean deserialize(String path, FileConfiguration config) {
        return config.getBoolean(path);
    }

    @Override
    public void serialize(Object value, String path, FileConfiguration config) {
        config.set(path, value);
    }
}
