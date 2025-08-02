package me.happy.warden.spigot.config;

import me.happy.warden.spigot.util.config.ConfigFile;
import me.happy.warden.spigot.util.config.ConfigValue;

@ConfigFile(name = "webhook.yml")
public class WebhookConfig {

    @ConfigValue(path = "bans")
    public static String BAN_WEBHOOK_URL = "https://discordapp.com/api/webhooks/1234567890/abcdefghijklmnopqrstuvwxyz";

    @ConfigValue(path = "blacklists")
    public static String BLACKLIST_WEBHOOK_URL = "https://discordapp.com/api/webhooks/1234567890/abcdefghijklmnopqrstuvwxyz";

    @ConfigValue(path = "punishments")
    public static String PUNISHMENT_WEBHOOK_URL = "https://discordapp.com/api/webhooks/1234567890/abcdefghijklmnopqrstuvwxyz";

    @ConfigValue(path = "removal")
    public static String REMOVAL_WEBHOOK_URL = "https://discordapp.com/api/webhooks/1234567890/abcdefghijklmnopqrstuvwxyz";
}
