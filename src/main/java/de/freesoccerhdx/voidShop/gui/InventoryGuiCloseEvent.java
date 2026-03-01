package de.freesoccerhdx.voidShop.gui;

import org.bukkit.entity.Player;

public interface InventoryGuiCloseEvent {

    public static byte RESULT_REOPEN = 0;
    public static byte RESULT_PASS = 1;
    public static byte RESULT_RETURN_IMMEDIATELY = 2; // Return immediately without reopening the inventory

    byte onClick(boolean isQuit, InventoryGUI<?, ?> gui, Player player);
    

}
