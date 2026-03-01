package de.freesoccerhdx.voidShop.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public interface InventoryGuiClickEvent {

    public static byte RESULT_NOTHING = 0;
    public static byte RESULT_CANCEL = 1;
    public static byte RESULT_ALLOW = 2;
    public static byte RESULT_UPDATE = 4; // Update the inventory after the click -> shouldnt be used if not explicitly needed
    public static byte RESULT_CLOSE = 8; // Close the inventory after the click

    byte onClick(InventoryClickEvent event, InventoryGUI<?, ?> gui, Player player);
    

}
