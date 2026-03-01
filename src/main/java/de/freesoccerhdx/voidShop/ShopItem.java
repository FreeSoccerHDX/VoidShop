package de.freesoccerhdx.voidShop;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShopItem {

    private final ItemStack itemStack;
    private final ItemStack displayItemStack;
    private final int cost;

    public ShopItem(int cost, Material material, int amount, Optional<String> customDisplayName, Optional<String[]> customLore) {
        ItemStack itemStack = new ItemStack(material, amount);
        if(customDisplayName.isPresent() || customLore.isPresent()) {
            ItemMeta meta = itemStack.getItemMeta();
            customDisplayName.ifPresent(meta::setDisplayName);
            customLore.ifPresent(lore -> meta.setLore(java.util.Arrays.asList(lore)));
            itemStack.setItemMeta(meta);
        }

        ItemStack displayItemStack = itemStack.clone();
        ItemMeta displayMeta = displayItemStack.getItemMeta();
        List<String> lore = displayMeta.hasLore() ? displayMeta.getLore() : new ArrayList<>();
        lore.add(" ");
        lore.add("§7Kosten: §a" + cost + " Levels");
        displayMeta.setLore(lore);
        displayItemStack.setItemMeta(displayMeta);


        this.cost = cost;
        this.itemStack = itemStack;
        this.displayItemStack = displayItemStack;
    }

    public ItemStack getDisplayItemStack() {
        return displayItemStack;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void onClick(Player clickingPlayer) {

        if(clickingPlayer.getLevel() >= cost) {
            if(PlayerMethods.hasEmptySlot(clickingPlayer, Optional.of(itemStack))) {
                clickingPlayer.setLevel(clickingPlayer.getLevel() - cost);
                clickingPlayer.getInventory().addItem(itemStack);
                String name = itemStack.getItemMeta().hasDisplayName() ? itemStack.getItemMeta().getDisplayName() : itemStack.getType().name();
                clickingPlayer.sendMessage("§aDu hast " + cost + " Levels ausgegeben und " + itemStack.getAmount() + "x " + name + " erhalten.");
                clickingPlayer.playSound(clickingPlayer, Sound.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 0.5f+(float)(Math.random()*0.5f));
            } else {
                clickingPlayer.sendMessage("§4Du hast keinen freien Platz im Inventar, um diesen Artikel zu kaufen.");
                clickingPlayer.playSound(clickingPlayer, Sound.ENTITY_RAVAGER_ROAR, SoundCategory.PLAYERS, 1.0f, 0.5f+(float)(Math.random()*0.5f));
            }
        } else {
            clickingPlayer.sendMessage("§4Du hast nicht genug Levels, um diesen Artikel zu kaufen. Benötigt: " + cost + " Levels.");
            clickingPlayer.playSound(clickingPlayer, Sound.ENTITY_RAVAGER_ROAR, SoundCategory.PLAYERS, 1.0f, 0.5f+(float)(Math.random()*0.5f));
        }

    }
}
