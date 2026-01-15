package net.mathias.vulcanoDaily;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DailyRewardsCmd implements CommandExecutor {

    private final VulcanoDailyPlugin plugin;
    private final DailyManager dailyManager;

    public DailyRewardsCmd(VulcanoDailyPlugin plugin, DailyManager dailyManager) {
        this.plugin = plugin;
        this.dailyManager = dailyManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cNur Spieler können diesen Befehl verwenden.");
            return true;
        }

        if (!p.hasPermission("vulcano.daily.use")) {
            p.sendMessage(Util.color(VulcanoDailyPlugin.PREFIX + "&cDu hast keine Berechtigung."));
            return true;
        }


        dailyManager.handleNpcClick(p);
        return true;
    }
}
