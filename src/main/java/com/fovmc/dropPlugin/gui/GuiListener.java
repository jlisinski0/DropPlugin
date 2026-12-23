package com.fovmc.dropPlugin.gui;

import com.fovmc.dropPlugin.DropPlugin;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class GuiListener implements Listener {

    private final DropPlugin plugin;

    public GuiListener(DropPlugin plugin) {
        this.plugin = plugin;
    }


    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof DropGui gui)) return;
        event.setCancelled(true);

        int slot = event.getRawSlot();

        if (slot == 43 || slot == 44) {
            for (DropPlugin.Drop drop : plugin.getDrops()) {
                plugin.getConfig().set("drops." + drop.material().name() + ".enabled", slot == 44);
            }
        } else {
            int index = gui.indexOf(slot);
            if (index < 0 || index >= plugin.getDrops().size()) return;

            String path = "drops." + plugin.getDrops().get(index).material().name() + ".enabled";
            plugin.getConfig().set(path, !plugin.getConfig().getBoolean(path));
        }

        plugin.saveConfig();
        plugin.loadDrops();
        gui.refresh();

        if (event.getWhoClicked() instanceof Player player) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DropGui) {
            event.setCancelled(true);
        }
    }
}
