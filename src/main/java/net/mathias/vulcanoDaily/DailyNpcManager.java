package net.mathias.vulcanoDaily;

import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DailyNpcManager {

    private final VulcanoDailyPlugin pl;
    private final NamespacedKey npcKey;

    private Location storedLocation;
    private Villager villager;
    private final List<ArmorStand> holo = new ArrayList<>();

    private File file;
    private FileConfiguration cfg;

    public DailyNpcManager(VulcanoDailyPlugin pl) {
        this.pl = pl;
        this.npcKey = new NamespacedKey(pl, "daily-npc");
    }

    public void loadAndSpawn() {
        file = new File(pl.getDataFolder(), "npc.yml");
        if (!file.exists()) {
            cfg = new YamlConfiguration();
            return;
        }
        cfg = YamlConfiguration.loadConfiguration(file);

        String worldName = cfg.getString("world");
        if (worldName == null) return;
        World w = Bukkit.getWorld(worldName);
        if (w == null) return;

        double x = cfg.getDouble("x");
        double y = cfg.getDouble("y");
        double z = cfg.getDouble("z");
        float yaw = (float) cfg.getDouble("yaw", 0);
        float pitch = (float) cfg.getDouble("pitch", 0);

        storedLocation = new Location(w, x, y, z, yaw, pitch);
        spawnNpc(storedLocation);
    }

    public void saveLocation() {
        if (storedLocation == null) return;
        if (cfg == null) cfg = new YamlConfiguration();

        cfg.set("world", storedLocation.getWorld().getName());
        cfg.set("x", storedLocation.getX());
        cfg.set("y", storedLocation.getY());
        cfg.set("z", storedLocation.getZ());
        cfg.set("yaw", storedLocation.getYaw());
        cfg.set("pitch", storedLocation.getPitch());

        try {
            cfg.save(file);
        } catch (IOException e) {
            pl.getLogger().severe("npc.yml konnte nicht gespeichert werden: " + e.getMessage());
        }
    }

    private Location center(Location in) {
        boolean center = pl.getConfig().getBoolean("settings.center-on-block", true);
        if (!center) return in.clone();
        return new Location(
                in.getWorld(),
                Math.floor(in.getX()) + 0.5,
                in.getY(),
                Math.floor(in.getZ()) + 0.5,
                in.getYaw(),
                in.getPitch()
        );
    }

    public void spawnNpc(Location loc) {
        despawnNpc();

        Location cLoc = center(loc);
        World w = cLoc.getWorld();
        if (w == null) return;

        villager = (Villager) w.spawnEntity(cLoc, EntityType.VILLAGER);
        villager.setAI(false);
        villager.setAdult();
        villager.setProfession(Villager.Profession.NONE);
        villager.setInvulnerable(true);
        villager.setPersistent(true);
        villager.setSilent(true);
        villager.setCollidable(false);
        villager.setCustomNameVisible(false);


        villager.getPersistentDataContainer().set(npcKey, PersistentDataType.BYTE, (byte) 1);

        storedLocation = cLoc.clone();

        new BukkitRunnable() {
            @Override
            public void run() {
                spawnHologram(cLoc.clone().add(0, 2.1, 0));
            }
        }.runTask(pl);
    }

    private void spawnHologram(Location base) {
        clearHologram();

        List<String> lines = pl.getConfig().getStringList("settings.holo-lines");
        if (lines.isEmpty()) {
            lines.add("&6&lDaily Rewards");
            lines.add("&7Rechtsklick zum Abholen");
        }

        double offset = 0;
        for (String line : lines) {
            Location l = base.clone().add(0, offset, 0);
            ArmorStand as = l.getWorld().spawn(l, ArmorStand.class, stand -> {
                stand.setInvisible(true);
                stand.setMarker(true);
                stand.setGravity(false);
                stand.setCustomNameVisible(true);
                stand.customName(Util.c(line));
                stand.setSmall(true);
            });
            holo.add(as);
            offset -= 0.25;
        }
    }

    public void despawnNpc() {
        if (villager != null && !villager.isDead()) {
            villager.remove();
        }
        villager = null;
        clearHologram();
    }

    private void clearHologram() {
        for (ArmorStand as : holo) {
            if (as != null && !as.isDead()) as.remove();
        }
        holo.clear();
    }

    public boolean isDailyNpc(Entity entity) {
        if (entity == null) return false;
        if (!(entity instanceof Villager)) return false;
        return entity.getPersistentDataContainer().has(npcKey, PersistentDataType.BYTE);
    }

    public void moveNpcTo(Location loc) {
        spawnNpc(loc);
        saveLocation();
    }

    public boolean hasNpc() {
        return storedLocation != null;
    }

    public Location getStoredLocation() {
        return storedLocation == null ? null : storedLocation.clone();
    }
}
