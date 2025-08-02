package me.happy.warden.spigot.commands.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import com.mongodb.client.model.Filters;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.menu.staffhistory.StaffHistoryMenu;
import me.happy.warden.spigot.util.Tasks;
import org.bson.Document;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.database.mongo.subscriber.RequestSubscriber;
import org.enforcedpvp.commons.utils.CC;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@CommandAlias("staffhistory|staffcheck|staffhist|audit|staffaudit")
@CommandPermission("warden.command.staffhistory")
public class StaffHistoryCommand extends BaseCommand {
    private final Warden warden = JavaPlugin.getPlugin(Warden.class);

    @Syntax("<player>")
    @Default
    public void onCommand(CommandSender sender, String target) {
        Tasks.runAsync(() -> {
            UUID uuid = UUIDFetcher.fetchUUID(target).orElse(null);

            if (uuid == null) {
                sender.sendMessage(CC.Red + "No data found.");
                return;
            }

            sender.sendMessage(CC.Green + "Fetching data.");

            Punishment.COLLECTION.getAsync().find(Filters.eq("issuer", uuid.toString())).subscribe(new RequestSubscriber(Long.MAX_VALUE) {
                final List<Punishment> punishments = new ArrayList<>();

                @Override
                public void onNext(Document document) {
                    punishments.add(new Punishment(document));
                }

                @Override
                public void onComplete() {
                    WardenHook.getInstance().getProfileManager().getOrLoadProfile(uuid, profile -> {
                        if (profile == null) {
                            sender.sendMessage(CC.Red + "No data found.");
                            return;
                        }

                        sender.sendMessage(CC.Green + "Found " + punishments.size() + " punishments.");

                        Tasks.runSync(() -> new StaffHistoryMenu(profile, punishments).getInventory().open((Player) sender));
                    });
                }
            });
        });
    }
}

