package de.freesoccerhdx.voidShop;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public class PlayerMethods {

    /**
     * Prüft, ob der Spieler mindestens einen freien Slot im Inventar hat (oder ob das Item auf ein existierendes Item gestapelt werden kann).
     * (Nicht Rüstungsplätze oder offhand)
     *
     * @param player Der Spieler, dessen Inventar überprüft werden soll.
     * @return true, wenn der Spieler mindestens einen freien Slot im Inventar hat, sonst false.
     */
    public static boolean hasEmptySlot(Player player, Optional<ItemStack> itemStackOptional) {
        boolean hasEmptySlot = false;
        int itemCount = itemStackOptional.map(ItemStack::getAmount).orElse(1);

        for(int i = 0; i < 4*9; i++) {
            ItemStack targetItem = player.getInventory().getItem(i);
            if(targetItem == null || targetItem.getType().isAir()) {
                hasEmptySlot = true;
                break;
            } else if(itemStackOptional.isPresent() && targetItem.isSimilar(itemStackOptional.get())) {
                int maxStackSize = targetItem.getMaxStackSize();
                if(targetItem.getAmount() + itemCount <= maxStackSize) {
                    hasEmptySlot = true;
                    break;
                } else {
                    itemCount -= (maxStackSize - targetItem.getAmount());
                }
            }
        }


        return hasEmptySlot;
    }

}
