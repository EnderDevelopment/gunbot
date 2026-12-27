package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class Commands {

    private final Main plugin;

    public Commands(Main plugin) {
        this.plugin = plugin;
    }

    public boolean handle(CommandSender sender, Command command, String[] args) {
        if (!sender.hasPermission("gunbot.use")) {
            sender.sendMessage(Component.text("You do not have permission to use this command.").color(NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /gunbot <spawn|remove|list>").color(NamedTextColor.YELLOW));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "spawn" -> {
                Location loc = locationOf(sender);
                if (loc == null) {
                    sender.sendMessage(Component.text("Only players can spawn a bot at their own position, or use from console with a player argument target.").color(NamedTextColor.RED));
                    return true;
                }
                plugin.bots().spawn(loc);
                sender.sendMessage(Component.text("Gun bot spawned.").color(NamedTextColor.GREEN));
            }
            case "remove" -> {
                int removed = plugin.bots().removeAll();
                sender.sendMessage(Component.text("Removed " + removed + " gun bot(s).").color(NamedTextColor.GREEN));
            }
            case "list" -> {
                sender.sendMessage(Component.text("Active gun bots: " + plugin.bots().count()).color(NamedTextColor.GOLD));
            }
            default -> sender.sendMessage(Component.text("Usage: /gunbot <spawn|remove|list>").color(NamedTextColor.YELLOW));
        }
        return true;
    }

    private Location locationOf(CommandSender sender) {
        if (sender instanceof Player p) {
            return p.getLocation();
        }
        Player online = Bukkit.getServer().getPlayer("GunBotSpawn");
        return online != null ? online.getLocation() : null;
    }
}
