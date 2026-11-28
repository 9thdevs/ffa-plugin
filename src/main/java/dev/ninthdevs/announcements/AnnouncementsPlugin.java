package dev.ninthdevs.announcements;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class AnnouncementsPlugin extends JavaPlugin implements TabExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private BukkitTask task;
    private int index = 0;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        var command = getCommand("announcements");
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }

        startTask();
        getLogger().info("NinthAnnouncements enabled!");
    }

    @Override
    public void onDisable() {
        stopTask();
        getLogger().info("NinthAnnouncements disabled.");
    }

    private void startTask() {
        stopTask();

        long intervalTicks = Math.max(1, getConfig().getLong("interval-seconds", 120)) * 20L;

        task = Bukkit.getScheduler().runTaskTimer(this, this::sendNext, intervalTicks, intervalTicks);
    }

    private void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void sendNext() {
        List<String> messages = getConfig().getStringList("messages");
        if (messages.isEmpty()) return;

        String message;
        if (getConfig().getBoolean("random", false)) {
            message = messages.get(ThreadLocalRandom.current().nextInt(messages.size()));
        } else {
            if (index >= messages.size()) index = 0;
            message = messages.get(index++);
        }

        broadcast(message);
    }

    private void broadcast(String message) {
        String prefix = getConfig().getString("prefix", "");
        Component component = MM.deserialize(prefix + message);
        Bukkit.broadcast(component);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(MM.deserialize("<gray>Usage: /" + label + " <reload|broadcast <message>>"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                reloadConfig();
                index = 0;
                startTask();
                sender.sendMessage(MM.deserialize("<green>Announcements config reloaded."));
            }
            case "broadcast" -> {
                if (args.length < 2) {
                    sender.sendMessage(MM.deserialize("<red>Usage: /" + label + " broadcast <message>"));
                    return true;
                }
                broadcast(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
            }
            default -> sender.sendMessage(MM.deserialize("<red>Unknown subcommand."));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("reload", "broadcast");
        }
        return List.of();
    }
}
