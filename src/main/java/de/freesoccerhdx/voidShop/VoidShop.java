package de.freesoccerhdx.voidShop;

import de.freesoccerhdx.voidShop.gui.InventoryGUI;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;
import java.util.logging.Logger;

public final class VoidShop extends JavaPlugin {

    private final Logger logger = getLogger();
    private CommandHandler commandHandler;
    private ShopManager shopManager;

    @Override
    public void onEnable() {
        InventoryGUI.init(this);
        shopManager = new ShopManager();
        addTestItems();
        commandHandler = new CommandHandler(this);
        registerCommands();
    }

    private void addTestItems() {
        shopManager.addShopItem(ShopCategory.SWORDS, new ShopItem(10, org.bukkit.Material.IRON_SWORD, 1, Optional.of("§6Schwert des Todes"), Optional.empty()));
        shopManager.addShopItem(ShopCategory.ARMOR, new ShopItem(20, org.bukkit.Material.IRON_HELMET, 1, Optional.empty(), Optional.of(new String[]{"§7Ein robuster Eisenhelm.", "§7Schützt deinen Kopf vor Schaden."})));
        shopManager.addShopItem(ShopCategory.BUILDING_BLOCKS, new ShopItem(5, org.bukkit.Material.STONE, 64, Optional.empty(), Optional.empty()));
        shopManager.addShopItem(ShopCategory.BUILDING_BLOCKS, new ShopItem(5, org.bukkit.Material.DIRT, 64, Optional.empty(), Optional.empty()));
        shopManager.addShopItem(ShopCategory.PICKAXES, new ShopItem(15, org.bukkit.Material.DIAMOND_PICKAXE, 1, Optional.of("§6Pickaxe of Fortune"), Optional.of(new String[]{"§7Diese Spitzhacke erhöht deine Chancen auf bessere Erze!", "§7Viel Glück beim Graben!"})));
        shopManager.addShopItem(ShopCategory.SHOVELS, new ShopItem(8, org.bukkit.Material.IRON_SHOVEL, 1, Optional.empty(), Optional.empty()));
        shopManager.addShopItem(ShopCategory.AXES, new ShopItem(12, org.bukkit.Material.STONE_AXE, 1, Optional.of("§9Axt der Äxte"), Optional.empty()));
        shopManager.addShopItem(ShopCategory.ARMOR, new ShopItem(25, org.bukkit.Material.DIAMOND_CHESTPLATE, 1, Optional.empty(), Optional.of(new String[]{"§7Ein starker Diamantbrustpanzer.", "§7Schützt deinen Körper vor Schaden."})));
    }

    private void registerCommands() {
        PluginCommand voidShopCommand = getCommand("voidshop");
        if(voidShopCommand != null) {
            voidShopCommand.setExecutor(commandHandler);
            voidShopCommand.setTabCompleter(commandHandler);
        } else {
            this.logger.severe("Der Befehl 'voidshop' konnte nicht registriert werden. Bitte überprüfe die plugin.yml.");
        }
    }

    public ShopManager getShopManager() {
        return shopManager;
    }

    @Override
    public void onDisable() {
    }
}
