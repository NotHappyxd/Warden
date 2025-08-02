package me.happy.warden.spigot.util.config.adapter.impl;

import me.happy.warden.spigot.util.config.adapter.ConfigAdapter;
import org.bukkit.configuration.file.FileConfiguration;

public class IntegerAdapter implements ConfigAdapter<Integer> {


    @Override
    public Integer deserialize(String path, FileConfiguration config) {
        return config.getInt(path);
    }

    @Override
    public void serialize(Object value, String path, FileConfiguration config) {
        config.set(path, value);
    }
}
