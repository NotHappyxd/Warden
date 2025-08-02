package me.happy.warden.commons.punishment;

import lombok.Getter;


@Getter
public enum PunishmentType {
    BLACKLIST("Blacklist", "&4", 1),
    BAN("Ban", "&c", 14),
    MUTE("Mute", "&a", 10),
    WARN("Warn", "&e", 8),
    KICK("Kick", "&f", 0);

    private final String displayName;
    private final String color;
    private final int dyeColor;

    PunishmentType(String displayName, String color, int dyeColor) {
        this.displayName = displayName;
        this.color = color;
        this.dyeColor = dyeColor;
    }
}
