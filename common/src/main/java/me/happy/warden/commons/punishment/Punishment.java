package me.happy.warden.commons.punishment;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.happy.warden.commons.UUIDFetcher;
import org.bson.Document;
import org.enforcedpvp.commons.database.mongo.Collection;
import org.enforcedpvp.commons.database.mongo.MongoManager;
import org.enforcedpvp.commons.database.mongo.subscriber.CommandSubscriber;

import java.util.UUID;

@Getter
@Setter
@ToString
public class Punishment {

    private PunishmentType type;
    private boolean active = true, removed = false;
    private long addedAt, removedAt, duration;
    private final int id;
    private UUID issuer, removedBy, owner;
    private String addedReason, removedReason;

    public static Collection COLLECTION = MongoManager.getCollection("warden", "punishments");

    public Punishment(int id, UUID owner, PunishmentType type, UUID issuer, long addedAt, String addedReason, long duration) {
        this.id = id;
        this.owner = owner;
        this.type = type;
        this.issuer = issuer;
        this.addedAt = addedAt;
        this.addedReason = addedReason;
        this.duration = duration;
    }

    public Punishment(Document document) {
        this.id = document.getInteger("_id");
        this.owner = UUID.fromString(document.getString("owner"));
        this.type = PunishmentType.valueOf(document.getString("type"));
        this.active = document.getBoolean("active");
        this.issuer = document.getString("issuer").equals("null") ? null : UUID.fromString(document.getString("issuer"));
        this.addedAt = document.getLong("addedAt");
        this.addedReason = document.getString("addedReason");
        this.duration = document.getLong("duration");

        if (document.getBoolean("removed")) {
            this.removed = document.getBoolean("removed");
            this.removedAt = document.getLong("removedAt");
            this.removedBy = document.getString("removedBy").equals("null") ? null : UUID.fromString(document.getString("removedBy"));
            this.removedReason = document.getString("removedReason");
        }

        if (hasExpired() && !isRemoved()) {
            this.removed = true;
            this.setRemovedAt(addedAt + duration);
            this.removedBy = null;
            this.removedReason = "Expired";

            save();
        }
    }
    public boolean hasExpired() {
        return !isPermanent() && addedAt + duration <= System.currentTimeMillis();
    }

    public void save() {
        COLLECTION.getAsync().replaceOne(Filters.eq("_id", id), toBson(), new ReplaceOptions().upsert(true))
                .subscribe(new CommandSubscriber(1));
    }

    public void saveBlocking() {
        COLLECTION.getSync().replaceOne(Filters.eq("_id", id), toBson(), new ReplaceOptions().upsert(true));
    }

    public boolean isPermanent() {
        return duration == Long.MAX_VALUE;
    }

    public Document toBson() {
        return new Document("_id", id)
                .append("owner", owner.toString())
                .append("type", type.toString())
                .append("active", active)
                .append("issuer", issuer == null ? "null" : issuer.toString())
                .append("addedAt", addedAt)
                .append("addedReason", addedReason)
                .append("duration", duration)
                .append("removed", removed)
                .append("removedAt", removedAt)
                .append("removedBy", removedBy == null ? "null" : removedBy.toString())
                .append("removedReason", removedReason == null ? "null" : removedReason);
    }

    public String getAddedByName() {
        if (issuer != null) {
            return UUIDFetcher.fetchName(issuer).orElse("§4Unknown???");
        }

        return "§4Console";
    }

    public String getRemovedByName() {
        if (removedBy != null) {
            return UUIDFetcher.fetchName(removedBy).orElse("§4Unknown???");
        }

        return "§4Console";
    }

    public boolean isActive() {
        return (isPermanent() || !hasExpired()) && !removed;
    }
}