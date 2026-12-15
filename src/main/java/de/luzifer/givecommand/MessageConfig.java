package de.luzifer.givecommand;

import java.io.Reader;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;

/** Bukkit 1.8 normally discards duplicate keys and null values before validation. */
final class MessageConfig extends SafeConstructor {
    private MessageConfig() {}

    @Override
    protected void flattenMapping(MappingNode node) {
        Set<String> keys = new HashSet<>();
        for (NodeTuple entry : node.getValue()) {
            Node key = entry.getKeyNode();
            if (key instanceof ScalarNode && !keys.add(((ScalarNode) key).getValue())) {
                throw new YAMLException("Duplicate key '" + ((ScalarNode) key).getValue()
                        + "' on line " + (key.getStartMark().getLine() + 1));
            }
        }
        super.flattenMapping(node);
    }

    static YamlConfiguration read(Reader reader) throws InvalidConfigurationException {
        Object document;
        try {
            document = new Yaml(new MessageConfig()).load(reader);
        } catch (RuntimeException error) {
            throw new InvalidConfigurationException("Invalid config.yml: " + error.getMessage(), error);
        }
        if (!(document instanceof Map)) {
            throw new InvalidConfigurationException("Expected a messages section in config.yml.");
        }
        Map<?, ?> root = (Map<?, ?>) document;
        YamlConfiguration result = new YamlConfiguration();
        if (root.containsKey("messages")) {
            Object section = root.get("messages");
            if (!(section instanceof Map)) {
                throw new InvalidConfigurationException("Expected a messages section in config.yml.");
            }
            result.createSection("messages");
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) section).entrySet()) {
                add(result, entry.getKey(), entry.getValue());
            }
        }
        // Older Bukkit configs also accept literal dotted paths at the root.
        for (Map.Entry<?, ?> entry : root.entrySet()) {
            if (entry.getKey() instanceof String && ((String) entry.getKey()).startsWith("messages.")) {
                add(result, ((String) entry.getKey()).substring("messages.".length()), entry.getValue());
            }
        }
        if (!result.isConfigurationSection("messages")) {
            throw new InvalidConfigurationException("Expected a messages section in config.yml.");
        }
        return result;
    }

    private static void add(YamlConfiguration config, Object key, Object value)
            throws InvalidConfigurationException {
        if (!(key instanceof String) || ((String) key).trim().isEmpty() || ((String) key).contains(".")) {
            throw new InvalidConfigurationException("Expected a nonempty message key without dots.");
        }
        String path = "messages." + key;
        if (config.contains(path)) {
            throw new InvalidConfigurationException("Duplicate message " + path);
        }
        if (!(value instanceof String)) {
            throw new InvalidConfigurationException(path + " must be text. Use '' to silence it.");
        }
        config.set(path, value);
    }
}
