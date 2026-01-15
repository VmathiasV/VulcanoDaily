package net.mathias.vulcanoDaily;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class DailyListener implements Listener {

    private final VulcanoDailyPlugin pl;
    private final DailyManager manager;
    private final DailyNpcManager npcManager;

    public DailyListener(VulcanoDailyPlugin pl, DailyManager manager, DailyNpcManager npcManager) {
        this.pl = pl;
        this.manager = manager;
        this.npcManager = npcManager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onAnyDamage(EntityDamageEvent e) {
        Entity ent = e.getEntity();
        if (npcManager.isDailyNpc(ent)) {
            e.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (npcManager.isDailyNpc(e.getEntity())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetLivingEntityEvent e) {
        if (e.getTarget() != null && npcManager.isDailyNpc(e.getTarget())) {
            e.setCancelled(true);
        }
    }

    private boolean isDailyGui(Inventory inv) {
        InventoryHolder h = inv.getHolder();
        return h instanceof DailyGuiHolder;
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;

        Inventory top = e.getView().getTopInventory();
        if (!isDailyGui(top)) return;

        if (e.getHotbarButton() != -1) {
            e.setCancelled(true);
            return;
        }

        if (e.getClickedInventory() == top) {
            e.setCancelled(true);

            int slot = e.getSlot();
            ItemStack it = e.getCurrentItem();
            if (it == null || it.getType() == Material.AIR) return;

            int center = top.getSize() / 2;
            if (slot == center) {
                manager.handleNpcClick(p);
                p.closeInventory();
            }

            return;
        }

        if (e.isShiftClick()) {
            e.setCancelled(true);
        }

        switch (e.getAction()) {
            case MOVE_TO_OTHER_INVENTORY, COLLECT_TO_CURSOR, HOTBAR_SWAP -> e.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent e) {
        Inventory top = e.getView().getTopInventory();
        if (!isDailyGui(top)) return;

        e.getRawSlots().forEach(slot -> {
            if (slot < top.getSize()) e.setCancelled(true);
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onNpcClick(PlayerInteractEntityEvent e) {
        Entity clicked = e.getRightClicked();
        if (!npcManager.isDailyNpc(clicked)) return;

        e.setCancelled(true);
        Player p = e.getPlayer();
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 0.6f, 1.2f);
        manager.handleNpcClick(p);
    }
}
