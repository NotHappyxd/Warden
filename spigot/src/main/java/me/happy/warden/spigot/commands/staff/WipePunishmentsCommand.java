package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.util.Tasks;
import org.bson.Document;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;
import org.enforcedpvp.commons.utils.CC;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@CommandAlias("wipepunishments")
@CommandPermission("warden.command.wipepunishments")
public class WipePunishmentsCommand extends BaseCommand {

    @CommandCompletion("@players")
    @Syntax("<type>")
    @Default
    public void onCommand(CommandSender sender, String type) {
        if (sender instanceof Player) {
            sender.sendMessage(CC.Red + "Console only.");
            return;
        }

        Tasks.runAsync(() -> {
            PunishmentType punishmentType = Arrays.stream(PunishmentType.values())
                    .filter(type1 -> type1.name().equalsIgnoreCase(type))
                    .findFirst()
                    .orElse(null);

            if (punishmentType == null) {
                sender.sendMessage(CC.Red + "Invalid punishment type.");
                return;
            }
            Punishment.COLLECTION.getAsync().find(Filters.eq("type", punishmentType)).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
                List<Punishment> punishments = new ArrayList<>();

                @Override
                public void onNext(Document document) {
                    punishments.add(new Punishment(document));
                }

                @Override
                public void onComplete() {
                    punishments.removeIf(punishment -> punishment.isRemoved() || punishment.hasExpired() || !punishment.isActive());
                    sender.sendMessage(CC.Yellow + "Found " + CC.Gold + punishments.size() + CC.Yellow + " punishments.");

                    punishments.forEach(punishment -> {
                        punishment.setRemoved(true);
                        punishment.setRemovedBy(null);
                        punishment.setRemovedAt(System.currentTimeMillis());
                        punishment.setRemovedReason("[System] Wiped Punishment");
                    });

                    sender.sendMessage(CC.Yellow + "Beginning bulk update.");
                    long start = System.currentTimeMillis();

                    Punishment.COLLECTION.getAsync().bulkWrite(punishments.stream()
                                    .map(punishment -> new ReplaceOneModel<>(Filters.eq("_id", punishment.getId()), punishment.toBson(), new ReplaceOptions().upsert(false)))
                                    .collect(Collectors.toList()), new BulkWriteOptions().ordered(false))
                            .subscribe(new Subscriber<BulkWriteResult>() {
                                @Override
                                public void onSubscribe(Subscription subscription) {
                                    subscription.request(Long.MAX_VALUE);
                                }

                                @Override
                                public void onNext(BulkWriteResult bulkWriteResult) {
                                    sender.sendMessage(CC.Green + "Saved " + bulkWriteResult.getModifiedCount() + " punishments.");
                                }

                                @Override
                                public void onError(Throwable throwable) {
                                    throwable.printStackTrace();
                                }

                                @Override
                                public void onComplete() {
                                    sender.sendMessage(CC.Green + "Saved data. Took " + (System.currentTimeMillis() - start) + "ms to save.");

                                    punishments.clear();
                                }
                            });
                }
            });
        });
    }
}

