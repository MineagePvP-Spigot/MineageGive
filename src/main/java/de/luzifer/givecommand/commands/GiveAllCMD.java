package de.luzifer.givecommand.commands;

import de.luzifer.givecommand.utils.Variables;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class GiveAllCMD implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if(command.getName().equalsIgnoreCase("giveall")) {

            if(!sender.hasPermission("mineage.admin")) {
                sender.sendMessage(Variables.noPermissions);
                return true;
            }

            if(args.length == 0) {

                if(!(sender instanceof Player)) {
                    sender.sendMessage(Variables.ingameOnly);
                    return true;
                }

                Player player = (Player) sender;

                if(player.getItemInHand().getType() == Material.AIR) {
                    player.sendMessage(Variables.giveAllIssue);
                    return true;
                }

                ItemStack itemStack = player.getItemInHand();

                boolean seperate = false;

                if(itemStack.hasItemMeta() || itemStack.getItemMeta().hasDisplayName()) {
                    seperate = true;
                }

                for(Player all : Bukkit.getOnlinePlayers()) {
                    if(all.getInventory().firstEmpty() != -1) {
                        if(seperate) {
                            if(all != sender) {
                                Inventory inv = all.getInventory();

                                for(int i = 0; i != inv.getSize(); i++) {
                                    if(inv.getItem(i) == null) {
                                        inv.setItem(i, itemStack);
                                        break;
                                    }
                                }
                            }
                        }else {
                            if(all != sender)
                                all.getInventory().addItem(itemStack);
                        }
                    } else {
                        all.getWorld().dropItem(all.getLocation(), itemStack);
                    }
                }
                sender.sendMessage(Variables.giveAllGiven);
                return true;
            } else {
                sender.sendMessage(Variables.incorrectUsage.replaceAll("%usage%", "/mineagegiveall"));
                return true;
            }

        }

        return false;
    }
}
