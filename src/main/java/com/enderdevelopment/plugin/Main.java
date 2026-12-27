package com.enderdevelopment.plugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private BotManager bots;
    private Commands commands;

    @Override
    public void onEnable() {
        bots = new BotManager(this);
        commands = new Commands(this);
        bots.start();
        getLogger().info("GunBot enabled.");
    }

    @Override
    public void onDisable() {
        if (bots != null) {
            bots.stop();
        }
        getLogger().info("GunBot disabled.");
    }

    public BotManager bots() {
        return bots;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return commands.handle(sender, command, args);
    }
}
