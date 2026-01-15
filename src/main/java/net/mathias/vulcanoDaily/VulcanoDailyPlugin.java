package net.mathias.vulcanoDaily;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class VulcanoDailyPlugin extends JavaPlugin {

    private static VulcanoDailyPlugin instance;

    public static final String RAW_PREFIX = "[&6&lVulcano&f&lSMP&7] ";
    public static String PREFIX;

    private RewardStore rewardStore;
    private PlayerDataStore playerDataStore;
    private DailyNpcManager npcManager;
    private DailyManager dailyManager;

    public static VulcanoDailyPlugin get() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        PREFIX = Util.color(getConfig().getString("prefix", RAW_PREFIX));

        this.rewardStore = new RewardStore(this);
        rewardStore.load();

        this.playerDataStore = new PlayerDataStore(this);
        playerDataStore.load();

        this.npcManager = new DailyNpcManager(this);
        npcManager.loadAndSpawn();

        this.dailyManager = new DailyManager(this, rewardStore, playerDataStore, npcManager);

        Bukkit.getPluginManager().registerEvents(
                new DailyListener(this, dailyManager, npcManager), this
        );
        if (getCommand("dailyrewards") != null) {
            getCommand("dailyrewards").setExecutor(new DailyRewardsCmd(this, dailyManager));
        }

        if (getCommand("daily") != null) {
            getCommand("daily").setExecutor(new DailyCmd(this, npcManager, dailyManager));
        }

        getLogger().info("VulcanoDaily aktiviert.");
    }

    @Override
    public void onDisable() {
        if (npcManager != null) {
            npcManager.despawnNpc();
            npcManager.saveLocation();
        }
        if (playerDataStore != null) {
            playerDataStore.save();
        }
        getLogger().info("VulcanoDaily deaktiviert.");
    }

    public RewardStore getRewardStore() {
        return rewardStore;
    }

    public PlayerDataStore getPlayerDataStore() {
        return playerDataStore;
    }

    public DailyNpcManager getNpcManager() {
        return npcManager;
    }

    public DailyManager getDailyManager() {
        return dailyManager;
    }
}
