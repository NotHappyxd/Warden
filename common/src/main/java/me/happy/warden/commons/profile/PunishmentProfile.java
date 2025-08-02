package me.happy.warden.commons.profile;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import lombok.Getter;
import lombok.Setter;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import org.bson.Document;
import org.enforcedpvp.commons.database.mongo.Collection;
import org.enforcedpvp.commons.database.mongo.MongoManager;
import org.enforcedpvp.commons.database.mongo.subscriber.CommandSubscriber;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
public class PunishmentProfile {

    private final UUID uuid;
    private String name;
    private Set<String> ips = new HashSet<>();
    private Set<UUID> alts = new HashSet<>();
    private List<Punishment> punishments = new ArrayList<>();
    private String ip;

    public static final Collection PROFILE_COLLECTION = MongoManager.getCollection("warden", "profiles");

    public PunishmentProfile(UUID uuid) {
        this.uuid = uuid;
    }

    public PunishmentProfile(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public PunishmentProfile(Document document) {
        this.uuid = UUID.fromString(document.getString("_id"));
        this.name = document.getString("name");
        this.ips = new HashSet<>(document.getList("ips", String.class));
        this.ip = document.getString("ip");
        this.alts = document.getList("alts", String.class).stream().map(UUID::fromString).collect(Collectors.toSet());

        if (document.containsKey("punishments")) {
            this.punishments = document.getList("punishments", Document.class)
                    .stream()
                    .map(Punishment::new)
                    .collect(Collectors.toList());
        }
    }

    public void save() {
        PROFILE_COLLECTION.getAsync().replaceOne(Filters.eq("_id", uuid.toString()), toBson(), new ReplaceOptions().upsert(true))
                .subscribe(new CommandSubscriber(1));
    }

    public void saveBlocking() {
        PROFILE_COLLECTION.getSync().replaceOne(Filters.eq("_id", uuid.toString()), toBson(), new ReplaceOptions().upsert(true));
    }

    public Document toBson() {
        return new Document("_id", uuid.toString())
                .append("name", name)
                .append("nameToLowerCase", name.toLowerCase())
                .append("ips", ips)
                .append("ip", ip)
                .append("alts", alts.stream()
                        .map(UUID::toString)
                        .collect(Collectors.toList()));
    }

    public Optional<Punishment> getActivePunishmentType(PunishmentType type) {
        return punishments.stream()
                .filter(punishment -> punishment.getType() == type && punishment.isActive() && !punishment.isRemoved() && !punishment.hasExpired())
                .findFirst();
    }
}
