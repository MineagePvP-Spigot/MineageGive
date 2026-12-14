package de.luzifer.givecommand;

import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

final class GiveAll {
    private GiveAll() {
    }

    static void execute(Player sender, Messages messages, Logger logger) {
        ItemStack held = sender.getItemInHand();
        // Minecraft 1.8 saves item counts as signed bytes. Reject invalid stacks before splitting.
        if (held == null || held.getType() == Material.AIR || held.getAmount() <= 0
                || held.getAmount() > Byte.MAX_VALUE) {
            Messages.send(sender, messages.giveAllIssue);
            return;
        }

        ItemStack gift = held.clone();
        int recipients = 0;
        int failed = 0;
        // Dropping overflow fires events that can change the live player list.
        for (Player target : new ArrayList<>(Bukkit.getOnlinePlayers())) {
            if (sender.getUniqueId().equals(target.getUniqueId()) || !target.isOnline()) {
                continue;
            }
            recipients++;
            try {
                int missing = deliver(target.getInventory(), gift, overflow -> {
                    Item drop = target.getWorld().dropItem(target.getLocation(), overflow);
                    return drop != null && drop.isValid();
                });
                if (missing > 0) {
                    failed++;
                    logger.warning("Could not drop " + missing + " x " + gift.getType() + " for " + target.getName());
                }
            } catch (RuntimeException error) {
                // A partial delivery cannot safely be retried.
                failed++;
                logger.log(Level.WARNING, "Could not finish giving items to " + target.getName(), error);
            }
        }
        if (recipients == 0) {
            Messages.send(sender, messages.noRecipients);
        } else if (failed > 0) {
            Messages.send(sender, messages.giveAllFailed.replace("%failed%", Integer.toString(failed)));
        } else {
            Messages.send(sender, messages.giveAllGiven);
        }
    }

    static int deliver(Inventory inventory, ItemStack gift, Predicate<ItemStack> drop) {
        // On 1.8, addItem can use the inventory limit even for an unstackable item.
        int limit = Math.min(gift.getMaxStackSize(), inventory.getMaxStackSize());
        if (limit <= 0) {
            throw new IllegalStateException("Invalid stack limit " + limit);
        }
        int missing = 0;
        int remaining = gift.getAmount();
        while (remaining > 0) {
            int amount = Math.min(remaining, limit);
            remaining -= amount;
            // CraftInventory may shrink the argument during a partial merge.
            ItemStack copy = gift.clone();
            copy.setAmount(amount);
            for (ItemStack overflow : inventory.addItem(copy).values()) {
                int count = overflow.getAmount();
                if (!drop.test(overflow)) {
                    missing += count;
                }
            }
        }
        return missing;
    }
}
