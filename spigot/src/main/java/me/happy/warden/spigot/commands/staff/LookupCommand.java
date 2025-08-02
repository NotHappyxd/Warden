package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import com.mongodb.client.model.Filters;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.spigot.menu.PunishmentLookupMenu;
import me.happy.warden.spigot.util.Tasks;
import org.bson.Document;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;
import org.enforcedpvp.commons.utils.CC;


@CommandAlias("lookup")
@CommandPermission("warden.command.lookup")
public class LookupCommand extends BaseCommand {

    @Syntax("<id>")
    @Default
    public void onCommand(CommandSender sender, int id) {
        Tasks.runAsync(() -> {
            sender.sendMessage(CC.Green + "Fetching data.");

            Punishment.COLLECTION.getAsync().find(Filters.eq("_id", id)).subscribe(new RequestSubscriber() {
                boolean completed = false;

                @Override
                public void onNext(Document document) {
                    Punishment punishment = new Punishment(document);

                    Tasks.runSync(() -> new PunishmentLookupMenu(punishment).getInventory().open((Player) sender));
                    completed = true;
                    onComplete();
                }

                @Override
                public void onComplete() {
                    if (!completed)
                        sender.sendMessage(CC.Red + "No data found.");
                }
            });
        });
    }
}

