package com.fovmc.dropPlugin;

import com.fovmc.dropPlugin.listener.BlockBreakingListener;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class DropPlugin extends JavaPlugin {

    public record Drop(Material material, double chance, boolean enabled) {}

    private final List<Drop> drops = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        ConfigurationSection sekcja = getConfig().getConfigurationSection("drops");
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

        getServer().getPluginManager().registerEvents(new BlockBreakingListener(this), this);
    }

    public List<Drop> getDrops() {
        return drops;
    }
}

