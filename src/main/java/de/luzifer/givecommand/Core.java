package de.luzifer.givecommand;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class Core extends JavaPlugin {
    private final YamlConfiguration defaults = new YamlConfiguration();
    private Messages messages;

    @Override
    public void onEnable() {
        try (InputStream input = getResource("config.yml")) {
            if (input == null) {
                throw new IOException("Missing config.yml in the JAR.");
            }
            defaults.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            messages = new Messages(defaults);
        } catch (IOException | InvalidConfigurationException error) {
            throw new IllegalStateException("Could not load the bundled config.yml.", error);
        }
        saveDefaultConfig();
        loadMessages(true);
    }

    private boolean loadMessages(boolean starting) {
        Messages updated;
        try (Reader reader = Files.newBufferedReader(getDataFolder().toPath().resolve("config.yml"),
                StandardCharsets.UTF_8)) {
            updated = Messages.load(reader, defaults);
        } catch (IOException | InvalidConfigurationException error) {
            String fallback = starting ? "Using the bundled messages." : "Keeping the previous messages.";
            getLogger().warning("Could not load config.yml. " + fallback + " " + error.getMessage());
            return false;
        }
        messages = updated;
        return true;
    }

    private static boolean canUse(CommandSender sender) {
        return sender.isOp() || sender.hasPermission("mineage.admin");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!canUse(sender)) {
            Messages.send(sender, messages.noPermissions);
        } else if ("giveall".equalsIgnoreCase(command.getName())) {
            if (args.length != 0) {
                messages.usage(sender, command.getUsage());
            } else if (!(sender instanceof Player)) {
                Messages.send(sender, messages.inGameOnly);
            } else {
                GiveAll.execute((Player) sender, messages, getLogger());
            }
        } else if ("mineagegive".equalsIgnoreCase(command.getName())) {
            if (args.length != 1 || !"reload".equalsIgnoreCase(args[0])) {
                messages.usage(sender, command.getUsage());
            } else if (loadMessages(false)) {
                Messages.send(sender, messages.reload);
            } else {
                Messages.send(sender, messages.reloadFailed);
            }
        } else {
            return false;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if ("mineagegive".equalsIgnoreCase(command.getName()) && canUse(sender)
                && args.length == 1 && "reload".startsWith(args[0].toLowerCase(Locale.ROOT))) {
            return Collections.singletonList("reload");
        }
        return Collections.emptyList();
    }
}
