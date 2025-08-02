package me.happy.warden.commons;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.enforcedpvp.commons.CommonsPlugin;
import org.enforcedpvp.commons.database.redis.JedisManager;
import redis.clients.jedis.Jedis;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class UUIDFetcher {

    private static final Gson GSON = new Gson();
    public static String JEDIS_PASSWORD;

    private static final Map<String, UUID> nameToUUIDCache = new ConcurrentHashMap<>();
    private static final Map<UUID, String> uuidToNameCache = new ConcurrentHashMap<>();

    public static Optional<UUID> fetchUUID(String name) {
        if (nameToUUIDCache.containsKey(name.toLowerCase())) {
            return Optional.of(nameToUUIDCache.get(name.toLowerCase()));
        }

        try (Jedis jedis = JedisManager.getPool().getResource()) {
            auth(jedis);
            String uuid = jedis.hget("name-uuids", name.toLowerCase());

            if (uuid != null) {
                nameToUUIDCache.put(name.toLowerCase(), UUID.fromString(uuid));
                uuidToNameCache.put(UUID.fromString(uuid), name);

                return Optional.of(UUID.fromString(uuid));
            }
        }

        try {
            HttpURLConnection connection = (HttpURLConnection) new URL("https://api.mojang.com/users/profiles/minecraft/" + name).openConnection();
            connection.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }

            in.close();
            connection.disconnect();

            JsonObject jsonObject = GSON.fromJson(content.toString(), JsonObject.class);
            String formattedUUID = jsonObject.get("id").getAsString().replaceFirst(
                    "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                    "$1-$2-$3-$4-$5"
            );

            setName(UUID.fromString(formattedUUID), name);
            setUUID(name, UUID.fromString(formattedUUID));

            return Optional.of(UUID.fromString(formattedUUID));
        } catch (IOException e) {
            WardenHook.getInstance().getLogger().severe("Failed to fetch UUID for name " + name + "!");
            return Optional.empty();
        }
    }

    public static Optional<String> fetchName(UUID uuid) {
        if (uuidToNameCache.containsKey(uuid)) {
            return Optional.of(uuidToNameCache.get(uuid));
        }

        try (Jedis jedis = JedisManager.getPool().getResource()) {
            auth(jedis);
            String name = jedis.hget("uuid-names", uuid.toString().toLowerCase());

            if (name != null) {
                uuidToNameCache.put(uuid, name);
                nameToUUIDCache.put(name.toLowerCase(), uuid);

                return Optional.of(name);
            }
        }

        try {
            HttpURLConnection connection = (HttpURLConnection) new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.toString()).openConnection();
            connection.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }

            in.close();
            connection.disconnect();

            JsonObject jsonObject = GSON.fromJson(content.toString(), JsonObject.class);
            String name = jsonObject.get("name").getAsString();

            setName(uuid, name);
            setUUID(name, UUID.fromString(jsonObject.get("id").getAsString().replaceFirst(
                    "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                    "$1-$2-$3-$4-$5"
            )));

            return Optional.of(name);
        } catch (IOException e) {
            WardenHook.getInstance().getLogger().severe("Failed to fetch name for UUID " + uuid.toString() + "!");
            return Optional.empty();
        }
    }

    public static void setName(UUID uuid, String name) {
        uuidToNameCache.put(uuid, name);
        nameToUUIDCache.put(name.toLowerCase(), uuid);

        try (Jedis jedis = JedisManager.getPool().getResource()) {
            auth(jedis);
            jedis.hset("uuid-names", uuid.toString().toLowerCase(), name);
        }
    }

    public static void setUUID(String name, UUID uuid) {
        uuidToNameCache.put(uuid, name);
        nameToUUIDCache.put(name.toLowerCase(), uuid);

        try (Jedis jedis = JedisManager.getPool().getResource()) {
            auth(jedis);
            jedis.hset("name-uuids", name.toLowerCase(), String.valueOf(uuid));
        }
    }

    private static void auth(Jedis jedis) {
        if (!JEDIS_PASSWORD.isEmpty())
            jedis.auth(JEDIS_PASSWORD);
    }

    static {
        JEDIS_PASSWORD = CommonsPlugin.getInstance().getConfig().getString("database.redis.password");
    }
}
