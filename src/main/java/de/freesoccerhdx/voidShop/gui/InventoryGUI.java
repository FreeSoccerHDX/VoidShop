package de.freesoccerhdx.voidShop.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;


import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;


public class InventoryGUI<T extends InventoryView, B extends InventoryViewBuilder<T>> {

    private static HashMap<Player, InventoryGUI<?, ?>> openInventories = new HashMap<>();
    private static Plugin pluginInstance;
    public static void init(Plugin plugin) {
        pluginInstance = plugin;
        // Register Events to handle stuff
        Bukkit.getPluginManager().registerEvents(new Listener() {

            // On click handle click event
            @EventHandler
            public void onClick(InventoryClickEvent event) {
                Player player = (Player) event.getWhoClicked();
                if(openInventories.containsKey(player)) {
                    InventoryGUI<?, ?> gui = openInventories.get(player);
                    gui.onClick(event);
                }
            }

            // On close handle close event
            @EventHandler
            public void onClose(InventoryCloseEvent event) {
                Player player = (Player) event.getPlayer();
                if (openInventories.containsKey(player)) {
                    InventoryGUI<?, ?> gui = openInventories.get(player);
                    
                    if (event.getView().equals(gui.getInventoryView())) {
                        gui.onClose(player);
                    }
                }
            }

            // On leave remove from open inventories
            @EventHandler
            public void onLeave(PlayerQuitEvent event) {
                Player player = event.getPlayer();
                if (openInventories.containsKey(player)) {
                    InventoryGUI<?, ?> gui = openInventories.get(player);
                    gui.onQuit(player);
                    openInventories.remove(player);
                }
            }

            // On Drag Event
            @EventHandler
            public void onDrag(InventoryDragEvent event) {
                Player player = (Player) event.getWhoClicked();
                if (openInventories.containsKey(player)) {
                    InventoryGUI<?, ?> gui = openInventories.get(player);
                    Set<Integer> rawSlots = event.getRawSlots();
                    boolean affectsTopInventory = false;
                    boolean affectsBottomInventory = false;
                    int topInventorySize = gui.getInventoryView().getTopInventory().getSize();
                    for (int slot : rawSlots) {
                        if (slot < topInventorySize) {
                            affectsTopInventory = true;
                        } else {
                            affectsBottomInventory = true;
                        }
                    }
                    if (affectsTopInventory && gui.defaultCancelTopInventoryDrag()) {
                        event.setCancelled(true);
                    }
                    if (affectsBottomInventory && gui.defaultCancelBottomInventoryDrag()) {
                        event.setCancelled(true);
                    }
                }
            }

        }, plugin);
    }

    public static InventoryGUI<?, ?> getOpenInventory(Player player) {
        return openInventories.get(player);
    }

    public static boolean hasGuiOpen(Player player) {
        return openInventories.containsKey(player);
    }


    private final MenuType.Typed<T, B> type;
    private final T inventoryView;

    private boolean defaultCancelTopInventoryClick = true;
    private boolean defaultCancelBottomInventoryClick = false;

    private boolean defaultCancelTopInventoryDrag = true;
    private boolean defaultCancelBottomInventoryDrag = false;

    private long minClickDelay = 250; // Minimum delay between clicks in milliseconds
    private HashMap<Player, Long> lastClickTimes = new HashMap<>();

    private ArrayList<InventoryGuiCloseEvent> closeConsumers = new ArrayList<>();
    private ArrayList<InventoryGuiClickEvent> genericClickEvents = new ArrayList<>();

    private InventoryGuiClickEvent[] slotEvents = null;
    

    public InventoryGUI(MenuType.Typed<T, B> type, String title, Player player) {
        this.type = type;
        this.inventoryView = type.builder().title(title).build(player);
        this.slotEvents = new InventoryGuiClickEvent[inventoryView.getTopInventory().getSize()];
    }

    public void minClickDelay(long delay) {
        this.minClickDelay = delay;
    }

    public long minClickDelay() {
        return this.minClickDelay;
    }

    public void open(Player player) {
        openInventories.put(player, this);
        player.openInventory(inventoryView);
    }

    public void addGenericClickEvent(InventoryGuiClickEvent event) {
        genericClickEvents.add(event);
    }

    protected void onQuit(@Nullable Player player) {
        for (InventoryGuiCloseEvent event : closeConsumers) {
            if (player != null) {
                event.onClick(true, this, player);
            }
        }

        openInventories.remove(inventoryView.getPlayer());
    }

    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        // Check for minimum click delay
        long currentTime = System.currentTimeMillis();
        if (lastClickTimes.containsKey(player)) {
            long lastClickTime = lastClickTimes.get(player);
            if (currentTime - lastClickTime < minClickDelay) {
                event.setCancelled(true);
                player.sendMessage("§cPlease wait before clicking again.");
                return;
            }
        }
        lastClickTimes.put(player, currentTime);

        // Check if the clicked inventory is the top inventory
        boolean isTopInventory = event.getClickedInventory() != null && event.getClickedInventory().equals(inventoryView.getTopInventory());
        int slot = event.getSlot();

        if(isTopInventory) {
            if (defaultCancelTopInventoryClick) {
                event.setCancelled(true);
            }
            if (defaultCancelBottomInventoryClick) {
               // Cancel Shift-Click from bottom to top inventory
                if (event.getClick().isShiftClick()) {
                    event.setCancelled(true);
                }
            }
        } else {
            if (defaultCancelBottomInventoryClick) {
                event.setCancelled(true);
            }
            if(defaultCancelTopInventoryClick) {
                // Cancel Shift-Click from bottom to top inventory
                if (event.getClick().isShiftClick()) {
                    event.setCancelled(true);
                }
            }

        }

