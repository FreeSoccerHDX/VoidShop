package de.freesoccerhdx.voidShop;

import de.freesoccerhdx.voidShop.gui.InventoryGUI;
import de.freesoccerhdx.voidShop.gui.InventoryGuiClickEvent;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;

import java.util.ArrayList;
import java.util.HashMap;

public class ShopManager {

    private HashMap<ShopCategory, ArrayList<ShopItem>> shopItems = new HashMap<>();
    private boolean isShopEnabled = true;
    private ItemStack backButton;

    public ShopManager() {
        // initialisiere die Shop-Kategorien mit leeren Listen
        for(ShopCategory category : ShopCategory.values()) {
            shopItems.put(category, new ArrayList<>());
        }

        ItemStack backButton = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backButton.getItemMeta();
        backMeta.setDisplayName("§6Zurück");
        backButton.setItemMeta(backMeta);
        this.backButton = backButton;

    }

    public void addShopItem(ShopCategory category, ShopItem item) {
        shopItems.get(category).add(item);
    }

    public boolean isShopEnabled() {
        return isShopEnabled;
    }

    public void setShopEnabled(boolean shopEnabled) {
        isShopEnabled = shopEnabled;
    }

    public void openShop(Player player) {
        if(!this.isShopEnabled) {
            player.sendMessage("§4Der VoidShop ist derzeit deaktiviert. Bitte versuche es später erneut.");
            player.playSound(player, Sound.ENTITY_RAVAGER_ROAR, SoundCategory.PLAYERS, 1.0f, 0.5f+(float)(Math.random()*0.5f));
            return;
        }
        player.playSound(player, Sound.BLOCK_ENDER_CHEST_OPEN, SoundCategory.PLAYERS, 1.0f, (float)(0.5f+Math.random()*0.5f));
        InventoryGUI<InventoryView, LocationInventoryViewBuilder<InventoryView>> categoryMenu = createCategoryMenu(player);
        categoryMenu.open(player);
    }

    private InventoryGUI<InventoryView, LocationInventoryViewBuilder<InventoryView>> createCategoryMenu(Player player) {
        InventoryGUI<InventoryView, LocationInventoryViewBuilder<InventoryView>> categoryMenu = new InventoryGUI<>(MenuType.GENERIC_3X3, "§6VoidShop", player);
        categoryMenu.setDefaultCancelClickTopInventory(true);
        categoryMenu.setDefaultCancelClickBottomInventory(false);
        categoryMenu.setDefaultCancelDragTopInventory(true);
        categoryMenu.setDefaultCancelDragBottomInventory(false);

        int i = 0;
        for(ShopCategory category : ShopCategory.values()) {
            ItemStack categoryItem = category.getDisplayItemStack(shopItems.get(category).size());
            categoryMenu.setItem(i++, categoryItem, (event, gui, clickingPlayer) -> {
                openCategory(clickingPlayer, category);
                return InventoryGuiClickEvent.RESULT_CANCEL;
            });

        }
        return categoryMenu;
    }

    private void openCategory(Player player, ShopCategory category) {
        InventoryGUI<InventoryView, InventoryViewBuilder<InventoryView>> categoryMenu = new InventoryGUI<>(MenuType.GENERIC_9X6, "§6" + category.getDisplayName(), player);
        categoryMenu.setDefaultCancelClickTopInventory(true);
        categoryMenu.setDefaultCancelClickBottomInventory(false);
        categoryMenu.setDefaultCancelDragTopInventory(true);
        categoryMenu.setDefaultCancelDragBottomInventory(false);

        ArrayList<ShopItem> items = shopItems.get(category);
        for(int i = 0; i < items.size(); i++) {
            ShopItem shopItem = items.get(i);
            ItemStack itemStack = shopItem.getDisplayItemStack();
            categoryMenu.setItem(i, itemStack, (event, gui, clickingPlayer) -> {
                shopItem.onClick(clickingPlayer);
                return InventoryGuiClickEvent.RESULT_CANCEL;
            });
        }

        // 6*9-9 = 45 -> erster Slot der letzten Reihe
        categoryMenu.setItem(6*9-9, backButton, (event, gui, clickingPlayer) -> {
            openShop(clickingPlayer);
            return InventoryGuiClickEvent.RESULT_CANCEL;
        });
        categoryMenu.open(player);
        player.playSound(player, Sound.BLOCK_CHEST_OPEN, SoundCategory.PLAYERS, 1.0f, (float)(0.5f+Math.random()*0.5f));
    }
}
