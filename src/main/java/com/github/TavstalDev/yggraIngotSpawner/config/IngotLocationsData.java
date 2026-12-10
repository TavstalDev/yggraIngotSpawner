package com.github.TavstalDev.yggraIngotSpawner.config;

import com.github.TavstalDev.yggraIngotSpawner.IngotSpawner;
import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores and manages configured ingot spawn locations.
 */
public class IngotLocationsData extends YggraConfig {

    /** In-memory list of configured spawn locations. */
    public List<Location> locations = new ArrayList<>();

    /**
     * Creates the locations configuration backed by {@code locations.yml}.
     */
    public IngotLocationsData() {
        super(IngotSpawner.instance, "locations.yml", null);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ensures the {@code locations} entry exists and populates the in-memory {@link #locations} list
     * from the stored serialized values.
     * </p>
     */
    @Override
    protected void loadDefaults() {
        if (!this.exists("locations")) {
            resolve("locations", new ArrayList<>());
        }

        List<String> rawData = this.getStringList("locations");
        if (rawData == null)
            rawData = new ArrayList<>();
        if (locations == null)
            locations = new ArrayList<>();

        for (String entry : rawData) {
            locations.add(deserializeLocation(entry));
        }
    }

    /**
     * Adds a new location to the list of spawn locations and saves the updated list.
     *
     * @param location The `Location` object to be added.
     */
    public void addLocation(Location location) {
        if (locations == null)
            return;
        locations.add(location);
        saveLocations();
    }

    /**
     * Removes a location from the list of spawn locations if it matches the given location.
     * <p>
     * A location is considered a match if it is the same location object/value, or if it is in the
     * same world and within 1 block (distance squared less than {@code 1}).
     * </p>
     *
     * @param location the location to remove
     * @return {@code true} if a location was removed, {@code false} otherwise
     */
    public boolean removeLocation(Location location) {
        if (locations == null)
            return false;

        boolean result = locations.removeIf(loc -> loc.equals(location) || loc.getWorld().equals(location.getWorld())
                && loc.distanceSquared(location) < 1);
        saveLocations();
        return result;
    }

    /**
     * Saves the current list of spawn locations to the configuration file.
     * <p>
     * The locations are serialized into strings and stored under the `locations` key.
     * </p>
     */
    private void saveLocations() {
        if (locations == null)
            return;

        List<String> serializedData = new ArrayList<>();
        for (Location loc : locations) {
            serializedData.add(serializeLocation(loc));
        }
        set("locations", serializedData);
        save();
    }

    /**
     * Serializes a `Location` object into a string representation.
     * <p>
     * The format is: `worldName,x,y,z`.
     * </p>
     *
     * @param location The `Location` object to serialize.
     * @return The serialized string representation of the location.
     */
    private String serializeLocation(Location location) {
        return location.getWorld().getName() + "," +
                location.getX() + "," +
                location.getY() + "," +
                location.getZ();
    }

    /**
     * Deserializes a string representation of a location into a `Location` object.
     * <p>
     * The string format should be: `worldName,x,y,z`.
     * </p>
     *
     * @param s The serialized string representation of the location.
     * @return The deserialized `Location` object.
     */
    private Location deserializeLocation(String s) {
        String[] parts = s.split(",");
        return new Location(Bukkit.getWorld(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
    }
}
