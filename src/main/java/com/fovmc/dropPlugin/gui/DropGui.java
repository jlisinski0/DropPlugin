package com.fovmc.dropPlugin.gui;

import com.fovmc.dropPlugin.DropPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class DropGui implements InventoryHolder {

    private final DropPlugin plugin;
    private final Inventory inventory;
    private static final int[] SLOTS = {10, 11, 12, 13, 14, 15, 16, 19};

    public static String name(Material material) {
        return switch (material) {
            case COBBLESTONE -> "Bruk";
            case COAL -> "Węgiel";
            case REDSTONE -> "Redstone";
            case IRON_ORE -> "Ruda żelaza";
            case GOLD_ORE -> "Ruda złota";
            case DIAMOND -> "Diament";
            case EMERALD -> "Szmaragd";
            case LAPIS_LAZULI -> "Lapis";
            default -> material.name();
        };
    }

    public DropGui(DropPlugin plugin) {
        this.plugin = plugin;
        this.inventory = Bukkit.createInventory(this, 45,
                Component.text("Drop ze stone", NamedTextColor.DARK_GRAY));
        refresh();
    }



    public int indexOf(int slot) {
        for (int i = 0; i < SLOTS.length; i++) {
            if (SLOTS[i] == slot) return i;
        }
        return -1;
    }
    public void refresh() {
        inventory.clear();

        ItemStack szklo = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        szklo.editMeta(meta -> meta.setHideTooltip(true));

        for (int i = 0; i < inventory.getSize(); i++) {

            if (i >= 20 && i <= 25) {
                continue;
            }

            if (i == 43 || i == 44) {
                continue;
            }
            inventory.setItem(i, szklo);
        }

        int index = 0;

        for (DropPlugin.Drop drop : plugin.getDrops()) {
            ItemStack item = new ItemStack(drop.material());
            item.editMeta(meta -> {
                meta.displayName(line(name(drop.material()), NamedTextColor.LIGHT_PURPLE));
                meta.lore(List.of(
                        Component.empty(),
                        line("Szansa: ", NamedTextColor.GRAY)
                                .append(line(drop.chance() + "%", NamedTextColor.LIGHT_PURPLE)),
                        line("Status: ", NamedTextColor.GRAY).append(
                                drop.enabled()
                                        ? line("Włączony", NamedTextColor.GREEN)
                                        : line("Wyłączony", NamedTextColor.RED)),
                        Component.empty()));
            });
            if (index < SLOTS.length) {
                inventory.setItem(SLOTS[index++], item);
            }
        }

        inventory.setItem(43, button(Material.RED_DYE, "Wyłącz wszystkie", NamedTextColor.RED));
        inventory.setItem(44, button(Material.LIME_DYE, "Włącz wszystkie", NamedTextColor.GREEN));
    }

    private Component line(String tekst, NamedTextColor kolor) {
        return Component.text(tekst, kolor).decoration(TextDecoration.ITALIC, false);
    }

    private ItemStack button(Material material, String tekst, NamedTextColor kolor) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> meta.displayName(line(tekst, kolor)));
        return item;
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}