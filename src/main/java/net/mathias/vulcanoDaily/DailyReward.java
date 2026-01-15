package net.mathias.vulcanoDaily;

import org.bukkit.inventory.ItemStack;

public record DailyReward(String id, ItemStack item, int weight) { }
