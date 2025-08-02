package me.happy.warden.spigot.util.config.adapter.impl;

import me.happy.warden.spigot.util.config.adapter.ConfigAdapter;
import org.bukkit.configuration.file.FileConfiguration;

public class DoubleAdapter implements ConfigAdapter<Double> {


    @Override
    public Double deserialize(String path, FileConfiguration config) {
        return config.getDouble(path);
    }

    @Override
    public void serialize(Object value, String path, FileConfiguration config) {
        config.set(path, value);
    }
}
