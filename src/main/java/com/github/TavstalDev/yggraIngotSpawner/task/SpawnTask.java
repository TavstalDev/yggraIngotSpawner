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
 * Periodic task that refreshes configured ingot spawn points.
 * <p>
 * For each configured location it clears nearby dropped items and spawns a newly tagged ingot.
 * </p>
 */
public class SpawnTask extends YggraTask {

    /**
     * {@inheritDoc}
     * <p>
     * Removes dropped items near each configured spawn point, then spawns a random configured ingot
     * with no velocity and immediate pickup availability. The spawned item is marked with the
     * {@code ingotSpawner.ingot} NBT flag so pickups can be handled by the plugin.
     * </p>
     */
    @Override
    public void run() {
        // Retrieve the list of spawn points from the plugin's configuration
        List<Location> spawnPoints = IngotSpawner.instance.getLocationsData().locations;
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