package me.happy.warden.spigot.menu;

import lombok.Getter;
import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.spigot.util.TimeUtil;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.enforcedpvp.commons.menu.ClickableItem;
import org.enforcedpvp.commons.menu.SmartInventory;
import org.enforcedpvp.commons.menu.content.InventoryContents;
import org.enforcedpvp.commons.menu.content.InventoryProvider;
import org.enforcedpvp.commons.utils.CC;
import org.enforcedpvp.commons.utils.ItemBuilder;

import java.util.UUID;

@Getter
public class PunishmentLookupMenu implements InventoryProvider {

    private final SmartInventory inventory;
    private final Punishment punishment;

    public PunishmentLookupMenu(Punishment punishment) {
        this.punishment = punishment;

        this.inventory = SmartInventory.builder()
                .id(UUID.randomUUID().toString())
                .provider(this)
                .title(CC.translate("&7Punishment ID " + punishment.getId()))
                .size(3, 9).build();
    }

    @Override
    public void init(Player player, InventoryContents contents) {
        contents.fill(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE, 1).setDyeColor(DyeColor.GRAY).setName(" ").build()));

        ItemBuilder builder = new ItemBuilder(Material.BOOK).setName(CC.translate("&7Punishment ID " + punishment.getId())).setLore(CC.translate(
                "",
                "&ePunishment Type: &f" + punishment.getType().getDisplayName(),
                "&ePunishment Reason: &f" + punishment.getAddedReason(),
                "&ePunishment Date: &f" + TimeUtil.formatDate(punishment.getAddedAt()),
                "&ePunishment Duration: &f" + (punishment.isPermanent() ? "&cPermanent" : TimeUtil.formatDetailed(punishment.getDuration())),
                "&ePunishment Status: &f" + (punishment.isActive() ? "&aActive" : (punishment.hasExpired() ? "&cExpired" : "&7Removed")),
                "",
                "&eTarget: &c" + UUIDFetcher.fetchName(punishment.getOwner()).orElse("???"),
                "&ePunisher: &c" + punishment.getAddedByName()));

        if (!punishment.isActive()) {
            builder.addLoreLine("");
            builder.addLoreLine(CC.translate("&eRemoved At: &c" + TimeUtil.formatDate(punishment.getRemovedAt())));
            builder.addLoreLine(CC.translate("&eRemoved By: &c" + punishment.getRemovedByName()));
            builder.addLoreLine(CC.translate("&eRemoved Reason: &c" + punishment.getRemovedReason()));
            builder.addLoreLine("");
        }

        contents.set(13, ClickableItem.of(builder.build(), event -> event.setCancelled(true)));
    }
}
