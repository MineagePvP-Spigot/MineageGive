package de.luzifer.givecommand;

import java.io.InputStreamReader;
import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import static org.junit.Assert.*;

public class MineageGiveTest {
    // Emulate the 1.8 addItem contract, including mutation of the argument during merging.
    private Inventory inventory(Consumer<ItemStack> insert) {
        return (Inventory) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Inventory.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMaxStackSize")) {
                        return 64;
                    }
                    if (!method.getName().equals("addItem")) {
                        throw new AssertionError(method.getName());
                    }
                    ItemStack copy = ((ItemStack[]) args[0])[0];
                    insert.accept(copy);
                    HashMap<Integer, ItemStack> leftovers = new HashMap<>();
                    if (copy.getAmount() > 0) {
                        leftovers.put(0, copy);
                    }
                    return leftovers;
                });
    }

    @Test
    public void partialMergeCannotShrinkTheGiftForLaterPlayers() {
        ItemStack gift = new ItemStack(Material.DIAMOND, 10);
        Inventory partial = inventory(copy -> copy.setAmount(copy.getAmount() - 4));
        List<Integer> drops = new ArrayList<>();
        assertEquals(0, GiveAll.deliver(partial, gift, stack -> drops.add(stack.getAmount())));
        assertEquals(Arrays.asList(6), drops);
        Inventory empty = inventory(copy -> {
            assertEquals(10, copy.getAmount());
            copy.setAmount(0);
        });
        assertEquals(0, GiveAll.deliver(empty, gift, stack -> drops.add(stack.getAmount())));
        assertEquals(Arrays.asList(6), drops);
        assertEquals(10, gift.getAmount());
    }

    @Test
    public void splitsOversizedStacksAndCountsOnlyRejectedDrops() {
        List<Integer> drops = new ArrayList<>();
        Inventory full = inventory(copy -> {});
        int missing = GiveAll.deliver(full, new ItemStack(Material.SNOW_BALL, 20), stack -> {
            drops.add(stack.getAmount());
            return stack.getAmount() == 16;
        });
        assertEquals(Arrays.asList(16, 4), drops);
        assertEquals(4, missing);
    }

    private YamlConfiguration defaults() throws Exception {
        YamlConfiguration config = new YamlConfiguration();
        config.load(new InputStreamReader(getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        return config;
    }

    @Test
    public void olderFilesInheritMissingMessagesAndKeepCustomText() throws Exception {
        YamlConfiguration defaults = defaults();
        Messages messages = Messages.load(new StringReader("messages:\n  Reload: '&aA & B'\n  NoPermissions: ''\n"), defaults);
        assertEquals("\u00a78[\u00a73Mineage\u00a76Give\u00a78] \u00a7aA & B", messages.reload);
        assertEquals("", messages.noPermissions);
        assertEquals(new Messages(defaults).giveAllFailed, messages.giveAllFailed);
        assertTrue(messages.giveAllFailed.contains("%failed%"));
    }

    @Test
    public void bundledPrefixAppliesToEveryMessageExceptTheFiveExclusions() throws Exception {
        YamlConfiguration config = defaults();
        Messages messages = new Messages(config);
        String prefix = ChatColor.translateAlternateColorCodes('&', "&8[&3Mineage&6Give&8]") + " ";
        List<String> plain = Arrays.asList("NoPermissions", "InGameOnly", "PlayerNotFound", "IncorrectUsage", "NoRecipients");
        for (String key : config.getConfigurationSection("messages").getKeys(false)) {
            if ("Prefix".equals(key)) {
                continue;
            }
            String value = ChatColor.translateAlternateColorCodes('&', config.getString("messages." + key));
            assertEquals(key, plain.contains(key) ? value : prefix + value, messages.format(key, value));
        }
        assertEquals("\u00a7cUSAGE: %usage%", messages.incorrectUsage);
        assertEquals("\u00a7cInsufficient Permission", messages.noPermissions);
        assertEquals("\u00a7c\u00a7l[!] \u00a7cPlayers not found", messages.noRecipients);
        assertEquals("\u00a7c\u00a7l[!] \u00a7cThat is an in-game only command", messages.inGameOnly);
        assertEquals(prefix + "\u00a7fConfig Reloaded", messages.reload);
        assertEquals(prefix + "\u00a7cCould not reload config.yml", messages.reloadFailed);
        assertEquals(prefix + "\u00a7cYou must be holding an item in your hand", messages.giveAllIssue);
        assertEquals(prefix + "\u00a76Targets have received the item(s)", messages.giveAllGiven);
        assertEquals(prefix + "\u00a7cCould not deliver the full gift to %failed% player(s)", messages.giveAllFailed);
    }

    @Test
    public void customPrefixUsesOneSpaceAndRespectsSilentOrAlreadyPrefixedMessages() throws Exception {
        String yaml = "messages:\n  Prefix: '&b[Give]    '\n  Reload: '  &fDone'\n"
                + "  GiveAllIssue: ''\n  GiveAllGiven: '&b[Give]   &aSent'\n";
        Messages messages = Messages.load(new StringReader(yaml), defaults());
        assertEquals("\u00a7b[Give] \u00a7fDone", messages.reload);
        assertEquals("\u00a7b[Give] \u00a7aSent", messages.giveAllGiven);
        assertEquals("", messages.giveAllIssue);
        assertEquals("\u00a7b[Give] \u00a7cCould not reload config.yml", messages.reloadFailed);
    }

    @Test
    public void blankPrefixAndOldReloadTextAreSupported() throws Exception {
        YamlConfiguration config = defaults();
        Messages blank = Messages.load(new StringReader("messages:\n  Prefix: ''\n"), config);
        assertEquals("\u00a7fConfig Reloaded", blank.reload);
        String old = "messages:\n  Reload: '&8[&3Mineage&6Give&8] &fConfig Reloaded'\n";
        assertEquals(new Messages(config).reload, Messages.load(new StringReader(old), config).reload);
    }

    @Test
    public void rejectsMalformedOrMistypedMessages() throws Exception {
        YamlConfiguration defaults = defaults();
        for (String input : Arrays.asList("", "messages: [", "messages: false", "messages:\n  Reload: 2", "messages:\n  Prefix: false",
                "messages:\n  null: test", "messages:\n  '': test")) {
            try {
                Messages.load(new StringReader(input), defaults);
                fail("Unexpectedly accepted " + input);
            } catch (InvalidConfigurationException expected) {
                assertNotNull(expected.getMessage());
            }
        }
    }
}
