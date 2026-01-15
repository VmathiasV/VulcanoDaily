package net.mathias.vulcanoDaily;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DailyGui {

    public static void openSpin(VulcanoDailyPlugin pl,
                                Player p,
                                List<DailyReward> pool,
                                ItemStack finalItem,
                                Runnable finish) {

        int size = pl.getConfig().getInt("settings.gui-size", 27);
        String title = Util.color(pl.getConfig().getString("settings.gui-title", "&6&lDaily Belohnung"));
        int spinTicks = pl.getConfig().getInt("settings.gui-spin-ticks", 40);
        int delay = pl.getConfig().getInt("settings.gui-step-delay", 3);

        if (size <= 0 || size % 9 != 0) size = 27;

        Inventory inv = Bukkit.createInventory(new DailyGuiHolder(), size, title);


        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta pm = pane.getItemMeta();
        if (pm != null) {
            pm.setDisplayName(" ");
            pane.setItemMeta(pm);
        }
        for (int i = 0; i < size; i++) {
            inv.setItem(i, pane);
        }

        int center = size / 2;
        inv.setItem(center, finalItem);

        p.openInventory(inv);

        List<ItemStack> poolItems = new ArrayList<>();
        for (DailyReward r : pool) {
            poolItems.add(r.item());
        }
        if (poolItems.isEmpty()) {
            poolItems.add(finalItem);
        }

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!p.isOnline() || !p.getOpenInventory().getTopInventory().equals(inv)) {
                    cancel();
                    return;
                }

                if (ticks < spinTicks) {
                    ItemStack random = poolItems.get(ThreadLocalRandom.current().nextInt(poolItems.size()));
                    inv.setItem(center, random);
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.4f);
                } else {
                    inv.setItem(center, finalItem);
                    p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.2f);
                    if (finish != null) finish.run();
                    cancel();
                }
                ticks++;
            }
        }.runTaskTimer(pl, 0L, delay);
    }
}
