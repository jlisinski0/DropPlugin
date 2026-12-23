package com.fovmc.dropPlugin;

import com.fovmc.dropPlugin.command.DropCommand;
import com.fovmc.dropPlugin.gui.GuiListener;
import com.fovmc.dropPlugin.listener.BlockBreakingListener;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class DropPlugin extends JavaPlugin {

    public record Drop(Material material, double chance, boolean enabled) {}

    private final List<Drop> drops = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadDrops();

        registerCommand("drop", "Edycja dropów", new DropCommand(this));
        getServer().getPluginManager().registerEvents(new BlockBreakingListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
    }

    public void loadDrops() {
        drops.clear();

        ConfigurationSection sekcja = getConfig().getConfigurationSection("drops");
        if (sekcja == null) {
            getLogger().warning("Brak sekcji 'drops' w config.yml");
            return;
        }

        for (String nazwa : sekcja.getKeys(false)) {
            Material material = Material.matchMaterial(nazwa);
            if (material == null) {
                getLogger().warning("Zły materiał w configu: " + nazwa);
                continue;
            }
            drops.add(new Drop(material,
                    sekcja.getDouble(nazwa + ".chance"),
                    sekcja.getBoolean(nazwa + ".enabled")));
        }
    }

    public List<Drop> getDrops() {
        return drops;
    }
}
