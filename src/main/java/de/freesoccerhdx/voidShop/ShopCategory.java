package de.freesoccerhdx.voidShop;


import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public enum ShopCategory {

    SWORDS("Schwerter", Material.GOLDEN_SWORD),
    AXES("Äxte", Material.STONE_AXE),
    SHOVELS("Schaufeln", Material.IRON_SHOVEL),
    PICKAXES("Spitzhacken", Material.DIAMOND_PICKAXE),
    ARMOR("Rüstungen", Material.NETHERITE_HELMET),
    BUILDING_BLOCKS("Baublöcke", Material.BRICKS),;

    private final String displayName;
    private final Material displayMaterial;

    ShopCategory(String displayName, Material displayMaterial) {
        this.displayName = displayName;
        this.displayMaterial = displayMaterial;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getDisplayMaterial() {
        return displayMaterial;
    }

    public ItemStack getDisplayItemStack(int amount) {
        ItemStack displayItemStack = new ItemStack(amount > 0 ? displayMaterial : Material.BARRIER);
        ItemMeta meta = displayItemStack.getItemMeta();
        meta.setMaxStackSize(64);
        meta.setDisplayName("§6" + displayName);
        displayItemStack.setItemMeta(meta);
        displayItemStack.setAmount(amount > 0 ? amount : 1);
        return displayItemStack;
    }
}
