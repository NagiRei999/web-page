package com.example.chatlink;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatLinkEvents extends JavaPlugin {

    private final Map<UUID, String> linkedUrl = new ConcurrentHashMap<>();
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("ChatLinkEvents enabled");
        // TODO: start platform listeners here
    }

    @Override
    public void onDisable() {
        getLogger().info("ChatLinkEvents disabled");
        // TODO: stop listeners
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        Player p = (Player) sender;

        if (args.length == 0) {
            p.sendMessage("/chatlink <url|off|status>");
            return true;
        }

        if (args[0].equalsIgnoreCase("off")) {
            linkedUrl.remove(p.getUniqueId());
            p.sendMessage("ChatLink stopped.");
            return true;
        }

        if (args[0].equalsIgnoreCase("status")) {
            String url = linkedUrl.get(p.getUniqueId());
            p.sendMessage(url == null ? "Not linked." : "Linked to: " + url);
            return true;
        }

        String url = args[0];
        linkedUrl.put(p.getUniqueId(), url);
        p.sendMessage("Linked: " + url);
        return true;
    }

    // Simulated entry point to be called by comment adapters
    public void onTrigger(UUID owner, String triggerWord) {
        Player target = Bukkit.getPlayer(owner);
        if (target == null) return;

        ConfigurationSection cmds = getConfig().getConfigurationSection("commands");
        if (cmds == null) return;

        for (String key : cmds.getKeys(false)) {
            List<String> triggers = cmds.getStringList(key + ".triggers");
            if (triggers.stream().anyMatch(triggerWord::contains)) {
                if (isCooldown(key)) return;
                List<String> commands = cmds.getStringList(key + ".commands");
                for (String c : commands) {
                    String replaced = c.replace("%owner%", target.getName());
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), replaced);
                }
                log(key, target.getName());
                setCooldown(key);
            }
        }
    }

    private boolean isCooldown(String key) {
        int cd = getConfig().getInt("settings.cooldown", 5);
        long now = System.currentTimeMillis();
        Long last = cooldowns.get(key);
        return last != null && (now - last) < cd * 1000L;
    }

    private void setCooldown(String key) {
        cooldowns.put(key, System.currentTimeMillis());
    }

    private void log(String event, String name) {
        if (getConfig().getBoolean("settings.log-to-console", true)) {
            getLogger().info("[ChatLink] " + event + " -> " + name);
        }
        if (getConfig().getBoolean("settings.log-to-op", true)) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.isOp()) {
                    p.sendMessage("§c[ChatLink] §f" + event + " → " + name);
                }
            }
        }
    }
}