package com.github.TavstalDev.yggraIngotSpawner.task;

import com.github.TavstalDev.yggraIngotSpawner.IngotSpawner;
import com.github.TavstalDev.yggraIngotSpawner.model.Ingot;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.github.TavstalDev.yggraLib.bukkit.items.INbtAccessor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.List;

/**
 * A task that handles the spawning of custom ingots at predefined locations.
 * <p>
 * This task is executed periodically and performs the following actions:
 * - Removes any existing items near the spawn points to prevent clutter.
 * - Spawns a new custom ingot at each spawn point with specific properties.
 * </p>
 */
public class SpawnTask extends YggraTask {

    /**
     * The main logic of the task, executed on each run.
     * <p>
     * This method iterates through all predefined spawn points and:
     * - Removes items within a 1-block radius of the spawn point.
     * - Retrieves a random custom ingot from the configuration.
     * - Spawns the ingot at the spawn point with no velocity, no gravity, and immediate pickup availability.
     * </p>
     */
    @Override
    public void run() {
        // Retrieve the list of spawn points from the plugin's configuration
        List<Location> spawnPoints = IngotSpawner.getLocations().locations;
        INbtAccessor nbtAccessor = IngotSpawner.instance.getService(INbtAccessor.class);
        if (nbtAccessor == null)
            return;

        // Iterate through each spawn point
        for (Location location : spawnPoints) {
            // Remove items near the spawn point to prevent clutter
            for (Entity entity : location.getWorld().getEntities()) {
                if (!(entity instanceof Item))
                    continue;
                Item item = (Item)entity;
                if (item.getLocation().distanceSquared(location) > 1.0)
                    continue;
                item.remove();
            }

            // Retrieve a random custom ingot from the configuration
            Ingot ingot = IngotSpawner.instance.config().getRandomIngot();

            // Spawn the ingot at the spawn point
            ItemStack itemStack = new ItemStack(ingot.getMaterial());
            nbtAccessor.set(itemStack, "ingotSpawner.ingot", true);
            Item goldIngot = location.getWorld().dropItem(location, itemStack);
            goldIngot.setVelocity(new Vector(0, 0, 0)); // Set no velocity
            goldIngot.setPickupDelay(0); // Allow immediate pickup
            //goldIngot.setGravity(false); // Disable gravity
            goldIngot.setPickupDelay(0); // Ensure immediate pickup
        }
    }
}