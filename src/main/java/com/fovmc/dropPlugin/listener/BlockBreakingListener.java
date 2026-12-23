package com.fovmc.dropPlugin.listener;

import com.fovmc.dropPlugin.DropPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class BlockBreakingListener implements Listener {
    private final DropPlugin plugin;

    public BlockBreakingListener(DropPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    void onBreakBlock(BlockBreakEvent e){
        Player player = e.getPlayer();
        Block block = e.getBlock();
        Material typ = block.getType();

        List<Component> myDrop = new ArrayList<>();

        if(typ != Material.STONE){
            return;
        }


        ItemStack tool = player.getInventory().getItemInMainHand();
        Collection<ItemStack> drops = block.getDrops(tool, player);
        int fortune = tool.getEnchantmentLevel(Enchantment.FORTUNE);
        int quantity = ThreadLocalRandom.current().nextInt(1, fortune + 2);

        e.setDropItems(false);

        for(ItemStack item : drops){
            Map<Integer, ItemStack> r = player.getInventory().addItem(item);
            r.values().forEach(re -> block.getWorld().dropItemNaturally(block.getLocation(), re));
        }

        for (DropPlugin.Drop drop : plugin.getDrops()) {
            if (!drop.enabled()) continue;

            if (ThreadLocalRandom.current().nextDouble(100) < drop.chance()) {
                player.getInventory().addItem(new ItemStack(drop.material(), quantity))
                        .values()
                        .forEach(r -> block.getWorld().dropItemNaturally(block.getLocation(), r));
                myDrop.add(Component.translatable(drop.material().translationKey(), NamedTextColor.DARK_PURPLE));

            }
        }
        if (!myDrop.isEmpty()) {
            player.sendActionBar(Component.text("Gratulacje udało ci się wykopać: ", NamedTextColor.GRAY)
                    .append(Component.join(JoinConfiguration.commas(true), myDrop)));
        }

    }
}
