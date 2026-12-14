package de.luzifer.givecommand;

import java.io.IOException;
import java.io.Reader;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

final class Messages {
    private final String prefix;
    final String noPermissions;
    final String inGameOnly;
    final String incorrectUsage;
    final String giveAllIssue;
    final String giveAllGiven;
    final String noRecipients;
    final String giveAllFailed;
    final String reload;
    final String reloadFailed;

    static Messages load(Reader reader, YamlConfiguration defaults) throws IOException, InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(reader);
        } catch (NullPointerException | IllegalArgumentException error) {
            // Bukkit 1.8 can throw these for null or empty YAML keys while building sections.
            throw new InvalidConfigurationException("Check for missing or empty YAML keys.", error);
        }
        if (!config.isConfigurationSection("messages")) {
            throw new InvalidConfigurationException("Expected a messages section in config.yml.");
        }
        config.setDefaults(defaults);
        return new Messages(config);
    }

    Messages(ConfigurationSection config) throws InvalidConfigurationException {
        prefix = text(config, "Prefix").trim();
        noPermissions = read(config, "NoPermissions");
        inGameOnly = read(config, "InGameOnly");
        incorrectUsage = read(config, "IncorrectUsage");
        giveAllIssue = read(config, "GiveAllIssue");
        giveAllGiven = read(config, "GiveAllGiven");
        noRecipients = read(config, "NoRecipients");
        giveAllFailed = read(config, "GiveAllFailed");
        reload = read(config, "Reload");
        reloadFailed = read(config, "ReloadFailed");
    }

    private String read(ConfigurationSection config, String key) throws InvalidConfigurationException {
        return format(key, text(config, key));
    }

    String format(String key, String message) {
        switch (key) {
            case "NoPermissions":
            case "InGameOnly":
            case "PlayerNotFound":
            case "IncorrectUsage":
            case "NoRecipients":
                return message;
            default:
                if (prefix.isEmpty() || message.isEmpty()) {
                    return message;
                }
                String body = message.trim();
                // Older configurations included the whole prefix in the Reload message.
                if (body.startsWith(prefix + " ")) {
                    body = body.substring(prefix.length()).trim();
                }
                return body.isEmpty() ? "" : prefix + " " + body;
        }
    }

    private static String text(ConfigurationSection config, String key) throws InvalidConfigurationException {
        String path = "messages." + key;
        Object value = config.get(path);
        if (!(value instanceof String)) {
            throw new InvalidConfigurationException(path + " must be text.");
        }
        return ChatColor.translateAlternateColorCodes('&', (String) value);
    }

    void usage(CommandSender sender, String syntax) {
        send(sender, incorrectUsage.replace("%usage%", syntax));
    }

    static void send(CommandSender sender, String message) {
        if (!message.isEmpty()) {
            sender.sendMessage(message);
        }
    }
}
