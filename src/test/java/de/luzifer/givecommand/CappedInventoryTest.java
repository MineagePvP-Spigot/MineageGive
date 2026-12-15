package de.luzifer.givecommand;

import java.lang.reflect.Proxy;
import java.util.Random;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;
import static org.junit.Assert.*;

public final class CappedInventoryTest {
    // Avoid a live Bukkit ItemFactory for this test. The server fixture uses real metadata.
    private static final class Stack extends ItemStack {
        Stack(Material type, int amount) { super(type, amount); }
        @Override public boolean isSimilar(ItemStack other) {
            return other != null && other.getType() == getType();
        }
    }

    @Test public void boundedSlotsConserveItemsAndKeepArmorAndOtherStacks() {
        Random rng = new Random(Long.getLong("give.seed", 421L));
        for (int trial = 0; trial < 1500; trial++) {
            final int limit = 1 + rng.nextInt(63);
            final ItemStack[] slots = new ItemStack[40];
            int available = 0, before = 0;
            for (int i = 0; i < 36; i++) {
                int type = rng.nextInt(4);
                if (type == 0 && trial % 3 != 0) {
                    available += limit;
                } else if (type == 1 && trial % 2 == 0) {
                    int count = 1 + rng.nextInt(limit);
                    slots[i] = new Stack(Material.DIAMOND, count);
                    available += limit - count;
                    before += count;
                } else {
                    slots[i] = new Stack(Material.STONE, 3);
                }
            }
            ItemStack[] initial = slots.clone();
            Inventory bag = (Inventory) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{Inventory.class}, (p, method, args) -> {
                        switch (method.getName()) {
                            case "getSize": return slots.length;
                            case "getMaxStackSize": return limit;
                            case "getItem": return slots[(int) args[0]];
                            case "setItem": slots[(int) args[0]] = (ItemStack) args[1]; return null;
                            default: throw new AssertionError(method);
                        }
                    });
            int amount = 1 + rng.nextInt(127);
            Stack gift = new Stack(Material.DIAMOND, amount);
            int[] overflow = new int[2];
            int missed = GiveAll.deliver(bag, gift, drop -> {
                int count = drop.getAmount();
                assertTrue(count > 0 && count <= limit);
                boolean refused = rng.nextBoolean();
                overflow[refused ? 1 : 0] += count;
                drop.setAmount(0);
                return !refused;
            });
            assertEquals(amount, gift.getAmount());
            assertEquals(overflow[1], missed);
            assertEquals(Math.max(0, amount - available), overflow[0] + missed);
            int after = 0;
            for (int i = 0; i < slots.length; i++) {
                if (i >= 36 || (initial[i] != null && initial[i].getType() == Material.STONE)) {
                    assertSame(initial[i], slots[i]);
                } else if (slots[i] != null) {
                    assertEquals(Material.DIAMOND, slots[i].getType());
                    assertTrue(slots[i].getAmount() > 0 && slots[i].getAmount() <= limit);
                    after += slots[i].getAmount();
                }
            }
            assertEquals(before + Math.min(available, amount), after);
        }
    }
}
