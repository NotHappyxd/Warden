package me.happy.warden.commons.punishment;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import me.happy.warden.commons.Counter;
import org.bson.Document;
import org.enforcedpvp.commons.database.mongo.subscriber.CommandSubscriber;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class PunishmentManager {

    public PunishmentManager() {
        Counter.getCount("punishments"); // Create if doesn't exist.

        Punishment.COLLECTION.getAsync().createIndex(Indexes.text("owner"), new IndexOptions().unique(false)).subscribe(new CommandSubscriber(1));
    }

    public void loadPunishmentsForPlayer(UUID uuid, Consumer<List<Punishment>> accept) {
        Punishment.COLLECTION.getAsync()
                .find(Filters.eq("owner", uuid.toString())).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
                    final List<Punishment> punishments = new ArrayList<>();

                    @Override
                    public void onNext(Document document) {
                        Punishment punishment = new Punishment(document);

                        punishments.add(punishment);
                    }

                    @Override
                    public void onComplete() {
                        accept.accept(punishments);
                    }
                });
    }

    public List<Punishment> loadPunishmentsForPlayerBlocking(UUID uuid) {
        List<Punishment> punishments = new ArrayList<>();

        Punishment.COLLECTION.getSync().find(Filters.eq("owner", uuid.toString())).forEach(document ->
                punishments.add(new Punishment(document)));

        return punishments;
    }

    public void loadPunishmentsIssuedByPlayer(UUID uuid, Consumer<List<Punishment>> accept) {
        Punishment.COLLECTION.getAsync().find(Filters.eq("issuer", uuid.toString())).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
            final List<Punishment> punishments = new ArrayList<>();

            @Override
            public void onNext(Document document) {
                punishments.add(new Punishment(document));
            }

            @Override
            public void onComplete() {
                accept.accept(punishments);
            }
        });
    }

    public List<Punishment> loadPunishmentsIssuedByPlayerBlocking(UUID uuid) {
        List<Punishment> punishments = new ArrayList<>();

        Punishment.COLLECTION.getSync().find(Filters.eq("issuer", uuid.toString())).forEach(document ->
                punishments.add(new Punishment(document)));

        return punishments;
    }

    public void loadPunishmentsRemovedByPlayer(UUID uuid, Consumer<List<Punishment>> accept) {
        Punishment.COLLECTION.getAsync().find(Filters.eq("removedBy", uuid.toString())).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
            final List<Punishment> punishments = new ArrayList<>();

            @Override
            public void onNext(Document document) {
                punishments.add(new Punishment(document));
            }

            @Override
            public void onComplete() {
                accept.accept(punishments);
            }
        });
    }

    public List<Punishment> loadPunishmentsRemovedByPlayerBlocking(UUID uuid) {
        List<Punishment> punishments = new ArrayList<>();

        Punishment.COLLECTION.getSync().find(Filters.eq("removedBy", uuid.toString())).forEach(document ->
                punishments.add(new Punishment(document)));

        return punishments;
    }

    public void getPunishmentById(int id, Consumer<Punishment> accept) {
        Punishment.COLLECTION.getAsync().find(Filters.eq("_id", id)).subscribe(new RequestSubscriber(1) {
            Punishment punishment = null;

            @Override
            public void onNext(Document document) {
                punishment = new Punishment(document);
            }

            @Override
            public void onComplete() {
                accept.accept(punishment);
            }
        });
    }

    public Punishment getPunishmentByIdBlocking(int id) {
        Document document = Punishment.COLLECTION.getSync().find(Filters.eq("_id", id)).first();

        if (document == null)
            return null;

        return new Punishment(document);
    }
}
