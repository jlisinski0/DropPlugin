package com.fovmc.dropPlugin.command;

import com.fovmc.dropPlugin.DropPlugin;
import com.fovmc.dropPlugin.gui.DropGui;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

public class DropCommand implements BasicCommand {
    private final DropPlugin plugin;

    public DropCommand(DropPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getSender() instanceof Player player)) return;
        new DropGui(plugin).open(player);
    }
}
