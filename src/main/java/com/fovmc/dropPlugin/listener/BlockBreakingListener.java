package com.fovmc.dropPlugin.listener;

import com.fovmc.dropPlugin.DropPlugin;
import com.fovmc.dropPlugin.gui.DropGui;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BlockBreakingListener implements Listener {

    private final DropPlugin plugin;

    public BlockBreakingListener(DropPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreakBlock(BlockBreakEvent e) {
        Player player = e.getPlayer();
        Block block = e.getBlock();
        double expChance = plugin.getConfig().getDouble("exp.chance");

        if (player.getGameMode() == GameMode.CREATIVE) return;
        if (block.getType() != Material.STONE) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        Collection<ItemStack> drops = block.getDrops(tool, player);

        e.setDropItems(false);


        if (drops.isEmpty()) return;

        if (plugin.getConfig().getBoolean("drops.COBBLESTONE.enabled")) {
            for (ItemStack item : drops) {
                give(player, block, item);
            }
        }

        int fortune = tool.getEnchantmentLevel(Enchantment.FORTUNE);
        List<Component> myDrop = new ArrayList<>();

        for (DropPlugin.Drop drop : plugin.getDrops()) {
            if (!drop.enabled() || drop.material() == Material.COBBLESTONE) continue;

            if (ThreadLocalRandom.current().nextDouble(100) < drop.chance()) {
                int quantity = ThreadLocalRandom.current().nextInt(1, fortune + 2);
                give(player, block, new ItemStack(drop.material(), quantity));
                myDrop.add(Component.text(DropGui.name(drop.material()), NamedTextColor.LIGHT_PURPLE));
            }
        }


        if (ThreadLocalRandom.current().nextDouble(100) < expChance) {
            int min = plugin.getConfig().getInt("exp.min");
            int max = plugin.getConfig().getInt("exp.max");
            int exp = ThreadLocalRandom.current().nextInt(min, max + 1);

            player.giveExp(exp, true);
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.3f, 1.0f);
        }

        if (!myDrop.isEmpty()) {
            player.sendActionBar(Component.text("Gratulacje, udało ci się wykopać: ", NamedTextColor.GRAY)
                    .append(Component.join(JoinConfiguration.commas(true), myDrop)));
        }
    }

    private void give(Player player, Block block, ItemStack item) {
        player.getInventory().addItem(item)
                .values()
                .forEach(rest -> block.getWorld().dropItemNaturally(block.getLocation(), rest));
    }
}