package de.freesoccerhdx.voidShop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public class CommandHandler implements CommandExecutor, TabCompleter {

    private final VoidShop plugin;
    private final ShopManager shopManager;

    public CommandHandler(VoidShop voidShop) {
        this.plugin = voidShop;
        this.shopManager = voidShop.getShopManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if(args.length == 0) {
            // Shop öffnen
            if(commandSender instanceof Player player) {
                shopManager.openShop(player);
            } else {
                commandSender.sendMessage("§4Dieser Befehl kann nur von einem Spieler ausgeführt werden.");
            }
            return true; // command executed successfully, no usage message needed
        } else if(args.length == 1) {
            // disable/enable/toggle Shop-Status
            if(commandSender.isOp()) {
                String subCommand = args[0].toLowerCase();
                switch (subCommand) {
                    case "disable" -> {
                        shopManager.setShopEnabled(false);
                        commandSender.sendMessage("§aDer VoidShop wurde deaktiviert.");
                    }
                    case "enable" -> {
                        shopManager.setShopEnabled(true);
                        commandSender.sendMessage("§aDer VoidShop wurde aktiviert.");
                    }
                    case "toggle" -> {
                        boolean newStatus = !shopManager.isShopEnabled();
                        shopManager.setShopEnabled(newStatus);
                        commandSender.sendMessage("§aDer VoidShop ist jetzt " + (newStatus ? "aktiviert" : "deaktiviert") + ".");
                    }
                    default -> commandSender.sendMessage("§4Ungültiges Argument. Verwende: /"+label+" <enable|disable|toggle>");
                }
            } else {
                commandSender.sendMessage("§4Dieser Befehl kann nur von einem Operator ausgeführt werden.");
            }
            return true; // command executed successfully, no usage message needed
        }
        return false; // command syntax error, show usage from plugin.yml
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1 && sender.isOp()) {
            return Stream.of("enable", "disable", "toggle")
                    .filter(opt -> opt.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
