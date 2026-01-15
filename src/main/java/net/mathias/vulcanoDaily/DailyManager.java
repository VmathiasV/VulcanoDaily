package net.mathias.vulcanoDaily;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

public class DailyManager {

    private final VulcanoDailyPlugin pl;
    private final RewardStore rewardStore;
    private final PlayerDataStore dataStore;
    private final DailyNpcManager npcManager;
    private final long cooldownMillis;

    public DailyManager(VulcanoDailyPlugin pl,
                        RewardStore rewardStore,
                        PlayerDataStore dataStore,
                        DailyNpcManager npcManager) {
        this.pl = pl;
        this.rewardStore = rewardStore;
        this.dataStore = dataStore;
        this.npcManager = npcManager;
        long hours = pl.getConfig().getLong("settings.cooldown-hours", 24L);
        this.cooldownMillis = Math.max(1L, hours) * 60L * 60L * 1000L;
    }

    public void reload() {
        pl.reloadConfig();
        rewardStore.load();
    }

    public boolean canClaim(UUID uuid) {
        long last = dataStore.getLastClaim(uuid);
        return last == 0 || System.currentTimeMillis() - last >= cooldownMillis;
    }

    public long getRemaining(UUID uuid) {
        long last = dataStore.getLastClaim(uuid);
        long elapsed = System.currentTimeMillis() - last;
        if (elapsed >= cooldownMillis) return 0;
        return cooldownMillis - elapsed;
    }

    public void handleNpcClick(Player p) {
        if (!canClaim(p.getUniqueId())) {
            long remaining = getRemaining(p.getUniqueId());
            p.sendMessage(VulcanoDailyPlugin.PREFIX + Util.color(
                    "&cDu hast deine Daily bereits abgeholt.&7 Versuche es in &e" +
                            Util.formatDuration(remaining) + " &7wieder."
            ));
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.7f, 0.6f);
            return;
        }

        DailyReward reward = rewardStore.roll();
        if (reward == null) {
            p.sendMessage(VulcanoDailyPlugin.PREFIX + Util.color("&cKeine Daily-Rewards konfiguriert."));
            return;
        }

        List<DailyReward> pool = rewardStore.getRewards();
        ItemStack finalItem = reward.item().clone();

        DailyGui.openSpin(pl, p, pool, finalItem, () -> {
            dataStore.setLastClaim(p.getUniqueId(), System.currentTimeMillis());
            p.getInventory().addItem(finalItem);
            p.sendMessage(VulcanoDailyPlugin.PREFIX + Util.color("&aDu hast deine Daily-Belohnung erhalten!"));
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        });
    }
}
