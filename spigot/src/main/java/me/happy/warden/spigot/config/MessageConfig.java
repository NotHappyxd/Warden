package me.happy.warden.spigot.config;

import me.happy.warden.spigot.util.config.ConfigFile;
import me.happy.warden.spigot.util.config.ConfigValue;

import java.util.Arrays;
import java.util.List;

@ConfigFile(name = "message.yml")
public class MessageConfig {


    @ConfigValue(path = "joinable")
    public static boolean JOINABLE = false;

    @ConfigValue(path = "prefix")
    public static String PREFIX = "&4&lWarden ";
    @ConfigValue(path = "ban.announce.permanent")
    public static String BAN_ANNOUNCE_PERMANENT = "&7{player} &chas been permanently banned by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "ban.announce.temporary")
    public static String BAN_ANNOUNCE_TEMPORARY = "&7{player} &chas been banned by &7{issuer} &cfor &7{duration} &cfor &7{reason}&c!.";

    @ConfigValue(path = "blacklist.announce")
    public static String BLACKLIST_ANNOUNCE = "&7{player} &chas been blacklisted by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "blacklist.unblacklist.announce")
    public static String UNBLACKLIST_ANNOUNCE = "&7{player} &chas been unblacklisted by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "blacklist.kick")
    public static List<String> BLACKLIST_KICK = Arrays.asList(
            "&cYou have been blacklisted by &7{issuer} &cfor &7{reason}&c!",
            "&cAppeal at &7test.com&c!"
    );

    @ConfigValue(path = "unban.announce")
    public static String UNBAN_ANNOUNCE = "&7{player} &chas been unbanned by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "ban.kick.permanent")
    public static List<String> BAN_KICK_PERMANENT = Arrays.asList(
            "&cYou have been permanently banned by &7{issuer} &cfor &7{reason}&c!",
            "&cAppeal at &7test.com&c!"
    );

    @ConfigValue(path = "ban.kick.temporary")
    public static List<String> BAN_KICK_TEMPORARY = Arrays.asList(
            "&cYou have been banned by &7{issuer} &cfor &7{duration} &cfor &7{reason}&c!",
            "Expires in &7{expires}&c!",
            "&cAppeal at &7test.com&c!"
    );

    @ConfigValue(path = "mute.announce.permanent")
    public static String MUTE_ANNOUNCE_PERMANENT = "&7{player} &chas been permanently muted by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "mute.announce.temporary")
    public static String MUTE_ANNOUNCE_TEMPORARY = "&7{player} &chas been muted by &7{issuer} &cfor &7{duration} &cfor &7{reason}&c!.";

    @ConfigValue(path = "mute.message.permanent")
    public static String MUTE_MESSAGE_PERMANENT = "&cYou have been permanently muted by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "mute.message.temporary")
    public static String MUTE_MESSAGE_TEMPORARY = "&cYou have been muted by &7{issuer} &cfor &7{duration} &cfor &7{reason}&c!.";

    @ConfigValue(path = "unmute.announce")
    public static String UNMUTE_ANNOUNCE = "&7{player} &chas been unmuted by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "warn.announce.permanent")
    public static String WARN_ANNOUNCE_PERMANENT = "&7{player} &chas been permanently warned by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "warn.announce.temporary")
    public static String WARN_ANNOUNCE_TEMPORARY = "&7{player} &chas been warned by &7{issuer} &cfor &7{duration} &cfor &7{reason}&c!.";

    @ConfigValue(path = "warn.message.permanent")
    public static String WARN_MESSAGE_PERMANENT = "&cYou have been permanently warned by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "warn.message.temporary")
    public static String WARN_MESSAGE_TEMPORARY = "&cYou have been warned by &7{issuer} &cfor &7{duration} &cfor &7{reason}&c!.";

    @ConfigValue(path = "warn.threshold")
    public static int WARN_THRESHOLD = 3;

    @ConfigValue(path = "kick.announce")
    public static String KICK_ANNOUNCE = "&7{player} &chas been kicked by &7{issuer} &cfor &7{reason}&c!.";

    @ConfigValue(path = "kick.message")
    public static List<String> KICK_MESSAGE = Arrays.asList(
            "&cYou have been kicked by &7{issuer} &cfor &7{reason}&c!",
            "&cAppeal at &7test.com&c!"
    );
}
