package com.github.TavstalDev.yggraIngotSpawner.events;

import com.github.TavstalDev.yggraIngotSpawner.IngotSpawner;
import com.github.TavstalDev.yggraIngotSpawner.model.Ingot;
import com.github.TavstalDev.yggraIngotSpawner.services.economy.IEconomyService;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.items.INbtAccessor;
import com.github.TavstalDev.yggraLib.bukkit.services.IChatService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupItemEvent;

/**
 * Handles player interactions related to spawned ingots.
 */
public class PlayerEventListener implements Listener {
    private final IngotSpawner plugin;
    private final IChatService chatService;
    private final IEconomyService economyService;
    private final INbtAccessor nbtAccessor;

    /**
     * Creates and registers the listener.
     *
     * @param plugin the plugin instance
     */
    public PlayerEventListener(IngotSpawner plugin) {
        this.plugin = plugin;
        chatService = plugin.getService(IChatService.class);
        economyService = plugin.getService(IEconomyService.class);
        nbtAccessor = plugin.getService(INbtAccessor.class);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Handles ingot pickups by rewarding the player and removing the spawned item.
     *
     * @param event the pickup event
     */
    @EventHandler
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        Item item = event.getItem();

        // Retrieve the custom ingot configuration for the item's material
        Ingot ingot = plugin.config().getIngotByMaterial(item.getItemStack().getType());
        if (ingot == null)
            return;

        if (ingot.getMoney() <= 0)
            return;

        Boolean result = nbtAccessor.getBoolean(item.getItemStack(), "ingotSpawner.ingot");
        if (result == null || !result)
            return;

        // Cancel the pickup event and remove the item from the world
        event.setCancelled(true);
        item.remove();

        // Deposit the ingot's monetary value into the player's account
        economyService.deposit(player, ingot.getMoney());

        // Send a localized message to the player about the ingot pickup
        chatService.sendLocalizedMsg(player, "general.ingot.pickup", MapUtil.of(
                "value", String.valueOf(ingot.getMoney())
        ));
    }
}