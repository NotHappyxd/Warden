package me.happy.warden.spigot.util.config.adapter.impl;

import me.happy.warden.spigot.util.config.adapter.ConfigAdapter;
import org.bukkit.configuration.file.FileConfiguration;

public class StringConfigAdapter implements ConfigAdapter<String> {

    private final String[] quotedCharacters = new String[]{":", "{", "}", "[", "]", ",", "&", "*", "#", "?", "|", "!", "-", "<", ">", "=", "!", "%", "@", "`"};

    @Override
    public String deserialize(String path, FileConfiguration config) {
        return config.getString(path);
    }

    @Override
    public void serialize(Object value, String path, FileConfiguration config) {
        String string = (String) value;

        config.set(path, value);
    }
}
