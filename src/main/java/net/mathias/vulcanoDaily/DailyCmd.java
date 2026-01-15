package net.mathias.vulcanoDaily;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DailyCmd implements CommandExecutor, TabCompleter {

    private final VulcanoDailyPlugin pl;
    private final DailyNpcManager npcManager;
    private final DailyManager dailyManager;

    public DailyCmd(VulcanoDailyPlugin pl, DailyNpcManager npcManager, DailyManager dailyManager) {
        this.pl = pl;
        this.npcManager = npcManager;
        this.dailyManager = dailyManager;
    }

    private boolean isAdmin(CommandSender s) {

        return s.isOp() || s.hasPermission("vulcano.daily.admin");
    }

    private void msg(CommandSender s, String m) {
        s.sendMessage(VulcanoDailyPlugin.PREFIX + Util.color(m));
    }

    private void help(CommandSender s) {
        msg(s, "&6&lDaily Admin-Commands:");
        msg(s, "&e/daily npc spawn &7- NPC an deiner Position spawnen");
        msg(s, "&e/daily npc move &7- NPC zu dir verschieben");
        msg(s, "&e/daily npc remove &7- NPC löschen (auch alte NPCs)");
        msg(s, "&e/daily npc tp &7- zu NPC teleportieren");
        msg(s, "&e/daily npc info &7- NPC Info anzeigen");
        msg(s, "&7Für Spieler: &e/dailyrewards &7öffnet das Daily-GUI.");
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {


        if (a.length == 0) {
            if (!isAdmin(s)) {
                msg(s, "&cKeine Rechte. Nutze &e/dailyrewards &cfür deine tägliche Belohnung.");
                return true;
            }
            help(s);
            return true;
        }


        if (a[0].equalsIgnoreCase("npc")) {

            if (!isAdmin(s)) {
                msg(s, "&cKeine Rechte. (&7vulcano.daily.admin&c)");
                return true;
            }

            if (a.length == 1) {
                help(s);
                return true;
            }

            String sub = a[1].toLowerCase();

            switch (sub) {

                case "spawn":
                case "set": {
                    if (!(s instanceof Player p)) {
                        msg(s, "&cNur ingame.");
                        return true;
                    }

                    Location loc = p.getLocation();
                    npcManager.spawnNpc(loc);
                    npcManager.saveLocation();

                    msg(s, "&aDaily-NPC gespawnt bei &e" +
                            loc.getWorld().getName() + " " +
                            loc.getBlockX() + " " +
                            loc.getBlockY() + " " +
                            loc.getBlockZ());
                    break;
                }

                case "move": {
                    if (!(s instanceof Player p)) {
                        msg(s, "&cNur ingame.");
                        return true;
                    }

                    Location loc = p.getLocation();
                    npcManager.moveNpcTo(loc);

                    msg(s, "&aDaily-NPC zu dir verschoben.");
                    break;
                }

                case "remove":
                case "delete": {

                    npcManager.despawnNpc();

                    int removed = 0;
                    for (World w : Bukkit.getWorlds()) {
                        for (Villager v : w.getEntitiesByClass(Villager.class)) {
                            if (npcManager.isDailyNpc(v)) {
                                v.setInvulnerable(false);
                                v.remove();
                                removed++;
                            }
                        }
                    }

                    File f = new File(pl.getDataFolder(), "npc.yml");
                    if (f.exists()) f.delete();

                    msg(s, "&aDaily-NPC entfernt. &7(Gelöscht: &e" + removed + "&7)");
                    break;
                }

                case "tp": {
                    if (!(s instanceof Player p)) {
                        msg(s, "&cNur ingame.");
                        return true;
                    }

                    Location loc = npcManager.getStoredLocation();
                    if (loc == null) {
                        msg(s, "&cKein NPC gespeichert.");
                        return true;
                    }

                    p.teleport(loc);
                    msg(s, "&aTeleportiert zum Daily-NPC.");
                    break;
                }

                case "info": {
                    Location loc = npcManager.getStoredLocation();
                    if (loc == null) {
                        msg(s, "&cKein NPC gespeichert.");
                        return true;
                    }

                    msg(s, "&6&lDaily-NPC Info:");
                    msg(s, "&7Welt: &e" + loc.getWorld().getName());
                    msg(s, "&7X/Y/Z: &e" + loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ());
                    msg(s, "&7Yaw/Pitch: &e" + Math.round(loc.getYaw()) + " / " + Math.round(loc.getPitch()));
                    break;
                }

                default:
                    help(s);
            }

            return true;
        }


        help(s);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String alias, String[] a) {
        if (!isAdmin(s)) return Collections.emptyList();

        if (a.length == 1) {
            return startsWith(a[0], List.of("npc"));
        }

        if (a.length == 2 && a[0].equalsIgnoreCase("npc")) {
            return startsWith(a[1], List.of("spawn", "move", "remove", "tp", "info"));
        }

        return Collections.emptyList();
    }

    private List<String> startsWith(String in, List<String> opts) {
        if (in == null || in.isEmpty()) return new ArrayList<>(opts);
        String low = in.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String o : opts) if (o.startsWith(low)) out.add(o);
        return out;
    }
}
