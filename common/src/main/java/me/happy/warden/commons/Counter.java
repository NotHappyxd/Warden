package me.happy.warden.commons;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.enforcedpvp.commons.database.mongo.MongoManager;

public class Counter {

    public static final MongoCollection<Document> COUNTER_COLLECTION = MongoManager.getSyncClient().getDatabase("warden").getCollection("counter");

    public static int getCount(String database) {
        Document document = COUNTER_COLLECTION.find(Filters.eq("database", database)).first();

        if (document == null) {
            COUNTER_COLLECTION.insertOne(new Document("database", database).append("count", 0));
            return 0;
        }

        return document.getInteger("count");
    }

    public static int getAndIncrementCount(String database) {
        int count = getCount(database);

        COUNTER_COLLECTION.updateOne(Filters.eq("database", database), new Document("$set", new Document("count", count + 1)));

        return count;
    }
}
