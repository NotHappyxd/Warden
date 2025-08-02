package me.happy.warden.spigot.util.config.adapter.impl;

import me.happy.warden.spigot.util.config.adapter.ConfigAdapter;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class StringListConfigAdapter implements ConfigAdapter<List<String>> {

    private final String[] quotedCharacters = new String[]{":", "{", "}", "[", "]", ",", "&", "*", "#", "?", "|", "!", "-", "<", ">", "=", "!", "%", "@", "`"};

    @Override
    public List<String> deserialize(String path, FileConfiguration config) {
        return config.getStringList(path);
    }

    @Override
    public void serialize(Object value, String path, FileConfiguration config) {
        List<String> list = (List<String>) value;

        config.set(path, list);
    }
}
