package me.happy.warden.spigot.menu.staffhistory;

import lombok.Getter;
import me.happy.warden.commons.profile.PunishmentProfile;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.enforcedpvp.commons.menu.ClickableItem;
import org.enforcedpvp.commons.menu.SmartInventory;
import org.enforcedpvp.commons.menu.content.InventoryContents;
import org.enforcedpvp.commons.menu.content.InventoryProvider;
import org.enforcedpvp.commons.utils.CC;
import org.enforcedpvp.commons.utils.ItemBuilder;
import org.enforcedpvp.commons.utils.PlayerUtils;

import java.util.List;
import java.util.UUID;

@Getter
public class StaffHistoryMenu implements InventoryProvider {

    private final SmartInventory inventory;
    private final PunishmentProfile target;
    private final List<Punishment> punishments;

    public StaffHistoryMenu(PunishmentProfile target, List<Punishment> punishments) {
        this.target = target;
        this.punishments = punishments;

        this.inventory = SmartInventory.builder()
                .id(UUID.randomUUID().toString())
                .provider(this)
                .title(CC.translate("&7Staff History of " + target.getName()))
                .size(5, 9).build();
    }

    @Override
    public void init(Player player, InventoryContents contents) {
        contents.fill(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE, 1).setDyeColor(DyeColor.GRAY).setName(" ").build()));

        PunishmentType[] punishmentTypes = PunishmentType.values();
        int[] slots = {11, 13, 15, 31};

        for (int i = 0; i < punishmentTypes.length && i < slots.length; i++) {
            PunishmentType punishmentType = punishmentTypes[i];
            int punishmentCount = getPunishmentCount(punishmentType);

            ItemStack item = new ItemBuilder(Material.INK_SACK, Math.min(64, punishmentCount), (byte) punishmentType.getDyeColor())
                    .setName(CC.DarkGray + "» " + punishmentType.getColor() + punishmentType.getDisplayName() + CC.DarkGray + "«")
                    .setLore(
                            "",
                            " " + punishmentType.getColor() + "• &f" + punishmentType.getDisplayName() + "'s Performed: &c" + punishmentCount,
                            "",
                            "&7Click here to view this history type.")
                    .build();

            contents.set(slots[i], ClickableItem.of(item, event -> {
                if (punishmentCount == 0) {
                    player.sendMessage(CC.Red + "That player has no history of " + punishmentType.getDisplayName() + "s.");
                    PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                    return;
                }

                new PunishmentCheckMenu(this, punishments, punishmentType).getInventory().open(player);
            }));
        }
    }


    private int getPunishmentCount(PunishmentType type) {
        return (int) this.punishments.stream()
                .filter(punishment -> punishment.getType() == type)
                .count();
    }
}
