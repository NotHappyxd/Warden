package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.*;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.util.HashUtil;
import me.happy.warden.spigot.util.Tasks;
import me.happy.warden.spigot.util.TimeUtil;
import org.bson.Document;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;
import org.enforcedpvp.commons.utils.CC;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@CommandAlias("wardentest")
@CommandPermission("warden.command.wardentest")
public class TestCommand extends BaseCommand {
    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @CommandCompletion("@players")
    @Syntax("")
    @Default
    public void onCommand(CommandSender sender) {
        sender.sendMessage(CC.Green + "Beginning Migration");

        PunishmentProfile.PROFILE_COLLECTION.getAsync().find()
                .subscribe(new RequestSubscriber(Long.MAX_VALUE) {
                    private final List<Document> documents = new ArrayList<>();
                    @Override
                    public void onNext(Document document) {
                        PunishmentProfile profile = new PunishmentProfile(document);

                        if (profile.getIp().contains(".")) {
                            profile.setIp(HashUtil.getHash(profile.getIp()));
                        }

                        profile.setIps(profile.getIps().stream()
                                .map(ip -> ip.contains(".") ? HashUtil.getHash(ip) : ip)
                                .collect(Collectors.toSet()));

                        documents.add(profile.toBson());
                    }

                    @Override
                    public void onComplete() {
                        sender.sendMessage(CC.Green + "Found " + documents.size() + " profiles.");

                        long start = System.currentTimeMillis();
                        PunishmentProfile.PROFILE_COLLECTION.getSync().bulkWrite(documents.stream()
                                .map(document -> new ReplaceOneModel<>(Filters.eq("_id", document.getString("_id")), document,
                                        new ReplaceOptions().upsert(true)))
                                .collect(Collectors.toList()), new BulkWriteOptions().ordered(false));
                        long end = System.currentTimeMillis() - start;

                        sender.sendMessage(CC.Green + "Finished migration in " + end + "ms.");

                        documents.clear();
                    }
                });
    }
}

