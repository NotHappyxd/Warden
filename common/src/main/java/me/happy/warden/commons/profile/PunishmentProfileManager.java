package me.happy.warden.commons.profile;

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import lombok.Getter;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Getter
public class PunishmentProfileManager {

    private final Map<UUID, PunishmentProfile> profiles = new ConcurrentHashMap<>();

    public void load(UUID uuid, Consumer<PunishmentProfile> callback, boolean loadPunishments) {
        List<Bson> pipeline = new ArrayList<>(loadPunishments ? 2 : 1);
        pipeline.add(Aggregates.match(Filters.eq("_id", uuid.toString())));

        if (loadPunishments)
            pipeline.add(Aggregates.lookup("punishments", "_id", "owner", "punishments"));

        PunishmentProfile.PROFILE_COLLECTION.getAsync().aggregate(pipeline).subscribe(new RequestSubscriber(1) {
            private boolean found = false;

            @Override
            public void onNext(Document document) {
                callback.accept(new PunishmentProfile(document));
                found = true;
            }

            @Override
            public void onComplete() {
                if (!found)
                    callback.accept(null);

                pipeline.clear();
            }
        });
    }

    public PunishmentProfile loadSync(UUID uuid) {
        Document document = PunishmentProfile.PROFILE_COLLECTION.getSync().aggregate(Arrays.asList(
                Aggregates.match(Filters.eq("_id", uuid.toString())),
                Aggregates.lookup("punishments", "_id", "owner", "punishments"))).first();

        if (document == null) return null;

        return new PunishmentProfile(document);
    }

    public void getOrLoadProfile(UUID uuid, Consumer<PunishmentProfile> callback) {
        getOrLoadProfile(uuid, callback, false);
    }

    public void getOrLoadProfile(UUID uuid, Consumer<PunishmentProfile> callback, boolean loadPunishments) {
        PunishmentProfile profile = profiles.get(uuid);

        if (profile != null) {
            callback.accept(profile);
            return;
        }

        load(uuid, loadedProfile -> {
            if (loadedProfile != null) {
                profiles.put(uuid, loadedProfile);
            }

            callback.accept(loadedProfile);
        }, loadPunishments);
    }

    public PunishmentProfile getOrLoadProfileSync(UUID uuid) {
        PunishmentProfile profile = profiles.get(uuid);

        if (profile != null) {
            return profile;
        }

        profile = loadSync(uuid);

        if (profile != null) {
            profiles.put(uuid, profile);
        }

        return profile;
    }

    public void getKnownProfiles(PunishmentProfile profile, Consumer<List<PunishmentProfile>> callback, boolean loadPunishments) {
        List<Bson> pipeline = new ArrayList<>(loadPunishments ? 2 : 1);
        pipeline.add(Aggregates.match(Filters.in("ips", profile.getIp())));

        if (loadPunishments)
            pipeline.add(Aggregates.lookup("punishments", "_id", "owner", "punishments"));

        PunishmentProfile.PROFILE_COLLECTION.getAsync().aggregate(pipeline).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
            private final List<PunishmentProfile> profileList = new ArrayList<>();
            @Override
            public void onNext(Document document) {
                profileList.add(new PunishmentProfile(document));
            }

            @Override
            public void onComplete() {
                callback.accept(profileList);

                pipeline.clear();
                profileList.clear();
            }
        });
    }

    public PunishmentProfile getProfile(UUID uuid) {
        return profiles.get(uuid);
    }
}
