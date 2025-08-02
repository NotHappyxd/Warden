package me.happy.warden.commons;

import com.mongodb.client.model.Indexes;
import lombok.Getter;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.profile.PunishmentProfileManager;
import me.happy.warden.commons.punishment.PunishmentManager;

import java.util.logging.Logger;

@Getter
public class WardenHook {

    private static WardenHook instance;
    private PunishmentManager punishmentManager;
    private PunishmentProfileManager profileManager;
    private Logger logger;

    public void init(Logger logger) {
        instance = this;

        this.punishmentManager = new PunishmentManager();
        this.profileManager = new PunishmentProfileManager();

        this.logger = logger;
    }

    public static WardenHook getInstance() {
        return instance;
    }
}
