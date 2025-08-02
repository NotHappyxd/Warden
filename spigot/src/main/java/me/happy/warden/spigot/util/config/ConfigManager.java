package me.happy.warden.spigot.util.config;

import com.google.common.base.Charsets;
import lombok.SneakyThrows;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.util.config.adapter.ConfigAdapter;
import me.happy.warden.spigot.util.config.adapter.impl.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.file.YamlRepresenter;
import org.bukkit.plugin.java.JavaPlugin;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.representer.Representer;

import javax.annotation.Nullable;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private final Map<Class<?>, ConfigAdapter<?>> configAdapterMap = new HashMap<>();

    public ConfigManager() {
        addAdapters(String.class, new StringConfigAdapter());
        addAdapters(List.class, new StringListConfigAdapter());
        addAdapters(int.class, new IntegerAdapter());
        addAdapters(double.class, new DoubleAdapter());
        addAdapters(boolean.class, new BooleanAdapter());
    }

    public void addAdapters(Class<?> clazz, ConfigAdapter<?> adapter) {
        configAdapterMap.put(clazz, adapter);
    }

    @SneakyThrows
    public void save(Class<?> clazz, @Nullable Object object) {
        ConfigFile file = clazz.getAnnotation(ConfigFile.class);

        if (file == null) {
            throw new IllegalArgumentException("Class " + clazz.getName() + " is not annotated with @ConfigFile");
        }

        File configFile = new File(JavaPlugin.getPlugin(Warden.class).getDataFolder(), file.name());

        if (!configFile.exists())
            configFile.createNewFile();

        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(configFile);

        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            ConfigValue value = field.getAnnotation(ConfigValue.class);

            if (value == null) {
                continue;
            }

            String path = value.path().isEmpty() ? field.getName() : value.path();
            ConfigAdapter<?> adapter = configAdapterMap.get(field.getType());

            if (adapter == null && !field.getClass().isPrimitive()) {
                throw new IllegalArgumentException("No adapter found for type " + field.getType().getName());
            }

            Object owner = Modifier.isStatic(field.getModifiers()) ? null : object;

            if (field.getClass().isPrimitive() && adapter == null) {
                configuration.set(path, field.get(owner));
            } else {
                adapter.serialize(field.get(owner), path, configuration);
            }

            // Comment
            if (value.comment().length > 0 && value.comment()[0].length() > 0) {
                String comment = String.join("\n", value.comment());

                configuration.set(path + "_COMMENT_TO_REPLACE", comment.replace(":", "{REPLACE_WITH_COLON}"));
            }
        }

        saveFile(configuration, configFile);
    }

    @SneakyThrows
    public void load(Class<?> clazz, @Nullable Object object) {
        ConfigFile file = clazz.getAnnotation(ConfigFile.class);

        if (file == null) {
            throw new IllegalArgumentException("Class " + clazz.getName() + " is not annotated with @ConfigFile");
        }

        File configFile = new File(JavaPlugin.getPlugin(Warden.class).getDataFolder(), file.name());

        if (!configFile.getParentFile().exists()) {
            configFile.getParentFile().mkdirs();
        }

        if (!configFile.exists()) {
            configFile.createNewFile();
            save(clazz, object);

            return;
        }

        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(configFile);

        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            ConfigValue value = field.getAnnotation(ConfigValue.class);

            if (value == null) {
                continue;
            }

            Object owner = Modifier.isStatic(field.getModifiers()) ? null : object;
            String path = value.path().isEmpty() ? field.getName() : value.path();
            ConfigAdapter<?> adapter = configAdapterMap.get(field.getType());

            if (adapter == null && !field.getClass().isPrimitive()) {
                throw new IllegalArgumentException("No adapter found for type " + field.getType().getName());
            }

            if (configuration.get(path) == null) {
                if (adapter == null && !field.getClass().isPrimitive()) {
                    throw new IllegalArgumentException("No adapter found for type " + field.getType().getName());
                }

                if (field.getClass().isPrimitive() && adapter == null) {
                    configuration.set(path, field.get(owner));
                } else {
                    adapter.serialize(field.get(owner), path, configuration);
                }
            }

            if (field.getClass().isPrimitive() && adapter == null) {
                field.set(owner, configuration.get(path));
            } else {
                field.set(owner, adapter.deserialize(path, configuration));
            }
        }

        saveFile(configuration, configFile);
    }

    @SneakyThrows
    private void saveFile(YamlConfiguration configuration, File configFile) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        options.setIndent(2);
        options.setDefaultScalarStyle(DumperOptions.ScalarStyle.DOUBLE_QUOTED);

        Representer yamlRepresenter = new YamlRepresenter();
        yamlRepresenter.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);

        Yaml yaml = new Yaml(yamlRepresenter, options);

        com.google.common.io.Files.createParentDirs(configFile);
        String data = yaml.dump(configuration.getValues(false));
        data = data.equals("{}\n") ? "" : data;

        Files.write(configFile.toPath(), data.getBytes(Charsets.UTF_8));

        // Comments
        List<String> lines = Files.readAllLines(configFile.toPath());
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);

            if (line.contains("_COMMENT_TO_REPLACE: ")) {
                String comment = line.split("_COMMENT_TO_REPLACE: ")[1];
                comment = comment.replace("{REPLACE_WITH_COLON}", ":");

                lines.set(i, "# " + comment);
            }
        }

        FileWriter writer = new FileWriter(configFile);

        writer.write(String.join("\n", lines));
        writer.close();
    }
}
