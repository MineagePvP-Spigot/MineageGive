package de.luzifer.givecommand;

import de.luzifer.givecommand.commands.GiveAllCMD;
import de.luzifer.givecommand.utils.Variables;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Core extends JavaPlugin {

    public static Core instance;

    @Override
    public void onEnable() {
        instance = this;
        loadConfig();
        Variables.init();
        getCommand("giveall").setExecutor(new GiveAllCMD());
        getCommand("giveall").setTabCompleter(new Tab());
    }

    @Override
    public void onDisable() {

    }

    static class Tab implements TabCompleter {

        final String[] ARGS = {};

        @Override
        public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {

            List<String> list = new ArrayList<>();

            if(args.length == 1) {
                List<String> playerNames = new ArrayList<>();

                for(Player all : Bukkit.getOnlinePlayers()) {
                    playerNames.add(all.getName());
                }

                Collections.sort(playerNames);

                return playerNames;
            }

            return list;
        }
    }

    public void loadConfig() {
        getConfig().options().copyDefaults();
        saveDefaultConfig();
    }
}