        // First call generic click events
        for (InventoryGuiClickEvent clickEvent : genericClickEvents) {
            byte result = clickEvent.onClick(event, this, player);

            //boolean nothing = (result == 0); // RESULT_NOTHING
            boolean cancel = (result & 0x01) != 0; // RESULT_CANCEL
            boolean allow = (result & 0x02) != 0; // RESULT_ALLOW
            boolean update = (result & 0x04) != 0; // bit 1: RESULT_UPDATE
            boolean close = (result & 0x08) != 0; // bit 2: RESULT_CLOSE

            if (cancel) {
                event.setCancelled(true);
            }
            if (allow) {
                event.setCancelled(false);
            }
            if (update) {
                player.updateInventory();
            }
            if (close) {
                player.closeInventory();
                return;
            }
        }

        // Then call slot specific event if exists
        if (isTopInventory && slot >= 0 && slot < slotEvents.length && slotEvents[slot] != null) {
            InventoryGuiClickEvent slotEvent = slotEvents[slot];
            byte result = slotEvent.onClick(event, this, player);

            //boolean nothing = (result == 0); // RESULT_NOTHING
            boolean cancel = (result & 0x01) != 0; // RESULT_CANCEL
            boolean allow = (result & 0x02) != 0; // RESULT_ALLOW
            boolean update = (result & 0x04) != 0; // bit 1: RESULT_UPDATE
            boolean close = (result & 0x08) != 0; // bit 2: RESULT_CLOSE

            if (cancel) {
                event.setCancelled(true);
            }
            if (allow) {
                event.setCancelled(false);
            }
            if (update) {
                player.updateInventory();
            }
            if (close) {
                player.closeInventory();
                return;
            }
        }
    }

    public void onClose(Player player) {
        for (InventoryGuiCloseEvent event : closeConsumers) {
            byte result = event.onClick(false, this, player);

            boolean reopen = (result == 0); // RESULT_REOPEN
            boolean pass = (result & 0x01) != 0; // bit 0: RESULT_PASS
            boolean returnImmediately = (result & 0x02) != 0; // bit 1: RESULT_RETURN_IMMEDIATELY
            
            if (reopen) {
                Bukkit.getScheduler().runTaskLater(pluginInstance, () -> {
                    this.open(player);
                }, 1L); // needs delay to prevent Exceptions
            }
            if (pass) {
                continue;
            }
            if (returnImmediately) {
                return;
            }
        }

        openInventories.remove(inventoryView.getPlayer());
    }

    public void setItem(int slot, ItemStack itemStack) {
        setItem(slot, itemStack, null);
    }

    public void setItem(int slot, ItemStack itemStack, @Nullable InventoryGuiClickEvent event) {
        inventoryView.setItem(slot, itemStack);
        if (event != null) {
           slotEvents[slot] = event;
        }
    }

    public void addCloseEvent(InventoryGuiCloseEvent event) {
        closeConsumers.add(event);
    }
    
    public T getInventoryView() {
        return inventoryView;
    }

    public MenuType.Typed<T, B> getType() {
        return type;
    }

    public boolean defaultCancelTopInventory() {
        return defaultCancelTopInventoryClick;
    }

    public boolean defaultCancelBottomInventory() {
        return defaultCancelBottomInventoryClick;
    }

    public boolean defaultCancelTopInventoryDrag() {
        return defaultCancelTopInventoryDrag;
    }

    public boolean defaultCancelBottomInventoryDrag() {
        return defaultCancelBottomInventoryDrag;
    }

    public void setDefaultCancelClickTopInventory(boolean cancel) {
        this.defaultCancelTopInventoryClick = cancel;
    }

    public void setDefaultCancelClickBottomInventory(boolean cancel) {
        this.defaultCancelBottomInventoryClick = cancel;
    }

    public void setDefaultCancelDragTopInventory(boolean cancel) {
        this.defaultCancelTopInventoryDrag = cancel;
    }

    public void setDefaultCancelDragBottomInventory(boolean cancel) {
        this.defaultCancelBottomInventoryDrag = cancel;
    }
    
    public void addItem(ItemStack itemStack) {
        inventoryView.getTopInventory().addItem(itemStack);
    }

    public void addItem(ItemStack itemStack, @Nullable InventoryGuiClickEvent event) {
        int slot = inventoryView.getTopInventory().firstEmpty();
        if (slot != -1) {
            inventoryView.setItem(slot, itemStack);
            if (event != null) {
                slotEvents[slot] = event;
            }
        }
    }

    

    // decoration methods
    public void fillBorder(ItemStack itemStack) {
        Inventory gui = getInventoryView().getTopInventory();
        for (int i = 0; i < gui.getSize(); i++) {
            if (i < 9 || i >= gui.getSize() - 9 || i % 9 == 0 || i % 9 == 8) {
                gui.setItem(i, itemStack);
            }
        }
    }

    public void fillEmpty(ItemStack itemStack) {
        Inventory gui = getInventoryView().getTopInventory();
        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null || gui.getItem(i).getType().isAir()) {
                gui.setItem(i, itemStack);
            }
        }
    }


}
