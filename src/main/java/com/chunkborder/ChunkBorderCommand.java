package com.chunkborder;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** /c on | off | toggle | reload */
public final class ChunkBorderCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("on", "off", "toggle");

    private final ChunkBorderPlugin plugin;
    private final BorderManager manager;
    private final Messages messages;

    ChunkBorderCommand(ChunkBorderPlugin plugin, BorderManager manager, Messages messages) {
        this.plugin = plugin;
        this.manager = manager;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("chunkborder.admin")) {
                messages.send(sender, "no-permission");
                return true;
            }
            plugin.reloadAll();
            messages.send(sender, "reload");
            return true;
        }

        if (!(sender instanceof Player player)) {
            messages.send(sender, "players-only");
            return true;
        }
        if (!player.hasPermission("chunkborder.use")) {
            messages.send(player, "no-permission");
            return true;
        }
        if (manager.isOnlyBedrock() && !BorderManager.isBedrock(player)) {
            messages.send(player, "only-bedrock");
            return true;
        }
        if (args.length == 0) {
            messages.send(player, "usage", "{label}", label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "on" -> enable(player);
            case "off" -> disable(player);
            case "toggle" -> {
                if (manager.isActive(player)) {
                    disable(player);
                } else {
                    enable(player);
                }
            }
            default -> messages.send(player, "usage", "{label}", label);
        }
        return true;
    }

    private void enable(Player player) {
        BorderManager.ChunkPos chunk = manager.enable(player);
        int minX = chunk.x() << 4;
        int minZ = chunk.z() << 4;
        messages.send(player, "enabled",
                "{x}", String.valueOf(chunk.x()),
                "{z}", String.valueOf(chunk.z()),
                "{minX}", String.valueOf(minX),
                "{maxX}", String.valueOf(minX + 15),
                "{minZ}", String.valueOf(minZ),
                "{maxZ}", String.valueOf(minZ + 15));
    }

    private void disable(Player player) {
        if (manager.disable(player)) {
            messages.send(player, "disabled");
        } else {
            messages.send(player, "already-off");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String sub : SUBCOMMANDS) {
            if (sub.startsWith(prefix)) {
                out.add(sub);
            }
        }
        if (sender.hasPermission("chunkborder.admin") && "reload".startsWith(prefix)) {
            out.add("reload");
        }
        return out;
    }
}
