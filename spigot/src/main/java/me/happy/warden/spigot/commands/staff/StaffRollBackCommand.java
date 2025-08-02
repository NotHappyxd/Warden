package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.Warden;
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


@CommandAlias("staffrollback")
@CommandPermission("warden.command.staffrollback")
public class StaffRollBackCommand extends BaseCommand {
    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @CommandCompletion("@players")
    @Syntax("<player> <duration> <type>")
    @Default
    public void onCommand(CommandSender sender, String target, String durationString, String type) {
        long duration = TimeUtil.parseTime(durationString);

        if (duration == -1) {
            sender.sendMessage(CC.Red + "Invalid duration.");
            return;
        }

        PunishmentType punishmentType = Arrays.stream(PunishmentType.values())
                .filter(type2 -> type2.name().equalsIgnoreCase(type))
                .findFirst()
                .orElse(null);

        if (punishmentType == null) {
            sender.sendMessage(CC.Red + "Invalid type.");
            return;
        }

        long start = System.currentTimeMillis();
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(CC.Red + "No data found.");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");

            Punishment.COLLECTION.getAsync().find(Filters.and(
                    Filters.or(
                            Filters.eq("issuer", uuid.toString()),
                            Filters.eq("removedBy", uuid.toString())),
                    Filters.eq("type", punishmentType.toString()))).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
                List<Punishment> punishments = new ArrayList<>();

                @Override
                public void onNext(Document document) {
                    punishments.add(new Punishment(document));
                }

                @Override
                public void onComplete() {
                    punishments = punishments.stream()
                            .filter(punishment -> System.currentTimeMillis() - duration <= punishment.getAddedAt())
                            .filter(punishment -> !punishment.isRemoved() || System.currentTimeMillis() - duration <= punishment.getRemovedAt())
                            .collect(Collectors.toList());

                    sender.sendMessage(CC.Green + "Found " + punishments.size() + " punishments.");
                    sender.sendMessage(CC.Green + "Rolling back removals.");

                    int count = 0;
                    for (Punishment punishment : punishments) {
                        if (punishment.isRemoved()) {
                            count++;
                            punishment.setRemoved(false);
                            punishment.setRemovedAt(0L);
                            punishment.setRemovedBy(null);
                            punishment.setRemovedReason(null);
                        }
                    }

                    sender.sendMessage(CC.Green + "Rolled back " + count + " removals.");
                    sender.sendMessage(CC.Green + "Rolling back punishments executed.");

                    count = 0;

                    for (Punishment punishment : punishments) {
                        if (!punishment.isRemoved()) {
                            count++;
                            punishment.setRemoved(true);
                            punishment.setRemovedAt(System.currentTimeMillis());
                            punishment.setRemovedBy(sender instanceof Player ? ((Player) sender).getUniqueId() : null);
                            punishment.setRemovedReason("Staff Rollback [Automatic]");
                        }
                    }

                    sender.sendMessage(CC.Green + "Rolled back " + count + " punishments executed.");
                    sender.sendMessage(CC.Green + "Saving data.");


                    Punishment.COLLECTION.getAsync().bulkWrite(punishments.stream()
                                    .map(punishment -> new ReplaceOneModel<>(Filters.eq("_id", punishment.getId()), punishment.toBson(),
                                            new ReplaceOptions().upsert(false)))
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
                                    sender.sendMessage(CC.Green + "Saved data. Took " + (System.currentTimeMillis() - start) + "ms to process.");

                                    punishments.clear();
                                }
                            });
                }
            });
        });
    }
}

