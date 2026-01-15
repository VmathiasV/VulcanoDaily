package net.mathias.vulcanoDaily;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class PlayerDataStore {

    private final VulcanoDailyPlugin pl;
    private File file;
    private FileConfiguration cfg;

    public PlayerDataStore(VulcanoDailyPlugin pl) {
        this.pl = pl;
    }

    public void load() {
        file = new File(pl.getDataFolder(), "data.yml");
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                pl.getLogger().severe("Konnte data.yml nicht erstellen: " + e.getMessage());
            }
        }
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        if (cfg == null || file == null) return;
        try {
            cfg.save(file);
        } catch (IOException e) {
            pl.getLogger().severe("Konnte data.yml nicht speichern: " + e.getMessage());
        }
    }

    public long getLastClaim(UUID uuid) {
        return cfg.getLong(uuid.toString(), 0L);
    }

    public void setLastClaim(UUID uuid, long millis) {
        cfg.set(uuid.toString(), millis);
        save();
    }
}
