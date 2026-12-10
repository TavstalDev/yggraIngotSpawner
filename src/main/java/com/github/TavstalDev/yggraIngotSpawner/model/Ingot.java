package com.github.TavstalDev.yggraIngotSpawner.model;

import lombok.Getter;
import org.bukkit.Material;

/**
 * Represents a spawnable ingot definition with a selection weight and money reward.
 */
@Getter
public class Ingot {

    /** The material used when spawning this ingot. */
    private final Material material;
    /** The relative selection weight for random spawning. */
    private final int weight;
    /** The money reward granted when the ingot is picked up. */
    private final double money;

    /**
     * Creates a new ingot definition.
     *
     * @param material the material to spawn
     * @param weight   the relative selection weight
     * @param money    the money reward to grant on pickup
     */
    public Ingot(Material material, int weight, double money) {
        this.material = material;
        this.weight = weight;
        this.money = money;
    }
}
