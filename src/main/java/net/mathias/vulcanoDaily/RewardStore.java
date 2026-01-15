package net.mathias.vulcanoDaily;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class RewardStore {

    private final VulcanoDailyPlugin pl;
    private final List<DailyReward> rewards = new ArrayList<>();
    private int totalWeight = 0;

    public RewardStore(VulcanoDailyPlugin pl) {
        this.pl = pl;
    }

    public void load() {
        rewards.clear();
        totalWeight = 0;

        ConfigurationSection sec = pl.getConfig().getConfigurationSection("rewards");
        if (sec == null) {
            pl.getLogger().warning("Keine rewards in config.yml gefunden.");
            return;
        }

        for (String id : sec.getKeys(false)) {
            ConfigurationSection rSec = sec.getConfigurationSection(id);
            if (rSec == null) continue;

            String matName = rSec.getString("material", "STONE");
            Material mat = Material.matchMaterial(matName);
            if (mat == null) {
                pl.getLogger().warning("Ungültiges Material bei Reward " + id + ": " + matName);
                continue;
            }

            int amount = rSec.getInt("amount", 1);
            int weight = Math.max(1, rSec.getInt("weight", 1));

            ItemStack is = new ItemStack(mat, amount);
            ItemMeta im = is.getItemMeta();
            if (im != null) {
                String name = rSec.getString("name");
                if (name != null && !name.isEmpty()) {
                    im.setDisplayName(Util.color(name));
                }
                List<String> loreCfg = rSec.getStringList("lore");
                if (!loreCfg.isEmpty()) {
                    List<String> lore = new ArrayList<>();
                    for (String line : loreCfg) lore.add(Util.color(line));
                    im.setLore(lore);
                }
                is.setItemMeta(im);
            }

            DailyReward reward = new DailyReward(id, is, weight);
            rewards.add(reward);
            totalWeight += weight;
        }

        pl.getLogger().info("DailyRewards geladen: " + rewards.size());
    }

    public List<DailyReward> getRewards() {
        return Collections.unmodifiableList(rewards);
    }

    public DailyReward roll() {
        if (rewards.isEmpty() || totalWeight <= 0) return null;
        int r = ThreadLocalRandom.current().nextInt(totalWeight);
        int acc = 0;
        for (DailyReward dr : rewards) {
            acc += dr.weight();
            if (r < acc) return dr;
        }
        return rewards.get(rewards.size() - 1);
    }
}
