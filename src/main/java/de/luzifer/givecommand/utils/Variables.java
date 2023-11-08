package de.luzifer.givecommand.utils;

import de.luzifer.givecommand.Core;

import java.util.ArrayList;
import java.util.List;

public class Variables {

    // Messages
    public static List<String> help = new ArrayList<>();

    public static String noPermissions;
    public static String playerNotFound;
    public static String incorrectUsage;
    public static String giveAllIssue;
    public static String integerIssue;
    public static String itemNotFound;
    public static String giveAllGiven;
    public static String reloaded;
    public static String ingameOnly;

    public static void init() {

        help = Core.instance.getConfig().getStringList("Help");

        noPermissions = Core.instance.getConfig().getString("messages.NoPermissions").replace("&", "§");
        playerNotFound = Core.instance.getConfig().getString("messages.PlayerNotFound").replace("&", "§");
        incorrectUsage = Core.instance.getConfig().getString("messages.IncorrectUsage").replace("&", "§");
        giveAllIssue = Core.instance.getConfig().getString("messages.GiveAllIssue").replace("&", "§");
        integerIssue = Core.instance.getConfig().getString("messages.IntegerIssue").replace("&", "§");
        itemNotFound = Core.instance.getConfig().getString("messages.ItemNotFound").replace("&", "§");
        giveAllGiven = Core.instance.getConfig().getString("messages.GiveAllGiven").replace("&", "§");
        reloaded = Core.instance.getConfig().getString("messages.Reload").replace("&", "§");
        ingameOnly = Core.instance.getConfig().getString("messages.InGameOnly").replace("&", "§");

    }

}
