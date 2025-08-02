package me.happy.warden.spigot.menu.staffhistory;

import me.happy.warden.commons.UUIDFetcher;
import me.happy.warden.commons.punishment.Punishment;
import me.happy.warden.commons.punishment.PunishmentType;
import me.happy.warden.spigot.Warden;
import me.happy.warden.spigot.util.Tasks;
import me.happy.warden.spigot.util.TimeUtil;
import me.happy.warden.spigot.util.conversation.wrapper.InputPrompt;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Material;
import org.bukkit.conversations.Prompt;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.menu.ClickableItem;
import org.enforcedpvp.commons.menu.PaginatedMenu;
import org.enforcedpvp.commons.utils.CC;
import org.enforcedpvp.commons.utils.ItemBuilder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class PunishmentCheckMenu extends PaginatedMenu {

    private final StaffHistoryMenu parentMenu;
    private final List<Punishment> filteredPunishments;
    private boolean isRemovingPunishment = false;

    public PunishmentCheckMenu(StaffHistoryMenu parentMenu, List<Punishment> punishments, PunishmentType type) {
        super(StringUtils.capitalize(type.name()) + " for " + parentMenu.getTarget().getName(), 45, new ArrayList<>());
        this.parentMenu = parentMenu;
        this.filteredPunishments = punishments.stream()
                .filter(punishment -> punishment.getType() == type)
                .collect(Collectors.toList());
        setAllButton();

        setHeader();
    }


    private void setAllButton() {
        filteredPunishments.stream()
                .filter(Punishment::isActive)
                .sorted(Comparator.comparingLong(Punishment::getAddedAt).reversed())
                .forEach(punishment -> getButtons().add(getItem(punishment)));

        filteredPunishments.stream()
                .filter(punishment -> !punishment.isActive())
                .sorted(Comparator.comparingLong(Punishment::getAddedAt).reversed())
                .forEach(punishment -> getButtons().add(getItem(punishment)));
    }

    private ClickableItem getItem(Punishment punishment) {
        return ClickableItem.of(getButtonItem(punishment), event -> {

            if (!punishment.isActive() || punishment.isRemoved()) return;
            isRemovingPunishment = true;
            Player player = (Player) event.getWhoClicked();

            player.closeInventory();
            player.sendMessage(CC.Yellow + "Enter the reason for the " + CC.Red + "removal" + CC.Yellow + ".");

            JavaPlugin.getPlugin(Warden.class).getConversationManager().startConversation(player, new InputPrompt(conversationContext -> CC.Yellow + "Enter the reason for the " + CC.Red + "removal" + CC.Yellow + ".",
                    (conversationContext, s) -> {
                        punishment.setRemoved(true);
                        punishment.setRemovedReason(s);
                        punishment.setRemovedBy(player.getUniqueId());
                        punishment.setRemovedAt(System.currentTimeMillis());

                        conversationContext.getForWhom().sendRawMessage(CC.Yellow + "You have removed a punishment for " + CC.Gold + parentMenu.getTarget().getName());
                        punishment.save();

                        return Prompt.END_OF_CONVERSATION;
                    }));
        });
    }

    private ItemStack getButtonItem(Punishment punishment) {
        boolean active = punishment.isActive(),
                expired = !active && punishment.hasExpired() && punishment.getRemovedBy() == null && punishment.getRemovedReason().equals("Expired");
        ItemBuilder builder = new ItemBuilder(Material.WOOL, 1, (byte) (active ? 5 : (expired ? 8 : 14)))
                .setName((active ? CC.GreenB + "(Active) " : (
                        expired ? CC.GrayB + "(Expired) " : CC.RedB + "(Removed) "))
                        + TimeUtil.formatDate(punishment.getAddedAt()))
                .addLoreLine(CC.GoldB + CC.Strike + "------------------------")
                .addLoreLine(CC.Yellow + "Target: " + CC.Red + UUIDFetcher.fetchName(punishment.getOwner()).orElse("???"))
                .addLoreLine(CC.Yellow + "Duration: " + CC.White + TimeUtil.formatDetailed(punishment.getDuration()))
                .addLoreLine(CC.GoldB + CC.Strike + "------------------------")
                .addLoreLine(CC.Yellow + "Issued By: " + punishment.getAddedByName())
                .addLoreLine(CC.Yellow + "Issued Reason: " + CC.Reset + punishment.getAddedReason())
                .addLoreLine(CC.GoldB + CC.Strike + "------------------------");

        if (expired || !active) {
            builder.addLoreLine(CC.Yellow + "Removed By: " + punishment.getRemovedByName())
                    .addLoreLine(CC.Yellow + "Removed Reason: " + CC.Reset + punishment.getRemovedReason())
                    .addLoreLine(CC.GoldB + CC.Strike + "------------------------");
        }

        return builder.build();
    }

    @Override
    public void onClose(Player player, InventoryCloseEvent event) {
        if (isRemovingPunishment) return;

        Tasks.runSync(() -> parentMenu.getInventory().open(player));
    }
}
